package egovframework.com.uat.uap.web;

import egovframework.com.pagination.EgovKrdsPaginationRenderer;
import egovframework.com.uat.uap.service.EgovLoginPolicyService;
import egovframework.com.uat.uap.service.LoginPolicyDTO;
import egovframework.com.uat.uap.service.LoginPolicyVO;
import lombok.RequiredArgsConstructor;
import org.egovframe.boot.crypto.service.impl.EgovEnvCryptoServiceImpl;
import org.egovframe.rte.ptl.mvc.tags.ui.pagination.PaginationInfo;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.util.ObjectUtils;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;
import java.util.HashMap;
import java.util.Map;

@Controller("uapEgovLoginPolicyAPIControllet")
@RequestMapping("/uat/uap")
@RequiredArgsConstructor
public class EgovLoginPolicyAPIControllet {

    @Value("${egov.page.unit}")
    private int pageUnit;

    @Value("${egov.page.size}")
    private int pageSize;

    private final EgovLoginPolicyService service;
    private final EgovEnvCryptoServiceImpl egovEnvCryptoService;
    private final EgovKrdsPaginationRenderer egovKrdsPaginationRenderer;

    @PostMapping(value="/loginPolicyList")
    public ResponseEntity<?> loginPolicyList(@ModelAttribute LoginPolicyVO loginPolicyVO) {
        PaginationInfo paginationInfo = new PaginationInfo();
        paginationInfo.setCurrentPageNo(loginPolicyVO.getPageIndex());
        paginationInfo.setRecordCountPerPage(pageUnit);
        paginationInfo.setPageSize(pageSize);

        loginPolicyVO.setFirstIndex(paginationInfo.getCurrentPageNo()-1);
        loginPolicyVO.setLastIndex(paginationInfo.getLastRecordIndex());
        loginPolicyVO.setRecordCountPerPage(paginationInfo.getRecordCountPerPage());

        Page<LoginPolicyDTO> list = service.list(loginPolicyVO);
        paginationInfo.setTotalRecordCount((int) list.getTotalElements());

        String pagination = egovKrdsPaginationRenderer.renderPagination(paginationInfo, "linkPage");

        Map<String, Object> response = new HashMap<>();
        response.put("loginPolicyList", list.getContent());
        response.put("pagination", pagination);
        response.put("lineNumber", (paginationInfo.getCurrentPageNo() - 1) * paginationInfo.getRecordCountPerPage());

        return ResponseEntity.ok(response);
    }

    @PostMapping(value="/loginPolicyDetail")
    public ResponseEntity<?> loginPolicyDetail(@ModelAttribute LoginPolicyVO loginPolicyVO, HttpServletRequest request) {
        LoginPolicyVO result;
        try {
            result = service.detail(loginPolicyVO, extracted(request));
        } catch (IllegalStateException e) {
            return responseEntityForLoginPolicyException(e);
        }

        Map<String, Object> response = new HashMap<>();
        if (!ObjectUtils.isEmpty(result)) {
            response.put("status", "success");
            response.put("result", result);
            return ResponseEntity.ok(response);
        } else {
            response.put("status", "error");
            return ResponseEntity.ok(response);
        }
    }

    @PostMapping(value="/loginPolicySave")
    public ResponseEntity<?> loginPolicySave(@Valid @ModelAttribute LoginPolicyVO loginPolicyVO, BindingResult bindingResult, HttpServletRequest request) {
        if (bindingResult.hasErrors()) {
            Map<String, String> errors = new HashMap<>();
            for (FieldError error : bindingResult.getFieldErrors()) {
                errors.put(error.getField(), error.getDefaultMessage());
            }
            Map<String, Object> response = new HashMap<>();
            response.put("status", "valid");
            response.put("errors", errors);
            return ResponseEntity.ok(response);
        }

        LoginPolicyVO result;
        try {
            result = service.save(loginPolicyVO, extracted(request));
        } catch (IllegalStateException e) {
            return responseEntityForLoginPolicyException(e);
        }

        Map<String, Object> response = new HashMap<>();
        if (!ObjectUtils.isEmpty(result)) {
            response.put("status", "success");
            response.put("result", result);
            return ResponseEntity.ok(response);
        } else {
            response.put("status", "error");
            return ResponseEntity.ok(response);
        }
    }

    @PostMapping(value="/loginPolicyDelete")
    public ResponseEntity<?> loginPolicyDelete(@ModelAttribute LoginPolicyVO loginPolicyVO, HttpServletRequest request) {
        try {
            service.delete(loginPolicyVO, extracted(request));
        } catch (IllegalStateException e) {
            return responseEntityForLoginPolicyException(e);
        }
        return ResponseEntity.ok("success");
    }

    /**
     * 로그인정책 서비스에서 던지는 권한/인증 관련 {@link IllegalStateException}을 HTTP 상태·본문으로 변환한다.
     */
    private ResponseEntity<?> responseEntityForLoginPolicyException(IllegalStateException e) {
        String msg = e.getMessage();
        if ("인증 정보가 없습니다.".equals(msg)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(msg);
        }
        if (msg != null && msg.contains("찾을 수 없습니다")) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(msg);
        }
        if (msg != null && msg.contains("권한")) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(msg);
        }
        throw e;
    }

    private Map<String, String> extracted(HttpServletRequest request) {
        Map<String, String> userInfo = new HashMap<>();

        String encryptUserId = request.getHeader("X-USER-ID");
        String encryptUserNm = request.getHeader("X-USER-NM");
        String encryptUniqId = request.getHeader("X-UNIQ-ID");

        userInfo.put("userId", egovEnvCryptoService.decrypt(encryptUserId));
        userInfo.put("userName", egovEnvCryptoService.decrypt(encryptUserNm));
        userInfo.put("uniqId", egovEnvCryptoService.decrypt(encryptUniqId));

        return userInfo;
    }

}
