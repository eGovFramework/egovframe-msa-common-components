package egovframework.com.cop.bls.web;

import java.util.Map;

import org.springframework.web.bind.annotation.RequestParam;

import org.springframework.web.bind.annotation.GetMapping;

import egovframework.com.cop.brd.service.impl.EgovBoardAddressResolver;

import egovframework.com.security.ownership.OwnerCheck;

import egovframework.com.cop.bls.service.BbsMasterVO;
import egovframework.com.cop.bls.service.BlogVO;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;

@Controller("blsEgovBbsMasterController")
@RequestMapping("/cop/bls")
public class EgovBbsMasterController {

    private final EgovBoardAddressResolver boardAddressResolver;

    public EgovBbsMasterController(EgovBoardAddressResolver boardAddressResolver) {
        this.boardAddressResolver = boardAddressResolver;
    }

    /**
     * 상세 화면에 표시하는 주소(/cop/bls/blogBoardList?blogId=...)로 바로 들어온 경우 게시판 목록을 표시한다.
     */
    @GetMapping(value="/blogBoardList")
    public String blogBoardListAddress(@RequestParam("blogId") String blogId, BbsMasterVO bbsMasterVO, Model model) {
        Map<String, Object> row = boardAddressResolver.findBlog(blogId);
        if (row.isEmpty()) {
            return "redirect:/cop/bls/blogListView";
        }
        bbsMasterVO.setBlogId(EgovBoardAddressResolver.text(row, "BLOG_ID"));
        bbsMasterVO.setBlogNm(EgovBoardAddressResolver.text(row, "BLOG_NM"));
        model.addAttribute("bbsMasterVO", bbsMasterVO);
        return "cop/bls/bbsMasterList";
    }

    @PostMapping(value="/blogBoardList")
    public String blogBoardList(BlogVO blogVO, BbsMasterVO bbsMasterVO, Model model) {
        bbsMasterVO.setBlogId(blogVO.getBlogId());
        bbsMasterVO.setBlogNm(blogVO.getBlogNm());
        model.addAttribute("bbsMasterVO", bbsMasterVO);
        return "cop/bls/bbsMasterList";
    }

    @RequestMapping(value="/bbsMasterListView", method={RequestMethod.GET, RequestMethod.POST})
    public String bbsMasterListView(BbsMasterVO bbsMasterVO, Model model) {
        model.addAttribute("bbsMasterVO", bbsMasterVO);
        return "cop/bls/bbsMasterList";
    }

    @PostMapping(value="/bbsMasterDetailView")
    public String bbsMasterDetailView(BbsMasterVO bbsMasterVO, Model model) {
        model.addAttribute("bbsMasterVO", bbsMasterVO);
        return "cop/bls/bbsMasterDetail";
    }

    @PostMapping(value="/bbsMasterInsertView")
    public String bbsMasterInsertView(BbsMasterVO bbsMasterVO, Model model) {
        model.addAttribute("bbsMasterVO", bbsMasterVO);
        return "cop/bls/bbsMasterInsert";
    }

    @PostMapping(value="/bbsMasterUpdateView")
    @OwnerCheck("bbsMaster")
    public String bbsMasterUpdateView(BbsMasterVO bbsMasterVO, Model model) {
        model.addAttribute("bbsMasterVO", bbsMasterVO);
        return "cop/bls/bbsMasterUpdate";
    }

}
