package egovframework.com.ext.ops.util;

import lombok.experimental.UtilityClass;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.text.StringEscapeUtils;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

@UtilityClass
@Slf4j
public class StrUtil {

    public static List<String> readWordsFromFile(String filePath) {
        List<String> words = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new FileReader(filePath))) {
            String line;
            while ((line = br.readLine()) != null) {
                words.add(line.trim());
            }
        } catch (IOException e) {
            log.error("##### StrUtil IOException >>> {}", e.getMessage());
        }
        return words;
    }

    /**
     * 색인·임베딩용 평문 변환. 게시글 내용은 에디터 HTML 이므로 줄바꿈 태그는 줄바꿈으로 바꾸고 나머지 태그는 제거한다.
     */
    public static String cleanString(String input) {
        if (ObjectUtils.isEmpty(input)) {
            return null;
        }

        String text = input.replace("\r", " ")
                .replace("\n", " ")
                .replace("\\", " ")
                .replaceAll("(?i)<br\\s*/?>", "\n")
                .replaceAll("(?i)</(p|div|li|h[1-6]|tr|figcaption)>", "\n")
                .replaceAll("<[^>]*>", " ");

        return StringEscapeUtils.unescapeHtml4(text)
                .replace("\u00A0", " ")
                .replaceAll("[ \\t]+", " ")
                .replaceAll(" *\n *", "\n")
                .trim();
    }

}
