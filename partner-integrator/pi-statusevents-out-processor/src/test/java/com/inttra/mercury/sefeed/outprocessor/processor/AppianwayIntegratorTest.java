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

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.clearInvocations;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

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
        configuration.setWatermillPublisherConfig(watermillPublisherConfig);
        configuration.setS3WorkspaceConfig(s3Config);
        configuration.setSqsDistributorConfig(sqsConfig);
        IntegrationProfileFormat ipf = new IntegrationProfileFormat();
        ipf.setFormatId(1);
        ipf.setIntegrationProfileId(1);

        when(workspaceService.putObject(anyString(), anyString(), anyString())).thenReturn(new PutObjectResult());
        when(integrationProfileFormatService.getIntegrationProfileFormat(anyString())).thenReturn(ipf);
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
        appianwayIntegrator.outbound("content", listSubscriptions,"keyId", metaData, new HashMap<>(),null );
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
        appianwayIntegrator.outbound("content", listSubscriptions,"keyId", metaData, new HashMap<>(),processRequest );
        verify(integrationProfileFormatService, never()).getIntegrationProfileFormat(anyString());
        verify(dxRouteService, times(1)).findDXRoutes(any());
        clearInvocations(integrationProfileFormatService, dxRouteService);

        // Test Reprocess Watermill Alone
        processRequest.setProcessWatermillAlone(false);
        processRequest.setDisableWatermillProcessing(true);
        appianwayIntegrator.outbound("content", listSubscriptions,"keyId", metaData, new HashMap<>(),processRequest );
        verify(integrationProfileFormatService, times(1)).getIntegrationProfileFormat(anyString());
        verify(dxRouteService, never()).findDXRoutes(any());
        clearInvocations(integrationProfileFormatService, dxRouteService);

        // Test Reprocess subscriptions except watermill
        processRequest.setProcessWatermillAlone(false);
        processRequest.setDisableWatermillProcessing(false);
        appianwayIntegrator.outbound("content", listSubscriptions,"keyId", metaData, new HashMap<>(),processRequest );
        verify(integrationProfileFormatService, times(1)).getIntegrationProfileFormat(anyString());
        verify(dxRouteService, times(1)).findDXRoutes(any());
    }
}