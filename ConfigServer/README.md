# ConfigServer

## 서비스 상태 (현재 모듈 기준)

| 항목 | 내용 |
|------|------|
| **역할** | Spring Cloud Config **native** 저장소. JAR 내 `classpath:/config` 의 YAML을 각 비즈니스 서비스에 제공 |
| **애플리케이션명** | `ConfigServer` |
| **포트** | `8888` (고정). 내장 공유 HSQLDB 서버 `9001` (`hsql.*`, 기본 `127.0.0.1` 바인딩) |
| **Eureka** | 미등록 (디스커버리 대상 아님) |
| **프로필** | `application.yml` 기준 `spring.profiles.active=native`, 검색 위치 `classpath:/config` |
| **보안** | Spring Security Basic 인증 (`CONFIG_SERVER_USERNAME`/`CONFIG_SERVER_PASSWORD`, 기본 `config`/`config01`). actuator 는 `health`, `info` 만 노출 |
| **연동** | Gateway·비즈니스 서비스(EgovMain 제외)가 `optional:configserver:${CONFIG_SERVER_URL:http://localhost:8888}` 로 설정 로드 (프로필 `local`) |

## 프로젝트 소개

Spring Cloud Config Server로, 로컬·개발 시 Git 없이 **내장 설정 파일**(`src/main/resources/config/`)만으로 DB·JPA·JWT·Gateway 서명키·암호화 키 등 공통 설정을 한곳에서 관리한다. 운영 환경에서는 저장소 방식·보안을 별도 검토한다.

또한 전 서비스가 공유하는 **HSQLDB 서버**(`EgovHsqlServer`, `jdbc:hsqldb:hsql://localhost:9001/com`)를 함께 기동한다. 메모리 DB 이므로 기동할 때마다 루트 `DATABASE/hsql/com_DDL_hsql.sql`, `com_DML_hsql.sql` 로 다시 초기화된다. MySQL 등 외부 DB 를 사용하면 `HSQL_ENABLED=false` 로 끈다.

## 프로젝트 구성

``` text
  ConfigServer
    ├ /src/main
    │   ├ java
    │   │   └ egovframework.com
    │   │       ├ config            (EgovHsqlServer, HsqlServerProperties)
    │   │       └ ConfigServerApplication
    │   └ resources
    │       ├ config
    │       │   └ application-local.yml
    │       └ application.yml
    └ pom.xml
```

## 설정파일 안내

`/src/main/resources/config/application-local.yml`

### 1. DB 설정

``` yaml
datasource:
    driver-class-name: ${DB_DRIVER:org.hsqldb.jdbc.JDBCDriver}
    url: ${DB_URL:jdbc:hsqldb:hsql://localhost:9001/com}
    username: ${DB_USERNAME:com}
    password: ${DB_PASSWORD:com01}
    hikari:
        maximum-pool-size: 20 # 각 서비스의 최대 연결 수 제한
        connection-timeout: 20000 # 연결을 얻기 위한 최대 대기 시간 (밀리초)
        idle-timeout: 30000 # 유휴 상태에서 연결을 유지할 시간 (밀리초)
        minimum-idle: 5 # 유휴 상태로 유지할 연결 수
        max-lifetime: 1800000 # 연결의 최대 수명 (밀리초)
```

- 데이터베이스 설정 (기본 - ConfigServer 에 내장된 공유 HSQLDB 서버 / localhost:9001, `hsql.*` 설정)
- MySQL 사용 시 `DB_DRIVER=com.mysql.cj.jdbc.Driver`, `DB_URL=jdbc:mysql://localhost:3306/com?connectionCollation=utf8mb4_unicode_ci` 지정
- ※ 테이블 및 데이터는 루트 `DATABASE/{db}` 스크립트 사용 (hsql, mysql, maria, oracle, postgres, cubrid, tibero, altibase, goldilocks)
- 같은 파일의 `jpa.*`(ddl-auto `none`, open-in-view `false` 등)도 각 서비스 `spring.jpa.*` 에 주입된다.

### 2. 인증 Token 설정

``` yaml
token:
  accessSecret: ${JWT_ACCESS_SECRET:...}   # Base64, 256bit 이상. 운영 시 반드시 교체
  refreshSecret: ${JWT_REFRESH_SECRET:...} # accessSecret 과 분리
  accessExpiration: 7200000    # TTL(ms) — 2시간
  refreshExpiration: 86400000  # TTL(ms) — 1일
  cookieSecure: ${TOKEN_COOKIE_SECURE:true} # 토큰 쿠키 Secure 속성

gateway:
  internalSecret: ${GATEWAY_INTERNAL_SECRET:...} # Gateway→서비스 HMAC 서명키 (JWT 키와 분리)
```

- Token Secret·Gateway 서명키의 기본값은 샘플용이므로 **실서비스에서는 반드시 환경변수로 변경**한다.
- 표준프레임워크 암호화 설정(`org.egovframe.crypto.*`, `EGOV_CRYPTO_ALGORITHM_KEY`, `EGOV_CRYPTO_ALGORITHM_KEY_HASH`)도 이 파일에 있다.
- Access 만료 후 Refresh 유효 기간 내에 Access 토큰을 재발급받는 구조는 `EgovLogin` 과 연동된다.

## 유의사항

- 기동 순서: **ConfigServer → EurekaServer → GatewayServer** 이후 비즈니스 서비스 (공유 HSQLDB 를 사용하는 서비스·DB 테스트보다 먼저 기동).
- 본 모듈 `pom.xml` 기준 **Java 1.8** (parent `org.egovframe.boot.starter.parent` 4.3.2).

## 참조
