package egovframework.com.cop.brd.service.impl;

import java.util.Collections;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

/**
 * 상세 화면에 표시하는 게시판·블로그·커뮤니티 주소(GET)로 바로 들어올 때 목록 화면에 필요한 이름을 조회한다.
 * 사용 중(USE_AT='Y')인 대상만 조회하며, 없으면 빈 Map 을 돌려준다.
 */
@Component
@RequiredArgsConstructor
public class EgovBoardAddressResolver {

    private final JdbcTemplate jdbcTemplate;

    /**
     * @return BBS_ID, BBS_NM, BLOG_ID, BLOG_NM, CMMNTY_ID, CMMNTY_NM
     */
    public Map<String, Object> findBoard(String bbsId) {
        return first(jdbcTemplate.queryForList(
                "SELECT M.BBS_ID, M.BBS_NM, M.BLOG_ID, B.BLOG_NM, M.CMMNTY_ID, C.CMMNTY_NM FROM COMTNBBSMASTER M "
                        + "LEFT JOIN COMTNBLOG B ON B.BLOG_ID = M.BLOG_ID LEFT JOIN COMTNCMMNTY C ON C.CMMNTY_ID = M.CMMNTY_ID "
                        + "WHERE M.BBS_ID = ? AND M.USE_AT = 'Y'", bbsId));
    }

    public Map<String, Object> findBlog(String blogId) {
        return first(jdbcTemplate.queryForList(
                "SELECT BLOG_ID, BLOG_NM FROM COMTNBLOG WHERE BLOG_ID = ? AND USE_AT = 'Y'", blogId));
    }

    public Map<String, Object> findCommunity(String cmmntyId) {
        return first(jdbcTemplate.queryForList(
                "SELECT CMMNTY_ID, CMMNTY_NM FROM COMTNCMMNTY WHERE CMMNTY_ID = ? AND USE_AT = 'Y'", cmmntyId));
    }

    private static Map<String, Object> first(List<Map<String, Object>> rows) {
        return rows.isEmpty() ? Collections.<String, Object>emptyMap() : rows.get(0);
    }

    public static String text(Map<String, Object> row, String column) {
        Object value = row.get(column);
        return value == null ? null : String.valueOf(value).trim();
    }

}
