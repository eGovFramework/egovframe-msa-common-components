# EgovMain

## 서비스 상태 (현재 모듈 기준)

| 항목 | 내용 |
|------|------|
| **역할** | 포털 **메인 진입점**. `/` 요청을 로그인 화면(`/uat/uia/loginView`)으로 리다이렉트 |
| **애플리케이션명** | `EgovMain` → Eureka `EGOVMAIN` |
| **포트** | `0` — **랜덤**. 외부에서는 `http://localhost:9000/` 또는 `/main/` (Gateway, `/main` 접두 제거 후 전달)로 접근 |
| **Config Server** | 사용 안 함 (`config.import` 없음) |
| **Eureka** | 등록 |
| **선행 조건** | EurekaServer. 화면 연동은 Gateway·EgovLogin 기동 후 |

## 프로젝트 소개

MSA 구성에서 사용자가 처음 접속하는 진입점이다. 각 서비스 화면이 헤더·메뉴·푸터를 포함한 전체 페이지이므로 별도 프레임 화면 없이 로그인 화면으로 이동하며(`EgovMainManageController`), 실제 업무 기능은 `EgovLogin`, `EgovBoard` 등 개별 서비스가 담당한다. ConfigServer·DB 를 사용하지 않는다.

## 유의사항

- 본 모듈 `pom.xml` 기준 **Java 1.8** (parent `org.egovframe.boot.starter.parent` 4.3.2).
- 직접 서비스 포트로 접속하지 말고 **Gateway 9000** 기준 URL을 사용한다.

## 참조

- 루트 `README.md` — 전체 구동·화면 설명
