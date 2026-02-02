package com.inttra.mercury.oceanschedules.portpair.generator.service;

import com.amazonaws.services.sqs.model.Message;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.inttra.mercury.oceanschedules.portpair.generator.config.PortPairGeneratorConfig;
import com.inttra.mercury.oceanschedules.portpair.generator.elastic.PreFetchElasticIndexer;
import com.inttra.mercury.oceanschedules.portpair.generator.mapper.InttraSchedulesMapper;
import com.inttra.mercury.oceanschedules.process.common.model.ExternalAPIResponse;
import com.inttra.mercury.oceanschedules.process.common.model.InttraSchedule;
import com.inttra.mercury.oceanschedules.process.common.s3.S3WorkspaceService;
import jakarta.ws.rs.ProcessingException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Unit tests for {@link ScheduleGeneratorProcessor}.
 * Tests SQS message processing for schedule generation.
 */
class ScheduleGeneratorProcessorTest {

    @Mock
    private S3WorkspaceService mockS3Service;

    @Mock
    private PortPairGeneratorConfig mockConfig;

    @Mock
    private PreFetchElasticIndexer mockElasticIndexer;

    @Mock
    private DynamoService mockDynamoService;

    @Mock
    private InttraSchedulesMapper mockMapper;

    private ScheduleGeneratorProcessor processor;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        
        when(mockMapper.getScacCodes()).thenReturn(Collections.singletonList("MAEU"));
        
        Set<InttraSchedulesMapper> mappers = new HashSet<>();
        mappers.add(mockMapper);
        
        processor = new ScheduleGeneratorProcessor(mappers, mockS3Service, mockConfig, 
                mockElasticIndexer, mockDynamoService);
    }

    @Test
    void testConstructor() {
        assertNotNull(processor, "ScheduleGeneratorProcessor should be instantiated");
    }

    @Test
    void testProcess_ValidMessage() throws Exception {
        // Given: valid SQS message with schedule data
        Message message = createMessage("msg-123", createExternalAPIResponseJson("MAEU"));
        Set<InttraSchedule> schedules = createValidSchedules("MAEU", 1);
        
        when(mockMapper.createInttraSchedules(any(ExternalAPIResponse.class))).thenReturn(schedules);
        doNothing().when(mockDynamoService).sendToDynamoDatastore(any(), any());

        // When: processing message
        processor.process(message);

        // Then: should process successfully
        verify(mockMapper, times(1)).createInttraSchedules(any(ExternalAPIResponse.class));
        verify(mockDynamoService, times(1)).sendToDynamoDatastore(eq(schedules), any(ExternalAPIResponse.class));
    }

    @Test
    void testProcess_NoMapperForScac() throws Exception {
        // Given: message with unknown SCAC
        Message message = createMessage("msg-123", createExternalAPIResponseJson("UNKN"));
        
        // When: processing message
        processor.process(message);

        // Then: should log warning and not process
        verify(mockMapper, never()).createInttraSchedules(any(ExternalAPIResponse.class));
        verify(mockDynamoService, never()).sendToDynamoDatastore(any(), any());
    }

    @Test
    void testProcess_EmptySchedules() throws Exception {
        // Given: mapper returns empty schedules
        Message message = createMessage("msg-123", createExternalAPIResponseJson("MAEU"));
        
        when(mockMapper.createInttraSchedules(any(ExternalAPIResponse.class)))
                .thenReturn(new HashSet<>());

        // When: processing message
        processor.process(message);

        // Then: should not send to dynamo
        verify(mockMapper, times(1)).createInttraSchedules(any(ExternalAPIResponse.class));
        verify(mockDynamoService, never()).sendToDynamoDatastore(any(), any());
    }

    @Test
    void testProcess_NullSchedules() throws Exception {
        // Given: mapper returns null
        Message message = createMessage("msg-123", createExternalAPIResponseJson("MAEU"));
        
        when(mockMapper.createInttraSchedules(any(ExternalAPIResponse.class))).thenReturn(null);

        // When: processing message
        processor.process(message);

        // Then: should not send to dynamo
        verify(mockMapper, times(1)).createInttraSchedules(any(ExternalAPIResponse.class));
        verify(mockDynamoService, never()).sendToDynamoDatastore(any(), any());
    }

    @Test
    void testProcess_InvalidSchedulesRemoved() throws Exception {
        // Given: schedules with invalid data
        Message message = createMessage("msg-123", createExternalAPIResponseJson("MAEU"));
        Set<InttraSchedule> schedules = new HashSet<>();
        
        // Valid schedule
        InttraSchedule validSchedule = createValidSchedule("MAEU");
        schedules.add(validSchedule);
        
        // Invalid schedules (will be removed)
        InttraSchedule noOriginDate = createValidSchedule("MAEU");
        noOriginDate.setOriginDepartureDate(null);
        schedules.add(noOriginDate);
        
        InttraSchedule noDestDate = createValidSchedule("MAEU");
        noDestDate.setDestinationArrivalDate(null);
        schedules.add(noDestDate);
        
        InttraSchedule noOriginUnloc = createValidSchedule("MAEU");
        noOriginUnloc.setOriginUnloc(null);
        schedules.add(noOriginUnloc);
        
        InttraSchedule emptyDestUnloc = createValidSchedule("MAEU");
        emptyDestUnloc.setDestinationUnloc("");
        schedules.add(emptyDestUnloc);
        
        InttraSchedule noCarrierId = createValidSchedule("MAEU");
        noCarrierId.setCarrierId(0);
        schedules.add(noCarrierId);
        
        InttraSchedule noVoyage = createValidSchedule("MAEU");
        noVoyage.setVoyageNumber(null);
        schedules.add(noVoyage);
        
        InttraSchedule emptyVessel = createValidSchedule("MAEU");
        emptyVessel.setVesselName("  ");
        schedules.add(emptyVessel);
        
        when(mockMapper.createInttraSchedules(any(ExternalAPIResponse.class))).thenReturn(schedules);
        doNothing().when(mockDynamoService).sendToDynamoDatastore(any(), any());

        // When: processing message
        processor.process(message);

        // Then: only valid schedule should be sent to dynamo
        verify(mockDynamoService, times(1)).sendToDynamoDatastore(argThat(set -> 
                set.size() == 1 && set.contains(validSchedule)), any(ExternalAPIResponse.class));
    }

    @Test
    void testProcess_AllSchedulesInvalid() throws Exception {
        // Given: all schedules are invalid
        Message message = createMessage("msg-123", createExternalAPIResponseJson("MAEU"));
        Set<InttraSchedule> schedules = new HashSet<>();
        
        InttraSchedule invalidSchedule = createValidSchedule("MAEU");
        invalidSchedule.setOriginDepartureDate(null);
        schedules.add(invalidSchedule);
        
        when(mockMapper.createInttraSchedules(any(ExternalAPIResponse.class))).thenReturn(schedules);

        // When: processing message
        processor.process(message);

        // Then: should not send to dynamo
        verify(mockDynamoService, never()).sendToDynamoDatastore(any(), any());
    }

    @Test
    void testProcess_ExceptionInProcessing() throws Exception {
        // Given: exception during processing
        Message message = createMessage("msg-123", createExternalAPIResponseJson("MAEU"));
        
        when(mockMapper.createInttraSchedules(any(ExternalAPIResponse.class)))
                .thenThrow(new RuntimeException("Processing error"));

        // When & Then: should throw ProcessingException
        assertThrows(ProcessingException.class, () -> {
            processor.process(message);
        });
    }

    @Test
    void testProcess_ExceptionInDynamo() throws Exception {
        // Given: exception during dynamo write
        Message message = createMessage("msg-123", createExternalAPIResponseJson("MAEU"));
        Set<InttraSchedule> schedules = createValidSchedules("MAEU", 1);
        
        when(mockMapper.createInttraSchedules(any(ExternalAPIResponse.class))).thenReturn(schedules);
        doThrow(new JsonProcessingException("JSON error") {})
                .when(mockDynamoService).sendToDynamoDatastore(any(), any());

        // When & Then: should throw ProcessingException
        assertThrows(ProcessingException.class, () -> {
            processor.process(message);
        });
    }

    @Test
    void testProcess_MultipleSchedules() throws Exception {
        // Given: multiple schedules
        Message message = createMessage("msg-123", createExternalAPIResponseJson("MAEU"));
        Set<InttraSchedule> schedules = createValidSchedules("MAEU", 5);
        
        when(mockMapper.createInttraSchedules(any(ExternalAPIResponse.class))).thenReturn(schedules);
        doNothing().when(mockDynamoService).sendToDynamoDatastore(any(), any());

        // When: processing message
        processor.process(message);

        // Then: should send all schedules to dynamo
        verify(mockDynamoService, times(1)).sendToDynamoDatastore(eq(schedules), any(ExternalAPIResponse.class));
    }

    @Test
    void testProcess_MultipleMappers() throws Exception {
        // Given: multiple mappers for different SCACs
        InttraSchedulesMapper mscMapper = mock(InttraSchedulesMapper.class);
        when(mscMapper.getScacCodes()).thenReturn(Collections.singletonList("MSCU"));
        
        Set<InttraSchedulesMapper> mappers = new HashSet<>();
        mappers.add(mockMapper);
        mappers.add(mscMapper);
        
        processor = new ScheduleGeneratorProcessor(mappers, mockS3Service, mockConfig, 
                mockElasticIndexer, mockDynamoService);
        
        Message message = createMessage("msg-123", createExternalAPIResponseJson("MSCU"));
        Set<InttraSchedule> schedules = createValidSchedules("MSCU", 1);
        
        when(mscMapper.createInttraSchedules(any(ExternalAPIResponse.class))).thenReturn(schedules);
        doNothing().when(mockDynamoService).sendToDynamoDatastore(any(), any());

        // When: processing message
        processor.process(message);

        // Then: should use correct mapper
        verify(mscMapper, times(1)).createInttraSchedules(any(ExternalAPIResponse.class));
        verify(mockMapper, never()).createInttraSchedules(any(ExternalAPIResponse.class));
    }

    // Helper methods

    private Message createMessage(String messageId, String body) {
        Message message = new Message();
        message.setMessageId(messageId);
        message.setBody(body);
        return message;
    }

    private String createExternalAPIResponseJson(String scac) {
        return "{\"scac\":\"" + scac + "\","
                + "\"originUnLoc\":\"USNYC\","
                + "\"destinationUnLoc\":\"GBLON\","
                + "\"dateIndicator\":\"2024-01\","
                + "\"portPairId\":12345,"
                + "\"carrierAPIResponse\":\"{}\"}";
    }

    private Set<InttraSchedule> createValidSchedules(String scac, int count) {
        Set<InttraSchedule> schedules = new HashSet<>();
        for (int i = 0; i < count; i++) {
            schedules.add(createValidSchedule(scac));
        }
        return schedules;
    }

    private InttraSchedule createValidSchedule(String scac) {
        InttraSchedule schedule = new InttraSchedule();
        schedule.setScac(scac);
        schedule.setCarrierId(123);
        schedule.setVesselName("Test Vessel");
        schedule.setVoyageNumber("V001");
        schedule.setOriginUnloc("USNYC");
        schedule.setDestinationUnloc("GBLON");
        schedule.setOriginDepartureDate(LocalDateTime.now());
        schedule.setDestinationArrivalDate(LocalDateTime.now().plusDays(7));
        return schedule;
    }
}
