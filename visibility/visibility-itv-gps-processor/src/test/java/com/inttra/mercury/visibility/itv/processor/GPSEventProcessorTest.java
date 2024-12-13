package com.inttra.mercury.visibility.itv.processor;

import com.amazonaws.services.lambda.runtime.events.SNSEvent;
import com.amazonaws.services.s3.event.S3EventNotification;
import com.amazonaws.services.sqs.model.Message;
import com.inttra.mercury.booking.util.Json;
import com.inttra.mercury.messaging.sqs.SQSClient;
import com.inttra.mercury.visibility.common.config.SQSConfig;
import com.inttra.mercury.visibility.common.config.ThreadPoolConfig;
import com.inttra.mercury.visibility.common.logging.EventLogHandler;
import com.inttra.mercury.visibility.common.model.containerEvent.ContainerEvent;
import com.inttra.mercury.visibility.common.model.containerEvent.ContainerEventSubmission;
import com.inttra.mercury.visibility.common.persistence.ContainerEventDao;
import com.inttra.mercury.visibility.common.processor.exception.ProcessingException;
import com.inttra.mercury.visibility.common.service.S3WorkspaceService;
import com.inttra.mercury.visibility.common.service.SNSMapper;
import com.inttra.mercury.visibility.inbound.processor.validator.ContainerEventValidator;
import com.inttra.mercury.visibility.itv.config.GPSEventProcessorConfig;
import com.inttra.mercury.visibility.itv.processor.model.ITVEvent;
import com.inttra.mercury.visibility.itv.processor.model.Upsert;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import java.io.IOException;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class GPSEventProcessorTest {

    @Mock
    ContainerEventValidator containerEventValidator;

    @Mock
    ContainerEventDao containerEventDao;

    @Mock
    ITVGPSEventMapper itvgpsEventMapper;

    @Mock
    EventLogHandler eventLogHandler;

    GPSEventProcessorConfig config;

    @Mock
    SQSClient sqsClient;

    @Mock
    S3WorkspaceService s3WorkspaceService;

    GPSEventProcessor processor;

    @BeforeEach
    void setUp() {
        config = new GPSEventProcessorConfig();
        ThreadPoolConfig threadPoolConfig = new ThreadPoolConfig();
        threadPoolConfig.setThreads(1);
        threadPoolConfig.setMaximumTasks(1);
        config.setThreadPoolConfig(threadPoolConfig);
        processor = new GPSEventProcessor(sqsClient, config, containerEventValidator, containerEventDao,
                eventLogHandler, itvgpsEventMapper, s3WorkspaceService);
    }

    @Test
    void isEnabled() {
        assertFalse(processor.isEnabled());
    }

    @Test
    void process() throws IOException {
        Message message = Mockito.mock(Message.class);
        SNSEvent.SNS sns = Mockito.mock(SNSEvent.SNS.class);
        S3EventNotification.S3EventNotificationRecord record = Mockito.mock(S3EventNotification.S3EventNotificationRecord.class);
        S3EventNotification s3EventNotification = Mockito.mock(S3EventNotification.class);
        S3EventNotification.S3Entity s3Entity = Mockito.mock(S3EventNotification.S3Entity.class);
        S3EventNotification.S3BucketEntity s3BucketEntity = Mockito.mock(S3EventNotification.S3BucketEntity.class);
        S3EventNotification.S3ObjectEntity s3ObjectEntity = Mockito.mock(S3EventNotification.S3ObjectEntity.class);
        ITVEvent event = new ITVEvent();
        try (MockedStatic<SNSMapper> mapperMockedStatic = Mockito.mockStatic(SNSMapper.class);
             MockedStatic<Json> mockedStaticJson = Mockito.mockStatic(Json.class)) {
            doReturn("body").when(message).getBody();
            doReturn("message").when(sns).getMessage();
            mapperMockedStatic.when(() -> SNSMapper.fromJsonString(anyString(), eq(SNSEvent.SNS.class))).thenReturn(sns);
            mockedStaticJson.when(() -> Json.fromJsonString(anyString(), eq(S3EventNotification.class))).thenReturn(s3EventNotification);
            mapperMockedStatic.when(() -> SNSMapper.fromJsonString(anyString(), eq(ITVEvent.class))).thenReturn(event);
            mockedStaticJson.when(() -> Json.fromJsonString(anyString(), eq(SNSEvent.SNS.class))).thenReturn(sns);
            doReturn(List.of(record)).when(s3EventNotification).getRecords();
            doReturn(s3Entity).when(record).getS3();
            doReturn(s3BucketEntity).when(s3Entity).getBucket();
            doReturn(s3ObjectEntity).when(s3Entity).getObject();
            doReturn("key").when(s3ObjectEntity).getKey();
            doReturn("bucket").when(s3BucketEntity).getName();
            doReturn("content").when(s3WorkspaceService).getEncodedContent(anyString(), anyString());

            //No Events processes
            processor.process(message);
            verify(itvgpsEventMapper, never()).createContainerEventSubmission(any());
            verify(containerEventValidator, never()).validate(any());
            verify(containerEventDao, never()).save(any(ContainerEvent.class));

            //ITV Event Null Case
            event = null;
            mapperMockedStatic.when(() -> SNSMapper.fromJsonString(anyString(), eq(ITVEvent.class))).thenReturn(event);
            assertThrows(ProcessingException.class, () -> processor.process(message));

            //Valid Events Case, but Exceptions while creating tokens and logging to X-Treacking
            event = new ITVEvent();
            event.setUpserts(List.of(ITVGPSEventMapperTest.createUpsert()));
            mapperMockedStatic.when(() -> SNSMapper.fromJsonString(anyString(), eq(ITVEvent.class))).thenReturn(event);
            processor.process(message);
            verify(itvgpsEventMapper).createContainerEventSubmission(any());
            verify(containerEventValidator).validate(any());

            ContainerEvent containerEvent = new ContainerEvent();
            containerEvent.setHashKey("123");
            ContainerEventSubmission submission = new ContainerEventSubmission();
            containerEvent.setContainerEventSubmission(submission);
            doReturn(submission).when(itvgpsEventMapper).createContainerEventSubmission(any(Upsert.class));
            doReturn(containerEvent).when(containerEventValidator).validate(any(ContainerEventSubmission.class));
            doReturn(containerEvent).when(containerEventDao).save(any(ContainerEvent.class));
            doNothing().when(eventLogHandler).logEvent(any(), any(), any(), eq(true), any(), any());
            SQSConfig inboundConfig = new SQSConfig();
            inboundConfig.setUrl("url");
            config.setInboundSqsConfig(inboundConfig);
            processor.process(message);
            verify(itvgpsEventMapper, times(2)).createContainerEventSubmission(any());
            verify(containerEventValidator, times(2)).validate(any());
            verify(containerEventDao, times(1)).save(any(ContainerEvent.class));
            verify(eventLogHandler).logEvent(any(), any(), any(), eq(true), any(), any());
        }
    }
}