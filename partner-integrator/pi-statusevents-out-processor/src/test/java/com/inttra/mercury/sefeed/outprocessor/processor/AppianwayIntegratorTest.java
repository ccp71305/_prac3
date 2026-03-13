package com.inttra.mercury.sefeed.outprocessor.processor;

import com.amazonaws.services.s3.model.PutObjectResult;
import com.inttra.mercury.common.config.S3Config;
import com.inttra.mercury.common.config.SQSConfig;
import com.inttra.mercury.common.messaging.SQSClient;
import com.inttra.mercury.common.networkservices.integrationprofileformat.IntegrationProfileFormat;
import com.inttra.mercury.common.networkservices.integrationprofileformat.IntegrationProfileFormatService;
import com.inttra.mercury.util.JsonSupport;
import com.inttra.mercury.common.workspace.S3WorkspaceService;
import com.inttra.mercury.messaging.model.MetaData;
import com.inttra.mercury.sefeed.model.ProcessRequest;
import com.inttra.mercury.sefeed.outprocessor.config.SEFeedApplicationConfig;
import com.inttra.mercury.sefeed.outprocessor.config.WatermillPublisherConfig;
import com.inttra.mercury.common.Subscription.Subscription;
import com.inttra.mercury.visibility.common.TestUtil;
import com.inttra.mercury.visibility.common.model.containerEvent.ContainerEvent;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.clearInvocations;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import org.mockito.ArgumentCaptor;
import com.inttra.mercury.visibility.common.model.containerEvent.ContainerEventSubmission;

@ExtendWith(MockitoExtension.class)
public class AppianwayIntegratorTest {

    @Mock
    private  S3WorkspaceService workspaceService;
    @Mock
    private  SQSClient sqsClient;
    @Mock
    private  IntegrationProfileFormatService integrationProfileFormatService;
    @Mock
    private  DXRouteService dxRouteService;

    private AppianwayIntegrator appianwayIntegrator;


    @BeforeEach
    public void setUp() {
        SEFeedApplicationConfig configuration = new SEFeedApplicationConfig();
        S3Config  s3Config = new S3Config();
        s3Config.setBucket("SomeBucket");
        SQSConfig sqsConfig = new SQSConfig();
        sqsConfig.setQueueUrl("SomeURL");
        WatermillPublisherConfig watermillPublisherConfig = new WatermillPublisherConfig();
        watermillPublisherConfig.setFormatId(1);
        watermillPublisherConfig.setQueueUrl("WatermillQueueURL");
        configuration.setWatermillPublisherConfig(watermillPublisherConfig);
        configuration.setS3WorkspaceConfig(s3Config);
        configuration.setSqsDistributorConfig(sqsConfig);
        IntegrationProfileFormat ipf = new IntegrationProfileFormat();
        ipf.setFormatId(1);
        ipf.setIntegrationProfileId(1);

        when(workspaceService.putObject(anyString(), anyString(), anyString())).thenReturn(new PutObjectResult());
        lenient().when(integrationProfileFormatService.getIntegrationProfileFormat(anyString())).thenReturn(ipf);
        doNothing().when(sqsClient).sendMessage(any(),anyString());
        when(dxRouteService.findDXRoutes(any())).thenReturn(Collections.singletonList("123"));
        appianwayIntegrator = new AppianwayIntegrator(configuration, sqsClient, workspaceService, integrationProfileFormatService, dxRouteService);
    }

    @Test
    public void testProcessingNormalFlow() throws Exception {
        Subscription subscription = JsonSupport.fromJson(TestUtil.loadResource("subscription_2.json"), Subscription.class);
        List<Subscription> listSubscriptions = new ArrayList<>();
        listSubscriptions.add(subscription);
        ContainerEvent containerEvent = TestUtil.loadContainerEventFromFile("container_event.json");
        MetaData metaData = containerEvent.getMetaData();
        appianwayIntegrator.outbound("content", listSubscriptions,"keyId", metaData, new HashMap<>(),null, containerEvent );
        verify(integrationProfileFormatService, times(1)).getIntegrationProfileFormat(anyString());
        verify(dxRouteService, times(1)).findDXRoutes(any());
    }

    @Test
    public void testReProcessingFlow() throws Exception {
        Subscription subscription = JsonSupport.fromJson(TestUtil.loadResource("subscription_2.json"), Subscription.class);
        List<Subscription> listSubscriptions = new ArrayList<>();
        listSubscriptions.add(subscription);
        ContainerEvent containerEvent = TestUtil.loadContainerEventFromFile("container_event.json");
        MetaData metaData = containerEvent.getMetaData();
        ProcessRequest processRequest = ProcessRequest.builder().build();

        // Test Reprocess All outbounds
        processRequest.setReprocess(true);
        processRequest.setProcessWatermillAlone(true);
        appianwayIntegrator.outbound("content", listSubscriptions,"keyId", metaData, new HashMap<>(),processRequest, containerEvent );
        verify(integrationProfileFormatService, never()).getIntegrationProfileFormat(anyString());
        verify(dxRouteService, times(1)).findDXRoutes(any());
        clearInvocations(integrationProfileFormatService, dxRouteService);

        // Test Reprocess Watermill Alone
        processRequest.setProcessWatermillAlone(false);
        processRequest.setDisableWatermillProcessing(true);
        appianwayIntegrator.outbound("content", listSubscriptions,"keyId", metaData, new HashMap<>(),processRequest, containerEvent );
        verify(integrationProfileFormatService, times(1)).getIntegrationProfileFormat(anyString());
        verify(dxRouteService, never()).findDXRoutes(any());
        clearInvocations(integrationProfileFormatService, dxRouteService);

        // Test Reprocess subscriptions except watermill
        processRequest.setProcessWatermillAlone(false);
        processRequest.setDisableWatermillProcessing(false);
        appianwayIntegrator.outbound("content", listSubscriptions,"keyId", metaData, new HashMap<>(),processRequest, containerEvent );
        verify(integrationProfileFormatService, times(1)).getIntegrationProfileFormat(anyString());
        verify(dxRouteService, times(1)).findDXRoutes(any());
    }

    @Test
    public void testEventProviderIsPopulatedInWatermillMetaData() throws Exception {
        // Arrange
        String expectedProvider = "TEST_PROVIDER";
        Subscription subscription = JsonSupport.fromJson(TestUtil.loadResource("subscription_2.json"), Subscription.class);
        List<Subscription> listSubscriptions = new ArrayList<>();
        listSubscriptions.add(subscription);
        ContainerEvent containerEvent = TestUtil.loadContainerEventFromFile("container_event.json");
        
        // Set provider in container event submission
        if (containerEvent.getContainerEventSubmission() == null) {
            containerEvent.setContainerEventSubmission(new ContainerEventSubmission());
        }
        containerEvent.getContainerEventSubmission().setProvider(expectedProvider);
        
        MetaData metaData = containerEvent.getMetaData();
        
        // Capture the message sent to Watermill SQS
        ArgumentCaptor<String> messageCaptor = ArgumentCaptor.forClass(String.class);
        
        // Act
        appianwayIntegrator.outbound("content", listSubscriptions, "keyId", metaData, new HashMap<>(), null, containerEvent);
        
        // Assert - verify SQS was called and capture the message
        verify(sqsClient, times(2)).sendMessage(anyString(), messageCaptor.capture());
        
        // Get the Watermill message (should be the last one sent to the watermill queue)
        List<String> capturedMessages = messageCaptor.getAllValues();
        String watermillMessage = capturedMessages.get(capturedMessages.size() - 1);
        
        // Parse the message and verify EVENT_PROVIDER is set
        com.inttra.mercury.common.appianway.MetaData parsedMetaData = 
            com.inttra.mercury.util.JsonSupport.fromJson(watermillMessage, com.inttra.mercury.common.appianway.MetaData.class);
        
        assertEquals(expectedProvider, parsedMetaData.getProjections().get(com.inttra.mercury.common.appianway.MetaData.Projection.EVENT_PROVIDER));
    }

    @Test
    public void testEventProviderIsPopulatedWhenProcessingWatermillAlone() throws Exception {
        // Arrange
        String expectedProvider = "SHIPPEO";
        Subscription subscription = JsonSupport.fromJson(TestUtil.loadResource("subscription_2.json"), Subscription.class);
        List<Subscription> listSubscriptions = new ArrayList<>();
        listSubscriptions.add(subscription);
        ContainerEvent containerEvent = TestUtil.loadContainerEventFromFile("container_event.json");
        
        // Set provider in container event submission
        if (containerEvent.getContainerEventSubmission() == null) {
            containerEvent.setContainerEventSubmission(new ContainerEventSubmission());
        }
        containerEvent.getContainerEventSubmission().setProvider(expectedProvider);
        
        MetaData metaData = containerEvent.getMetaData();
        ProcessRequest processRequest = ProcessRequest.builder()
            .processWatermillAlone(true)
            .build();
        
        // Capture the message sent to Watermill SQS
        ArgumentCaptor<String> messageCaptor = ArgumentCaptor.forClass(String.class);
        
        // Act
        appianwayIntegrator.outbound("content", listSubscriptions, "keyId", metaData, new HashMap<>(), processRequest, containerEvent);
        
        // Assert - verify only Watermill SQS was called (subscriptions should be skipped)
        verify(sqsClient, times(1)).sendMessage(anyString(), messageCaptor.capture());
        verify(integrationProfileFormatService, never()).getIntegrationProfileFormat(anyString());
        
        // Parse the message and verify EVENT_PROVIDER is set
        String watermillMessage = messageCaptor.getValue();
        com.inttra.mercury.common.appianway.MetaData parsedMetaData = 
            com.inttra.mercury.util.JsonSupport.fromJson(watermillMessage, com.inttra.mercury.common.appianway.MetaData.class);
        
        assertEquals(expectedProvider, parsedMetaData.getProjections().get(com.inttra.mercury.common.appianway.MetaData.Projection.EVENT_PROVIDER));
    }

    @Test
    public void testEventProviderIsNullWhenNotSetInContainerEvent() throws Exception {
        // Arrange
        Subscription subscription = JsonSupport.fromJson(TestUtil.loadResource("subscription_2.json"), Subscription.class);
        List<Subscription> listSubscriptions = new ArrayList<>();
        listSubscriptions.add(subscription);
        ContainerEvent containerEvent = TestUtil.loadContainerEventFromFile("container_event.json");
        
        // Ensure provider is null
        if (containerEvent.getContainerEventSubmission() == null) {
            containerEvent.setContainerEventSubmission(new ContainerEventSubmission());
        }
        containerEvent.getContainerEventSubmission().setProvider(null);
        
        MetaData metaData = containerEvent.getMetaData();
        ProcessRequest processRequest = ProcessRequest.builder()
            .processWatermillAlone(true)
            .build();
        
        // Capture the message sent to Watermill SQS
        ArgumentCaptor<String> messageCaptor = ArgumentCaptor.forClass(String.class);
        
        // Act
        appianwayIntegrator.outbound("content", listSubscriptions, "keyId", metaData, new HashMap<>(), processRequest, containerEvent);
        
        // Assert
        verify(sqsClient, times(1)).sendMessage(anyString(), messageCaptor.capture());
        
        // Parse the message and verify EVENT_PROVIDER is null or not set
        String watermillMessage = messageCaptor.getValue();
        com.inttra.mercury.common.appianway.MetaData parsedMetaData = 
            com.inttra.mercury.util.JsonSupport.fromJson(watermillMessage, com.inttra.mercury.common.appianway.MetaData.class);
        
        // EVENT_PROVIDER should be null when provider is not set
        assertTrue(parsedMetaData.getProjections().get(com.inttra.mercury.common.appianway.MetaData.Projection.EVENT_PROVIDER) == null ||
                   parsedMetaData.getProjections().get(com.inttra.mercury.common.appianway.MetaData.Projection.EVENT_PROVIDER).equals("null"));
    }
}