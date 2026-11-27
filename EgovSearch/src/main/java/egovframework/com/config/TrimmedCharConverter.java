package egovframework.com.config;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

/**
 * CHAR 컬럼 값의 앞뒤 공백을 제거한다.
 * HSQLDB 등은 CHAR(n) 값을 공백으로 채워 반환하므로(예: '2026-11-01          ', 'Y ') 기간·여부 컬럼에 사용한다.
 * 빈 값은 null 로 저장·조회한다.
 */
@Converter
public class TrimmedCharConverter implements AttributeConverter<String, String> {

    @Override
    public String convertToDatabaseColumn(String attribute) {
        return trimToNull(attribute);
    }

    @Override
    public String convertToEntityAttribute(String dbData) {
        return trimToNull(dbData);
    }

    private static String trimToNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }

}
