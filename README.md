# 표준프레임워크 MSA 공통컴포넌트
[![eGovFrame](https://img.shields.io/badge/eGovFrame-5.1.0-134F8C?labelColor=white&logo=data:image/svg%2Bxml;base64,PHN2ZyB4bWxucz0iaHR0cDovL3d3dy53My5vcmcvMjAwMC9zdmciIHZpZXdCb3g9IjAgMCAxNzMuMjgyIDE3My4yODIiPjxwYXRoIGZpbGw9IiNmZmYiIGQ9Ik0xNzMuMjgyIDg2LjY1YzAgNDcuODQ0LTM4Ljc5NCA4Ni42MzItODYuNjQ2IDg2LjYzMkMzOC43OTkgMTczLjI4MiAwIDEzNC40OTQgMCA4Ni42NSAwIDM4Ljc4OCAzOC43OTkgMCA4Ni42MzYgMGM0Ny44NTIgMCA4Ni42NDYgMzguNzg4IDg2LjY0NiA4Ni42NSIvPjxwYXRoIGZpbGw9IiMwMDM3NjQiIGQ9Ik0xMjcuMzg5IDgwLjU5OGMtMTMuNzkxLTkuMzY1LTMxLjQzOS01LjU0Mi00MC43MTcgOC41MzMtNy43MiAxMS43NjctMTkuNDA1IDEzLjIzNS0yMy45MDYgMTMuMjM1LTE0Ljc1MSAwLTI0LjgyNC0xMC4zNjctMjcuODE4LTIxLjA5NWgtLjAxYy0uMDM5LS4xMDgtLjA1OS0uMi0uMDktLjMwNy0uMDI1LS4xMi0uMDU2LS4yMzMtLjA4OS0uMzY2LTEuMTc3LTQuNDY3LTEuNDY3LTYuNjA5LTEuNDY3LTExLjM2OCAwLTI1LjY1IDI2LjMyMS01NC4yMTMgNjQuMjE1LTU0LjIxMyAzOC44MjkgMCA2MS4wNSAyOS41NDUgNjYuNzggNDUuOTc5LS4xMDctLjI5NS0uMjA5LS41ODEtLjI5MS0uODc3LTExLjAxNS0zMi4xMjUtNDEuNDc0LTU1LjIxNi03Ny4zNTctNTUuMjE2LTQ1LjEzIDAtODEuNzI5IDM2LjU5LTgxLjcyOSA4MS43MzkgMCA0MC4zNTEgMjkuMTA4IDc0Ljg5MSA2OS40NzkgNzQuODkxIDMyLjE5NyAwIDUzLjg0Mi0xOC4wNTIgNjMuNzU3LTQyLjkzIDUuNDUtMTMuNjE0IDEuNTk1LTI5LjYwNS0xMC43NTctMzguMDA1Ii8%2BPHBhdGggZmlsbD0iI2U0MDMyZSIgZD0iTTE2NC43ODggNjIuNTg5Yy00Ljc3Ny0xNi4wMjYtMjcuMTUzLTQ3LjU3MS02Ny4yODItNDcuNTcxLTM3Ljg5NCAwLTY0LjIxNCAyOC41NjMtNjQuMjE0IDU0LjIxMiAwIDQuNzU5LjI5IDYuOTAxIDEuNDY2IDExLjM2OC0uNDg5LTEuOTUxLS43NC0zLjkwOC0uNzQtNS44MjMgMC0yNi43MjEgMjYuNzQxLTQ1LjIyNyA1NC4yNDgtNDUuMjI3IDM3LjIxOCAwIDY3LjM4OCAzMC4xNzQgNjcuMzg4IDY3LjM5IDAgMjkuMTczLTE2Ljc4NSA1NC40MzctNDEuMTc5IDY2LjU2NXYuMDIzYzMxLjQ1NS0xMS4zOTEgNTMuOTA4LTQxLjUxMiA1My45MDgtNzYuODg0IDAtOC4zNzgtMS4xMjctMTUuNzU5LTMuNTk1LTI0LjA1MyIvPjwvc3ZnPg%3D%3D)](https://www.egovframe.go.kr)
[![Java](https://img.shields.io/badge/Java-17-007396?logo=openjdk&logoColor=white)](https://openjdk.org/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.5.16-F2F4F9?logo=spring-boot)](https://spring.io/projects/spring-boot)
[![maven](https://img.shields.io/badge/Maven-C71A36?logo=apache-maven&logoColor=white)](https://maven.apache.org/)
[![CSS3](https://img.shields.io/badge/CSS3-1572B6?logo=css&logoColor=white)](https://developer.mozilla.org/docs/Web/CSS)
[![html5](https://img.shields.io/badge/HTML5-E34F26?logo=html5&logoColor=white)](https://developer.mozilla.org/docs/Web/HTML)
[![javascript](https://img.shields.io/badge/javascript-F7DF1E?logo=javascript&logoColor=black)](https://developer.mozilla.org/docs/Web/JavaScript)
[![jQuery](https://img.shields.io/badge/jquery-%230769AD.svg?logo=jquery&logoColor=white)](https://jquery.com/)

## 프로젝트 소개

해당 프로젝트는 Spring Boot, Spring Data JPA, Spring Cloud를 이용하여 MSA 형식으로 제작되어 기존 공통컴포넌트 23종으로 구성되어있다.

### 프로젝트 환경

프로젝트에서 사용된 환경 프로그램 정보는 다음과 같다.

| 프로그램 명 | 버전 명                                  |
| :----- |:--------------------------------------|
| Java   | 17 (각 모듈 `pom.xml` 기준) |
| Spring Boot | 3.5.16 (`egovframe-boot-starter-parent` 5.1.0) |
| Spring Cloud | 2025.0.3                              |
| Docker Desktop | 4.39.0 |
| Open Search | 2.15.0 |
| Python | 3.11.5 (Embedding 용 Model export 시 사용) |

### 프로젝트 구성

```
  egovframe-msa-common-components (멀티 모듈 Maven)
    ├ DATABASE          … DB별 DDL·DML 스크립트 (hsql, mysql, maria, oracle, postgres, cubrid, tibero, altibase, goldilocks)
    ├ ConfigServer      … 중앙 설정 (native, classpath:/config) + 전 서비스 공유 HSQLDB 서버 (기본 DB, 포트 9001, 기동 시 DATABASE/hsql 로 초기화)
    ├ EurekaServer      … 서비스 디스커버리
    ├ GatewayServer     … API 게이트웨이 (기본 포트 9000)
    ├ EgovMain         … 메인 진입 (/main/ → 로그인 화면으로 이동)
    ├ EgovLogin        … 로그인·JWT 쿠키 발급 (Redis 사용)
    ├ EgovLoginPolicy  … 로그인 정책(IP 등)
    ├ EgovAuthor       … 권한·롤·그룹
    ├ EgovBoard        … 게시판·협업 (RabbitMQ: 검색 연동 시)
    ├ EgovCmmnCode     … 공통코드
    ├ EgovQuestionnaire … 설문
    └ EgovSearch       … OpenSearch·통합검색 (고정 포트 9992)
```
※ Redis·MySQL용 `docker-compose`는 루트 `docker-compose/` (일괄 실행: `docker-compose-up.bat`·`-start.bat`·`-stop.bat`·`-down.bat`), OpenSearch·RabbitMQ용은 `EgovSearch/docker-compose/` 에 있음. 검색 설정 디렉터리 `EgovSearch-Config`는 루트에 있으며 사용자 홈에 복사해 사용 ([EgovSearch README](EgovSearch/README.md#기타-파일-설정) 참조).

### 공통컴포넌트 목록

- `EgovLogin` : 로그인·JWT 발급
- `EgovLoginPolicy` : 로그인정책관리
- `EgovAuthor` : 보안 (4종)
  - 권한관리
  - 권한그룹관리
  - 그룹관리
  - 롤관리
- `EgovBoard` : 협업 (7종)
  - 블로그관리
  - 게시판관리
  - 커뮤니티관리
  - 게시판(방명록)
  - 게시판(통합게시판)
  - 댓글관리
  - 만족도조사
- `EgovQuestionnaire` : 사용자지원(6종)
  - 설문관리
  - 설문조사
  - 설문템플릿관리
  - 응답자관리
  - 질문관리
  - 항목관리
- `EgovCmmnCode` : 시스템관리 (3종)
  - 공통분류코드
  - 공통상세코드
  - 공통코드
- `EgovSearch` : 시스템/서비스연계 (1종)
  - OpenSearch 검색엔진
 
## 빌드 (5.1.0)

- 모든 모듈은 `org.egovframe.boot:egovframe-boot-starter-parent:5.1.0` 을 parent 로 사용하며 프로젝트 버전은 `5.1.0` 입니다. 대부분의 라이브러리 버전은 parent(Spring Boot 3.5.16 + 표준프레임워크 실행환경 5.1.0 BOM)가 관리합니다.
- 모듈에서 사용하는 표준프레임워크 스타터(`egovframe-boot-starter-crypto` 5.1.0 — 대부분의 모듈, `egovframe-boot-starter-security` 5.1.0 — `EgovLogin`)와 parent 는 Maven 저장소(`https://maven.egovframe.go.kr/maven/`)에서 받을 수 있어야 합니다. 실행환경의 `-egov.N` 자체 빌드(예: Spring Security 6.5.11-egov.2)는 Maven Central 에 없습니다.
- JDK 17 이상, Maven 3.9 권장.
- [Build](.github/workflows/build.yml)에서는 Java 17 컴파일 기준을 유지하면서 JDK 17·21·25별로 루트에서 `mvn -B -ntp --fail-at-end -DfailIfNoTests=true verify`를 실행합니다. 11개 모듈 중 테스트가 실행되지 않은 모듈이 있으면 빌드가 실패합니다.
- CI에서 업무 서비스는 `docker-compose/mysql`로 초기화한 MySQL을 사용합니다. ConfigServer와 EurekaServer는 임의 포트에서 독립적으로 기동해 내장 HSQLDB의 한글 초기 데이터·상태 응답과 서비스 등록 전 목록을 검증합니다.

```bash
# 전체 모듈 빌드 (루트에서)
mvn clean package -DskipTests

# 테스트 (DB 를 사용하는 테스트는 ConfigServer(내장 HSQLDB)가 실행 중이어야 함)
mvn test
```

## 프로젝트 구동 방법
0. docker-compose/redis 실행 `docker compose up -d` (127.0.0.1 바인딩)
   - EgovLogin 은 로그인 실패 횟수·토큰을 Redis 에 저장하므로 Redis 에 접속할 수 없으면 로그인이 되지 않는다 (화면: 요청처리를 실패하였습니다)
   - 기본 접속값은 localhost:6379 / `redis001` 이다. 다른 Redis 가 6379 를 쓰고 있으면 `REDIS_PORT`(예: 6380)로 포트를 바꿔 함께 지정하거나 그 Redis 의 비밀번호를 `REDIS_PASSWORD` 로 지정한다
1. ConfigServer 실행 (클라이언트보다 먼저 기동)
   - `ConfigServer/src/main/resources/config/application-local.yml` : DB, Token 설정 확인
   - 공유 HSQLDB 서버를 함께 기동 → `jdbc:hsqldb:hsql://localhost:9001/com`
   - 메모리 DB 이므로 기동할 때마다 `DATABASE/hsql/com_DDL_hsql.sql`, `com_DML_hsql.sql` 로 다시 초기화됨
   - MySQL 을 사용하려면 docker-compose/mysql 을 실행(`DATABASE/mysql` 로 초기화)하고 `HSQL_ENABLED=false`,
     `DB_DRIVER=com.mysql.cj.jdbc.Driver`, `DB_URL=jdbc:mysql://localhost:3306/com?connectionCollation=utf8mb4_unicode_ci` 지정
2. EurekaServer 실행
3. GatewayServer 실행 (기본 포트 :9000)
4. EgovMain 실행 (`/` 접속 시 로그인 화면으로 이동)
5. EgovLogin 실행 (로그인 후 인증토큰이 있어야 컴포넌트 사용 가능)
6. 필요한 컴포넌트 실행

- 기본 사용자 (비밀번호는 BCrypt, `DATABASE/*/com_DML_*.sql` 의 `MSATNUSERINFO`) : `webmaster`(업무, 관리자), `TEST1`(업무, 관리자), `USER`(일반), `ENTERPRISE`(기업)
- 로그인 5회 실패 시 30분간 잠김 (`egov.login.lockCount`, `egov.login.lockMinutes`, 실패 횟수는 Redis 에 저장)
- 게시판·블로그·커뮤니티·게시글·설문 리소스는 등록자만 수정·삭제할 수 있고, 시작된 설문의 문항·항목은 수정·삭제할 수 없음
- 설문 템플릿·문항·항목·응답자 상세와 설문 통계는 등록자만, 커뮤니티 상세는 해당 커뮤니티 회원만 조회할 수 있음
- 승인 상태(`MSATNUSERINFO.USER_STTUS = 'P'`)인 사용자만 로그인할 수 있음
- 권한관리(롤·권한 매핑, 사용자별 권한)를 바꾸면 다음 로그인부터 반영됨 (EgovLogin 이 토큰 발급 시 DB 에서 다시 읽음)
- 내장 HSQLDB 는 ConfigServer 를 재기동할 때마다 초기 데이터로 돌아가지만 OpenSearch 인덱스는 유지되므로,
  게시판 검색을 사용한다면 재기동 후 인덱스를 다시 만든다 (`/ext/ops/deleteIndex/{indexName}` → `/ext/ops/createTextIndex`·`createVectorIndex` → `/ext/ops/insertTextData`·`insertVectorData`)

### 환경변수 (운영 시 반드시 지정, 미지정 시 로컬 개발용 기본값 사용)

| 변수 | 용도 |
| :--- | :--- |
| `CONFIG_SERVER_URL`, `CONFIG_SERVER_USERNAME`, `CONFIG_SERVER_PASSWORD` | ConfigServer 주소·Basic 인증 (ConfigServer·클라이언트 공통) |
| `EUREKA_URL` | Eureka 주소 |
| `DB_DRIVER`, `DB_URL`, `DB_USERNAME`, `DB_PASSWORD` | 공통 DB 접속 정보 (기본: ConfigServer 내장 HSQLDB) |
| `HSQL_ENABLED`, `HSQL_ADDRESS`, `HSQL_PORT` | ConfigServer 내장 HSQLDB 사용 여부(기본 `true`)·바인딩 주소(기본 127.0.0.1)·포트(기본 9001) |
| `JWT_ACCESS_SECRET`, `JWT_REFRESH_SECRET` | JWT 서명키 (Base64, 256bit 이상) |
| `GATEWAY_INTERNAL_SECRET` | Gateway→서비스 HMAC 서명키 (JWT 키와 별도) |
| `TOKEN_COOKIE_SECURE` | 토큰 쿠키 Secure 속성 (기본 `true`) |
| `EGOV_CRYPTO_ALGORITHM_KEY`, `EGOV_CRYPTO_ALGORITHM_KEY_HASH` | 표준프레임워크 암호화 키 |
| `REDIS_HOST`, `REDIS_PORT`, `REDIS_PASSWORD` | EgovLogin 토큰 저장소 |
| `RABBITMQ_HOST`, `RABBITMQ_PORT`, `RABBITMQ_USERNAME`, `RABBITMQ_PASSWORD` | EgovBoard·EgovSearch 메시징 |
| `OPENSEARCH_*`, `SPRINGDOC_ENABLED` | EgovSearch 검색엔진 접속, API 문서 노출 (기본 비활성) |

## 화면 구성

### KRDS (대한민국정부 디자인 시스템)

본 프로젝트에는 KRDS Component Kit 1.0.3 ver을 적용  
KRDS의 컴포넌트 일부를 사용하였으며 용도에 따라 패턴 등을 추가하여 사용하고있다.

#### Custom resource

- CSS (`src/main/resources/static/css/egovframe.css`) : layout pattern 등
- JavaScript (`src/main/resources/static/js/egovframework/common.js`) : nullCheck, 키보드 접근성 등
- Image (`src/main/resources/static/img/egovframework`) : EgovFramework 로고 등

※ 추가로 사용한 리소스의 사용법은 제공하지않으며, 디자인에 관련된 자세한 사항은 KRDS를 확인.

### 화면

#### 1. 메인 화면

![메인레이아웃 화면](https://github.com/user-attachments/assets/36b0c623-f957-4586-a8bd-e9502828e52b)   
※ 1,2,3 번의 경우 KRDS의 컴포넌트 사용

1. 헤더(Header)
2. 사이드 네비게이션(Side-Navigation)
3. 푸터(Footer)
4. 콘텐츠 영역 : 각 공통컴포넌트 화면
   - 각 서비스 화면이 헤더·메뉴·푸터를 포함한 전체 페이지이며, 메뉴는 Gateway 를 통해 해당 서비스 화면으로 이동
   - 기본 첫 화면은 로그인화면 (로그인 인증 후 다른 컴포넌트 이용가능)  


#### 2. 로그인 화면
- 로그인 Token 관리를 위해 Redis가 구성되어야합니다.</br>
- [Redis 구성방법 참조](EgovLogin/README.md/#3-redis-구성방법---docker-이미지를-이용)

![로그인](https://github.com/user-attachments/assets/460b906e-ebe5-42d7-ad82-d0d9a6a17b14)   
- DB에 저장된 USER 정보를 이용해 로그인

- 로그인 성공   
![로그인 성공 화면](https://github.com/user-attachments/assets/0e001527-a628-45aa-a273-9e826ab2dd40)   

- 로그인 실패 시 다른 컴포넌트 페이지 접근 불가 (인증 토큰 부재)

- Token 발급 확인      
  - AccessToken과 RefreshToken이 발급된 상태   
    - AccessToken : 개발자모드(F12) → Application → Storage → Cookies 에서 확인
    - RefreshToken : 쿠키(HttpOnly)와 함께 Redis 에도 저장되며, [Redis 구성방법 참조](EgovLogin/README.md/#3-redis-구성방법---docker-이미지를-이용)을 참조하여 redis-cli를 통해 redis 내부에 저장된 값 확인
   
      

- 접근권한이 없는 페이지에 접근한 경우   
![403error](https://github.com/user-attachments/assets/ea7fdfa9-56ec-4ac5-9050-49aa9add8012)   
로그인은 성공하였으나 권한이 부여되지 않은 경로인 경우

- 프로젝트가 서버에 올라가지 못한 경우
![Image](https://github.com/user-attachments/assets/a5a0113d-dd20-4f15-bfb5-a45673f11d31)   
  - 서비스가 실행되지 않은 상태에서 접근한 경우 나타나는 에러
  - 서비스를 실행 후 5 ~ 10초가 지나도 실행되지 않는 경우 서비스가 에러없이 제대로 실행되었는지 확인 필요

## 참조

1. [KRDS](https://www.krds.go.kr/)
2. [Spring](https://spring.io/)
3. [공통컴포넌트 테이블 구성 정보](https://www.egovframe.go.kr/wiki/doku.php?id=egovframework:com:v4.3:init_table)
