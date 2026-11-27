package egovframework.com.web;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;

@Controller
public class EgovMainManageController {

    @RequestMapping(value="/", method={RequestMethod.GET, RequestMethod.POST})
    public String index() {
        // 각 서비스 화면이 헤더·메뉴를 포함하므로 별도 프레임 화면 없이 로그인 화면으로 이동
        return "redirect:/uat/uia/loginView";
    }

}
