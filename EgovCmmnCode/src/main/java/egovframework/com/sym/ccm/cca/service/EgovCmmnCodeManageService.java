package egovframework.com.sym.ccm.cca.service;

import org.springframework.data.domain.Page;

import java.util.Map;

public interface EgovCmmnCodeManageService {

    Page<CmmnCodeVO> list(CmmnCodeVO cmmnCodeVO);

    CmmnCodeVO detail(CmmnCodeVO cmmnCodeVO);

    CmmnCodeVO insert(CmmnCodeVO cmmnCodeVO, Map<String, String> userInfo);

    CmmnCodeVO update(CmmnCodeVO cmmnCodeVO, Map<String, String> userInfo);

    CmmnCodeVO delete(CmmnCodeVO cmmnCodeVO, Map<String, String> userInfo);

    /**
     * 등록 시 키 중복 확인 (기존 데이터를 덮어쓰지 않도록)
     */
    boolean exists(CmmnCodeVO cmmnCodeVO);

}
