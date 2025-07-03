package com.inttra.mercury.common.appianway;


import com.inttra.mercury.common.config.S3Config;
import com.inttra.mercury.common.config.SQSConfig;
import com.inttra.mercury.common.messaging.SQSClient;
import com.inttra.mercury.common.networkservices.integrationprofileformat.IntegrationProfileFormat;
import com.inttra.mercury.common.networkservices.integrationprofileformat.IntegrationProfileFormatService;
import com.inttra.mercury.common.workspace.S3WorkspaceService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Collections;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;


class AppianwayIntegratorTest {

    private S3WorkspaceService workspaceService;
    private SQSClient sqsClient;
    private SQSConfig sqsPickupConfig;
    private S3Config s3WorkspaceConfig;
    private IntegrationProfileFormatService integrationProfileFormatService;
    private AppianwayIntegrator integrator;

    @BeforeEach
    void setUp() {
        workspaceService = mock(S3WorkspaceService.class);
        sqsClient = mock(SQSClient.class);
        sqsPickupConfig = new SQSConfig();
        sqsPickupConfig.setQueueUrl("queueUrl");
        s3WorkspaceConfig = new S3Config();
        s3WorkspaceConfig.setBucket("bucket");
        integrationProfileFormatService = mock(IntegrationProfileFormatService.class);

        integrator = new AppianwayIntegrator(
                sqsPickupConfig,
                s3WorkspaceConfig,
                sqsClient,
                workspaceService,
                integrationProfileFormatService
        );
    }

    @Test
    void outbound_withEmptyIpfIds_doesNothing() {
        integrator.outbound("content", Collections.emptyList(), "keyId", "component", "context");
        verify(workspaceService, times(1)).putObject(anyString(), anyString(), anyString());
        verifyNoInteractions(integrationProfileFormatService, sqsClient);
    }

    @Test
    void outbound_withSingleIpfId_callsAllDependencies() {
        IntegrationProfileFormat ipf = new IntegrationProfileFormat();
        ipf.setFormatId(42);
        ipf.setIntegrationProfileId(99);
        when(integrationProfileFormatService.getIntegrationProfileFormat("ipf1")).thenReturn(ipf);

        integrator.outbound("content", Collections.singletonList("ipf1"), "keyId", "component", "context");

        verify(workspaceService, times(1)).putObject(eq("bucket"), anyString(), eq("content"));
        verify(integrationProfileFormatService, times(1)).getIntegrationProfileFormat("ipf1");
        verify(sqsClient, times(1)).sendMessage(eq("queueUrl"), anyString());
    }

    @Test
    void outbound_withMultipleIpfIds_callsSendSubscriptionForEach() {
        IntegrationProfileFormat ipf = new IntegrationProfileFormat();
        ipf.setFormatId(1);
        ipf.setIntegrationProfileId(2);
        when(integrationProfileFormatService.getIntegrationProfileFormat(anyString())).thenReturn(ipf);

        integrator.outbound("content", Arrays.asList("ipf1", "ipf2"), "keyId", "component", "context");

        verify(workspaceService, times(1)).putObject(eq("bucket"), anyString(), eq("content"));
        verify(integrationProfileFormatService, times(1)).getIntegrationProfileFormat("ipf1");
        verify(integrationProfileFormatService, times(1)).getIntegrationProfileFormat("ipf2");
        verify(sqsClient, times(2)).sendMessage(eq("queueUrl"), anyString());
    }
}