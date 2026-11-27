package egovframework.com.uss.olp.qmc.service.impl;

import com.querydsl.core.types.Projections;
import com.querydsl.core.types.dsl.Expressions;
import com.querydsl.core.types.dsl.NumberExpression;
import com.querydsl.core.types.dsl.NumberTemplate;
import com.querydsl.jpa.JPAExpressions;
import com.querydsl.jpa.impl.JPAQueryFactory;
import egovframework.com.uss.olp.qmc.entity.QQustnrIem;
import egovframework.com.uss.olp.qmc.entity.QQustnrRspnsResult;
import egovframework.com.uss.olp.qmc.entity.QustnrRspnsResult;
import egovframework.com.uss.olp.qmc.repository.EgovQustnrRspnsResultRepository;
import egovframework.com.uss.olp.qmc.service.EgovQustnrRspnsResultService;
import egovframework.com.uss.olp.qmc.service.QestnrInfoVO;
import egovframework.com.uss.olp.qmc.service.QustnrRspnsResultESStatsDTO;
import egovframework.com.uss.olp.qmc.service.QustnrRspnsResultMCStatsDTO;
import egovframework.com.uss.olp.qmc.entity.QQestnrInfo;
import com.querydsl.core.BooleanBuilder;
import lombok.RequiredArgsConstructor;
import org.egovframe.rte.fdl.cmmn.EgovAbstractServiceImpl;
import org.springframework.stereotype.Service;
import org.springframework.util.ObjectUtils;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

@Service("qmcEgovQustnrRspnsResultService")
@RequiredArgsConstructor
public class EgovQustnrRspnsResultServiceImpl extends EgovAbstractServiceImpl implements EgovQustnrRspnsResultService {

    private final EgovQustnrRspnsResultRepository repository;
    private final JPAQueryFactory queryFactory;

    @Override
    public List<QustnrRspnsResultMCStatsDTO> qustnrRspnsResultMCStats(QestnrInfoVO qestnrInfoVO, Map<String, String> userInfo) {
        assertQestnrOwner(qestnrInfoVO.getQustnrTmplatId(), qestnrInfoVO.getQestnrId(), userInfo);

        QQustnrIem qustnrIem = QQustnrIem.qustnrIem;
        QQustnrRspnsResult qustnrRspnsResult = QQustnrRspnsResult.qustnrRspnsResult;

        NumberExpression<Long> iemCount = qustnrRspnsResult.qustnrIemId.count();
        NumberTemplate<Long> percentageExpr = Expressions.numberTemplate(Long.class,
                "CASE WHEN ({1}) = 0 THEN 0 ELSE ROUND((100.0 * {0}) / ({1})) END",
                qustnrRspnsResult.qustnrIemId.count(),
                JPAExpressions.select(qustnrRspnsResult.count())
                        .from(qustnrRspnsResult)
                        .where(qustnrRspnsResult.qustnrRspnsResultId.qustnrQesitmId.eq(qustnrIem.qustnrIemId.qustnrQesitmId))
        );

        return queryFactory
                .select(Projections.constructor(
                       QustnrRspnsResultMCStatsDTO.class,
                        qustnrIem.qustnrIemId.qustnrTmplatId,
                        qustnrIem.qustnrIemId.qestnrId,
                        qustnrIem.qustnrIemId.qustnrQesitmId,
                        qustnrIem.qustnrIemId.qustnrIemId,
                        qustnrIem.iemCn,
                        iemCount,
                        percentageExpr
                ))
                .from(qustnrIem)
                .leftJoin(qustnrRspnsResult)
                .on(qustnrIem.qustnrIemId.qustnrIemId.eq(qustnrRspnsResult.qustnrIemId))
                .where(qustnrIem.qustnrIemId.qustnrTmplatId.eq(qestnrInfoVO.getQustnrTmplatId())
                        .and(qustnrIem.qustnrIemId.qestnrId.eq(qestnrInfoVO.getQestnrId())))
                .groupBy(qustnrIem.qustnrIemId.qustnrTmplatId,
                        qustnrIem.qustnrIemId.qestnrId,
                        qustnrIem.qustnrIemId.qustnrQesitmId,
                        qustnrIem.qustnrIemId.qustnrIemId,
                        qustnrRspnsResult.qustnrRspnsResultId.qustnrQesitmId,
                        qustnrIem.iemCn)
                .fetch();
    }

    @Override
    public List<QustnrRspnsResultESStatsDTO> qustnrRspnsResultESStats(QestnrInfoVO qestnrInfoVO, Map<String, String> userInfo) {
        assertQestnrOwner(qestnrInfoVO.getQustnrTmplatId(), qestnrInfoVO.getQestnrId(), userInfo);

        QQustnrRspnsResult qustnrRspnsResult = QQustnrRspnsResult.qustnrRspnsResult;

        List<QustnrRspnsResult> results = queryFactory
                .select(qustnrRspnsResult)
                .from(qustnrRspnsResult)
                .where(qustnrRspnsResult.qustnrRspnsResultId.qustnrTmplatId.eq(qestnrInfoVO.getQustnrTmplatId())
                        .and(qustnrRspnsResult.qustnrRspnsResultId.qestnrId.eq(qestnrInfoVO.getQestnrId()))
                        .and(qustnrRspnsResult.qustnrIemId.isNull().or(qustnrRspnsResult.qustnrIemId.eq(""))))
                .fetch();

        return results.stream().map(qrs -> new QustnrRspnsResultESStatsDTO(
                qrs.getQustnrRspnsResultId().getQustnrTmplatId(),
                qrs.getQustnrRspnsResultId().getQestnrId(),
                qrs.getQustnrRspnsResultId().getQustnrQesitmId(),
                qrs.getQustnrIemId(),
                qrs.getRespondAnswerCn(),
                qrs.getEtcAnswerCn(),
                qrs.getRespondNm()
        )).collect(Collectors.toList());
    }

    // 설문 통계는 해당 설문지 등록자만 조회할 수 있다.
    private void assertQestnrOwner(String qustnrTmplatId, String qestnrId, Map<String, String> userInfo) {
        String uniqId = userInfo != null ? userInfo.get("uniqId") : null;
        if (ObjectUtils.isEmpty(uniqId)) {
            throw new IllegalStateException("인증 정보가 없습니다.");
        }
        if (ObjectUtils.isEmpty(qestnrId)) {
            throw new IllegalStateException("권한이 없습니다.");
        }
        // 목록 화면은 설문지ID 만 전달하는 경우가 있어 설문템플릿ID 는 있을 때만 조건에 포함한다.
        QQestnrInfo qestnrInfo = QQestnrInfo.qestnrInfo;
        BooleanBuilder where = new BooleanBuilder(qestnrInfo.qestnrInfoId.qestnrId.eq(qestnrId));
        if (!ObjectUtils.isEmpty(qustnrTmplatId)) {
            where.and(qestnrInfo.qestnrInfoId.qustnrTmplatId.eq(qustnrTmplatId));
        }
        String frstRegisterId = queryFactory.select(qestnrInfo.frstRegisterId).from(qestnrInfo).where(where).fetchFirst();
        if (!Objects.equals(uniqId, frstRegisterId)) {
            throw new IllegalStateException("권한이 없습니다.");
        }
    }

}
