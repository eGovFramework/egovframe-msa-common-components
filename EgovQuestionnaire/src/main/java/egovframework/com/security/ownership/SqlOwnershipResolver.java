package egovframework.com.security.ownership;

import org.springframework.jdbc.core.JdbcTemplate;

import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * 등록자 고유ID(FRST_REGISTER_ID)를 SQL 한 건으로 조회하는 소유권 확인.
 * keyNames 순서대로 요청 값을 바인딩하며, 값이 하나라도 없으면 대상 없음으로 본다.
 */
public class SqlOwnershipResolver implements OwnershipResolver {

    private final String resource;
    private final String ownerSql;
    private final List<String> keyNames;
    private final JdbcTemplate jdbcTemplate;

    public SqlOwnershipResolver(String resource, String ownerSql, List<String> keyNames, JdbcTemplate jdbcTemplate) {
        this.resource = resource;
        this.ownerSql = ownerSql;
        this.keyNames = keyNames;
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public String resource() {
        return resource;
    }

    @Override
    public Optional<String> findOwnerId(Map<String, ?> keys) {
        Object[] args = new Object[keyNames.size()];
        for (int i = 0; i < args.length; i++) {
            args[i] = OwnershipResolver.key(keys, keyNames.get(i));
            if (args[i] == null) {
                return Optional.empty();
            }
        }
        return jdbcTemplate.queryForList(ownerSql, String.class, args).stream()
                .filter(ownerId -> ownerId != null && !ownerId.trim().isEmpty())
                .map(String::trim)
                .findFirst();
    }

}
