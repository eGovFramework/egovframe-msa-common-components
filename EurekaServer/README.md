# EurekaServer

## 서비스 상태 (현재 모듈 기준)

| 항목 | 내용 |
|------|------|
| **역할** | Netflix Eureka **서비스 레지스트리**. 게이트웨이와 마이크로서비스가 여기에 등록·조회 |
| **애플리케이션명** | `EurekaServer` |
| **포트** | `8761` (고정). 대시보드: `http://localhost:8761` |
| **Eureka 클라이언트** | 자기 자신은 레지스트리에 등록하지 않음 (`register-with-eureka: false`) |
| **선행 조건** | 없음 (ConfigServer 를 사용하지 않음) — ConfigServer 와 함께 Gateway·비즈니스 서비스보다 **먼저** 기동 |

## 프로젝트 소개

Spring Cloud Netflix Eureka Server 인스턴스. 비즈니스 서비스는 대부분 `server.port: 0`(랜덤 포트, `EgovSearch` 만 9992 고정)으로 뜨므로, **실제 호출 URL은 항상 Gateway(9000)** 또는 Eureka에 표시되는 호스트/포트를 참고한다.

## 유의사항

- 본 모듈 `pom.xml` 기준 **Java 1.8** (parent `org.egovframe.boot.starter.parent` 4.3.2).
- 루트 `README.md` 기준 기동 순서: **ConfigServer(8888) → EurekaServer(8761) → GatewayServer(9000)** → 비즈니스 서비스.
- 클라이언트는 `EUREKA_URL`(기본 `http://localhost:8761/eureka/`)로 접속하며, heartbeat 3초·만료 10초·레지스트리 갱신 5초로 짧게 설정되어 있다.

## 참조

- 루트 `README.md` — 전체 구동 순서
