package com.inttra.mercury.elasticsearchpurge;

import com.amazonaws.services.lambda.runtime.Context;
import com.amazonaws.services.lambda.runtime.LambdaLogger;
import org.elasticsearch.action.bulk.BulkRequest;
import org.elasticsearch.action.search.SearchRequest;
import org.elasticsearch.common.unit.TimeValue;
import org.elasticsearch.search.Scroll;
import org.elasticsearch.search.SearchHit;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junitpioneer.jupiter.ClearEnvironmentVariable;
import org.junitpioneer.jupiter.SetEnvironmentVariable;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.lang.reflect.Method;
import java.time.OffsetDateTime;
import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@DisplayName("Processor - Unit Tests")
class ProcessorUnitTest {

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
    @SetEnvironmentVariable(key = "TEST_KEY", value = "123")
    @DisplayName("getenv - with valid key and no default - should return converted value")
    void getenv_withValidKeyAndNoDefault_shouldReturnConvertedValue() {
        Integer result = processor.getenv("TEST_KEY", Integer::parseInt);
        assertEquals(123, result);
    }

    @Test
    @ClearEnvironmentVariable(key = "MISSING_KEY")
    @DisplayName("getenv - with missing key and no default - should throw IllegalArgumentException")
    void getenv_withMissingKeyAndNoDefault_shouldThrowIllegalArgumentException() {
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            processor.getenv("MISSING_KEY", Integer::parseInt);
        });

        assertTrue(exception.getMessage().contains("Environment setting for 'MISSING_KEY' is missing"));
    }

    @Test
    @SetEnvironmentVariable(key = "EMPTY_KEY", value = "")
    @DisplayName("getenv - with empty key and no default - should throw IllegalArgumentException")
    void getenv_withEmptyKeyAndNoDefault_shouldThrowIllegalArgumentException() {
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            processor.getenv("EMPTY_KEY", Integer::parseInt);
        });

        assertTrue(exception.getMessage().contains("Environment setting for 'EMPTY_KEY' is missing"));
    }

    @Test
    @SetEnvironmentVariable(key = "TEST_KEY", value = "456")
    @DisplayName("getenv - with valid key and default - should return converted value")
    void getenv_withValidKeyAndDefault_shouldReturnConvertedValue() {
        Integer result = processor.getenv("TEST_KEY", Integer::parseInt, 999);
        assertEquals(456, result);
    }

    @Test
    @ClearEnvironmentVariable(key = "MISSING_KEY")
    @DisplayName("getenv - with missing key and default - should return default value")
    void getenv_withMissingKeyAndDefault_shouldReturnDefaultValue() {
        Integer result = processor.getenv("MISSING_KEY", Integer::parseInt, 999);
        assertEquals(999, result);
    }

    @Test
    @SetEnvironmentVariable(key = "EMPTY_KEY", value = "")
    @DisplayName("getenv - with empty key and default - should return default value")
    void getenv_withEmptyKeyAndDefault_shouldReturnDefaultValue() {
        Integer result = processor.getenv("EMPTY_KEY", Integer::parseInt, 999);
        assertEquals(999, result);
    }

    @Test
    @SetEnvironmentVariable(key = "STRING_KEY", value = "test-value")
    @DisplayName("getenv - with string value and default - should return string")
    void getenv_withStringValueAndDefault_shouldReturnString() {
        String result = processor.getenv("STRING_KEY", x -> x, "default");
        assertEquals("test-value", result);
    }

    @Test
    @SetEnvironmentVariable(key = "BAD_INT", value = "not-a-number")
    @DisplayName("getenv - with conversion function throwing exception - should propagate exception")
    void getenv_withConversionFunctionThrowingException_shouldPropagateException() {
        assertThrows(NumberFormatException.class, () -> {
            processor.getenv("BAD_INT", Integer::parseInt);
        });
    }

    @Test
    @DisplayName("getBulkDeleteRequest - with empty set - should return empty BulkRequest")
    void getBulkDeleteRequest_withEmptySet_shouldReturnEmptyBulkRequest() throws Exception {
        Method method = Processor.class.getDeclaredMethod("getBulkDeleteRequest", Set.class);
        method.setAccessible(true);

        BulkRequest result = (BulkRequest) method.invoke(processor, new HashSet<String>());

        assertNotNull(result);
        assertEquals(0, result.numberOfActions());
    }

    @Test
    @DisplayName("getBulkDeleteRequest - with single id - should return BulkRequest with one delete")
    void getBulkDeleteRequest_withSingleId_shouldReturnBulkRequestWithOneDelete() throws Exception {
        Method method = Processor.class.getDeclaredMethod("getBulkDeleteRequest", Set.class);
        method.setAccessible(true);

        Set<String> idSet = new HashSet<>();
        idSet.add("test-id-123");

        BulkRequest result = (BulkRequest) method.invoke(processor, idSet);

        assertNotNull(result);
        assertEquals(1, result.numberOfActions());
    }

    @Test
    @DisplayName("getBulkDeleteRequest - with multiple ids - should return BulkRequest with multiple deletes")
    void getBulkDeleteRequest_withMultipleIds_shouldReturnBulkRequestWithMultipleDeletes() throws Exception {
        Method method = Processor.class.getDeclaredMethod("getBulkDeleteRequest", Set.class);
        method.setAccessible(true);

        Set<String> idSet = new HashSet<>();
        idSet.add("id-1");
        idSet.add("id-2");
        idSet.add("id-3");

        BulkRequest result = (BulkRequest) method.invoke(processor, idSet);

        assertNotNull(result);
        assertEquals(3, result.numberOfActions());
    }

    @Test
    @DisplayName("getSearchRequest - should return properly configured SearchRequest")
    void getSearchRequest_shouldReturnProperlyConfiguredSearchRequest() throws Exception {
        Method method = Processor.class.getDeclaredMethod("getSearchRequest", int.class, OffsetDateTime.class, Scroll.class);
        method.setAccessible(true);

        int batchSize = 100;
        OffsetDateTime dateTime = OffsetDateTime.now().minusDays(30);
        Scroll scroll = new Scroll(TimeValue.timeValueMinutes(1L));

        SearchRequest result = (SearchRequest) method.invoke(processor, batchSize, dateTime, scroll);

        assertNotNull(result);
        assertNotNull(result.source());
        assertEquals(batchSize, result.source().size());
        assertNotNull(result.indices());
        assertEquals(1, result.indices().length);
        assertEquals("booking", result.indices()[0]);
    }

    @Test
    @DisplayName("getSearchRequest - with large batch size - should use specified batch size")
    void getSearchRequest_withLargeBatchSize_shouldUseSpecifiedBatchSize() throws Exception {
        Method method = Processor.class.getDeclaredMethod("getSearchRequest", int.class, OffsetDateTime.class, Scroll.class);
        method.setAccessible(true);

        int batchSize = 10000;
        OffsetDateTime dateTime = OffsetDateTime.now().minusDays(100);
        Scroll scroll = new Scroll(TimeValue.timeValueMinutes(5L));

        SearchRequest result = (SearchRequest) method.invoke(processor, batchSize, dateTime, scroll);

        assertNotNull(result);
        assertEquals(batchSize, result.source().size());
    }

    @Test
    @DisplayName("getIdSetFromSearchHits - with null searchHits - should return empty set")
    void getIdSetFromSearchHits_withNullSearchHits_shouldReturnEmptySet() throws Exception {
        Method method = Processor.class.getDeclaredMethod("getIdSetFromSearchHits", SearchHit[].class, OffsetDateTime.class, LambdaLogger.class);
        method.setAccessible(true);

        OffsetDateTime dateTime = OffsetDateTime.now().minusDays(30);

        @SuppressWarnings("unchecked")
        Set<String> result = (Set<String>) method.invoke(processor, (SearchHit[]) null, dateTime, mockLogger);

        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    @DisplayName("getIdSetFromSearchHits - with empty searchHits - should return empty set")
    void getIdSetFromSearchHits_withEmptySearchHits_shouldReturnEmptySet() throws Exception {
        Method method = Processor.class.getDeclaredMethod("getIdSetFromSearchHits", SearchHit[].class, OffsetDateTime.class, LambdaLogger.class);
        method.setAccessible(true);

        SearchHit[] searchHits = new SearchHit[0];
        OffsetDateTime dateTime = OffsetDateTime.now().minusDays(30);

        @SuppressWarnings("unchecked")
        Set<String> result = (Set<String>) method.invoke(processor, searchHits, dateTime, mockLogger);

        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    @DisplayName("getIdSetFromSearchHits - with valid hit before cutoff - should include id")
    void getIdSetFromSearchHits_withValidHitBeforeCutoff_shouldIncludeId() throws Exception {
        Method method = Processor.class.getDeclaredMethod("getIdSetFromSearchHits", SearchHit[].class, OffsetDateTime.class, LambdaLogger.class);
        method.setAccessible(true);

        OffsetDateTime cutoffDate = OffsetDateTime.now().minusDays(30);
        OffsetDateTime oldDate = cutoffDate.minusDays(10);

        SearchHit mockHit = mock(SearchHit.class);
        String hitJson = String.format("{\"_id\":\"test-id-123\",\"_source\":{\"createdDateUtc\":\"%s\"}}", oldDate.toString());
        when(mockHit.toString()).thenReturn(hitJson);

        SearchHit[] searchHits = new SearchHit[] { mockHit };

        @SuppressWarnings("unchecked")
        Set<String> result = (Set<String>) method.invoke(processor, searchHits, cutoffDate, mockLogger);

        assertNotNull(result);
        assertEquals(1, result.size());
        assertTrue(result.contains("test-id-123"));
    }

    @Test
    @DisplayName("getIdSetFromSearchHits - with valid hit after cutoff - should not include id")
    void getIdSetFromSearchHits_withValidHitAfterCutoff_shouldNotIncludeId() throws Exception {
        Method method = Processor.class.getDeclaredMethod("getIdSetFromSearchHits", SearchHit[].class, OffsetDateTime.class, LambdaLogger.class);
        method.setAccessible(true);

        OffsetDateTime cutoffDate = OffsetDateTime.now().minusDays(30);
        OffsetDateTime recentDate = cutoffDate.plusDays(10);

        SearchHit mockHit = mock(SearchHit.class);
        String hitJson = String.format("{\"_id\":\"test-id-456\",\"_source\":{\"createdDateUtc\":\"%s\"}}", recentDate.toString());
        when(mockHit.toString()).thenReturn(hitJson);

        SearchHit[] searchHits = new SearchHit[] { mockHit };

        @SuppressWarnings("unchecked")
        Set<String> result = (Set<String>) method.invoke(processor, searchHits, cutoffDate, mockLogger);

        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    @DisplayName("getIdSetFromSearchHits - with invalid date format - should log error and skip")
    void getIdSetFromSearchHits_withInvalidDateFormat_shouldLogErrorAndSkip() throws Exception {
        Method method = Processor.class.getDeclaredMethod("getIdSetFromSearchHits", SearchHit[].class, OffsetDateTime.class, LambdaLogger.class);
        method.setAccessible(true);

        OffsetDateTime cutoffDate = OffsetDateTime.now().minusDays(30);

        SearchHit mockHit = mock(SearchHit.class);
        String hitJson = "{\"_id\":\"test-id-789\",\"_source\":{\"createdDateUtc\":\"invalid-date-format\"}}";
        when(mockHit.toString()).thenReturn(hitJson);

        SearchHit[] searchHits = new SearchHit[] { mockHit };

        @SuppressWarnings("unchecked")
        Set<String> result = (Set<String>) method.invoke(processor, searchHits, cutoffDate, mockLogger);

        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(mockLogger, atLeastOnce()).log(org.mockito.ArgumentMatchers.contains("Error while parsing created date"));
    }

    @Test
    @DisplayName("getIdSetFromSearchHits - with multiple hits mixed dates - should filter correctly")
    void getIdSetFromSearchHits_withMultipleHitsMixedDates_shouldFilterCorrectly() throws Exception {
        Method method = Processor.class.getDeclaredMethod("getIdSetFromSearchHits", SearchHit[].class, OffsetDateTime.class, LambdaLogger.class);
        method.setAccessible(true);

        OffsetDateTime cutoffDate = OffsetDateTime.now().minusDays(30);
        OffsetDateTime oldDate1 = cutoffDate.minusDays(10);
        OffsetDateTime oldDate2 = cutoffDate.minusDays(5);
        OffsetDateTime recentDate = cutoffDate.plusDays(5);

        SearchHit mockHit1 = mock(SearchHit.class);
        String hitJson1 = String.format("{\"_id\":\"old-id-1\",\"_source\":{\"createdDateUtc\":\"%s\"}}", oldDate1.toString());
        when(mockHit1.toString()).thenReturn(hitJson1);

        SearchHit mockHit2 = mock(SearchHit.class);
        String hitJson2 = String.format("{\"_id\":\"recent-id\",\"_source\":{\"createdDateUtc\":\"%s\"}}", recentDate.toString());
        when(mockHit2.toString()).thenReturn(hitJson2);

        SearchHit mockHit3 = mock(SearchHit.class);
        String hitJson3 = String.format("{\"_id\":\"old-id-2\",\"_source\":{\"createdDateUtc\":\"%s\"}}", oldDate2.toString());
        when(mockHit3.toString()).thenReturn(hitJson3);

        SearchHit[] searchHits = new SearchHit[] { mockHit1, mockHit2, mockHit3 };

        @SuppressWarnings("unchecked")
        Set<String> result = (Set<String>) method.invoke(processor, searchHits, cutoffDate, mockLogger);

        assertNotNull(result);
        assertEquals(2, result.size());
        assertTrue(result.contains("old-id-1"));
        assertTrue(result.contains("old-id-2"));
    }

    @Test
    @SetEnvironmentVariable(key = "elasticsearchendpointurl", value = "http://invalid-host:9999")
    @SetEnvironmentVariable(key = "awsregion", value = "us-east-1")
    @SetEnvironmentVariable(key = "elasticsearchservicename", value = "es")
    @SetEnvironmentVariable(key = "maxttlindays", value = "400")
    @SetEnvironmentVariable(key = "maxbatchsize", value = "500")
    @SetEnvironmentVariable(key = "maxnumberofbatches", value = "5")
    @DisplayName("handleRequest - with connection error - should handle gracefully")
    void handleRequest_withConnectionError_shouldHandleGracefully() {
        // This test verifies environment variable processing works
        // The actual ES connection will fail but demonstrates the method can be invoked
        processor.handleRequest(mockContext);

        // Should log at least the cutoff date message before connection fails
        verify(mockLogger, atLeastOnce()).log(org.mockito.ArgumentMatchers.anyString());
    }
}



