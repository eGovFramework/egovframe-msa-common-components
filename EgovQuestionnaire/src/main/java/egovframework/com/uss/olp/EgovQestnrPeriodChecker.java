package egovframework.com.uss.olp;

import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;

/**
 * 설문 기간 확인 (QUSTNR_BGNDE·QUSTNR_ENDDE 는 yyyyMMdd).
 * 시작된 설문은 문항·항목을 등록·수정·삭제할 수 없고, 설문조사(응답)는 기간 안에만 할 수 있다.
 */
@Component
@RequiredArgsConstructor
public class EgovQestnrPeriodChecker {

    private static final String PERIOD_SQL =
            "SELECT QUSTNR_BGNDE, QUSTNR_ENDDE FROM COMTNQESTNRINFO WHERE QUSTNR_TMPLAT_ID = ? AND QESTNR_ID = ?";

    private final JdbcTemplate jdbcTemplate;

    public boolean isStarted(String qustnrTmplatId, String qestnrId) {
        LocalDate[] period = findPeriod(qustnrTmplatId, qestnrId);
        return period != null && period[0] != null && !LocalDate.now().isBefore(period[0]);
    }

    public boolean isOpen(String qustnrTmplatId, String qestnrId) {
        LocalDate[] period = findPeriod(qustnrTmplatId, qestnrId);
        LocalDate today = LocalDate.now();
        return period != null && period[0] != null && period[1] != null
                && !today.isBefore(period[0]) && !today.isAfter(period[1]);
    }

    private LocalDate[] findPeriod(String qustnrTmplatId, String qestnrId) {
        if (qustnrTmplatId == null || qestnrId == null) {
            return null;
        }
        List<LocalDate[]> rows = jdbcTemplate.query(PERIOD_SQL,
                (rs, rowNum) -> new LocalDate[]{parseDate(rs.getString(1)), parseDate(rs.getString(2))},
                qustnrTmplatId.trim(), qestnrId.trim());
        return rows.isEmpty() ? null : rows.get(0);
    }

    private static LocalDate parseDate(String value) {
        if (value == null || value.trim().isEmpty()) {
            return null;
        }
        try {
            return LocalDate.parse(value.trim().replace("-", "").replace("/", ""), DateTimeFormatter.BASIC_ISO_DATE);
        } catch (DateTimeParseException e) {
            return null;
        }
    }

}
