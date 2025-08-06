package com.inttra.mercury.webbl.config;

import com.amazonaws.services.s3.AmazonS3;
import com.amazonaws.services.s3.AmazonS3ClientBuilder;
import com.amazonaws.services.sns.AmazonSNS;
import com.amazonaws.services.sns.AmazonSNSClientBuilder;
import com.amazonaws.services.sqs.AmazonSQS;
import com.amazonaws.services.sqs.AmazonSQSClientBuilder;
import com.google.inject.Guice;
import com.google.inject.Injector;
import com.google.inject.util.Modules;
import com.inttra.mercury.config.ServiceDefinition;
import com.inttra.mercury.dynamo.respository.module.DynamoDBModule;
import com.inttra.mercury.dynamo.respository.module.DynamoDbConfig;
import com.inttra.mercury.email.module.EmailSenderConfig;
import com.inttra.mercury.email.module.EmailSenderModule;
import com.inttra.mercury.email.service.EmailTemplatesLoader;
import com.inttra.mercury.messaging.logging.EventPublisher;
import com.inttra.mercury.messaging.sns.SNSClient;
import com.inttra.mercury.webbl.common.listener.SQSListener;
import com.inttra.mercury.webbl.common.messaging.SQSClient;
import com.inttra.mercury.webbl.inbound.pdf.WebBLPDFInboundProcessorTask;
import com.inttra.mercury.webbl.inbound.zip.WebBLZipInboundProcessorTask;
import com.inttra.mercury.webbl.persistence.RetryRequestMapper;
import com.inttra.mercury.webbl.persistence.WebBLMapper;
import io.dropwizard.core.setup.Environment;
import io.dropwizard.db.DataSourceFactory;
import io.dropwizard.lifecycle.setup.ExecutorServiceBuilder;
import io.dropwizard.lifecycle.setup.LifecycleEnvironment;
import io.dropwizard.util.Duration;
import jakarta.ws.rs.client.Client;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import org.mockito.Mockito;

import java.util.List;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.RejectedExecutionHandler;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.anyInt;
import static org.mockito.Mockito.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class WebBLInjectorTest {

    private WebBLConfig config;
    private Environment environment;
    private ESConfiguration esConfig;
    private AppianWayConfig appianWayConfig;
    private EmailSenderConfig emailSenderConfig;
    private ServiceDefinition serviceDefinition;

    @BeforeEach
    void setUp() {
        config = mock(WebBLConfig.class);
        environment = mock(Environment.class);
        esConfig = mock(ESConfiguration.class);
        appianWayConfig = mock(AppianWayConfig.class);
        emailSenderConfig = mock(EmailSenderConfig.class);
        serviceDefinition = mock(ServiceDefinition.class);

        when(config.getBlElasticSearchConfig()).thenReturn(esConfig);
        when(config.getAppianWayConfig()).thenReturn(appianWayConfig);
        when(config.getEmailSenderConfig()).thenReturn(emailSenderConfig);
        when(config.getSnsEventTopicArn()).thenReturn("test-topic-arn");
        when(serviceDefinition.getName()).thenReturn("testService");

        when(appianWayConfig.getWaitTimeSeconds()).thenReturn(10);
        when(appianWayConfig.getMaxNumberOfMessages()).thenReturn(5);
        when(appianWayConfig.getInZIPQueueUrl()).thenReturn("zip-queue-url");
        when(appianWayConfig.getInPDFQueueUrl()).thenReturn("pdf-queue-url");
    }

    @Test
    void testInjector() {
        WebBLConfig webBLConfig = getWebBLConfig();

        try (MockedStatic<AmazonS3ClientBuilder> s3Builder = mockStatic(AmazonS3ClientBuilder.class);
             MockedStatic<AmazonSQSClientBuilder> sqsBuilder = mockStatic(AmazonSQSClientBuilder.class);
             MockedStatic<AmazonSNSClientBuilder> snsBuilder = mockStatic(AmazonSNSClientBuilder.class)) {

            AmazonS3 mockS3 = mock(AmazonS3.class);
            AmazonSQS mockSQS = mock(AmazonSQS.class);
            AmazonSNS mockSNS = mock(AmazonSNS.class);

            s3Builder.when(AmazonS3ClientBuilder::defaultClient).thenReturn(mockS3);
            sqsBuilder.when(AmazonSQSClientBuilder::defaultClient).thenReturn(mockSQS);
            snsBuilder.when(AmazonSNSClientBuilder::defaultClient).thenReturn(mockSNS);
            WebBLInjectorWrapper moduleInjector = new WebBLInjectorWrapper(webBLConfig, environment);
            DynamoDBModule dynamoDBModule = new DynamoDBModule(mock(DynamoDbConfig.class), environment);
            InboundServiceModule inboundServiceModule = new InboundServiceModule(environment);
            OutboundServiceModule outboundServiceModule = new OutboundServiceModule(webBLConfig.getAppianWayConfig(), environment);
            EmailSenderModule emailSenderModule = new EmailSenderModule(mock(EmailSenderConfig.class), environment);
            LifecycleEnvironment lifecycleEnvironment = mock(LifecycleEnvironment.class);
            ExecutorServiceBuilder executorServiceBuilder = mock(ExecutorServiceBuilder.class);
            setExpectations(lifecycleEnvironment, executorServiceBuilder);
            Injector injector = Guice.createInjector(Modules.combine(inboundServiceModule, outboundServiceModule, emailSenderModule, moduleInjector, dynamoDBModule));
            injector.getInstance(WebBLConfig.class);
        }
    }

    private void setExpectations(LifecycleEnvironment lifecycleEnvironment, ExecutorServiceBuilder executorServiceBuilder) {
        when(environment.lifecycle()).thenReturn(lifecycleEnvironment);
        when(lifecycleEnvironment.executorService(anyString())).thenReturn(executorServiceBuilder);
        when(environment.getName()).thenReturn("test-environment");
        when(executorServiceBuilder.minThreads(anyInt())).thenReturn(executorServiceBuilder);
        when(executorServiceBuilder.maxThreads(anyInt())).thenReturn(executorServiceBuilder);
        when(executorServiceBuilder.keepAliveTime(any(Duration.class))).thenReturn(executorServiceBuilder);
        when(executorServiceBuilder.workQueue(any(BlockingQueue.class))).thenReturn(executorServiceBuilder);
        when(executorServiceBuilder.shutdownTime(any(Duration.class))).thenReturn(executorServiceBuilder);
        when(executorServiceBuilder.rejectedExecutionHandler(any(RejectedExecutionHandler.class))).thenReturn(executorServiceBuilder);
        when(executorServiceBuilder.build()).thenReturn(Mockito.mock(ExecutorService.class));
    }

    private static WebBLConfig getWebBLConfig() {
        WebBLConfig webBLConfig = new WebBLConfig();
        ESConfiguration esConfiguration = getEsConfiguration();
        webBLConfig.setBlElasticSearchConfig(esConfiguration);
        webBLConfig.setServiceDefinitions(List.of(
                new ServiceDefinition("auth", "https://api-alpha.inttra.com/auth"),
                new ServiceDefinition("subscription", "https://api-alpha.inttra.com/subscription"),
                new ServiceDefinition("blacklist-email", "https://api-alpha.inttra.com/blacklist"),
                new ServiceDefinition("integration-profile-format", "https://api-alpha.inttra.com/ipf"),
                new ServiceDefinition("network-participants", "https://api-alpha.inttra.com/np"),
                new ServiceDefinition("geography", "https://api-alpha.inttra.com/geography"),
                new ServiceDefinition("participants-alias", "https://api-alpha.inttra.com/pa")
        ));
        AppianWayConfig appianWayConfig = new AppianWayConfig();
        appianWayConfig.setNetworkDataBase(mock(DataSourceFactory.class));
        appianWayConfig.setInttraDatabase(mock(DataSourceFactory.class));
        appianWayConfig.setWaitTimeSeconds(10);
        appianWayConfig.setMaxNumberOfMessages(5);
        appianWayConfig.setInZIPQueueUrl("zip-queue-url");
        appianWayConfig.setInPDFQueueUrl("pdf-queue-url");
        webBLConfig.setAppianWayConfig(appianWayConfig);
        EmailSenderConfig emailSenderConfig = new EmailSenderConfig();
        webBLConfig.setEmailSenderConfig(emailSenderConfig);

        return webBLConfig;
    }

    private static ESConfiguration getEsConfiguration() {
        ESConfiguration esConfiguration = new ESConfiguration();
        esConfiguration.setUsername("test");
        esConfiguration.setPassword("test");
        esConfiguration.setEndpointUrl("http://localhost:9200");
        esConfiguration.setConnTimeoutMillis(1000);
        esConfiguration.setReadTimeoutMillis(1000);
        esConfiguration.setMaxRetries(3);
        esConfiguration.setIndexingEnabled(true);
        esConfiguration.setRegion("us-east-1");
        esConfiguration.setNumberOfReplicas(1);
        esConfiguration.setNumberOfShards(5);
        return esConfiguration;
    }

    @Test
    void testConfigureWithNullServiceDefinitions() {
        when(config.getServiceDefinitions()).thenReturn(null);

        try (MockedStatic<AmazonS3ClientBuilder> s3Builder = mockStatic(AmazonS3ClientBuilder.class);
             MockedStatic<AmazonSQSClientBuilder> sqsBuilder = mockStatic(AmazonSQSClientBuilder.class);
             MockedStatic<AmazonSNSClientBuilder> snsBuilder = mockStatic(AmazonSNSClientBuilder.class)) {

            AmazonS3 mockS3 = mock(AmazonS3.class);
            AmazonSQS mockSQS = mock(AmazonSQS.class);
            AmazonSNS mockSNS = mock(AmazonSNS.class);

            s3Builder.when(AmazonS3ClientBuilder::defaultClient).thenReturn(mockS3);
            sqsBuilder.when(AmazonSQSClientBuilder::defaultClient).thenReturn(mockSQS);
            snsBuilder.when(AmazonSNSClientBuilder::defaultClient).thenReturn(mockSNS);

            WebBLInjector moduleInjector = spy(new WebBLInjector(config, environment));
            assertThrows(Exception.class, () -> Guice.createInjector(moduleInjector));

            verify(config).getServiceDefinitions();
            verify(serviceDefinition, never()).getName();
        }
    }

    @Test
    void testProvideSqsListenerForZipFiles() {
        SQSClient sqsClient = mock(SQSClient.class);
        WebBLZipInboundProcessorTask processorTask = mock(WebBLZipInboundProcessorTask.class);

        WebBLInjector moduleInjector = new WebBLInjector(config, environment);
        SQSListener listener = moduleInjector.provideSqsListenerForZipFiles(sqsClient, processorTask);

        assertNotNull(listener);
        verify(appianWayConfig).getWaitTimeSeconds();
        verify(appianWayConfig).getMaxNumberOfMessages();
        verify(appianWayConfig).getInZIPQueueUrl();
    }

    @Test
    void testProvideSqsListenerForPDFFiles() {
        SQSClient sqsClient = mock(SQSClient.class);
        WebBLPDFInboundProcessorTask processorTask = mock(WebBLPDFInboundProcessorTask.class);

        WebBLInjector moduleInjector = new WebBLInjector(config, environment);
        SQSListener listener = moduleInjector.provideSqsListenerForPDFFiles(sqsClient, processorTask);

        assertNotNull(listener);
        verify(appianWayConfig).getWaitTimeSeconds();
        verify(appianWayConfig).getMaxNumberOfMessages();
        verify(appianWayConfig).getInPDFQueueUrl();
    }

    @Test
    void testCreateEventPublisher() {
        SNSClient snsClient = mock(SNSClient.class);

        WebBLInjector moduleInjector = new WebBLInjector(config, environment);
        EventPublisher publisher = moduleInjector.createEventPublisher(config, snsClient);

        assertNotNull(publisher);
        verify(config).getSnsEventTopicArn();
    }

    @Test
    void testCreateEmailTemplateLoader() {
        WebBLInjector moduleInjector = new WebBLInjector(config, environment);
        EmailTemplatesLoader templateLoader = moduleInjector.createEmailTemplateLoader();

        assertNotNull(templateLoader);
    }

    private static class WebBLInjectorWrapper extends WebBLInjector {
        public WebBLInjectorWrapper(WebBLConfig applicationConfig, Environment environment) {
            super(applicationConfig, environment);
        }

        @Override
        public void configure() {
            super.configure();
            bind(Client.class).toInstance(Mockito.mock(Client.class));
            bind(RetryRequestMapper.class).toInstance(Mockito.mock(RetryRequestMapper.class));
            bind(WebBLMapper.class).toInstance(Mockito.mock(WebBLMapper.class));
        }
    }
}