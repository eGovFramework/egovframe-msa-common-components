package egovframework.com.uss.olp.qmc.service.impl;

import egovframework.com.uss.olp.qmc.repository.EgovQustnrTmplatRepository;
import egovframework.com.uss.olp.qmc.service.EgovQustnrTmplatService;
import egovframework.com.uss.olp.qmc.service.QustnrTmplatVO;
import egovframework.com.uss.olp.qmc.util.EgovQestnrInfoUtility;
import lombok.RequiredArgsConstructor;
import org.egovframe.rte.fdl.cmmn.EgovAbstractServiceImpl;
import org.springframework.stereotype.Service;
import org.springframework.util.ObjectUtils;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service("qmcEgovQustnrTmplatService")
@RequiredArgsConstructor
public class EgovQustnrTmplatServiceImpl extends EgovAbstractServiceImpl implements EgovQustnrTmplatService {

    private final EgovQustnrTmplatRepository repository;

    @Override
    public List<QustnrTmplatVO> list() {
        return repository.findAll().stream().map(EgovQestnrInfoUtility::qustnrTmplatEntityToVO).collect(Collectors.toList());
    }

    @Override
    public byte[] getImage(String qustnrTmplatId, Map<String, String> userInfo) {
        // 템플릿 이미지는 목록·설문지 화면에서 함께 조회되므로 등록자 확인 대신 로그인 여부만 확인한다.
        String uniqId = userInfo != null ? userInfo.get("uniqId") : null;
        if (ObjectUtils.isEmpty(uniqId)) {
            throw new IllegalStateException("인증 정보가 없습니다.");
        }
        return repository.findById(qustnrTmplatId)
                .map(template -> template.getQustnrTmplatImageInfo())
                .orElseThrow(() -> new IllegalStateException("템플릿을 찾을 수 없습니다."));
    }

}
