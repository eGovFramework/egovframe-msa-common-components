package egovframework.com.sym.ccm.ccc.service;

import org.springframework.data.domain.Page;

import java.util.Map;

public interface EgovCmmnClCodeManageService {

    Page<CmmnClCodeVO> list(CmmnClCodeVO cmmnClCodeVO);

    CmmnClCodeVO detail(CmmnClCodeVO cmmnClCodeVO);

    CmmnClCodeVO insert(CmmnClCodeVO cmmnClCodeVO, Map<String, String> userInfo);

    CmmnClCodeVO update(CmmnClCodeVO cmmnClCodeVO, Map<String, String> userInfo);

    CmmnClCodeVO delete(CmmnClCodeVO cmmnClCodeVO, Map<String, String> userInfo);

    /**
     * 등록 시 키 중복 확인 (기존 데이터를 덮어쓰지 않도록)
     */
    boolean exists(CmmnClCodeVO cmmnClCodeVO);

}
