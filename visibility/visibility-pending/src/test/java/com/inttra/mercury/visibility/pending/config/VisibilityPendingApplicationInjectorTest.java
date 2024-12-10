package com.inttra.mercury.visibility.pending.config;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapperConfig;
import com.amazonaws.services.sns.AmazonSNS;
import com.amazonaws.services.sns.AmazonSNSClientBuilder;
import com.amazonaws.services.sqs.AmazonSQS;
import com.google.inject.Guice;
import com.google.inject.Injector;
import com.inttra.mercury.config.ServiceDefinition;
import com.inttra.mercury.messaging.sns.SNSClient;
import com.inttra.mercury.messaging.sqs.SQSClient;
import com.inttra.mercury.visibility.common.config.ESConfiguration;
import com.inttra.mercury.visibility.common.config.EventLoggingConfig;
import com.inttra.mercury.visibility.common.config.SQSConfig;
import com.inttra.mercury.visibility.common.config.ThreadPoolConfig;
import com.inttra.mercury.visibility.pending.processor.PendingSqsProcessor;
import io.dropwizard.core.setup.Environment;
import jakarta.ws.rs.client.Client;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertNotNull;

@ExtendWith(MockitoExtension.class)
class VisibilityPendingApplicationInjectorTest {

    private static VisibilityPendingApplicationConfig applicationConfig;

    @Mock
    Environment environment;

    static ESConfiguration esConfiguration;


    @BeforeAll
    public static void setUp(){
        applicationConfig = new VisibilityPendingApplicationConfig();
        esConfiguration = new ESConfiguration();
        esConfiguration.setEndpointUrl("http://localhost:9200");
        esConfiguration.setConnTimeoutMillis(10);
        esConfiguration.setReadTimeoutMillis(10);
        esConfiguration.setPassword("password");
        esConfiguration.setUsername("username");
        esConfiguration.setMaxRetries(3);
        esConfiguration.setIndexingEnabled(true);
        esConfiguration.setRegion("es-east");
        esConfiguration.setNumberOfReplicas(1);
        esConfiguration.setNumberOfShards(23);
        applicationConfig.setEsConfiguration(esConfiguration);
        applicationConfig.setEventLoggingConfig(new EventLoggingConfig());
        applicationConfig.setPendingProcessorConfig(new PendingProcessorConfig());
        ThreadPoolConfig threadPoolConfig = new ThreadPoolConfig();
        threadPoolConfig.setThreads(1);
        threadPoolConfig.setMaximumTasks(1);
        PendingProcessorConfig pendingProcessorConfig = new PendingProcessorConfig();
        pendingProcessorConfig.setSqsThreadPoolConfig(threadPoolConfig);
        pendingProcessorConfig.setOutboundSqsConfig(new SQSConfig());
        applicationConfig.setPendingProcessorConfig(pendingProcessorConfig);
    }

    @Test
    void testInstanceInjection() {
        VisibilityPendingApplicationInjectorWrapper visibilityInjector = new VisibilityPendingApplicationInjectorWrapper(applicationConfig, environment);
        Injector injector = Guice.createInjector(visibilityInjector);
        assertNotNull(injector.getInstance(EventLoggingConfig.class));
        assertNotNull(injector.getInstance(PendingProcessorConfig.class));
        assertNotNull(injector.getInstance(PendingSqsProcessor.class));

        VisibilityPendingApplicationInjector visibilityPendingApplicationInjector = VisibilityPendingApplicationInjector.generator(applicationConfig, environment);
        assertNotNull(visibilityPendingApplicationInjector);
    }

    private static class VisibilityPendingApplicationInjectorWrapper extends VisibilityPendingApplicationInjector {

        public VisibilityPendingApplicationInjectorWrapper(VisibilityPendingApplicationConfig applicationConfig, Environment environment) {
            super(applicationConfig, environment);
        }

        @Override
        public void configure(){
            super.configure();
            bind(AmazonSNS.class).toInstance(AmazonSNSClientBuilder.standard().build());
            ServiceDefinition auth = new ServiceDefinition("auth","uri");
            ServiceDefinition geography = new ServiceDefinition("geography","uri");
            ServiceDefinition geography_aliaS = new ServiceDefinition("geography-alias","uri");
            ServiceDefinition np = new ServiceDefinition("network-participants","uri");
            ServiceDefinition pa = new ServiceDefinition("participants-alias","uri");
            ServiceDefinition rdc = new ServiceDefinition("reference-data-containertype","uri");
            ServiceDefinition se = new ServiceDefinition("statusEventCode","uri");
            ServiceDefinition subscription = new ServiceDefinition("subscription","uri");
            ServiceDefinition format = new ServiceDefinition("format","uri");
            ServiceDefinition ipf = new ServiceDefinition("integrationProfileFormat","uri");

            bindNetworkServices(List.of(auth, geography, geography_aliaS, np, pa, rdc, se, subscription, format, ipf));
            ESConfiguration config = new ESConfiguration();
            config.setEndpointUrl("http://localhost:9200");
            bindS3();
            EventLoggingConfig eventLoggingConfig = new EventLoggingConfig();
            eventLoggingConfig.setEnabled(true);
            eventLoggingConfig.setSnsEventTopicArn("sndArn");
            createEventLoggingPublisher(new SNSClient(AmazonSNSClientBuilder.defaultClient()), eventLoggingConfig);
            bind(AmazonSQS.class).toInstance(Mockito.mock(AmazonSQS.class));
            bind(SQSClient.class).toInstance(Mockito.mock(SQSClient.class));
            bind(DynamoDBMapper.class).toInstance(Mockito.mock(DynamoDBMapper.class));
            bind(DynamoDBMapperConfig.class).toInstance(Mockito.mock(DynamoDBMapperConfig.class));
            bind(Client.class).toInstance(Mockito.mock(Client.class));
        }
    }
}