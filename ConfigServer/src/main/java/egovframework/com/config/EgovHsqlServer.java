package egovframework.com.config;

import javax.sql.DataSource;

import org.hsqldb.server.Server;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;
import org.springframework.jdbc.datasource.SimpleDriverDataSource;
import org.springframework.jdbc.datasource.init.DatabasePopulatorUtils;
import org.springframework.jdbc.datasource.init.ResourceDatabasePopulator;

/**
 * 전 서비스가 공유하는 HSQLDB 서버 (ConfigServer 에 내장).
 * 서비스가 모두 같은 DB 를 사용하므로 별도 DB 서비스를 두지 않고, 서비스보다 먼저 기동하는 ConfigServer 가 함께 띄운다.
 * 메모리 DB 를 만들어 DATABASE/hsql 의 DDL·DML 스크립트(classpath:/db/hsql 로 패키징)를 실행한 뒤
 * HSQL 서버 모드로 공개한다. 각 서비스는 jdbc:hsqldb:hsql://localhost:9001/com 으로 접속한다.
 * 메모리 DB 이므로 기동할 때마다 초기 데이터로 다시 만들어진다.
 */
@Configuration
@ConditionalOnProperty(prefix = "hsql", name = "enabled", havingValue = "true", matchIfMissing = true)
@EnableConfigurationProperties(HsqlServerProperties.class)
public class EgovHsqlServer {

    private static final Logger log = LoggerFactory.getLogger(EgovHsqlServer.class);

    @Bean
    public DataSource hsqlDataSource(HsqlServerProperties properties) {
        // 첫 접속 계정이 새 DB 의 DBA 가 된다 (기본 SA/빈 비밀번호 대신 지정 계정 사용)
        return new SimpleDriverDataSource(new org.hsqldb.jdbc.JDBCDriver(),
                "jdbc:hsqldb:mem:" + properties.getDatabase(), properties.getUsername(), properties.getPassword());
    }

    @Bean(initMethod = "start", destroyMethod = "shutdown")
    public Server hsqlServer(HsqlServerProperties properties, DataSource hsqlDataSource) {
        ResourceDatabasePopulator populator = new ResourceDatabasePopulator();
        populator.setSqlScriptEncoding("UTF-8");
        populator.addScript(new ClassPathResource("db/hsql/com_DDL_hsql.sql"));
        populator.addScript(new ClassPathResource("db/hsql/com_DML_hsql.sql"));
        DatabasePopulatorUtils.execute(populator, hsqlDataSource);

        Server server = new Server();
        server.setLogWriter(null);
        server.setErrWriter(null);
        server.setSilent(true);
        server.setAddress(properties.getAddress());
        server.setPort(properties.getPort());
        server.setDatabaseName(0, properties.getDatabase());
        server.setDatabasePath(0, "mem:" + properties.getDatabase());
        server.setNoSystemExit(true);
        log.info("HSQLDB 서버 jdbc:hsqldb:hsql://{}:{}/{}", properties.getAddress(), properties.getPort(), properties.getDatabase());
        return server;
    }

}
