package egovframework.com.ext.ops.service;

import egovframework.com.config.ConfigUtils;
import egovframework.com.ext.ops.entity.BbsSyncLog;
import egovframework.com.ext.ops.event.BoardEvent;
import egovframework.com.ext.ops.repository.EgovBbsRepository;
import egovframework.com.ext.ops.repository.EgovBbsSyncLogRepository;
import egovframework.com.ext.ops.service.impl.EgovOpenSearchManageServiceImpl;
import egovframework.com.ext.ops.service.impl.EgovOpenSearchServiceImpl;
import egovframework.com.ext.ops.web.EgovOpenSearchAPIController;
import org.junit.jupiter.api.Test;
import org.opensearch.client.opensearch.OpenSearchClient;
import org.opensearch.client.opensearch.core.UpdateRequest;
import org.springframework.http.HttpStatus;
import org.springframework.test.util.ReflectionTestUtils;

import java.io.IOException;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class BoardSyncFailureTest {
    private final EgovBbsSyncLogRepository logs = mock(EgovBbsSyncLogRepository.class);
    private final EgovBbsRepository articles = mock(EgovBbsRepository.class);
    private final OpenSearchClient client = mock(OpenSearchClient.class);
    private final ConfigUtils config = mock(ConfigUtils.class);

    @Test
    void unavailableIndexLeavesEventRecoverable() throws IOException {
        BbsSyncLog pending = entry(1L, "P");
        when(logs.findTopByNttIdOrderByRegistPnttmDesc(1L)).thenReturn(Optional.of(pending));
        when(logs.findByNttIdAndSyncSttusCode(1L, "P")).thenReturn(List.of(pending));
        when(articles.findBBSDTOByNttId(1L)).thenReturn(Optional.of(new BbsDTO()));
        EgovOpenSearchServiceImpl indexer = new EgovOpenSearchServiceImpl(client, config);
        ReflectionTestUtils.setField(indexer, "textIndexName", "articles");
        doThrow(new IOException("offline")).when(client).update(any(UpdateRequest.class), eq(BoardVO.class));

        new BoardEventListener(logs, articles, indexer).handleBoardEvent(BoardEvent.builder().nttId(1L).build());

        verify(logs).save(pending);
        assertThat(pending.getSyncSttusCode()).isEqualTo("F");
        assertThat(pending.getErrorPnttm()).isNotNull();
        assertThat(pending.getSyncPnttm()).isNull();
    }

    @Test
    void retryCountsFailedArticlesOnceAndCompletesOtherArticles() throws IOException {
        BbsSyncLog first = entry(1L, "F");
        BbsSyncLog repeated = entry(1L, "F");
        BbsSyncLog recovered = entry(2L, "F");
        when(logs.findBySyncSttusCode("F")).thenReturn(List.of(first, repeated, recovered));
        when(articles.findBBSDTOByNttId(1L)).thenReturn(Optional.of(new BbsDTO()));
        when(articles.findBBSDTOByNttId(2L)).thenReturn(Optional.of(new BbsDTO()));
        EgovOpenSearchService indexer = mock(EgovOpenSearchService.class);
        doThrow(new IOException("offline")).when(indexer).processOpenSearchOperations(eq(1L), any());
        var service = new EgovOpenSearchManageServiceImpl(config, client, logs, articles, indexer);

        var response = new EgovOpenSearchAPIController(service).reprocessFailedSync("F");

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.INTERNAL_SERVER_ERROR);
        assertThat(response.getBody()).contains("1 article");
        assertThat(List.of(first, repeated)).allSatisfy(log -> {
            assertThat(log.getSyncSttusCode()).isEqualTo("F");
            assertThat(log.getErrorPnttm()).isNotNull();
        });
        assertThat(recovered.getSyncSttusCode()).isEqualTo("C");
        assertThat(recovered.getSyncPnttm()).isNotNull();
    }

    private BbsSyncLog entry(long id, String status) {
        BbsSyncLog log = new BbsSyncLog();
        log.setNttId(id);
        log.setSyncSttusCode(status);
        return log;
    }
}
