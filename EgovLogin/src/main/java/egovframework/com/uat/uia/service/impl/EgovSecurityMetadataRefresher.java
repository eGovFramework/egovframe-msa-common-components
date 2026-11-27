package egovframework.com.uat.uia.service.impl;

import lombok.RequiredArgsConstructor;
import org.egovframe.boot.security.EgovSecurityMetadataCache;
import org.egovframe.boot.security.bean.EgovReloadableFilterInvocationSecurityMetadataSource;
import org.egovframe.boot.security.secureobject.EgovSecuredObjectService;
import org.springframework.stereotype.Component;

/**
 * 롤-권한 매핑(MSATNROLEINFO·MSATNAUTHORROLERELATE)을 DB 에서 다시 읽어 인가 메타데이터를 갱신한다.
 * 보안 스타터는 기동 시 한 번만 적재하므로, 권한관리 서비스(EgovAuthor)에서 바꾼 매핑이
 * 새로 발급하는 토큰의 접근 가능 URL 에 바로 반영되도록 토큰 발급 전에 호출한다.
 */
@Component
@RequiredArgsConstructor
public class EgovSecurityMetadataRefresher {

    private final EgovSecuredObjectService securedObjectService;
    private final EgovReloadableFilterInvocationSecurityMetadataSource securityMetadataSource;

    public synchronized void refresh() {
        EgovSecurityMetadataCache.setRequestMap(securedObjectService.getRolesAndUrl());
        securityMetadataSource.reload();
    }

}
