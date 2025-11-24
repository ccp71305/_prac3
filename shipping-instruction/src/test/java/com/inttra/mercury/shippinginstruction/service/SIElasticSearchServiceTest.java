package com.inttra.mercury.shippinginstruction.service;

import com.inttra.mercury.shippinginstruction.elasticsearch.ElasticsearchSupport;
import io.searchbox.client.JestClient;
import io.searchbox.core.Search;
import io.searchbox.core.SearchResult;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.mockito.ArgumentCaptor;

import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.atLeast;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Tests for {@link SIElasticSearchService} focusing on:
 * 1. Query date formatting and request structure (capturing Search instance).
 * 2. Exception path when Jest client throws IOException.
 * 3. Basic concurrency scenario (multiple parallel calls) for thread-safety of
 * stateless logic.
 * 4. Empty hit list behavior (zero counts, non-null response fields).
 */
class SIElasticSearchServiceTest {
    private JestClient mockClient;
    private SIElasticSearchService service;

    @BeforeEach
    void setUp() {
        mockClient = mock(JestClient.class);
        service = new SIElasticSearchService(mockClient);
    }

    @Test
    @DisplayName("Empty hits yield zero counts and non-null list")
    void testEmptyHitsResponse() throws IOException {
        SearchResult mockResult = mock(SearchResult.class);
        when(mockClient.execute(any(Search.class))).thenReturn(mockResult);
        when(mockResult.getHits(Map.class)).thenReturn(List.of());
        ElasticSearchResponse response = service.getSISummary(100, LocalDateTime.now().minusDays(1));
        assertEquals(0, response.getSubmittedStatusCount());
        assertEquals(0, response.getAmendedStatusCount());
        assertNotNull(response.getInttraRefIds());
        assertTrue(response.getInttraRefIds().isEmpty());
    }

    @Test
    @DisplayName("Search request should embed formatted date and company id")
    void testSearchRequestStructure() throws IOException {
        SearchResult mockResult = mock(SearchResult.class);
        when(mockClient.execute(any(Search.class))).thenReturn(mockResult);
        when(mockResult.getHits(Map.class)).thenReturn(List.of());

        LocalDateTime from = LocalDateTime.of(2025, 1, 2, 3, 4, 5);
        service.getSISummary(42, from);

        ArgumentCaptor<Search> captor = ArgumentCaptor.forClass(Search.class);
        verify(mockClient).execute(captor.capture());
        String queryJson = captor.getValue().getData(new com.google.gson.Gson()).toString();
        String expectedDate = from.format(DateTimeFormatter.ofPattern(ElasticsearchSupport.DATE_FORMAT));
        // Assert core structural elements of the generated query
        assertTrue(queryJson.contains(ElasticsearchSupport.REQUESTOR_FIELD), "Should include requestor field name");
        assertTrue(queryJson.contains("42"), "Company id should appear in query JSON");
        assertTrue(queryJson.contains(expectedDate), "Formatted from date should be present");
        assertTrue(queryJson.contains(String.valueOf(ElasticsearchSupport.MAX_RESULT_SET_SIZE)),
                "Size limit should be set");
    }

    @Test
    @DisplayName("IOException from client should wrap into RuntimeException")
    void testInvokeIOExceptionWrapping() throws IOException {
        when(mockClient.execute(any(Search.class))).thenThrow(new IOException("boom"));
        RuntimeException ex = assertThrows(RuntimeException.class, () -> service.getSISummary(1, LocalDateTime.now()));
        assertTrue(ex.getMessage().contains("Elastic"), "Message should mention Elastic Search");
    }

    @Test
    @DisplayName("Concurrent summary calls should all succeed")
    @Timeout(value = 2, unit = TimeUnit.SECONDS)
    void testConcurrentCalls() throws IOException, InterruptedException {
        SearchResult mockResult = mock(SearchResult.class);
        when(mockClient.execute(any(Search.class))).thenReturn(mockResult);
        when(mockResult.getHits(Map.class)).thenReturn(List.of());
        int threads = 10;
        CountDownLatch latch = new CountDownLatch(threads);
        for (int i = 0; i < threads; i++) {
            final int idx = i;
            new Thread(() -> {
                try {
                    ElasticSearchResponse r = service.getSISummary(100 + idx, LocalDateTime.now().minusHours(2));
                    assertEquals(0, r.getSubmittedStatusCount());
                } finally {
                    latch.countDown();
                }
            }).start();
        }
        assertTrue(latch.await(2, TimeUnit.SECONDS), "All threads should finish promptly");
        // Verify multiple executions occurred
        verify(mockClient, atLeast(threads)).execute(any(Search.class));
    }

    // NOTE: Detailed state counting test omitted due to non-trivial construction of
    // SearchResult.Hit instances.
}
