package egovframework.com.ext.ops.util;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class StrUtilTest {

    @Test
    void cleanStringRemovesEditorHtml() {
        String html = "<p>재점검 <strong>굵게</strong> 본문 <a href=\"https://www.egovframe.go.kr\">링크</a></p>"
                + "<ul><li>항목</li></ul><p>A&amp;B &lt;태그&gt;<br>다음 줄</p>";
        assertThat(StrUtil.cleanString(html)).isEqualTo("재점검 굵게 본문 링크\n항목\nA&B <태그>\n다음 줄");
    }

    @Test
    void cleanStringKeepsPlainTextAndHandlesEmpty() {
        assertThat(StrUtil.cleanString("일반 텍스트")).isEqualTo("일반 텍스트");
        assertThat(StrUtil.cleanString("")).isNull();
    }

}
