package egovframework.com.uat.uia.service.impl;

import lombok.RequiredArgsConstructor;
import org.egovframe.boot.security.bean.EgovReloadableFilterInvocationSecurityMetadataSource;
import org.egovframe.boot.security.secureobject.impl.SecuredObjectDAO;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
import org.springframework.util.ObjectUtils;

import javax.sql.DataSource;
import java.util.AbstractMap;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 롤-권한 매핑(MSATNROLEINFO·MSATNAUTHORROLERELATE)을 DB 에서 다시 읽어 인가 메타데이터를 갱신한다.
 * 보안 스타터는 기동 시 한 번만 적재하므로, 권한관리 서비스(EgovAuthor)에서 바꾼 매핑이
 * 새로 발급하는 토큰의 접근 가능 URL 에 바로 반영되도록 토큰 발급 전에 호출한다.
 * (4.3.2 보안 스타터에는 EgovSecurityMetadataCache / EgovUserDetailsHelper.getRoleAndPatternList 가 없어
 *  롤-URL 패턴 목록은 스타터의 sqlRolesAndUrl 쿼리를 직접 조회해 구성한다.)
 */
@Component
@RequiredArgsConstructor
public class EgovSecurityMetadataRefresher {

    private final EgovReloadableFilterInvocationSecurityMetadataSource securityMetadataSource;
    private final SecuredObjectDAO securedObjectDAO;
    private final DataSource dataSource;

    public synchronized void refresh() throws Exception {
        securityMetadataSource.reload();
    }

    /**
     * 롤(권한코드) - URL 패턴 목록 (org.egovframe.security.sqlRolesAndUrl 쿼리 결과, ROLE_SORT 순)
     */
    public List<Map.Entry<String, String>> getRoleAndPatternList() {
        List<Map.Entry<String, String>> result = new ArrayList<>();
        for (Map<String, Object> row : new JdbcTemplate(dataSource).queryForList(securedObjectDAO.getSqlRolesAndUrl())) {
            Object authority = row.get("AUTHORITY") != null ? row.get("AUTHORITY") : row.get("authority");
            Object url = row.get("URL") != null ? row.get("URL") : row.get("url");
            if (authority != null && url != null) {
                result.add(new AbstractMap.SimpleImmutableEntry<>(String.valueOf(authority), String.valueOf(url)));
            }
        }
        return result;
    }

    /**
     * 사용자가 가진 권한(authorList)에 매핑된 URL 패턴을 콤마로 연결한다. (Gateway 인가 필터에서 사용)
     */
    public String getAccessiblePatterns(List<Map.Entry<String, String>> rolePatternList, List<String> authorList) {
        if (ObjectUtils.isEmpty(rolePatternList) || ObjectUtils.isEmpty(authorList)) {
            return "";
        }
        return rolePatternList.stream()
                .filter(entry -> authorList.contains(entry.getKey()))
                .map(Map.Entry::getValue)
                .distinct()
                .collect(Collectors.joining(","));
    }

}
