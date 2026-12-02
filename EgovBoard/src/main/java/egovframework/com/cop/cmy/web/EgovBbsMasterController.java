package egovframework.com.cop.cmy.web;

import java.util.Map;

import org.springframework.web.bind.annotation.RequestParam;

import org.springframework.web.bind.annotation.GetMapping;

import egovframework.com.cop.brd.service.impl.EgovBoardAddressResolver;

import egovframework.com.security.ownership.OwnerCheck;

import egovframework.com.cop.cmy.service.BbsMasterVO;
import egovframework.com.cop.cmy.service.CommunityVO;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;

@Controller("cmyEgovBbsMasterController")
@RequestMapping("/cop/cmy")
public class EgovBbsMasterController {

    private final EgovBoardAddressResolver boardAddressResolver;

    public EgovBbsMasterController(EgovBoardAddressResolver boardAddressResolver) {
        this.boardAddressResolver = boardAddressResolver;
    }

    /**
     * 상세 화면에 표시하는 주소(/cop/cmy/communityBoardList?cmmntyId=...)로 바로 들어온 경우 게시판 목록을 표시한다.
     */
    @GetMapping(value="/communityBoardList")
    public String communityBoardListAddress(@RequestParam("cmmntyId") String cmmntyId, BbsMasterVO bbsMasterVO, Model model) {
        Map<String, Object> row = boardAddressResolver.findCommunity(cmmntyId);
        if (row.isEmpty()) {
            return "redirect:/cop/cmy/communityListView";
        }
        bbsMasterVO.setCmmntyId(EgovBoardAddressResolver.text(row, "CMMNTY_ID"));
        bbsMasterVO.setCmmntyNm(EgovBoardAddressResolver.text(row, "CMMNTY_NM"));
        model.addAttribute("bbsMasterVO", bbsMasterVO);
        return "cop/cmy/bbsMasterList";
    }

    @PostMapping(value="/communityBoardList")
    public String communityBoardList(CommunityVO communityVO, BbsMasterVO bbsMasterVO, Model model) {
        bbsMasterVO.setCmmntyId(communityVO.getCmmntyId());
        bbsMasterVO.setCmmntyNm(communityVO.getCmmntyNm());
        model.addAttribute("bbsMasterVO", bbsMasterVO);
        return "cop/cmy/bbsMasterList";
    }

    @RequestMapping(value="/bbsMasterListView", method={RequestMethod.GET, RequestMethod.POST})
    public String bbsMasterListView(BbsMasterVO bbsMasterVO, Model model) {
        model.addAttribute("bbsMasterVO", bbsMasterVO);
        return "cop/cmy/bbsMasterList";
    }

    @PostMapping(value="/bbsMasterDetailView")
    public String bbsMasterDetailView(BbsMasterVO bbsMasterVO, Model model) {
        model.addAttribute("bbsMasterVO", bbsMasterVO);
        return "cop/cmy/bbsMasterDetail";
    }

    @PostMapping(value="/bbsMasterInsertView")
    public String bbsMasterInsertView(BbsMasterVO bbsMasterVO, Model model) {
        model.addAttribute("bbsMasterVO", bbsMasterVO);
        return "cop/cmy/bbsMasterInsert";
    }

    @PostMapping(value="/bbsMasterUpdateView")
    @OwnerCheck("bbsMaster")
    public String bbsMasterUpdateView(BbsMasterVO bbsMasterVO, Model model) {
        model.addAttribute("bbsMasterVO", bbsMasterVO);
        return "cop/cmy/bbsMasterUpdate";
    }

}
