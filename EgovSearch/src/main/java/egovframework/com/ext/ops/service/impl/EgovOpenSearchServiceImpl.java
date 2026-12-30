package egovframework.com.ext.ops.service.impl;

import dev.langchain4j.data.embedding.Embedding;
import dev.langchain4j.model.embedding.EmbeddingModel;
import dev.langchain4j.model.embedding.onnx.OnnxEmbeddingModel;
import dev.langchain4j.model.embedding.onnx.PoolingMode;
import egovframework.com.config.ConfigUtils;
import egovframework.com.config.EgovSearchConfig;
import egovframework.com.ext.ops.service.BoardVO;
import egovframework.com.ext.ops.service.BoardVectorVO;
import egovframework.com.ext.ops.service.EgovOpenSearchService;
import egovframework.com.ext.ops.util.StrUtil;
import lombok.RequiredArgsConstructor;
import org.egovframe.rte.fdl.cmmn.EgovAbstractServiceImpl;
import org.opensearch.client.opensearch.OpenSearchClient;
import org.opensearch.client.opensearch.core.UpdateRequest;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.IOException;

@Service("opsEgovOpenSearchService")
@RequiredArgsConstructor
public class EgovOpenSearchServiceImpl extends EgovAbstractServiceImpl implements EgovOpenSearchService, InitializingBean {

    @Value("${opensearch.text.indexname}")
    private String textIndexName;

    @Value("${opensearch.vector.indexname}")
    private String vectorIndexName;

    private EmbeddingModel embeddingModel;
    private final OpenSearchClient client;
    
    private final ConfigUtils configUtils;

    @Override
    public void afterPropertiesSet() {
    	EgovSearchConfig config = configUtils.loadConfig();
    	if (config != null) {
            String modelPath = config.getModelPath();
            String tokenizerPath = config.getTokenizerPath();
            this.embeddingModel = new OnnxEmbeddingModel(modelPath, tokenizerPath, PoolingMode.MEAN);
        } 
    }

    @Override
    public void processOpenSearchOperations(Long nttId, BoardVO boardVO) throws IOException {
        BoardVO cleaned = new BoardVO();
        BeanUtils.copyProperties(boardVO, cleaned);
        cleaned.setNttCn(StrUtil.cleanString(boardVO.getNttCn()));
        cleaned.setNttSj(StrUtil.cleanString(boardVO.getNttSj()));
        if (cleaned.getLastUpdtPnttm() != null && cleaned.getLastUpdtPnttm().isBlank()) {
            cleaned.setLastUpdtPnttm(null);
        }

        // 한쪽만 저장된 요청도 같은 게시글 ID로 다시 처리할 수 있습니다.
        String id = nttId.toString();
        upsert(textIndexName, id, cleaned, BoardVO.class);
        upsert(vectorIndexName, id, addVector(cleaned), BoardVectorVO.class);
    }

    private <T> void upsert(String index, String id, T document, Class<T> type) throws IOException {
        UpdateRequest<T, T> request = new UpdateRequest.Builder<T, T>()
                .index(index)
                .id(id)
                .doc(document)
                .docAsUpsert(true)
                .build();
        client.update(request, type);
    }

    private BoardVectorVO addVector(BoardVO boardVO) {
        String combinedText = boardVO.getNttSj() + " " + boardVO.getNttCn();

        Embedding articleResponse = embeddingModel.embed(StrUtil.cleanString(combinedText)).content();
        float[] bbsArticleVector = articleResponse.vector();

        BoardVectorVO boardVectorVO = new BoardVectorVO();
        BeanUtils.copyProperties(boardVO, boardVectorVO); // 기존 필드 복사
        boardVectorVO.setBbsArticleVector(bbsArticleVector);

        return boardVectorVO;
    }

}
