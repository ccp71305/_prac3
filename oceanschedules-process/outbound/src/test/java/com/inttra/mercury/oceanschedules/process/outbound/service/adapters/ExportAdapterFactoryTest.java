package com.inttra.mercury.oceanschedules.process.outbound.service.adapters;

import com.inttra.mercury.config.ServiceDefinition;
import com.inttra.mercury.oceanschedules.process.common.eventhandler.EventHandlerConfig;
import com.inttra.mercury.oceanschedules.process.common.eventhandler.logging.InformationLogger;
import com.inttra.mercury.oceanschedules.process.common.messaging.SQSClient;
import com.inttra.mercury.oceanschedules.process.common.networkservices.integrationprofile.IntegrationProfileServiceImpl;
import com.inttra.mercury.oceanschedules.process.common.networkservices.integrationprofileformat.IntegrationProfileFormatServiceImpl;
import com.inttra.mercury.oceanschedules.process.common.networkservices.participant.NetworkParticipantServiceImpl;
import com.inttra.mercury.oceanschedules.process.common.s3.S3WorkspaceService;
import com.inttra.mercury.oceanschedules.process.outbound.config.OceanSchedulesOutboundProcessorConfiguration;
import com.inttra.mercury.oceanschedules.process.outbound.config.S3Config;
import com.inttra.mercury.oceanschedules.process.outbound.config.SparkConfig;
import com.inttra.mercury.oceanschedules.process.outbound.service.CSVWrite;
import com.inttra.mercury.oceanschedules.process.outbound.service.EdifactControlNumGenerator;
import com.inttra.mercury.oceanschedules.process.outbound.service.adapters.glv.ExportAdapterForGLV;
import mockit.Mocked;
import mockit.integration.junit4.JMockit;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.util.ArrayList;
import java.util.List;

@RunWith(JMockit.class)
public class ExportAdapterFactoryTest {

    @Mocked
    IntegrationProfileServiceImpl integrationProfileServiceImpl;

    @Mocked
    IntegrationProfileFormatServiceImpl integrationProfileFormatServiceImpl;

    @Mocked
    NetworkParticipantServiceImpl networkParticipantServiceImpl;

    @Mocked
    InformationLogger informationLogger;

    @Mocked
    S3WorkspaceService s3WorkspaceService;

    @Mocked
    SQSClient sqsClient;

    @Mocked
    CSVWrite csvWrite;

    @Mocked
    TokenResolver tokenResolver;

    @Mocked
    EdifactControlNumGenerator edifactControlNumGenerator;

    DefaultExportAdapter defaultExportAdapter;
    ExportAdapterForAgility adapterForAgility;
    ExportAdapterForCng adapterForCng;
    ExportAdapterForGLV adapterForGLV;


    @Before
    public void setup() {
        OceanSchedulesOutboundProcessorConfiguration config = createConfig();
        defaultExportAdapter = new DefaultExportAdapter(integrationProfileServiceImpl, integrationProfileFormatServiceImpl, informationLogger, config, s3WorkspaceService, sqsClient, edifactControlNumGenerator, tokenResolver);
        adapterForAgility = new ExportAdapterForAgility(integrationProfileServiceImpl, integrationProfileFormatServiceImpl, informationLogger, config, s3WorkspaceService, sqsClient, edifactControlNumGenerator, tokenResolver);
        adapterForCng = new ExportAdapterForCng(integrationProfileServiceImpl, integrationProfileFormatServiceImpl, informationLogger, config, s3WorkspaceService, sqsClient, csvWrite, edifactControlNumGenerator, tokenResolver);
        adapterForGLV = new ExportAdapterForGLV(integrationProfileServiceImpl, integrationProfileFormatServiceImpl, informationLogger, config, s3WorkspaceService, sqsClient, edifactControlNumGenerator, tokenResolver, networkParticipantServiceImpl);
    }

    private OceanSchedulesOutboundProcessorConfiguration createConfig() {
        OceanSchedulesOutboundProcessorConfiguration config = new OceanSchedulesOutboundProcessorConfiguration();
        S3Config s3Config = new S3Config();
        s3Config.setS3Bucket("inttra-int-osng-workspace");
        s3Config.setS3InputPath("os/current");
        s3Config.setS3OutputBucket("inttra-int-osng-workspace");
        s3Config.setS3OutputPath("os/outbound");
        s3Config.setS3DeltaPath("os/delta");
        s3Config.setS3TransformerBucket("inttra-int-workspace");
        s3Config.setS3LogPath("os/logs/outbound");
        config.setS3Config(s3Config);

        SparkConfig sparkConfig = new SparkConfig();
        sparkConfig.setExecutorInstances("3");
        sparkConfig.setExecutorCores("5");
        sparkConfig.setExecutorMemory("19g");
        sparkConfig.setDriverMaxResultSize("55g");
        sparkConfig.setDynamicAllocation("false");
        config.setSparkConfig(sparkConfig);

        List<ServiceDefinition> serviceDefinitions = new ArrayList<>();
        ServiceDefinition sd = new ServiceDefinition();
        sd.setName("auth");
        sd.setUri("https://api-alpha.inttra.com");
        sd.setClientId("/inttra/int/oceanschedules/admin/authclientid");
        sd.setClientSecret("/inttra/int/oceanschedules/admin/authclientsecret");
        serviceDefinitions.add(sd);


        sd = new ServiceDefinition();
        sd.setName("subscription");
        sd.setUri("https://api-alpha.inttra.com/network/subscription");
        serviceDefinitions.add(sd);

        sd = new ServiceDefinition();
        sd.setName("network-participant");
        sd.setUri("https://api-alpha.inttra.com");
        serviceDefinitions.add(sd);

        sd = new ServiceDefinition();
        sd.setName("network-participants");
        sd.setUri("https://api-alpha.inttra.com/network/reference/participants");
        serviceDefinitions.add(sd);

        sd = new ServiceDefinition();
        sd.setName("alias");
        sd.setUri("https://api-alpha.inttra.com/network/participants");
        serviceDefinitions.add(sd);

        sd = new ServiceDefinition();
        sd.setName("integrationProfileFormat");
        sd.setUri("https://api-alpha.inttra.com/network/participant/integrationProfile/format");
        serviceDefinitions.add(sd);

        sd = new ServiceDefinition();
        sd.setName("integrationProfile");
        sd.setUri("https://api-alpha.inttra.com/network/participant/integrationProfile");
        serviceDefinitions.add(sd);
        config.setServiceDefinitions(serviceDefinitions);

        EventHandlerConfig eventHandlerConfig = new EventHandlerConfig();
        eventHandlerConfig.setErrorQueueUrl("https://sqs.us-east-1.amazonaws.com/081020446316/inttra_int_sqs_os_outbound_dlq");
        config.setEventHandlerConfig(eventHandlerConfig);

        config.setInQueueUrl("https://sqs.us-east-1.amazonaws.com/081020446316/inttra_int_sqs_os_outbound");
        config.setWaitTimeSeconds(20);
        config.setMaxNumberOfMessages(1);
        config.setExitOnEmptyQueue(true);
        config.setOutQueueUrl("https://sqs.us-east-1.amazonaws.com/081020446316/inttra_int_sqs_transformer_os_inbound");
        config.setSnsTopicArn("arn:aws:sns:us-east-1:081020446316:inttra_int_sns_event");

        return config;
    }

    @Test
    public void testUnknownAdapter() {
        ExportAdapterFactory exportAdapterFactory = new ExportAdapterFactory(defaultExportAdapter, adapterForAgility, adapterForCng, adapterForGLV);
        ExportAdapter exportAdapter = exportAdapterFactory.getAdapter("UNKNOWN");
        Assert.assertEquals(exportAdapter, defaultExportAdapter);
    }

    @Test
    public void testKnownAdapter() {
        ExportAdapterFactory exportAdapterFactory = new ExportAdapterFactory(defaultExportAdapter, adapterForAgility, adapterForCng, adapterForGLV);
        ExportAdapter exportAdapter = exportAdapterFactory.getAdapter("ExportAdapterForAgility");
        Assert.assertEquals(exportAdapter, adapterForAgility);
    }
}