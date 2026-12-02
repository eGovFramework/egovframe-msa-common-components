package egovframework.com.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.ConstructorBinding;

/**
 * 공유 HSQLDB 서버 설정 (application.yml 의 hsql.*)
 * <ul>
 * <li>address  바인딩 주소 (기본 127.0.0.1, 로컬에서만 접근)</li>
 * <li>port     리스닝 포트</li>
 * <li>database 데이터베이스 별칭 (jdbc:hsqldb:hsql://{address}:{port}/{database})</li>
 * <li>username DBA 계정</li>
 * <li>password DBA 비밀번호</li>
 * </ul>
 */
@ConfigurationProperties(prefix = "hsql")
@ConstructorBinding
public class HsqlServerProperties {

    private final String address;
    private final int port;
    private final String database;
    private final String username;
    private final String password;

    public HsqlServerProperties(String address, int port, String database, String username, String password) {
        this.address = address;
        this.port = port;
        this.database = database;
        this.username = username;
        this.password = password;
    }

    public String getAddress() {
        return address;
    }

    public int getPort() {
        return port;
    }

    public String getDatabase() {
        return database;
    }

    public String getUsername() {
        return username;
    }

    public String getPassword() {
        return password;
    }

}
