# 로그인

아이디와 비밀번호를 통한 로그인을 진행하고 인증토큰을 받아 처리하는 컴포넌트

## 서비스 상태 (현재 모듈 기준)

| 항목 | 내용 |
|------|------|
| **역할** | 로그인·JWT(Access/Refresh) 쿠키 발급·재발급·로그아웃 |
| **애플리케이션명** | `EgovLogin` → Eureka `EGOVLOGIN` |
| **포트** | `0`(랜덤). **Gateway** `http://localhost:9000/uat/uia/...` |
| **Config Server** | 사용 |
| **Eureka** | 등록 |
| **필수** | **Redis** (`spring.redis`, 기본 `localhost:6379`) — refreshToken·로그인 실패 횟수 저장 |
| **DB** | JPA·QueryDSL, ConfigServer 공통 datasource (기본 내장 HSQLDB). 사용자 `MSATNUSERINFO`, 권한·롤 테이블 |
| **보안** | 표준프레임워크 Security 간소화 스타터(`org.egovframe.security.spring.boot.starter` 4.3.2, Spring Security 5.8.16-egov.2) — 권한·롤(URL 패턴) 조회용. 설정은 `Globals.auth: security`, `org.egovframe.security.*`(`excludeList`, `logoutUrl` 등) |

※ **로그인정책(IP 제한 등)** 은 별도 모듈 `EgovLoginPolicy` (`/uat/uap`) 이다.

## 프로젝트 구성

``` text
  EgovLogin
    ├ /src/main
    │   ├ java
    │   │   └ egovframework.com
    │   │       ├ config
    │   │       ├ filter
    │   │       ├ pagination
    │   │       ├ security
    │   │       ├ uat
    │   │       │  └ uia
    │   │       └ EgovLoginApplication
    │   │
    │   └ resources
    │       ├ messages.egovframework.com
    │       │   └ uat.uia
    │       ├ static
    │       ├ templates.egovframework.com.uat
    │       │   └ uia
    │       └ application.yml
    └ pom.xml
```

- 로그인 (`/uat/uia`) : 화면 `loginView`·`loginForbidden`, API `actionLogin`·`actionLogout`, Gateway 전용 `validateRefreshToken`·`recreateAccessToken`

## 화면 구성

### 1. 로그인
  - userID와 userPW를 이용해 로그인 (`POST /uat/uia/actionLogin`, 화면은 `/uat/uia/loginView`)
   ![login](https://github.com/user-attachments/assets/1253495b-7a9d-485a-82f2-e45da880ff4d)

  - 일반(GNR), 기업(ENT), 업무(USR) 회원별 로그인 가능
  - 비밀번호는 `EgovLoginManageService` 에서 BCrypt 로 검증하며, 사용자 상태(`MSATNUSERINFO.USER_STTUS`)가 승인(`P`)인 계정만 로그인할 수 있다. 로그인정책(`EgovLoginPolicy`)의 IP 제한과 로그인 실패 잠금(`egov.login.lock`, `lockCount` 5회, `lockMinutes` 30분, 실패 횟수는 Redis 저장)을 먼저 확인한다.

  - 사용자의 권한 및 역할(Role) 정보를 조회 (`EgovLoginManageAPIController`)
      ```java
          // 1. 롤-권한 매핑을 DB 에서 다시 읽어 최신 상태로 반영
          securityMetadataRefresher.refresh();

          // 사용자의 ID와 비밀번호로 인증 토큰을 생성하고 Security 간소화 서비스의 AuthenticationManager 로 인증
          Authentication authentication = new UsernamePasswordAuthenticationToken(loginDTO.getId(), loginDTO.getPassword());
          SecurityContextHolder.getContext().setAuthentication(authenticationManager.authenticate(authentication));

          // 권한 및 Role 정보 조회 (4.3.2 스타터에는 롤-패턴 조회 API 가 없어 EgovSecurityMetadataRefresher 가 sqlRolesAndUrl 쿼리로 계산)
          List<Map.Entry<String, String>> rolePatternList = securityMetadataRefresher.getRoleAndPatternList();
          List<String> authorList = EgovUserDetailsHelper.getAuthorities();

          // 권한에 해당하는 Role(URL 패턴) 정보를 문자열 형태로 설정 >> token 에서 사용
          String accessiblePatterns = securityMetadataRefresher.getAccessiblePatterns(rolePatternList, authorList);

          // SecurityContextHolder 삭제
          new SecurityContextLogoutHandler().logout(request, response, authentication);
      ```

  - 로그인 정보를 이용해 AccessToken·RefreshToken 을 발급
      ```java
          @PostMapping("/actionLogin")
          public ResponseEntity<?> actionLogin(@RequestBody LoginVO loginVO, HttpServletRequest request, HttpServletResponse response) {
                  .
                  .
                  .
                  // 2. 토큰 발급 및 Redis 저장 (기존 토큰 폐기)
                  String accessToken = jwtProvider.createAccessToken(tokenVO);
                  String refreshToken = jwtProvider.createRefreshToken(tokenVO);
                  .
                  .
                  String tokenKey = jwtProvider.generateHash(accessToken);
                  authorizeTokenService.saveTokenById(tokenKey, tokenVO.getUserId(), refreshExpiration);
                  authorizeTokenService.saveToken(tokenVO.getUserId(), tokenKey, refreshToken, refreshExpiration);

                  // 3. 토큰은 HttpOnly 쿠키로만 전달 (응답 본문 미포함)
                  long accessMaxAge = Long.parseLong(jwtProvider.getAccessExpiration()) / 1000 + 60;
                  long refreshMaxAge = Long.parseLong(refreshExpiration) / 1000;
                  response.addHeader(HttpHeaders.SET_COOKIE, jwtProvider.createCookie("accessToken", accessToken, accessMaxAge).toString());
                  response.addHeader(HttpHeaders.SET_COOKIE, jwtProvider.createCookie("refreshToken", refreshToken, refreshMaxAge).toString());

                  Map<String, Object> message = new HashMap<>();
                  message.put("status", "loginSuccess");
                  message.put("userInfo", loginDTO.getName() + "(" + loginDTO.getId() + ")");
                  message.put("userId", loginDTO.getId());
                  message.put("errors", "");
                  return ResponseEntity.ok(message);
          }
      ```
      1. jwtProvider를 이용해 accessToken과 refreshToken을 발급하고, refreshToken 은 Redis 에 저장(로그인할 때마다 기존 토큰 폐기)
      2. 발급된 Token은 HttpOnly·SameSite=Strict cookie에 저장 (Secure 속성은 `token.cookieSecure`)
          * 브라우저 > 개발자모드(F12) > 애플리케이션 > 쿠키 > 페이지 URL 에서 확인 가능
        ![cookie_token](https://github.com/user-attachments/assets/aed367b1-b4da-423b-a600-2e260951b2e8)
      3. accessToken의 지정된 시간이 종료되면 GatewayServer 의 `Auth` 필터가 refreshToken 으로 accessToken 을 재발급받는다.
         `/uat/uia/validateRefreshToken`·`/uat/uia/recreateAccessToken` 은 Gateway 내부 호출 전용이며 외부 요청은 Gateway 에서 403 으로 차단된다.

          ```java
            // Gateway 전용: refreshToken 으로 accessToken 재발급
            @GetMapping("/recreateAccessToken")
            @ResponseBody
            public ResponseEntity<?> recreateAccessToken(@RequestHeader String refreshToken) {
                String username = jwtProvider.decrypt(jwtProvider.extractUserId(refreshToken));
                AuthorizeToken authToken = ObjectUtils.isEmpty(username) ? null : authorizeTokenService.findToken(username);
                if (ObjectUtils.isEmpty(authToken) || !authToken.getRefreshToken().equals(refreshToken)) {
                    return ResponseEntity.badRequest().body("Invalid refresh token");
                }
                String newAccessToken = jwtProvider.recreateAccessToken(refreshToken); // refreshToken 의 userId·userNm·uniqId·authLs 클레임 복사, accessSecret 으로 서명
                .
                .
                response.put("accessToken", newAccessToken);
                response.put("status", "success");
                return ResponseEntity.ok(response);
            }
          ```

          *accessToken과 refreshToken의 시간(`token.accessExpiration`, `token.refreshExpiration`)은 ConfigServer에서 지정할 수 있음

### 2. 로그아웃

로그아웃(`POST /uat/uia/actionLogout`) 시 Redis 에 저장된 토큰을 폐기하고 cookie에 저장된 accessToken과 refreshToken 삭제
  ``` java
        @PostMapping("/actionLogout")
        public ResponseEntity<?> actionLogout(@RequestHeader(value = "refreshToken", required = false) String refreshToken,
                                              HttpServletRequest request, HttpServletResponse response) {
            // 헤더 미전달 시 쿠키의 refreshToken 으로 Redis 토큰 폐기
            String token = ObjectUtils.isEmpty(refreshToken) ? jwtProvider.getCookie(request, "refreshToken") : refreshToken;
            .
            .
            jwtProvider.deleteCookie(request, response, "accessToken");
            jwtProvider.deleteCookie(request, response, "refreshToken");
            return ResponseEntity.ok(message);
        }
  ```

### 3. Redis 구성방법 - Docker 이미지를 이용
- 루트의 `docker-compose/redis` 에서 `docker compose up -d` 로 실행하는 것을 권장한다 (`redis:7-alpine`, 컨테이너명 `egov-redis`, `127.0.0.1:${REDIS_PORT:-6379}` 바인딩, 비밀번호 `${REDIS_PASSWORD:-redis001}`)
- 직접 실행하려면 docker run 명령어 실행</br>
  `docker run -d --name egov-redis -p 127.0.0.1:6379:6379 redis:7-alpine redis-server --requirepass redis001`
    - --name <컨테이너명>
    - -p <포트>
    - --requirepass <Redis에서 사용할 비밀번호>
    - <redis 이미지 이름>
- `application.yml` 의 `spring.redis.*`(`REDIS_HOST`, `REDIS_PORT`, `REDIS_PASSWORD`, 기본 `localhost:6379`/`redis001`) 값과 동일하게 서버 실행 필요 (`AuthorizeTokenRedisConfig` 가 이 값을 사용)
- 로그인 후 redis-cli를 통해 등록된 key값을 확인할 수 있다.
    - docker redis의 cli 접속 : `docker exec -it egov-redis redis-cli -a redis001`
    - 등록된 모든 키 값 확인 : `keys *`
    - 특정 Key의 값 확인 : `get <KEY값>`

## 유의사항

- 본 모듈 `pom.xml` 기준 **Java 1.8**. Redis 에 접속할 수 없으면 로그인이 실패한다 (화면: 요청처리를 실패하였습니다, HTTP 503).

## 참조
