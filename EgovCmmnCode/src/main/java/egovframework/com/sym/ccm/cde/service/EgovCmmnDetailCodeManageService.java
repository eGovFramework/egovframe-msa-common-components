package egovframework.com.sym.ccm.cde.service;

import org.springframework.data.domain.Page;

import java.util.Map;

public interface EgovCmmnDetailCodeManageService {

    Page<CmmnDetailCodeVO> list(CmmnDetailCodeVO cmmnDetailCodeVO);

    CmmnDetailCodeVO detail(CmmnDetailCodeVO cmmnDetailCodeVO);

    CmmnDetailCodeVO insert(CmmnDetailCodeVO cmmnDetailCodeVO, Map<String, String> userInfo);

    CmmnDetailCodeVO update(CmmnDetailCodeVO cmmnDetailCodeVO, Map<String, String> userInfo);

    CmmnDetailCodeVO delete(CmmnDetailCodeVO cmmnDetailCodeVO, Map<String, String> userInfo);

    /**
     * 등록 시 키 중복 확인 (기존 데이터를 덮어쓰지 않도록)
     */
    boolean exists(CmmnDetailCodeVO cmmnDetailCodeVO);

}
