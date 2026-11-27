package egovframework.com.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * 공유 HSQLDB 서버 설정 (application.yml 의 hsql.*)
 *
 * @param address  바인딩 주소 (기본 127.0.0.1, 로컬에서만 접근)
 * @param port     리스닝 포트
 * @param database 데이터베이스 별칭 (jdbc:hsqldb:hsql://{address}:{port}/{database})
 * @param username DBA 계정
 * @param password DBA 비밀번호
 */
@ConfigurationProperties(prefix = "hsql")
public record HsqlServerProperties(String address, int port, String database, String username, String password) {
}
