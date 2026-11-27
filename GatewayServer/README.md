# GatewayServer

## 서비스 상태 (현재 모듈 기준)

| 항목 | 내용 |
|------|------|
| **역할** | Spring Cloud **Gateway** (WebFlux). 라우팅·CORS·JWT(`Auth` 필터) 처리 |
| **애플리케이션명** | `GatewayServer` |
| **포트** | `9000` (고정) — 브라우저·클라이언트의 **단일 진입점** |
| **Config Server** | `optional:configserver:${CONFIG_SERVER_URL:http://localhost:8888}` (Basic 인증 `CONFIG_SERVER_USERNAME`/`CONFIG_SERVER_PASSWORD`), 프로필 `local` |
| **Eureka** | 클라이언트로 등록·조회 (`lb://서비스명` 로드밸런싱, `EUREKA_URL`) |
| **선행 조건** | EurekaServer, ConfigServer |

## 라우팅 개요

`src/main/resources/application.yml` 의 `spring.cloud.gateway.server.webflux.routes` 에 정의된다.

| 클라이언트 경로(접두) | 백엔드(Eureka) | 비고 |
|----------------------|----------------|------|
| `/` | - | `/main/` 으로 302 리다이렉트 |
| `/main/**` | `lb://EGOVMAIN` | 메인 (`/main` 접두 제거 후 전달 → 로그인 화면으로 이동) |
| `/uat/uia/validateRefreshToken`, `/uat/uia/recreateAccessToken` | - | Gateway 내부 호출 전용 토큰 API, 외부 요청은 403 |
| `/uat/uia/**` | `lb://EGOVLOGIN` | 로그인 (Auth 필터 미적용) |
| `/uat/uap/**` | `lb://EGOVLOGINPOLICY` | 로그인정책 |
| `/sec/ram/**`, `/sec/rgm/**`, `/sec/gmt/**`, `/sec/rmt/**` | `lb://EGOVAUTHOR` | 권한·권한그룹·그룹·롤 |
| `/cop/bls/**`, `/cop/bbs/**`, `/cop/brd/**`, `/cop/cmy/**` | `lb://EGOVBOARD` | 블로그·게시판·게시글·커뮤니티 |
| `/uss/olp/qmc/**`, `qri`, `qtm`, `qrm`, `qqm`, `qim` | `lb://EGOVQUESTIONNAIRE` | 설문 |
| `/sym/ccm/ccc/**`, `/sym/ccm/cde/**`, `/sym/ccm/cca/**` | `lb://EGOVCMMNCODE` | 공통분류코드·공통상세코드·공통코드 |
| `/ext/ops/**` | `lb://EGOVSEARCH` | 검색 UI·API |

- 보호가 필요한 경로(`/uat/uia/**`, `/main/**` 제외 전부)에는 `filters: - Auth` 가 붙어 `accessToken` 쿠키(JWT)를 검사한다.
  - accessToken 이 없거나 만료되면 `refreshToken` 쿠키로 EgovLogin 에 검증(`validateRefreshToken`)·재발급(`recreateAccessToken`)을 요청하고, 실패하면 토큰 쿠키를 지우고 `/uat/uia/loginView` 로 302 이동한다.
  - 토큰의 권한 URL 패턴(`MSATNROLEINFO.ROLE_PTTRN`)에 맞지 않으면 `/uat/uia/loginForbidden` 으로 이동한다.
  - 인증된 요청에는 사용자 정보 헤더와 Gateway 서명 헤더(`X-GATEWAY-TIMESTAMP`, `X-GATEWAY-SIGNATURE`, HMAC 키 `gateway.internalSecret` = `GATEWAY_INTERNAL_SECRET`)를 붙여 전달하며, 각 서비스는 이 서명을 검증한다.
- `StripTrustHeadersGlobalFilter` 가 외부 클라이언트가 보낸 내부 신뢰 헤더를 Gateway 진입 시 제거한다.
- CORS 는 `http://localhost` 에 대해 `GET`·`POST` 만 허용한다 (`globalcors`).

## 유의사항

- 본 모듈 `pom.xml` 기준 **Java 17** (`spring-cloud-starter-gateway-server-webflux`).
- JWT 서명키(`token.accessSecret`·`token.refreshSecret`)와 Gateway 서명키는 ConfigServer `config/application-local.yml` 에서 읽는다.
