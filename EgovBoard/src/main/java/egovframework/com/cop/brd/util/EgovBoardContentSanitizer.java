package egovframework.com.cop.brd.util;

import org.jsoup.Jsoup;
import org.jsoup.safety.Safelist;

/**
 * 게시글 내용(CKEditor HTML)을 허용 태그·속성만 남기고 정제한다.
 * 내용은 요청 단계의 HTML 이스케이프(EgovHtmlTagFilter)에서 제외되므로 저장할 때와 조회할 때 모두 이 정제를 거친다.
 */
public final class EgovBoardContentSanitizer {

    /**
     * 허용 목록. 기본(relaxed)에 에디터가 쓰는 figure(이미지·표), 클래스, 이미지 크기, 할일 목록을 더한다.
     * 업로드 이미지(/cop/brd/ckeditor/...)처럼 상대경로 링크는 유지한다(기준 URI 로 검증 후 상대경로 그대로 보존).
     */
    private static final Safelist SAFELIST = Safelist.relaxed()
            .addTags("figure", "figcaption", "s", "hr", "label", "input")
            .addAttributes(":all", "class")
            .addAttributes("figure", "style")
            .addAttributes("img", "style", "width", "height")
            .addAttributes("input", "type", "checked")
            .addEnforcedAttribute("input", "disabled", "disabled")
            .preserveRelativeLinks(true);
    private static final String BASE_URI = "http://localhost/";

    private EgovBoardContentSanitizer() {
    }

    public static String sanitize(String html) {
        if (html == null) {
            return null;
        }
        return Jsoup.clean(html, BASE_URI, SAFELIST);
    }

}
