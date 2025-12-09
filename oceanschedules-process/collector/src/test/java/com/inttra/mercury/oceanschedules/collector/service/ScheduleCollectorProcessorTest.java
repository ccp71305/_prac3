package com.inttra.mercury.oceanschedules.collector.service;

import com.amazonaws.services.sqs.AmazonSQS;
import com.inttra.mercury.oceanschedules.collector.client.external.OceanSchedulesMapper;
import com.inttra.mercury.oceanschedules.collector.client.throttling.TokenBucket;
import com.inttra.mercury.oceanschedules.collector.config.ExternalServiceDefinition;
import com.inttra.mercury.oceanschedules.collector.config.OceanSchedulesCollectorConfig;
import com.inttra.mercury.oceanschedules.collector.config.ScheduleCollectorConfig;
import com.inttra.mercury.oceanschedules.collector.config.ThrottlingConfig;
import com.inttra.mercury.oceanschedules.collector.persistence.PortPairReadOnlyDao;
import com.inttra.mercury.oceanschedules.process.common.listener.model.SQSConfig;
import com.inttra.mercury.oceanschedules.process.common.messaging.SQSClient;
import com.inttra.mercury.oceanschedules.process.common.model.ExternalAPIResponse;
import com.inttra.mercury.oceanschedules.process.common.model.PortPair;
import com.inttra.mercury.oceanschedules.process.common.model.ServiceEnablement;
import com.inttra.mercury.oceanschedules.process.common.threading.model.ThreadPoolConfig;
import jakarta.ws.rs.ProcessingException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ScheduleCollectorProcessorTest {

    @Mock
    private OceanSchedulesMapper oceanSchedulesMapper;

    @Mock
    private SQSClient sqsClient;

    @Mock
    private PortPairReadOnlyDao portPairReadOnlyDao;

    @Mock
    private AmazonSQS extendedSqs;

    @Mock
    private TokenBucket tokenBucket;

    private OceanSchedulesCollectorConfig configuration;
    private ScheduleCollectorProcessor processor;

    @BeforeEach
    void setUp() {
        // Setup configuration
        configuration = new OceanSchedulesCollectorConfig();
        
        ExternalServiceDefinition externalServiceDefinition = new ExternalServiceDefinition();
        externalServiceDefinition.setName("TestService");
        externalServiceDefinition.setScacs(Arrays.asList("TSCU", "TEST"));
        configuration.setExternalServiceDefinition(externalServiceDefinition);

        ScheduleCollectorConfig scheduleCollectorConfig = new ScheduleCollectorConfig();
        SQSConfig outboundSqs = new SQSConfig();
        outboundSqs.setUrl("test-queue-url");
        scheduleCollectorConfig.setOutboundScheduleSqs(outboundSqs);
        
        ThreadPoolConfig threadPoolConfig = new ThreadPoolConfig();
        threadPoolConfig.setThreadCount(2);
        threadPoolConfig.setMaximumTasks(10);
        threadPoolConfig.setKeepThreadAliveAfterExecutionInSeconds(60);
        scheduleCollectorConfig.setThreadPoolConfig(threadPoolConfig);
        
        configuration.setScheduleCollectorConfig(scheduleCollectorConfig);
        configuration.setRetryErrorCodes(Arrays.asList("500", "503"));

        // Setup mapper to return SCAC codes
        lenient().when(oceanSchedulesMapper.getScacCodes()).thenReturn(Arrays.asList("TSCU", "TEST"));
        lenient().when(oceanSchedulesMapper.initializeTokenBucket(any(ThrottlingConfig.class))).thenReturn(tokenBucket);

        // Create processor with mocked dependencies
        Set<OceanSchedulesMapper> mappers = new HashSet<>();
        mappers.add(oceanSchedulesMapper);
        
        processor = new ScheduleCollectorProcessor(
            mappers,
            sqsClient,
            portPairReadOnlyDao,
            configuration,
            extendedSqs
        );
    }

    @Test
    void testProcessSuccessfully() throws Exception {
        // Arrange
        ServiceEnablement serviceEnablement = new ServiceEnablement();
        serviceEnablement.setEnabledFlag(true);
        serviceEnablement.setTokenIntervalUnit("SECONDS");
        serviceEnablement.setTokenInterval(1);
        serviceEnablement.setTokenCount(10);

        PortPair portPair1 = createPortPair(1L, "TSCU", "USNYC", "GBLON");
        PortPair portPair2 = createPortPair(2L, "TEST", "USCHI", "CNSHA");
        List<PortPair> portPairs = Arrays.asList(portPair1, portPair2);

        ExternalAPIResponse response1 = new ExternalAPIResponse();
        response1.setScac("TSCU");
        ExternalAPIResponse response2 = new ExternalAPIResponse();
        response2.setScac("TEST");

        when(portPairReadOnlyDao.getServiceEnablement("TestService")).thenReturn(serviceEnablement);
        when(portPairReadOnlyDao.collectPortPairs(anyList())).thenReturn(portPairs);
        when(portPairReadOnlyDao.collectRetryPortPairs(anyList(), anyList())).thenReturn(Collections.emptyList());
        when(oceanSchedulesMapper.invokeExternalApi(portPair1)).thenReturn(Arrays.asList(response1));
        when(oceanSchedulesMapper.invokeExternalApi(portPair2)).thenReturn(Arrays.asList(response2));

        // Act
        processor.process();

        // Assert
        verify(portPairReadOnlyDao).getServiceEnablement("TestService");
        verify(portPairReadOnlyDao).collectPortPairs(Arrays.asList("TSCU", "TEST"));
        verify(portPairReadOnlyDao).collectRetryPortPairs(Arrays.asList("TSCU", "TEST"), Arrays.asList("500", "503"));
        verify(oceanSchedulesMapper).invokeExternalApi(portPair1);
        verify(oceanSchedulesMapper).invokeExternalApi(portPair2);
        verify(sqsClient, times(2)).sendMessage(eq("test-queue-url"), anyString());
        verify(tokenBucket).stopRefillThread();
    }

    @Test
    void testProcessWhenServiceNotEnabled() throws Exception {
        // Arrange
        ServiceEnablement serviceEnablement = new ServiceEnablement();
        serviceEnablement.setEnabledFlag(false);
        serviceEnablement.setTokenIntervalUnit("SECONDS");
        serviceEnablement.setTokenInterval(1);
        serviceEnablement.setTokenCount(10);

        when(portPairReadOnlyDao.getServiceEnablement("TestService")).thenReturn(serviceEnablement);

        // Act
        processor.process();

        // Assert
        verify(portPairReadOnlyDao).getServiceEnablement("TestService");
        verify(portPairReadOnlyDao, never()).collectPortPairs(anyList());
        verify(oceanSchedulesMapper, never()).invokeExternalApi(any());
        verify(sqsClient, never()).sendMessage(anyString(), anyString());
        verify(tokenBucket).stopRefillThread();
    }

    @Test
    void testProcessThrowsExceptionWhenServiceEnablementNotFound() {
        // Arrange
        when(portPairReadOnlyDao.getServiceEnablement("TestService")).thenReturn(null);

        // Act & Assert
        ProcessingException exception = assertThrows(ProcessingException.class, () -> {
            processor.process();
        });

        assertTrue(exception.getMessage().contains("Service Enablement entry not found"));
        verify(portPairReadOnlyDao).getServiceEnablement("TestService");
        verify(portPairReadOnlyDao, never()).collectPortPairs(anyList());
    }

    @Test
    void testProcessThrowsExceptionWhenThrottlingConfigInvalid() {
        // Arrange
        ServiceEnablement serviceEnablement = new ServiceEnablement();
        serviceEnablement.setEnabledFlag(true);
        serviceEnablement.setTokenIntervalUnit(null); // Invalid
        serviceEnablement.setTokenInterval(null);
        serviceEnablement.setTokenCount(null);

        when(portPairReadOnlyDao.getServiceEnablement("TestService")).thenReturn(serviceEnablement);

        // Act & Assert
        ProcessingException exception = assertThrows(ProcessingException.class, () -> {
            processor.process();
        });

        assertTrue(exception.getMessage().contains("Throttling configuration is not set"));
        verify(portPairReadOnlyDao).getServiceEnablement("TestService");
    }

    @Test
    void testProcessThrowsExceptionWhenInvalidTokenIntervalUnit() {
        // Arrange
        ServiceEnablement serviceEnablement = new ServiceEnablement();
        serviceEnablement.setEnabledFlag(true);
        serviceEnablement.setTokenIntervalUnit("INVALID_UNIT");
        serviceEnablement.setTokenInterval(1);
        serviceEnablement.setTokenCount(10);

        when(portPairReadOnlyDao.getServiceEnablement("TestService")).thenReturn(serviceEnablement);

        // Act & Assert
        ProcessingException exception = assertThrows(ProcessingException.class, () -> {
            processor.process();
        });

        assertTrue(exception.getMessage().contains("Invalid token interval unit"));
        verify(portPairReadOnlyDao).getServiceEnablement("TestService");
    }

    @Test
    void testProcessWithEmptyPortPairs() throws Exception {
        // Arrange
        ServiceEnablement serviceEnablement = new ServiceEnablement();
        serviceEnablement.setEnabledFlag(true);
        serviceEnablement.setTokenIntervalUnit("SECONDS");
        serviceEnablement.setTokenInterval(1);
        serviceEnablement.setTokenCount(10);

        when(portPairReadOnlyDao.getServiceEnablement("TestService")).thenReturn(serviceEnablement);
        when(portPairReadOnlyDao.collectPortPairs(anyList())).thenReturn(Collections.emptyList());
        when(portPairReadOnlyDao.collectRetryPortPairs(anyList(), anyList())).thenReturn(Collections.emptyList());

        // Act
        processor.process();

        // Assert
        verify(portPairReadOnlyDao).getServiceEnablement("TestService");
        verify(portPairReadOnlyDao).collectPortPairs(Arrays.asList("TSCU", "TEST"));
        verify(portPairReadOnlyDao).collectRetryPortPairs(Arrays.asList("TSCU", "TEST"), Arrays.asList("500", "503"));
        verify(oceanSchedulesMapper, never()).invokeExternalApi(any());
        verify(sqsClient, never()).sendMessage(anyString(), anyString());
        verify(tokenBucket).stopRefillThread();
    }

    @Test
    void testProcessWithNullExternalApiResponse() throws Exception {
        // Arrange
        ServiceEnablement serviceEnablement = new ServiceEnablement();
        serviceEnablement.setEnabledFlag(true);
        serviceEnablement.setTokenIntervalUnit("SECONDS");
        serviceEnablement.setTokenInterval(1);
        serviceEnablement.setTokenCount(10);

        PortPair portPair = createPortPair(1L, "TSCU", "USNYC", "GBLON");
        List<PortPair> portPairs = Arrays.asList(portPair);

        when(portPairReadOnlyDao.getServiceEnablement("TestService")).thenReturn(serviceEnablement);
        when(portPairReadOnlyDao.collectPortPairs(anyList())).thenReturn(portPairs);
        when(portPairReadOnlyDao.collectRetryPortPairs(anyList(), anyList())).thenReturn(Collections.emptyList());
        when(oceanSchedulesMapper.invokeExternalApi(portPair)).thenReturn(null);

        // Act
        processor.process();

        // Assert
        verify(oceanSchedulesMapper).invokeExternalApi(portPair);
        verify(sqsClient, never()).sendMessage(anyString(), anyString());
        verify(tokenBucket).stopRefillThread();
    }

    @Test
    void testProcessWithEmptyExternalApiResponse() throws Exception {
        // Arrange
        ServiceEnablement serviceEnablement = new ServiceEnablement();
        serviceEnablement.setEnabledFlag(true);
        serviceEnablement.setTokenIntervalUnit("SECONDS");
        serviceEnablement.setTokenInterval(1);
        serviceEnablement.setTokenCount(10);

        PortPair portPair = createPortPair(1L, "TSCU", "USNYC", "GBLON");
        List<PortPair> portPairs = Arrays.asList(portPair);

        when(portPairReadOnlyDao.getServiceEnablement("TestService")).thenReturn(serviceEnablement);
        when(portPairReadOnlyDao.collectPortPairs(anyList())).thenReturn(portPairs);
        when(portPairReadOnlyDao.collectRetryPortPairs(anyList(), anyList())).thenReturn(Collections.emptyList());
        when(oceanSchedulesMapper.invokeExternalApi(portPair)).thenReturn(Collections.emptyList());

        // Act
        processor.process();

        // Assert
        verify(oceanSchedulesMapper).invokeExternalApi(portPair);
        verify(sqsClient, never()).sendMessage(anyString(), anyString());
        verify(tokenBucket).stopRefillThread();
    }

    @Test
    void testProcessWithRetryPortPairs() throws Exception {
        // Arrange
        ServiceEnablement serviceEnablement = new ServiceEnablement();
        serviceEnablement.setEnabledFlag(true);
        serviceEnablement.setTokenIntervalUnit("SECONDS");
        serviceEnablement.setTokenInterval(1);
        serviceEnablement.setTokenCount(10);

        PortPair portPair1 = createPortPair(1L, "TSCU", "USNYC", "GBLON");
        PortPair retryPortPair = createPortPair(3L, "TSCU", "USSFO", "JPYOK");
        
        List<PortPair> portPairs = Arrays.asList(portPair1);
        List<PortPair> retryPortPairs = Arrays.asList(retryPortPair);

        ExternalAPIResponse response = new ExternalAPIResponse();
        response.setScac("TSCU");

        when(portPairReadOnlyDao.getServiceEnablement("TestService")).thenReturn(serviceEnablement);
        when(portPairReadOnlyDao.collectPortPairs(anyList())).thenReturn(portPairs);
        when(portPairReadOnlyDao.collectRetryPortPairs(anyList(), anyList())).thenReturn(retryPortPairs);
        when(oceanSchedulesMapper.invokeExternalApi(any())).thenReturn(Arrays.asList(response));

        // Act
        processor.process();

        // Assert
        verify(portPairReadOnlyDao).collectPortPairs(Arrays.asList("TSCU", "TEST"));
        verify(portPairReadOnlyDao).collectRetryPortPairs(Arrays.asList("TSCU", "TEST"), Arrays.asList("500", "503"));
        verify(oceanSchedulesMapper).invokeExternalApi(portPair1);
        verify(oceanSchedulesMapper).invokeExternalApi(retryPortPair);
        verify(sqsClient, times(2)).sendMessage(eq("test-queue-url"), anyString());
        verify(tokenBucket).stopRefillThread();
    }

    @Test
    void testProcessHandlesExceptionInPortPairProcessing() throws Exception {
        // Arrange
        ServiceEnablement serviceEnablement = new ServiceEnablement();
        serviceEnablement.setEnabledFlag(true);
        serviceEnablement.setTokenIntervalUnit("SECONDS");
        serviceEnablement.setTokenInterval(1);
        serviceEnablement.setTokenCount(10);

        PortPair portPair1 = createPortPair(1L, "TSCU", "USNYC", "GBLON");
        PortPair portPair2 = createPortPair(2L, "TEST", "USCHI", "CNSHA");
        List<PortPair> portPairs = Arrays.asList(portPair1, portPair2);

        ExternalAPIResponse response = new ExternalAPIResponse();
        response.setScac("TEST");

        when(portPairReadOnlyDao.getServiceEnablement("TestService")).thenReturn(serviceEnablement);
        when(portPairReadOnlyDao.collectPortPairs(anyList())).thenReturn(portPairs);
        when(portPairReadOnlyDao.collectRetryPortPairs(anyList(), anyList())).thenReturn(Collections.emptyList());
        when(oceanSchedulesMapper.invokeExternalApi(portPair1)).thenThrow(new RuntimeException("API Error"));
        when(oceanSchedulesMapper.invokeExternalApi(portPair2)).thenReturn(Arrays.asList(response));

        // Act - should not throw exception, just log it
        processor.process();

        // Assert - processing continues despite exception
        verify(oceanSchedulesMapper).invokeExternalApi(portPair1);
        verify(oceanSchedulesMapper).invokeExternalApi(portPair2);
        verify(sqsClient, times(1)).sendMessage(eq("test-queue-url"), anyString());
        verify(tokenBucket).stopRefillThread();
    }

    private PortPair createPortPair(Long id, String scac, String loadPort, String destPort) {
        PortPair portPair = new PortPair();
        portPair.setId(id.intValue());
        portPair.setScac(scac);
        portPair.setLoadPortUnCode(loadPort);
        portPair.setDestinationPortUnCode(destPort);
        return portPair;
    }
}
