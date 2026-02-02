package com.inttra.mercury.oceanschedules.portpair.generator.service;

import com.amazonaws.http.SdkHttpMetadata;
import com.amazonaws.services.dynamodbv2.AmazonDynamoDB;
import com.amazonaws.services.dynamodbv2.model.AttributeValue;
import com.amazonaws.services.dynamodbv2.model.PutItemRequest;
import com.amazonaws.services.dynamodbv2.model.PutItemResult;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.inttra.mercury.oceanschedules.portpair.generator.config.DynamoConfig;
import com.inttra.mercury.oceanschedules.portpair.generator.config.PortPairGeneratorConfig;
import com.inttra.mercury.oceanschedules.process.common.model.ExternalAPIResponse;
import com.inttra.mercury.oceanschedules.process.common.model.InttraSchedule;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Unit tests for {@link DynamoService}.
 * Tests DynamoDB operations for schedule storage.
 */
class DynamoServiceTest {

    @Mock
    private AmazonDynamoDB mockDynamoClient;

    @Mock
    private PortPairGeneratorConfig mockConfig;

    @Mock
    private DynamoConfig mockDynamoConfig;

    @Mock
    private PutItemResult mockPutItemResult;

    @Mock
    private SdkHttpMetadata mockSdkHttpMetadata;

    private DynamoService dynamoService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        
        when(mockConfig.getDynamoConfig()).thenReturn(mockDynamoConfig);
        when(mockDynamoConfig.getDynamoTable()).thenReturn("test-table");
        when(mockPutItemResult.getSdkHttpMetadata()).thenReturn(mockSdkHttpMetadata);
        when(mockSdkHttpMetadata.getHttpStatusCode()).thenReturn(200);
        
        dynamoService = new DynamoService(mockDynamoClient, mockConfig);
    }

    @Test
    void testConstructor() {
        assertNotNull(dynamoService, "DynamoService should be instantiated");
    }

    @Test
    void testSendToDynamoDatastore_Success() throws JsonProcessingException {
        // Given: valid schedules and response
        Set<InttraSchedule> schedules = createTestSchedules(1);
        ExternalAPIResponse response = createTestResponse("MAEU", "USNYC", "GBLON", "2024-01");
        
        when(mockDynamoClient.putItem(any(PutItemRequest.class))).thenReturn(mockPutItemResult);

        // When: sending to dynamo
        dynamoService.sendToDynamoDatastore(schedules, response);

        // Then: putItem should be called once
        verify(mockDynamoClient, times(1)).putItem(any(PutItemRequest.class));
    }

    @Test
    void testSendToDynamoDatastore_VerifyPortPairIndicator() throws JsonProcessingException {
        // Given: valid schedules and response
        Set<InttraSchedule> schedules = createTestSchedules(1);
        ExternalAPIResponse response = createTestResponse("MSCU", "CNSHA", "USLAX", "2024-02");
        
        when(mockDynamoClient.putItem(any(PutItemRequest.class))).thenReturn(mockPutItemResult);
        
        ArgumentCaptor<PutItemRequest> requestCaptor = ArgumentCaptor.forClass(PutItemRequest.class);

        // When: sending to dynamo
        dynamoService.sendToDynamoDatastore(schedules, response);

        // Then: verify portPairIndicator format
        verify(mockDynamoClient).putItem(requestCaptor.capture());
        PutItemRequest capturedRequest = requestCaptor.getValue();
        
        assertEquals("test-table", capturedRequest.getTableName());
        Map<String, AttributeValue> items = capturedRequest.getItem();
        assertEquals("MSCU", items.get("scac").getS());
        assertEquals("CNSHA-USLAX-2024-02", items.get("portPairIndicator").getS());
        assertEquals("API", items.get("scheduleSource").getS());
        assertNotNull(items.get("scheduleJson"));
        assertNotNull(items.get("lastUpdated"));
        assertNotNull(items.get("expiresOn"));
    }

    @Test
    void testSendToDynamoDatastore_RetryOnFailure() throws JsonProcessingException, InterruptedException {
        // Given: schedules and response, first call fails, second succeeds
        Set<InttraSchedule> schedules = createTestSchedules(1);
        ExternalAPIResponse response = createTestResponse("MAEU", "USNYC", "GBLON", "2024-01");
        
        when(mockDynamoClient.putItem(any(PutItemRequest.class)))
                .thenThrow(new RuntimeException("Temporary failure"))
                .thenReturn(mockPutItemResult);

        // When: sending to dynamo
        dynamoService.sendToDynamoDatastore(schedules, response);

        // Then: putItem should be called twice (1 failure + 1 success)
        verify(mockDynamoClient, times(2)).putItem(any(PutItemRequest.class));
    }

    @Test
    void testSendToDynamoDatastore_MaxRetriesExceeded() throws JsonProcessingException {
        // Given: schedules and response, all calls fail
        Set<InttraSchedule> schedules = createTestSchedules(1);
        ExternalAPIResponse response = createTestResponse("MAEU", "USNYC", "GBLON", "2024-01");
        
        when(mockDynamoClient.putItem(any(PutItemRequest.class)))
                .thenThrow(new RuntimeException("Persistent failure"));

        // When & Then: should throw exception after max retries
        assertThrows(RuntimeException.class, () -> {
            dynamoService.sendToDynamoDatastore(schedules, response);
        });

        // Then: putItem should be called 3 times (max retries)
        verify(mockDynamoClient, times(3)).putItem(any(PutItemRequest.class));
    }

    @Test
    void testSendToDynamoDatastore_ItemSizeExceeded() throws JsonProcessingException {
        // Given: schedules that exceed size limit
        Set<InttraSchedule> schedules = createTestSchedules(100);
        ExternalAPIResponse response = createTestResponse("MAEU", "USNYC", "GBLON", "2024-01");
        
        when(mockDynamoClient.putItem(any(PutItemRequest.class)))
                .thenThrow(new RuntimeException("Item size has exceeded the maximum allowed size"))
                .thenReturn(mockPutItemResult);

        // When: sending to dynamo
        dynamoService.sendToDynamoDatastore(schedules, response);

        // Then: putItem should be called at least twice (size reduction + success)
        verify(mockDynamoClient, atLeast(2)).putItem(any(PutItemRequest.class));
    }

    @Test
    void testSendToDynamoDatastore_EmptyScheduleSet() throws JsonProcessingException {
        // Given: empty schedule set
        Set<InttraSchedule> schedules = new HashSet<>();
        ExternalAPIResponse response = createTestResponse("MAEU", "USNYC", "GBLON", "2024-01");
        
        when(mockDynamoClient.putItem(any(PutItemRequest.class))).thenReturn(mockPutItemResult);

        // When: sending to dynamo
        dynamoService.sendToDynamoDatastore(schedules, response);

        // Then: should still call putItem with empty schedule json
        verify(mockDynamoClient, times(1)).putItem(any(PutItemRequest.class));
    }

    @Test
    void testSendToDynamoDatastore_MultipleSchedules() throws JsonProcessingException {
        // Given: multiple schedules
        Set<InttraSchedule> schedules = createTestSchedules(5);
        ExternalAPIResponse response = createTestResponse("MAEU", "USNYC", "GBLON", "2024-01");
        
        when(mockDynamoClient.putItem(any(PutItemRequest.class))).thenReturn(mockPutItemResult);

        // When: sending to dynamo
        dynamoService.sendToDynamoDatastore(schedules, response);

        // Then: should call putItem once with all schedules
        ArgumentCaptor<PutItemRequest> requestCaptor = ArgumentCaptor.forClass(PutItemRequest.class);
        verify(mockDynamoClient).putItem(requestCaptor.capture());
        
        PutItemRequest request = requestCaptor.getValue();
        assertNotNull(request.getItem().get("scheduleJson"));
    }

    @Test
    void testSendToDynamoDatastore_VerifyExpiryTimestamp() throws JsonProcessingException {
        // Given: valid schedules and response
        Set<InttraSchedule> schedules = createTestSchedules(1);
        ExternalAPIResponse response = createTestResponse("MAEU", "USNYC", "GBLON", "2024-01");
        
        when(mockDynamoClient.putItem(any(PutItemRequest.class))).thenReturn(mockPutItemResult);
        
        ArgumentCaptor<PutItemRequest> requestCaptor = ArgumentCaptor.forClass(PutItemRequest.class);

        // When: sending to dynamo
        dynamoService.sendToDynamoDatastore(schedules, response);

        // Then: verify expiry is set to 400 days from now
        verify(mockDynamoClient).putItem(requestCaptor.capture());
        PutItemRequest request = requestCaptor.getValue();
        
        String expiresOnStr = request.getItem().get("expiresOn").getN();
        String lastUpdatedStr = request.getItem().get("lastUpdated").getN();
        
        long expiresOn = Long.parseLong(expiresOnStr);
        long lastUpdated = Long.parseLong(lastUpdatedStr);
        
        // Should be approximately 400 days (allowing some variance for test execution time)
        long daysDiff = (expiresOn - lastUpdated) / (24 * 60 * 60);
        assertTrue(daysDiff >= 399 && daysDiff <= 401, 
                "Expiry should be approximately 400 days from lastUpdated");
    }

    @Test
    void testSendToDynamoDatastore_DifferentScacs() throws JsonProcessingException {
        // Given: different SCAC codes
        String[] scacs = {"MAEU", "MSCU", "CMDU", "ZIMU"};
        
        when(mockDynamoClient.putItem(any(PutItemRequest.class))).thenReturn(mockPutItemResult);
        
        for (String scac : scacs) {
            Set<InttraSchedule> schedules = createTestSchedules(1);
            ExternalAPIResponse response = createTestResponse(scac, "USNYC", "GBLON", "2024-01");
            
            // When: sending to dynamo
            dynamoService.sendToDynamoDatastore(schedules, response);
        }

        // Then: should call putItem for each SCAC
        verify(mockDynamoClient, times(scacs.length)).putItem(any(PutItemRequest.class));
    }

    @Test
    void testSendToDynamoDatastore_InterruptedDuringRetry() throws JsonProcessingException {
        // Given: schedules and response, exception during retry sleep
        Set<InttraSchedule> schedules = createTestSchedules(1);
        ExternalAPIResponse response = createTestResponse("MAEU", "USNYC", "GBLON", "2024-01");
        
        when(mockDynamoClient.putItem(any(PutItemRequest.class)))
                .thenThrow(new RuntimeException("Failure"));

        // When: interrupt the thread before calling
        Thread.currentThread().interrupt();

        // Then: should throw RuntimeException with interrupted cause
        assertThrows(RuntimeException.class, () -> {
            dynamoService.sendToDynamoDatastore(schedules, response);
        });
        
        // Clear interrupt flag
        assertTrue(Thread.interrupted());
    }

    // Helper methods

    private Set<InttraSchedule> createTestSchedules(int count) {
        Set<InttraSchedule> schedules = new HashSet<>();
        for (int i = 0; i < count; i++) {
            InttraSchedule schedule = new InttraSchedule();
            schedule.setScac("MAEU");
            schedule.setVesselName("Test Vessel " + i);
            schedule.setVoyageNumber("V00" + i);
            schedule.setOriginUnloc("USNYC");
            schedule.setDestinationUnloc("GBLON");
            schedules.add(schedule);
        }
        return schedules;
    }

    private ExternalAPIResponse createTestResponse(String scac, String origin, String dest, String dateIndicator) {
        ExternalAPIResponse response = new ExternalAPIResponse();
        response.setScac(scac);
        response.setOriginUnLoc(origin);
        response.setDestinationUnLoc(dest);
        response.setDateIndicator(dateIndicator);
        response.setPortPairId(12345);
        return response;
    }
}
