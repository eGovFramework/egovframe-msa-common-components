package egovframework.com.sec.ram.service;

import org.springframework.data.domain.Page;

import java.util.Map;

public interface EgovAuthorManageService {

    Page<AuthorInfoVO> list(AuthorInfoVO authorInfoVO);

    AuthorInfoVO detail(AuthorInfoVO authorInfoVO, Map<String, String> userInfo);

    AuthorInfoVO insert(AuthorInfoVO authorInfoVO);

    AuthorInfoVO update(AuthorInfoVO authorInfoVO);

    boolean delete(AuthorInfoVO authorInfoVO, Map<String, String> userInfo);

    /**
     * 등록 시 키 중복 확인 (기존 데이터를 덮어쓰지 않도록)
     */
    boolean exists(AuthorInfoVO authorInfoVO);

}
