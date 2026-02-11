package com.inttra.mercury.elasticsearchpurge;

import com.amazonaws.services.lambda.runtime.Context;
import com.amazonaws.services.lambda.runtime.LambdaLogger;
import org.elasticsearch.action.DocWriteResponse;
import org.elasticsearch.action.bulk.BulkItemResponse;
import org.elasticsearch.action.bulk.BulkRequest;
import org.elasticsearch.action.bulk.BulkResponse;
import org.elasticsearch.action.delete.DeleteResponse;
import org.elasticsearch.action.search.ClearScrollRequest;
import org.elasticsearch.action.search.ClearScrollResponse;
import org.elasticsearch.action.search.SearchRequest;
import org.elasticsearch.action.search.SearchResponse;
import org.elasticsearch.action.search.SearchScrollRequest;
import org.elasticsearch.client.RequestOptions;
import org.elasticsearch.client.RestClient;
import org.elasticsearch.client.RestHighLevelClient;
import org.elasticsearch.search.SearchHit;
import org.elasticsearch.search.SearchHits;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junitpioneer.jupiter.SetEnvironmentVariable;
import org.mockito.Mock;
import org.mockito.MockedConstruction;
import org.mockito.MockitoAnnotations;

import java.time.OffsetDateTime;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockConstruction;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Supplemental tests for Processor class focusing on the handleRequest main loop logic
 * and uncovered branches. Uses constructor mocking to test the Elasticsearch client interactions.
 */
@DisplayName("Processor - Supplemental Unit Tests for Loop Coverage")
class ProcessorUnitTests {

    @Mock
    private Context mockContext;

    @Mock
    private LambdaLogger mockLogger;

    private Processor processor;
    
    private AutoCloseable closeable;

    @BeforeEach
    void setUp() {
        closeable = MockitoAnnotations.openMocks(this);
        processor = new Processor();
        when(mockContext.getLogger()).thenReturn(mockLogger);
    }
    
    @AfterEach
    void tearDown() throws Exception {
        if (closeable != null) {
            closeable.close();
        }
    }

    @Test
    @SetEnvironmentVariable(key = "elasticsearchendpointurl", value = "http://localhost:9200")
    @SetEnvironmentVariable(key = "awsregion", value = "us-east-1")
    @SetEnvironmentVariable(key = "elasticsearchservicename", value = "es")
    @SetEnvironmentVariable(key = "maxttlindays", value = "400")
    @SetEnvironmentVariable(key = "maxbatchsize", value = "500")
    @SetEnvironmentVariable(key = "maxnumberofbatches", value = "5")
    @DisplayName("handleRequest - with valid search hits in while loop - should process and delete")
    void handleRequest_withValidSearchHitsInWhileLoop_shouldProcessAndDelete() {
        try (MockedConstruction<RestHighLevelClient> mockedClient = mockConstruction(RestHighLevelClient.class,
                (mock, context) -> {
                    // Setup initial search response
                    SearchResponse initialResponse = mock(SearchResponse.class);
                    SearchHits initialHits = mock(SearchHits.class);
                    
                    OffsetDateTime oldDate = OffsetDateTime.now().minusDays(500);
                    SearchHit hit1 = mock(SearchHit.class);
                    String hitJson = String.format("{\"_id\":\"test-id-1\",\"_source\":{\"createdDateUtc\":\"%s\"}}", oldDate.toString());
                    when(hit1.toString()).thenReturn(hitJson);
                    
                    SearchHit[] searchHits = new SearchHit[] { hit1 };
                    when(initialHits.getHits()).thenReturn(searchHits);
                    when(initialResponse.getHits()).thenReturn(initialHits);
                    when(initialResponse.getScrollId()).thenReturn("scroll-123");
                    when(mock.search(any(SearchRequest.class), eq(RequestOptions.DEFAULT))).thenReturn(initialResponse);
                    
                    // Setup bulk delete response
                    BulkResponse bulkResponse = mock(BulkResponse.class);
                    BulkItemResponse bulkItemResponse = mock(BulkItemResponse.class);
                    DeleteResponse deleteResponse = mock(DeleteResponse.class);
                    when(deleteResponse.getResult()).thenReturn(DocWriteResponse.Result.DELETED);
                    when(bulkItemResponse.getResponse()).thenReturn(deleteResponse);
                    when(bulkResponse.getItems()).thenReturn(new BulkItemResponse[] { bulkItemResponse });
                    when(mock.bulk(any(BulkRequest.class), eq(RequestOptions.DEFAULT))).thenReturn(bulkResponse);
                    
                    // Setup scroll response (empty to exit loop)
                    SearchResponse scrollResponse = mock(SearchResponse.class);
                    SearchHits emptyHits = mock(SearchHits.class);
                    when(emptyHits.getHits()).thenReturn(new SearchHit[0]);
                    when(scrollResponse.getHits()).thenReturn(emptyHits);
                    when(scrollResponse.getScrollId()).thenReturn("scroll-123");
                    when(mock.scroll(any(SearchScrollRequest.class), eq(RequestOptions.DEFAULT))).thenReturn(scrollResponse);
                    
                    // Setup clear scroll response
                    ClearScrollResponse clearScrollResponse = mock(ClearScrollResponse.class);
                    when(clearScrollResponse.isSucceeded()).thenReturn(true);
                    when(mock.clearScroll(any(ClearScrollRequest.class), eq(RequestOptions.DEFAULT))).thenReturn(clearScrollResponse);
                })) {
            
            assertDoesNotThrow(() -> processor.handleRequest(mockContext));
            
            verify(mockLogger, atLeastOnce()).log(org.mockito.ArgumentMatchers.contains("Delete older entries"));
            verify(mockLogger, atLeastOnce()).log(org.mockito.ArgumentMatchers.contains("total hits"));
            verify(mockLogger, atLeastOnce()).log(org.mockito.ArgumentMatchers.contains("Deleting from search"));
            verify(mockLogger, atLeastOnce()).log(org.mockito.ArgumentMatchers.contains("DeletedCount"));
            verify(mockLogger, atLeastOnce()).log(org.mockito.ArgumentMatchers.contains("Closing scroll"));
        }
    }

    @Test
    @SetEnvironmentVariable(key = "elasticsearchendpointurl", value = "http://localhost:9200")
    @SetEnvironmentVariable(key = "awsregion", value = "us-east-1")
    @SetEnvironmentVariable(key = "elasticsearchservicename", value = "es")
    @SetEnvironmentVariable(key = "maxttlindays", value = "400")
    @SetEnvironmentVariable(key = "maxbatchsize", value = "500")
    @SetEnvironmentVariable(key = "maxnumberofbatches", value = "5")
    @DisplayName("handleRequest - with NOT_FOUND delete results - should count correctly")
    void handleRequest_withNotFoundDeleteResults_shouldCountCorrectly() {
        try (MockedConstruction<RestHighLevelClient> mockedClient = mockConstruction(RestHighLevelClient.class,
                (mock, context) -> {
                    SearchResponse initialResponse = mock(SearchResponse.class);
                    SearchHits initialHits = mock(SearchHits.class);
                    
                    OffsetDateTime oldDate = OffsetDateTime.now().minusDays(500);
                    SearchHit hit1 = mock(SearchHit.class);
                    String hitJson = String.format("{\"_id\":\"test-id-2\",\"_source\":{\"createdDateUtc\":\"%s\"}}", oldDate.toString());
                    when(hit1.toString()).thenReturn(hitJson);
                    
                    SearchHit[] searchHits = new SearchHit[] { hit1 };
                    when(initialHits.getHits()).thenReturn(searchHits);
                    when(initialResponse.getHits()).thenReturn(initialHits);
                    when(initialResponse.getScrollId()).thenReturn("scroll-456");
                    when(mock.search(any(SearchRequest.class), eq(RequestOptions.DEFAULT))).thenReturn(initialResponse);
                    
                    // Setup bulk delete response with NOT_FOUND result
                    BulkResponse bulkResponse = mock(BulkResponse.class);
                    BulkItemResponse bulkItemResponse = mock(BulkItemResponse.class);
                    DeleteResponse deleteResponse = mock(DeleteResponse.class);
                    when(deleteResponse.getResult()).thenReturn(DocWriteResponse.Result.NOT_FOUND);
                    when(bulkItemResponse.getResponse()).thenReturn(deleteResponse);
                    when(bulkResponse.getItems()).thenReturn(new BulkItemResponse[] { bulkItemResponse });
                    when(mock.bulk(any(BulkRequest.class), eq(RequestOptions.DEFAULT))).thenReturn(bulkResponse);
                    
                    // Setup scroll response (empty to exit loop)
                    SearchResponse scrollResponse = mock(SearchResponse.class);
                    SearchHits emptyHits = mock(SearchHits.class);
                    when(emptyHits.getHits()).thenReturn(new SearchHit[0]);
                    when(scrollResponse.getHits()).thenReturn(emptyHits);
                    when(scrollResponse.getScrollId()).thenReturn("scroll-456");
                    when(mock.scroll(any(SearchScrollRequest.class), eq(RequestOptions.DEFAULT))).thenReturn(scrollResponse);
                    
                    ClearScrollResponse clearScrollResponse = mock(ClearScrollResponse.class);
                    when(clearScrollResponse.isSucceeded()).thenReturn(true);
                    when(mock.clearScroll(any(ClearScrollRequest.class), eq(RequestOptions.DEFAULT))).thenReturn(clearScrollResponse);
                })) {
            
            assertDoesNotThrow(() -> processor.handleRequest(mockContext));
            
            verify(mockLogger, atLeastOnce()).log(org.mockito.ArgumentMatchers.contains("NotFound"));
        }
    }

    @Test
    @SetEnvironmentVariable(key = "elasticsearchendpointurl", value = "http://localhost:9200")
    @SetEnvironmentVariable(key = "awsregion", value = "us-east-1")
    @SetEnvironmentVariable(key = "elasticsearchservicename", value = "es")
    @SetEnvironmentVariable(key = "maxttlindays", value = "400")
    @SetEnvironmentVariable(key = "maxbatchsize", value = "500")
    @SetEnvironmentVariable(key = "maxnumberofbatches", value = "2")
    @DisplayName("handleRequest - with multiple batches - should process all until max")
    void handleRequest_withMultipleBatches_shouldProcessAllUntilMax() {
        try (MockedConstruction<RestHighLevelClient> mockedClient = mockConstruction(RestHighLevelClient.class,
                (mock, context) -> {
                    SearchResponse initialResponse = mock(SearchResponse.class);
                    SearchHits initialHits = mock(SearchHits.class);
                    
                    OffsetDateTime oldDate = OffsetDateTime.now().minusDays(500);
                    SearchHit hit1 = mock(SearchHit.class);
                    String hitJson1 = String.format("{\"_id\":\"batch-1-id\",\"_source\":{\"createdDateUtc\":\"%s\"}}", oldDate.toString());
                    when(hit1.toString()).thenReturn(hitJson1);
                    
                    SearchHit[] searchHits = new SearchHit[] { hit1 };
                    when(initialHits.getHits()).thenReturn(searchHits);
                    when(initialResponse.getHits()).thenReturn(initialHits);
                    when(initialResponse.getScrollId()).thenReturn("scroll-batch-1");
                    when(mock.search(any(SearchRequest.class), eq(RequestOptions.DEFAULT))).thenReturn(initialResponse);
                    
                    BulkResponse bulkResponse = mock(BulkResponse.class);
                    BulkItemResponse bulkItemResponse = mock(BulkItemResponse.class);
                    DeleteResponse deleteResponse = mock(DeleteResponse.class);
                    when(deleteResponse.getResult()).thenReturn(DocWriteResponse.Result.DELETED);
                    when(bulkItemResponse.getResponse()).thenReturn(deleteResponse);
                    when(bulkResponse.getItems()).thenReturn(new BulkItemResponse[] { bulkItemResponse });
                    when(mock.bulk(any(BulkRequest.class), eq(RequestOptions.DEFAULT))).thenReturn(bulkResponse);
                    
                    // First scroll response - more hits
                    SearchResponse scrollResponse1 = mock(SearchResponse.class);
                    SearchHits scrollHits1 = mock(SearchHits.class);
                    SearchHit hit2 = mock(SearchHit.class);
                    String hitJson2 = String.format("{\"_id\":\"batch-2-id\",\"_source\":{\"createdDateUtc\":\"%s\"}}", oldDate.toString());
                    when(hit2.toString()).thenReturn(hitJson2);
                    when(scrollHits1.getHits()).thenReturn(new SearchHit[] { hit2 });
                    when(scrollResponse1.getHits()).thenReturn(scrollHits1);
                    when(scrollResponse1.getScrollId()).thenReturn("scroll-batch-2");
                    
                    // Second scroll response - should hit max batches limit
                    SearchResponse scrollResponse2 = mock(SearchResponse.class);
                    SearchHits scrollHits2 = mock(SearchHits.class);
                    SearchHit hit3 = mock(SearchHit.class);
                    String hitJson3 = String.format("{\"_id\":\"batch-3-id\",\"_source\":{\"createdDateUtc\":\"%s\"}}", oldDate.toString());
                    when(hit3.toString()).thenReturn(hitJson3);
                    when(scrollHits2.getHits()).thenReturn(new SearchHit[] { hit3 });
                    when(scrollResponse2.getHits()).thenReturn(scrollHits2);
                    when(scrollResponse2.getScrollId()).thenReturn("scroll-batch-3");
                    
                    when(mock.scroll(any(SearchScrollRequest.class), eq(RequestOptions.DEFAULT)))
                        .thenReturn(scrollResponse1)
                        .thenReturn(scrollResponse2);
                    
                    ClearScrollResponse clearScrollResponse = mock(ClearScrollResponse.class);
                    when(clearScrollResponse.isSucceeded()).thenReturn(true);
                    when(mock.clearScroll(any(ClearScrollRequest.class), eq(RequestOptions.DEFAULT))).thenReturn(clearScrollResponse);
                })) {
            
            assertDoesNotThrow(() -> processor.handleRequest(mockContext));
            
            // Should process 2 batches (maxnumberofbatches=2) plus initial search = 3 total delete operations
            verify(mockLogger, times(2)).log(org.mockito.ArgumentMatchers.contains("DeletedCount"));
        }
    }

    @Test
    @SetEnvironmentVariable(key = "elasticsearchendpointurl", value = "http://localhost:9200")
    @SetEnvironmentVariable(key = "awsregion", value = "us-east-1")
    @SetEnvironmentVariable(key = "elasticsearchservicename", value = "es")
    @SetEnvironmentVariable(key = "maxttlindays", value = "400")
    @SetEnvironmentVariable(key = "maxbatchsize", value = "500")
    @SetEnvironmentVariable(key = "maxnumberofbatches", value = "5")
    @DisplayName("handleRequest - with empty initial results - should exit loop immediately")
    void handleRequest_withEmptyInitialResults_shouldExitLoopImmediately() {
        try (MockedConstruction<RestHighLevelClient> mockedClient = mockConstruction(RestHighLevelClient.class,
                (mock, context) -> {
                    SearchResponse initialResponse = mock(SearchResponse.class);
                    SearchHits initialHits = mock(SearchHits.class);
                    when(initialHits.getHits()).thenReturn(new SearchHit[0]);
                    when(initialResponse.getHits()).thenReturn(initialHits);
                    when(initialResponse.getScrollId()).thenReturn("scroll-empty");
                    when(mock.search(any(SearchRequest.class), eq(RequestOptions.DEFAULT))).thenReturn(initialResponse);
                    
                    ClearScrollResponse clearScrollResponse = mock(ClearScrollResponse.class);
                    when(clearScrollResponse.isSucceeded()).thenReturn(true);
                    when(mock.clearScroll(any(ClearScrollRequest.class), eq(RequestOptions.DEFAULT))).thenReturn(clearScrollResponse);
                })) {
            
            assertDoesNotThrow(() -> processor.handleRequest(mockContext));
            
            verify(mockLogger, atLeastOnce()).log(org.mockito.ArgumentMatchers.contains("total hits"));
            verify(mockLogger, atLeastOnce()).log(org.mockito.ArgumentMatchers.contains("Closing scroll"));
        }
    }

    @Test
    @SetEnvironmentVariable(key = "elasticsearchendpointurl", value = "http://localhost:9200")
    @SetEnvironmentVariable(key = "awsregion", value = "us-east-1")
    @SetEnvironmentVariable(key = "elasticsearchservicename", value = "es")
    @SetEnvironmentVariable(key = "maxttlindays", value = "400")
    @SetEnvironmentVariable(key = "maxbatchsize", value = "500")
    @SetEnvironmentVariable(key = "maxnumberofbatches", value = "5")
    @DisplayName("handleRequest - with hits but empty idSet - should skip bulk delete")
    void handleRequest_withHitsButEmptyIdSet_shouldSkipBulkDelete() {
        try (MockedConstruction<RestHighLevelClient> mockedClient = mockConstruction(RestHighLevelClient.class,
                (mock, context) -> {
                    SearchResponse initialResponse = mock(SearchResponse.class);
                    SearchHits initialHits = mock(SearchHits.class);
                    
                    // Hit with date AFTER cutoff (should not be added to idSet)
                    OffsetDateTime recentDate = OffsetDateTime.now().minusDays(100);
                    SearchHit hit1 = mock(SearchHit.class);
                    String hitJson = String.format("{\"_id\":\"recent-id\",\"_source\":{\"createdDateUtc\":\"%s\"}}", recentDate.toString());
                    when(hit1.toString()).thenReturn(hitJson);
                    
                    SearchHit[] searchHits = new SearchHit[] { hit1 };
                    when(initialHits.getHits()).thenReturn(searchHits);
                    when(initialResponse.getHits()).thenReturn(initialHits);
                    when(initialResponse.getScrollId()).thenReturn("scroll-recent");
                    when(mock.search(any(SearchRequest.class), eq(RequestOptions.DEFAULT))).thenReturn(initialResponse);
                    
                    // Setup scroll response (empty to exit loop)
                    SearchResponse scrollResponse = mock(SearchResponse.class);
                    SearchHits emptyHits = mock(SearchHits.class);
                    when(emptyHits.getHits()).thenReturn(new SearchHit[0]);
                    when(scrollResponse.getHits()).thenReturn(emptyHits);
                    when(scrollResponse.getScrollId()).thenReturn("scroll-recent");
                    when(mock.scroll(any(SearchScrollRequest.class), eq(RequestOptions.DEFAULT))).thenReturn(scrollResponse);
                    
                    ClearScrollResponse clearScrollResponse = mock(ClearScrollResponse.class);
                    when(clearScrollResponse.isSucceeded()).thenReturn(true);
                    when(mock.clearScroll(any(ClearScrollRequest.class), eq(RequestOptions.DEFAULT))).thenReturn(clearScrollResponse);
                })) {
            
            assertDoesNotThrow(() -> processor.handleRequest(mockContext));
            
            // Should log "Deleting from search: count: 0" and NOT call bulk delete
            verify(mockLogger, atLeastOnce()).log(org.mockito.ArgumentMatchers.contains("Deleting from search"));
        }
    }

    @Test
    @SetEnvironmentVariable(key = "elasticsearchendpointurl", value = "http://localhost:9200")
    @SetEnvironmentVariable(key = "awsregion", value = "us-east-1")
    @SetEnvironmentVariable(key = "elasticsearchservicename", value = "es")
    @SetEnvironmentVariable(key = "maxttlindays", value = "400")
    @SetEnvironmentVariable(key = "maxbatchsize", value = "500")
    @SetEnvironmentVariable(key = "maxnumberofbatches", value = "5")
    @DisplayName("handleRequest - with mixed delete results - should count both deleted and not found")
    void handleRequest_withMixedDeleteResults_shouldCountBothDeletedAndNotFound() {
        try (MockedConstruction<RestHighLevelClient> mockedClient = mockConstruction(RestHighLevelClient.class,
                (mock, context) -> {
                    SearchResponse initialResponse = mock(SearchResponse.class);
                    SearchHits initialHits = mock(SearchHits.class);
                    
                    OffsetDateTime oldDate = OffsetDateTime.now().minusDays(500);
                    SearchHit hit1 = mock(SearchHit.class);
                    String hitJson1 = String.format("{\"_id\":\"mixed-id-1\",\"_source\":{\"createdDateUtc\":\"%s\"}}", oldDate.toString());
                    when(hit1.toString()).thenReturn(hitJson1);
                    
                    SearchHit hit2 = mock(SearchHit.class);
                    String hitJson2 = String.format("{\"_id\":\"mixed-id-2\",\"_source\":{\"createdDateUtc\":\"%s\"}}", oldDate.toString());
                    when(hit2.toString()).thenReturn(hitJson2);
                    
                    SearchHit[] searchHits = new SearchHit[] { hit1, hit2 };
                    when(initialHits.getHits()).thenReturn(searchHits);
                    when(initialResponse.getHits()).thenReturn(initialHits);
                    when(initialResponse.getScrollId()).thenReturn("scroll-mixed");
                    when(mock.search(any(SearchRequest.class), eq(RequestOptions.DEFAULT))).thenReturn(initialResponse);
                    
                    // Setup bulk delete response with mixed results
                    BulkResponse bulkResponse = mock(BulkResponse.class);
                    
                    BulkItemResponse bulkItemResponse1 = mock(BulkItemResponse.class);
                    DeleteResponse deleteResponse1 = mock(DeleteResponse.class);
                    when(deleteResponse1.getResult()).thenReturn(DocWriteResponse.Result.DELETED);
                    when(bulkItemResponse1.getResponse()).thenReturn(deleteResponse1);
                    
                    BulkItemResponse bulkItemResponse2 = mock(BulkItemResponse.class);
                    DeleteResponse deleteResponse2 = mock(DeleteResponse.class);
                    when(deleteResponse2.getResult()).thenReturn(DocWriteResponse.Result.NOT_FOUND);
                    when(bulkItemResponse2.getResponse()).thenReturn(deleteResponse2);
                    
                    when(bulkResponse.getItems()).thenReturn(new BulkItemResponse[] { bulkItemResponse1, bulkItemResponse2 });
                    when(mock.bulk(any(BulkRequest.class), eq(RequestOptions.DEFAULT))).thenReturn(bulkResponse);
                    
                    SearchResponse scrollResponse = mock(SearchResponse.class);
                    SearchHits emptyHits = mock(SearchHits.class);
                    when(emptyHits.getHits()).thenReturn(new SearchHit[0]);
                    when(scrollResponse.getHits()).thenReturn(emptyHits);
                    when(scrollResponse.getScrollId()).thenReturn("scroll-mixed");
                    when(mock.scroll(any(SearchScrollRequest.class), eq(RequestOptions.DEFAULT))).thenReturn(scrollResponse);
                    
                    ClearScrollResponse clearScrollResponse = mock(ClearScrollResponse.class);
                    when(clearScrollResponse.isSucceeded()).thenReturn(true);
                    when(mock.clearScroll(any(ClearScrollRequest.class), eq(RequestOptions.DEFAULT))).thenReturn(clearScrollResponse);
                })) {
            
            assertDoesNotThrow(() -> processor.handleRequest(mockContext));
            
            // Should log both DeletedCount and NotFound in the same log message
            verify(mockLogger, atLeastOnce()).log(org.mockito.ArgumentMatchers.contains("DeletedCount: 1"));
            verify(mockLogger, atLeastOnce()).log(org.mockito.ArgumentMatchers.contains("NotFound: 1"));
        }
    }

    @Test
    @SetEnvironmentVariable(key = "elasticsearchendpointurl", value = "http://localhost:9200")
    @SetEnvironmentVariable(key = "awsregion", value = "us-east-1")
    @SetEnvironmentVariable(key = "elasticsearchservicename", value = "es")
    @SetEnvironmentVariable(key = "maxttlindays", value = "400")
    @SetEnvironmentVariable(key = "maxbatchsize", value = "500")
    @SetEnvironmentVariable(key = "maxnumberofbatches", value = "5")
    @DisplayName("handleRequest - with clear scroll failed - should log result")
    void handleRequest_withClearScrollFailed_shouldLogResult() {
        try (MockedConstruction<RestHighLevelClient> mockedClient = mockConstruction(RestHighLevelClient.class,
                (mock, context) -> {
                    SearchResponse initialResponse = mock(SearchResponse.class);
                    SearchHits initialHits = mock(SearchHits.class);
                    when(initialHits.getHits()).thenReturn(new SearchHit[0]);
                    when(initialResponse.getHits()).thenReturn(initialHits);
                    when(initialResponse.getScrollId()).thenReturn("scroll-fail");
                    when(mock.search(any(SearchRequest.class), eq(RequestOptions.DEFAULT))).thenReturn(initialResponse);
                    
                    ClearScrollResponse clearScrollResponse = mock(ClearScrollResponse.class);
                    when(clearScrollResponse.isSucceeded()).thenReturn(false);
                    when(mock.clearScroll(any(ClearScrollRequest.class), eq(RequestOptions.DEFAULT))).thenReturn(clearScrollResponse);
                })) {
            
            assertDoesNotThrow(() -> processor.handleRequest(mockContext));
            
            verify(mockLogger, atLeastOnce()).log(org.mockito.ArgumentMatchers.contains("Closing scroll :false"));
        }
    }

    @Test
    @SetEnvironmentVariable(key = "elasticsearchendpointurl", value = "http://localhost:9200")
    @SetEnvironmentVariable(key = "awsregion", value = "us-east-1")
    @SetEnvironmentVariable(key = "elasticsearchservicename", value = "es")
    @SetEnvironmentVariable(key = "maxttlindays", value = "400")
    @SetEnvironmentVariable(key = "maxbatchsize", value = "500")
    @SetEnvironmentVariable(key = "maxnumberofbatches", value = "5")
    @DisplayName("handleRequest - with null searchHits in first batch - should handle gracefully")
    void handleRequest_withNullSearchHitsInFirstBatch_shouldHandleGracefully() {
        try (MockedConstruction<RestHighLevelClient> mockedClient = mockConstruction(RestHighLevelClient.class,
                (mock, context) -> {
                    SearchResponse initialResponse = mock(SearchResponse.class);
                    SearchHits initialHits = mock(SearchHits.class);
                    when(initialHits.getHits()).thenReturn(null);
                    when(initialResponse.getHits()).thenReturn(initialHits);
                    when(initialResponse.getScrollId()).thenReturn("scroll-null");
                    when(mock.search(any(SearchRequest.class), eq(RequestOptions.DEFAULT))).thenReturn(initialResponse);
                    
                    ClearScrollResponse clearScrollResponse = mock(ClearScrollResponse.class);
                    when(clearScrollResponse.isSucceeded()).thenReturn(true);
                    when(mock.clearScroll(any(ClearScrollRequest.class), eq(RequestOptions.DEFAULT))).thenReturn(clearScrollResponse);
                })) {
            
            assertDoesNotThrow(() -> processor.handleRequest(mockContext));
            
            verify(mockLogger, atLeastOnce()).log(org.mockito.ArgumentMatchers.contains("Closing scroll"));
        }
    }

    @Test
    @SetEnvironmentVariable(key = "elasticsearchendpointurl", value = "http://localhost:9200")
    @SetEnvironmentVariable(key = "awsregion", value = "us-east-1")
    @SetEnvironmentVariable(key = "elasticsearchservicename", value = "es")
    @SetEnvironmentVariable(key = "maxttlindays", value = "400")
    @SetEnvironmentVariable(key = "maxbatchsize", value = "500")
    @SetEnvironmentVariable(key = "maxnumberofbatches", value = "1")
    @DisplayName("handleRequest - with counter exceeding max batches - should stop processing")
    void handleRequest_withCounterExceedingMaxBatches_shouldStopProcessing() {
        try (MockedConstruction<RestHighLevelClient> mockedClient = mockConstruction(RestHighLevelClient.class,
                (mock, context) -> {
                    SearchResponse initialResponse = mock(SearchResponse.class);
                    SearchHits initialHits = mock(SearchHits.class);
                    
                    OffsetDateTime oldDate = OffsetDateTime.now().minusDays(500);
                    SearchHit hit1 = mock(SearchHit.class);
                    String hitJson = String.format("{\"_id\":\"limit-id\",\"_source\":{\"createdDateUtc\":\"%s\"}}", oldDate.toString());
                    when(hit1.toString()).thenReturn(hitJson);
                    
                    SearchHit[] searchHits = new SearchHit[] { hit1 };
                    when(initialHits.getHits()).thenReturn(searchHits);
                    when(initialResponse.getHits()).thenReturn(initialHits);
                    when(initialResponse.getScrollId()).thenReturn("scroll-limit");
                    when(mock.search(any(SearchRequest.class), eq(RequestOptions.DEFAULT))).thenReturn(initialResponse);
                    
                    BulkResponse bulkResponse = mock(BulkResponse.class);
                    BulkItemResponse bulkItemResponse = mock(BulkItemResponse.class);
                    DeleteResponse deleteResponse = mock(DeleteResponse.class);
                    when(deleteResponse.getResult()).thenReturn(DocWriteResponse.Result.DELETED);
                    when(bulkItemResponse.getResponse()).thenReturn(deleteResponse);
                    when(bulkResponse.getItems()).thenReturn(new BulkItemResponse[] { bulkItemResponse });
                    when(mock.bulk(any(BulkRequest.class), eq(RequestOptions.DEFAULT))).thenReturn(bulkResponse);
                    
                    // Scroll would return more hits, but should exit due to max batches
                    SearchResponse scrollResponse = mock(SearchResponse.class);
                    SearchHits scrollHits = mock(SearchHits.class);
                    when(scrollHits.getHits()).thenReturn(searchHits);
                    when(scrollResponse.getHits()).thenReturn(scrollHits);
                    when(scrollResponse.getScrollId()).thenReturn("scroll-limit-2");
                    when(mock.scroll(any(SearchScrollRequest.class), eq(RequestOptions.DEFAULT))).thenReturn(scrollResponse);
                    
                    ClearScrollResponse clearScrollResponse = mock(ClearScrollResponse.class);
                    when(clearScrollResponse.isSucceeded()).thenReturn(true);
                    when(mock.clearScroll(any(ClearScrollRequest.class), eq(RequestOptions.DEFAULT))).thenReturn(clearScrollResponse);
                })) {
            
            assertDoesNotThrow(() -> processor.handleRequest(mockContext));
            
            // Should only process 1 batch (maxnumberofbatches=1) then exit
            verify(mockLogger, times(1)).log(org.mockito.ArgumentMatchers.contains("DeletedCount"));
        }
    }
}
