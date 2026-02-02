package com.inttra.mercury.oceanschedules.portpair.generator.elastic;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.inttra.mercury.oceanschedules.process.common.model.InttraSchedule;
import io.searchbox.client.JestClient;
import io.searchbox.client.JestResult;
import io.searchbox.core.Cat;
import io.searchbox.core.CatResult;
import io.searchbox.core.Delete;
import io.searchbox.core.DocumentResult;
import io.searchbox.core.Ping;
import io.searchbox.core.Update;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Collections;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Unit tests for {@link PreFetchElasticIndexer}.
 * Tests the Elasticsearch indexing operations for prefetch cache.
 */
class PreFetchElasticIndexerTest {

    private JestClient mockJestClient;
    private PreFetchElasticIndexer preFetchElasticIndexer;
    private String expectedIndexDateSuffix;

    @BeforeEach
    void setUp() {
        mockJestClient = mock(JestClient.class);
        preFetchElasticIndexer = new PreFetchElasticIndexer(mockJestClient);
        
        // Calculate expected date suffix
        LocalDateTime utcDateTime = LocalDateTime.now(ZoneId.of("UTC"));
        expectedIndexDateSuffix = utcDateTime.format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
    }

    @Test
    void testConstructor() {
        assertNotNull(preFetchElasticIndexer, "PreFetchElasticIndexer should be instantiated");
    }

    @Test
    void testUpdatePreFetchCache_WithValidSchedule() throws Exception {
        InttraSchedule schedule = createValidSchedule("MAEU", "VesselA", "V001", "USNYC", "GBSOU");
        
        DocumentResult mockResult = mock(DocumentResult.class);
        when(mockResult.isSucceeded()).thenReturn(true);
        when(mockJestClient.execute(any(Update.class))).thenReturn(mockResult);

        preFetchElasticIndexer.updatePreFetchCache(Set.of(schedule));

        // Give time for parallel processing
        Thread.sleep(100);
        
        verify(mockJestClient, atLeastOnce()).execute(any(Update.class));
    }

    @Test
    void testUpdatePreFetchCache_WithMultipleSchedules() throws Exception {
        InttraSchedule schedule1 = createValidSchedule("MAEU", "VesselA", "V001", "USNYC", "GBSOU");
        InttraSchedule schedule2 = createValidSchedule("MSCU", "VesselB", "V002", "CNSHA", "USLAX");
        
        DocumentResult mockResult = mock(DocumentResult.class);
        when(mockResult.isSucceeded()).thenReturn(true);
        when(mockJestClient.execute(any(Update.class))).thenReturn(mockResult);

        preFetchElasticIndexer.updatePreFetchCache(Set.of(schedule1, schedule2));

        // Give time for parallel processing
        Thread.sleep(100);
        
        verify(mockJestClient, atLeast(2)).execute(any(Update.class));
    }

    @Test
    void testUpdatePreFetchCache_WithNullScac() throws Exception {
        InttraSchedule schedule = createValidSchedule(null, "VesselA", "V001", "USNYC", "GBSOU");
        
        preFetchElasticIndexer.updatePreFetchCache(Set.of(schedule));

        // Give time for parallel processing
        Thread.sleep(100);
        
        // Should not call execute for invalid schedule
        verify(mockJestClient, never()).execute(any(Update.class));
    }

    @Test
    void testUpdatePreFetchCache_WithBlankVesselName() throws Exception {
        InttraSchedule schedule = createValidSchedule("MAEU", "", "V001", "USNYC", "GBSOU");
        
        preFetchElasticIndexer.updatePreFetchCache(Set.of(schedule));

        // Give time for parallel processing
        Thread.sleep(100);
        
        verify(mockJestClient, never()).execute(any(Update.class));
    }

    @Test
    void testUpdatePreFetchCache_WithBlankVoyageNumber() throws Exception {
        InttraSchedule schedule = createValidSchedule("MAEU", "VesselA", "  ", "USNYC", "GBSOU");
        
        preFetchElasticIndexer.updatePreFetchCache(Set.of(schedule));

        // Give time for parallel processing
        Thread.sleep(100);
        
        verify(mockJestClient, never()).execute(any(Update.class));
    }

    @Test
    void testUpdatePreFetchCache_WithNullOriginUnloc() throws Exception {
        InttraSchedule schedule = createValidSchedule("MAEU", "VesselA", "V001", null, "GBSOU");
        
        preFetchElasticIndexer.updatePreFetchCache(Set.of(schedule));

        // Give time for parallel processing
        Thread.sleep(100);
        
        verify(mockJestClient, never()).execute(any(Update.class));
    }

    @Test
    void testUpdatePreFetchCache_WithBlankDestinationUnloc() throws Exception {
        InttraSchedule schedule = createValidSchedule("MAEU", "VesselA", "V001", "USNYC", "");
        
        preFetchElasticIndexer.updatePreFetchCache(Set.of(schedule));

        // Give time for parallel processing
        Thread.sleep(100);
        
        verify(mockJestClient, never()).execute(any(Update.class));
    }

    @Test
    void testUpdatePreFetchCache_WithNullSchedule() throws Exception {
        Set<InttraSchedule> schedules = Collections.singleton(null);
        
        preFetchElasticIndexer.updatePreFetchCache(schedules);

        // Give time for parallel processing
        Thread.sleep(100);
        
        verify(mockJestClient, never()).execute(any(Update.class));
    }

    @Test
    void testUpdatePreFetchCache_HandlesException() throws Exception {
        InttraSchedule schedule = createValidSchedule("MAEU", "VesselA", "V001", "USNYC", "GBSOU");
        
        when(mockJestClient.execute(any(Update.class))).thenThrow(new RuntimeException("Test exception"));

        // Should not throw exception, just log it
        assertDoesNotThrow(() -> {
            preFetchElasticIndexer.updatePreFetchCache(Set.of(schedule));
            Thread.sleep(100);
        });
    }

    @Test
    void testGetPreFetchIndexes_Success() throws Exception {
        JestResult pingResult = mock(JestResult.class);
        when(pingResult.isSucceeded()).thenReturn(true);
        when(mockJestClient.execute(any(Ping.class))).thenReturn(pingResult);

        CatResult catResult = mock(CatResult.class);
        String jsonResponse = "[{\"health\":\"green\",\"status\":\"open\"," +
                "\"index\":\"os-pre-fetch-maersk-2026-01-22\",\"uuid\":\"uuid1\"," +
                "\"pri\":\"1\",\"rep\":\"1\",\"docs.count\":\"100\",\"docs.deleted\":\"0\"," +
                "\"store.size\":\"1mb\",\"pri.store.size\":\"500kb\"," +
                "\"creation.date.string\":\"2026-01-22T10:00:00.000Z\"}," +
                "{\"health\":\"green\",\"status\":\"open\"," +
                "\"index\":\"other-index\",\"uuid\":\"uuid2\"," +
                "\"pri\":\"1\",\"rep\":\"1\",\"docs.count\":\"50\",\"docs.deleted\":\"0\"," +
                "\"store.size\":\"500kb\",\"pri.store.size\":\"250kb\"," +
                "\"creation.date.string\":\"2026-01-22T10:00:00.000Z\"}]";
        when(catResult.getJsonString()).thenReturn(jsonResponse);
        when(mockJestClient.execute(any(Cat.class))).thenReturn(catResult);

        List<IndexDetail> result = preFetchElasticIndexer.getPreFetchIndexes();

        assertNotNull(result);
        assertEquals(1, result.size(), "Should return only os-pre-fetch indexes");
        assertEquals("os-pre-fetch-maersk-2026-01-22", result.get(0).getIndex());
        assertEquals("green", result.get(0).getHealth());
        
        verify(mockJestClient).execute(any(Ping.class));
        verify(mockJestClient).execute(any(Cat.class));
    }

    @Test
    void testGetPreFetchIndexes_PingFailed() throws Exception {
        JestResult pingResult = mock(JestResult.class);
        when(pingResult.isSucceeded()).thenReturn(false);
        when(pingResult.getErrorMessage()).thenReturn("Ping failed");
        when(mockJestClient.execute(any(Ping.class))).thenReturn(pingResult);

        List<IndexDetail> result = preFetchElasticIndexer.getPreFetchIndexes();

        assertNotNull(result);
        assertTrue(result.isEmpty(), "Should return empty list when ping fails");
        
        verify(mockJestClient).execute(any(Ping.class));
        verify(mockJestClient, never()).execute(any(Cat.class));
    }

    @Test
    void testGetPreFetchIndexes_EmptyResponse() throws Exception {
        JestResult pingResult = mock(JestResult.class);
        when(pingResult.isSucceeded()).thenReturn(true);
        when(mockJestClient.execute(any(Ping.class))).thenReturn(pingResult);

        CatResult catResult = mock(CatResult.class);
        when(catResult.getJsonString()).thenReturn("[]");
        when(mockJestClient.execute(any(Cat.class))).thenReturn(catResult);

        List<IndexDetail> result = preFetchElasticIndexer.getPreFetchIndexes();

        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    void testGetPreFetchIndexes_InvalidJson() throws Exception {
        JestResult pingResult = mock(JestResult.class);
        when(pingResult.isSucceeded()).thenReturn(true);
        when(mockJestClient.execute(any(Ping.class))).thenReturn(pingResult);

        CatResult catResult = mock(CatResult.class);
        when(catResult.getJsonString()).thenReturn("invalid json");
        when(mockJestClient.execute(any(Cat.class))).thenReturn(catResult);

        assertThrows(RuntimeException.class, () -> preFetchElasticIndexer.getPreFetchIndexes());
    }

    @Test
    void testDeletePreFetchIndex() throws Exception {
        IndexDetail indexDetail = new IndexDetail();
        indexDetail.setIndex("os-pre-fetch-test-2026-01-22");

        DocumentResult deleteResult = mock(DocumentResult.class);
        when(deleteResult.getJsonString()).thenReturn("{\"acknowledged\":true}");
        when(mockJestClient.execute(any(Delete.class))).thenReturn(deleteResult);

        preFetchElasticIndexer.deletePreFetchIndex(indexDetail);

        verify(mockJestClient).execute(any(Delete.class));
    }

    @Test
    void testSubmit_Success() throws Exception {
        Ping pingAction = new Ping.Builder().build();
        JestResult mockResult = mock(JestResult.class);
        when(mockResult.isSucceeded()).thenReturn(true);
        when(mockResult.getJsonString()).thenReturn("{\"result\":\"success\"}");
        when(mockJestClient.execute(any(Ping.class))).thenReturn(mockResult);

        JestResult result = preFetchElasticIndexer.submit(pingAction);

        assertNotNull(result);
        assertTrue(result.isSucceeded());
        verify(mockJestClient).execute(any(Ping.class));
    }

    @Test
    void testSubmit_VersionConflict409() throws Exception {
        Update updateAction = new Update.Builder("{}").index("test").type("test").id("1").build();
        DocumentResult mockResult = mock(DocumentResult.class);
        when(mockResult.isSucceeded()).thenReturn(false);
        when(mockResult.getResponseCode()).thenReturn(409);
        when(mockResult.getJsonString()).thenReturn("{\"error\":\"version conflict\"}");
        when(mockJestClient.execute(any(Update.class))).thenReturn(mockResult);

        JestResult result = preFetchElasticIndexer.submit(updateAction);

        assertNotNull(result);
        assertFalse(result.isSucceeded());
        assertEquals(409, result.getResponseCode());
    }

    @Test
    void testSubmit_AuthorizationError403() throws Exception {
        Ping pingAction = new Ping.Builder().build();
        JestResult mockResult = mock(JestResult.class);
        when(mockResult.isSucceeded()).thenReturn(false);
        when(mockResult.getResponseCode()).thenReturn(403);
        when(mockResult.getJsonString()).thenReturn("{\"error\":\"forbidden\"}");
        when(mockResult.getErrorMessage()).thenReturn("Authorization failed");
        when(mockJestClient.execute(any(Ping.class))).thenReturn(mockResult);

        assertThrows(RuntimeException.class, () -> preFetchElasticIndexer.submit(pingAction));
    }

    @Test
    void testSubmit_OtherError() throws Exception {
        Ping pingAction = new Ping.Builder().build();
        JestResult mockResult = mock(JestResult.class);
        when(mockResult.isSucceeded()).thenReturn(false);
        when(mockResult.getResponseCode()).thenReturn(500);
        when(mockResult.getJsonString()).thenReturn("{\"error\":\"internal server error\"}");
        when(mockJestClient.execute(any(Ping.class))).thenReturn(mockResult);

        JestResult result = preFetchElasticIndexer.submit(pingAction);

        assertNotNull(result);
        assertFalse(result.isSucceeded());
    }

    @Test
    void testSubmit_ExceptionThrown() throws Exception {
        Ping pingAction = new Ping.Builder().build();
        when(mockJestClient.execute(any(Ping.class))).thenThrow(new RuntimeException("Connection failed"));

        assertThrows(RuntimeException.class, () -> preFetchElasticIndexer.submit(pingAction));
    }

    @Test
    void testSubmit_RetryMechanism() throws Exception {
        Ping pingAction = new Ping.Builder().build();
        
        // First two attempts fail, third succeeds
        when(mockJestClient.execute(any(Ping.class)))
                .thenThrow(new RuntimeException("Attempt 1 failed"))
                .thenThrow(new RuntimeException("Attempt 2 failed"))
                .thenReturn(createSuccessResult());

        JestResult result = preFetchElasticIndexer.submit(pingAction);

        assertNotNull(result);
        assertTrue(result.isSucceeded());
        verify(mockJestClient, times(3)).execute(any(Ping.class));
    }

    @Test
    void testSubmit_RetryExhausted() throws Exception {
        Ping pingAction = new Ping.Builder().build();
        
        // All attempts fail
        when(mockJestClient.execute(any(Ping.class)))
                .thenThrow(new RuntimeException("Attempt 1 failed"))
                .thenThrow(new RuntimeException("Attempt 2 failed"))
                .thenThrow(new RuntimeException("Attempt 3 failed"));

        assertThrows(RuntimeException.class, () -> preFetchElasticIndexer.submit(pingAction));
        verify(mockJestClient, times(3)).execute(any(Ping.class));
    }

    @Test
    void testIndexNameGeneration_WithLowercaseScac() throws Exception {
        InttraSchedule schedule = createValidSchedule("MAEU", "VesselA", "V001", "USNYC", "GBSOU");
        
        DocumentResult mockResult = mock(DocumentResult.class);
        when(mockResult.isSucceeded()).thenReturn(true);
        
        // Capture the Update action to verify index name
        when(mockJestClient.execute(any(Update.class))).thenAnswer(invocation -> {
            Update update = invocation.getArgument(0);
            String expectedIndex = "os-pre-fetch-maeu-" + expectedIndexDateSuffix;
            assertTrue(update.getIndex().equals(expectedIndex), 
                    "Index should be lowercase: expected " + expectedIndex + " but got " + update.getIndex());
            return mockResult;
        });

        preFetchElasticIndexer.updatePreFetchCache(Set.of(schedule));
        Thread.sleep(100);
        
        verify(mockJestClient).execute(any(Update.class));
    }

    @Test
    void testElasticIdentifierGeneration_RemovesWhitespace() throws Exception {
        InttraSchedule schedule = createValidSchedule("MAEU", "Vessel With Spaces", "V 001", "US NYC", "GB SOU");
        
        DocumentResult mockResult = mock(DocumentResult.class);
        when(mockResult.isSucceeded()).thenReturn(true);
        
        // Capture the Update action to verify ID has no whitespace
        when(mockJestClient.execute(any(Update.class))).thenAnswer(invocation -> {
            Update update = invocation.getArgument(0);
            String id = update.getId();
            assertFalse(id.contains(" "), "ID should not contain whitespace: " + id);
            return mockResult;
        });

        preFetchElasticIndexer.updatePreFetchCache(Set.of(schedule));
        Thread.sleep(100);
        
        verify(mockJestClient).execute(any(Update.class));
    }

    // Helper methods

    private InttraSchedule createValidSchedule(String scac, String vesselName, String voyageNumber, 
                                                String originUnloc, String destinationUnloc) {
        InttraSchedule schedule = new InttraSchedule();
        schedule.setScac(scac);
        schedule.setVesselName(vesselName);
        schedule.setVoyageNumber(voyageNumber);
        schedule.setOriginUnloc(originUnloc);
        schedule.setDestinationUnloc(destinationUnloc);
        return schedule;
    }

    private JestResult createSuccessResult() {
        JestResult result = mock(JestResult.class);
        when(result.isSucceeded()).thenReturn(true);
        when(result.getJsonString()).thenReturn("{\"result\":\"success\"}");
        return result;
    }
}
