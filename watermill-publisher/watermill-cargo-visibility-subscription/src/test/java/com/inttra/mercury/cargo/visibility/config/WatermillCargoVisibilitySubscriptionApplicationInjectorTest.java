package com.inttra.mercury.cargo.visibility.config;

import com.amazonaws.services.dynamodbv2.AmazonDynamoDB;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapperConfig;
import com.amazonaws.services.s3.AmazonS3;
import com.amazonaws.services.s3.AmazonS3ClientBuilder;
import com.amazonaws.services.sns.AmazonSNS;
import com.amazonaws.services.sns.AmazonSNSClientBuilder;
import com.amazonaws.services.sqs.AmazonSQS;
import com.amazonaws.services.sqs.AmazonSQSClientBuilder;
import com.google.inject.Guice;
import com.google.inject.Injector;
import com.google.inject.Provider;
import com.inttra.mercury.cargo.visibility.dao.DynamoSupport;
import com.inttra.mercury.cargo.visibility.task.CargoVisibilitySubscriptionPublisherTask;
import com.inttra.mercury.config.ServiceDefinition;
import com.inttra.mercury.dynamo.respository.module.DynamoDbConfig;
import com.inttra.mercury.messaging.logging.EventPublisher;
import com.inttra.mercury.messaging.logging.SNSEventPublisher;
import com.inttra.mercury.messaging.sns.SNSClient;
import com.inttra.mercury.watermill.commons.config.SQSConfig;
import com.inttra.mercury.watermill.commons.sqs.DeadLetterService;
import com.inttra.mercury.watermill.commons.sqs.ListenerManager;
import com.inttra.mercury.watermill.commons.sqs.SQSClient;
import com.inttra.mercury.watermill.commons.sqs.SQSListener;
import com.inttra.mercury.watermill.commons.sqs.SQSListenerClient;
import io.dropwizard.core.setup.Environment;
import io.grpc.ManagedChannel;
import jakarta.ws.rs.client.Client;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class WatermillCargoVisibilitySubscriptionApplicationInjectorTest {

    @Mock
    private CargoVisibilitySubscriptionConfig config;

    @Mock
    private Environment environment;

    @Mock
    private SQSConfig sqsConfig;

    @Mock
    private WatermillServiceConfig watermillServiceConfig;

    @Mock
    private DynamoDbConfig dynamoDBConfig;

    @Mock
    private Provider<CargoVisibilitySubscriptionPublisherTask> taskProvider;

    @Mock
    private CargoVisibilitySubscriptionPublisherTask publisherTask;

    @Mock
    private SQSListenerClient sqsListenerClient;

    @Mock
    private SQSClient sqsClient;

    @Mock
    private SNSClient snsClient;


    private AutoCloseable closeable;

    @BeforeEach
    void setUp() {
        closeable = MockitoAnnotations.openMocks(this);

        // Setup default service definitions required by the application
        ServiceDefinition authServiceDef = mock(ServiceDefinition.class);
        when(authServiceDef.getName()).thenReturn("auth");

        ServiceDefinition participantServiceDef = mock(ServiceDefinition.class);
        when(participantServiceDef.getName()).thenReturn("network-participants");

        // Setup default mocks
        when(config.getSqsPickupConfig()).thenReturn(sqsConfig);
        when(config.getWatermillServiceConfig()).thenReturn(watermillServiceConfig);
        when(config.getDynamoDbConfig()).thenReturn(dynamoDBConfig);
        when(config.getListenerThreads()).thenReturn(2);
        when(config.getServiceDefinitions()).thenReturn(Arrays.asList(authServiceDef, participantServiceDef));
        when(config.getSnsEventTopicArn()).thenReturn("test-topic-arn");
        when(sqsConfig.getWaitTimeSeconds()).thenReturn(20);
        when(sqsConfig.getMaxNumberOfMessages()).thenReturn(10);
        when(sqsConfig.getQueueUrl()).thenReturn("https://sqs.us-east-1.amazonaws.com/123456789012/test-queue");
        when(taskProvider.get()).thenReturn(publisherTask);
    }

    @AfterEach
    void tearDown() throws Exception {
        closeable.close();
    }

    @Test
    void testInjector() {
        CargoVisibilitySubscriptionConfig testConfig = getCargoVisibilitySubscriptionConfig();

        try (MockedStatic<AmazonS3ClientBuilder> s3Builder = mockStatic(AmazonS3ClientBuilder.class);
             MockedStatic<AmazonSQSClientBuilder> sqsBuilder = mockStatic(AmazonSQSClientBuilder.class);
             MockedStatic<AmazonSNSClientBuilder> snsBuilder = mockStatic(AmazonSNSClientBuilder.class);
             MockedStatic<DynamoSupport> dynamoSupportMock = mockStatic(DynamoSupport.class);
             MockedStatic<PublisherInitializer> publisherInitializerMock = mockStatic(PublisherInitializer.class)) {

            AmazonS3 mockS3 = mock(AmazonS3.class);
            AmazonSQS mockSQS = mock(AmazonSQS.class);
            AmazonSNS mockSNS = mock(AmazonSNS.class);
            AmazonDynamoDB mockDynamoDB = mock(AmazonDynamoDB.class);
            DynamoDBMapperConfig mockMapperConfig = mock(DynamoDBMapperConfig.class);
            DynamoDBMapper mockMapper = mock(DynamoDBMapper.class);
            PublisherInitializer mockPublisherInit = mock(PublisherInitializer.class);
            ManagedChannel mockChannel = mock(ManagedChannel.class);

            s3Builder.when(AmazonS3ClientBuilder::standard).thenReturn(mock(AmazonS3ClientBuilder.class));
            s3Builder.when(() -> AmazonS3ClientBuilder.standard().build()).thenReturn(mockS3);
            sqsBuilder.when(AmazonSQSClientBuilder::standard).thenReturn(mock(AmazonSQSClientBuilder.class));
            sqsBuilder.when(() -> AmazonSQSClientBuilder.standard().build()).thenReturn(mockSQS);
            snsBuilder.when(AmazonSNSClientBuilder::standard).thenReturn(mock(AmazonSNSClientBuilder.class));
            snsBuilder.when(() -> AmazonSNSClientBuilder.standard().build()).thenReturn(mockSNS);
            dynamoSupportMock.when(() -> DynamoSupport.newClient(any())).thenReturn(mockDynamoDB);
            dynamoSupportMock.when(() -> DynamoSupport.newDynamoDBMapperConfig(any())).thenReturn(mockMapperConfig);
            dynamoSupportMock.when(() -> DynamoSupport.newMapper(any(AmazonDynamoDB.class), any(DynamoDbConfig.class), any(DynamoDBMapperConfig.class))).thenReturn(mockMapper);
            when(mockPublisherInit.initializeChannel(any())).thenReturn(mockChannel);
            publisherInitializerMock.when(PublisherInitializer::getPublisherInitSingleton).thenReturn(mockPublisherInit);

            WatermillCargoVisibilitySubscriptionApplicationInjectorWrapper moduleInjector =
                    new WatermillCargoVisibilitySubscriptionApplicationInjectorWrapper(testConfig, environment);

            Injector injector = Guice.createInjector(moduleInjector);
            assertNotNull(injector.getInstance(WatermillServiceConfig.class));
            assertNotNull(injector.getInstance(AmazonDynamoDB.class));
            assertNotNull(injector.getInstance(DynamoDBMapper.class));
        }
    }

    private CargoVisibilitySubscriptionConfig getCargoVisibilitySubscriptionConfig() {
        CargoVisibilitySubscriptionConfig testConfig = new CargoVisibilitySubscriptionConfig();

        SQSConfig sqsConfig = new SQSConfig();
        sqsConfig.setWaitTimeSeconds(20);
        sqsConfig.setMaxNumberOfMessages(10);
        sqsConfig.setQueueUrl("https://sqs.us-east-1.amazonaws.com/123456789012/test-queue");
        testConfig.setSqsPickupConfig(sqsConfig);

        WatermillServiceConfig watermillConfig = new WatermillServiceConfig();
        testConfig.setWatermillServiceConfig(watermillConfig);

        DynamoDbConfig dynamoConfig = new DynamoDbConfig();
        testConfig.setDynamoDbConfig(dynamoConfig);

        testConfig.setListenerThreads(2);
        testConfig.setSnsEventTopicArn("test-topic-arn");

        ServiceDefinition authServiceDef = new ServiceDefinition("auth", "https://api-test.inttra.com/auth");
        ServiceDefinition participantServiceDef = new ServiceDefinition("network-participants", "https://api-test.inttra.com/np");
        testConfig.setServiceDefinitions(Arrays.asList(authServiceDef, participantServiceDef));

        return testConfig;
    }

    @Test
    void constructor_shouldInitializeFieldsCorrectly() {
        // Given & When
        WatermillCargoVisibilitySubscriptionApplicationInjector newInjector =
                new WatermillCargoVisibilitySubscriptionApplicationInjector(config, environment);

        // Then
        assertThat(newInjector).isNotNull();
    }

    @Test
    void generator_shouldCreateNewInstance() {
        // When
        WatermillCargoVisibilitySubscriptionApplicationInjector generatedInjector =
                WatermillCargoVisibilitySubscriptionApplicationInjector.generator(config, environment);

        // Then
        assertThat(generatedInjector).isNotNull();
        assertThat(generatedInjector).isInstanceOf(WatermillCargoVisibilitySubscriptionApplicationInjector.class);
    }

    @Test
    void listenerManager_shouldCreateListenerManagerWithProvidedDependencies() {
        // Given
        WatermillCargoVisibilitySubscriptionApplicationInjector injector =
                new WatermillCargoVisibilitySubscriptionApplicationInjector(config, environment);
        List<SQSListener> sqsListeners = new ArrayList<>();
        sqsListeners.add(mock(SQSListener.class));
        DeadLetterService dlqService = mock(DeadLetterService.class);

        // When
        ListenerManager listenerManager = injector.listenerManager(sqsListeners, dlqService);

        // Then
        assertThat(listenerManager).isNotNull();
        assertThat(listenerManager).isInstanceOf(ListenerManager.class);
    }

    @Test
    void getSQSListener_shouldCreateMultipleSQSListenersBasedOnThreadCount() {
        // Given
        WatermillCargoVisibilitySubscriptionApplicationInjector injector =
                new WatermillCargoVisibilitySubscriptionApplicationInjector(config, environment);
        when(config.getListenerThreads()).thenReturn(3);

        // When
        List<SQSListener> listeners = injector.getSQSListener(taskProvider, sqsListenerClient);

        // Then
        assertThat(listeners).isNotNull();
        assertThat(listeners).hasSize(3);
        verify(config, times(1)).getSqsPickupConfig();
        verify(config, times(1)).getListenerThreads();
        verify(taskProvider, times(3)).get();
    }

    @Test
    void getSQSListener_shouldCreateSingleListenerWhenThreadCountIsOne() {
        // Given
        WatermillCargoVisibilitySubscriptionApplicationInjector injector =
                new WatermillCargoVisibilitySubscriptionApplicationInjector(config, environment);
        when(config.getListenerThreads()).thenReturn(1);

        // When
        List<SQSListener> listeners = injector.getSQSListener(taskProvider, sqsListenerClient);

        // Then
        assertThat(listeners).isNotNull();
        assertThat(listeners).hasSize(1);
        verify(taskProvider, times(1)).get();
    }

    @Test
    void getDLQService_shouldCreateDeadLetterServiceWithCorrectQueueUrls() {
        // Given
        WatermillCargoVisibilitySubscriptionApplicationInjector injector =
                new WatermillCargoVisibilitySubscriptionApplicationInjector(config, environment);
        String queueUrl = "https://sqs.us-east-1.amazonaws.com/123456789012/my-queue";
        when(sqsConfig.getQueueUrl()).thenReturn(queueUrl);

        // When
        DeadLetterService dlqService = injector.getDLQService(sqsListenerClient, sqsClient);

        // Then
        assertThat(dlqService).isNotNull();
        assertThat(dlqService).isInstanceOf(DeadLetterService.class);
        verify(sqsConfig, times(2)).getQueueUrl();
    }

    @Test
    void createEventPublisher_shouldCreateSNSEventPublisherWithConfig() {
        // Given
        WatermillCargoVisibilitySubscriptionApplicationInjector injector =
                new WatermillCargoVisibilitySubscriptionApplicationInjector(config, environment);
        String topicArn = "arn:aws:sns:us-east-1:123456789012:test-topic";
        when(config.getSnsEventTopicArn()).thenReturn(topicArn);

        // When
        EventPublisher eventPublisher = injector.createEventPublisher(config, snsClient);

        // Then
        assertThat(eventPublisher).isNotNull();
        assertThat(eventPublisher).isInstanceOf(SNSEventPublisher.class);
        verify(config, times(1)).getSnsEventTopicArn();
    }

    @Test
    void testConfigureWithNullServiceDefinitions() {
        when(config.getServiceDefinitions()).thenReturn(null);

        try (MockedStatic<AmazonS3ClientBuilder> s3Builder = mockStatic(AmazonS3ClientBuilder.class);
             MockedStatic<AmazonSQSClientBuilder> sqsBuilder = mockStatic(AmazonSQSClientBuilder.class);
             MockedStatic<AmazonSNSClientBuilder> snsBuilder = mockStatic(AmazonSNSClientBuilder.class);
             MockedStatic<DynamoSupport> dynamoSupportMock = mockStatic(DynamoSupport.class);
             MockedStatic<PublisherInitializer> publisherInitializerMock = mockStatic(PublisherInitializer.class)) {

            AmazonS3 mockS3 = mock(AmazonS3.class);
            AmazonSQS mockSQS = mock(AmazonSQS.class);
            AmazonSNS mockSNS = mock(AmazonSNS.class);
            AmazonDynamoDB mockDynamoDB = mock(AmazonDynamoDB.class);
            DynamoDBMapperConfig mockMapperConfig = mock(DynamoDBMapperConfig.class);
            DynamoDBMapper mockMapper = mock(DynamoDBMapper.class);
            PublisherInitializer mockPublisherInit = mock(PublisherInitializer.class);
            ManagedChannel mockChannel = mock(ManagedChannel.class);

            s3Builder.when(AmazonS3ClientBuilder::standard).thenReturn(mock(AmazonS3ClientBuilder.class));
            s3Builder.when(() -> AmazonS3ClientBuilder.standard().build()).thenReturn(mockS3);
            sqsBuilder.when(AmazonSQSClientBuilder::standard).thenReturn(mock(AmazonSQSClientBuilder.class));
            sqsBuilder.when(() -> AmazonSQSClientBuilder.standard().build()).thenReturn(mockSQS);
            snsBuilder.when(AmazonSNSClientBuilder::standard).thenReturn(mock(AmazonSNSClientBuilder.class));
            snsBuilder.when(() -> AmazonSNSClientBuilder.standard().build()).thenReturn(mockSNS);
            dynamoSupportMock.when(() -> DynamoSupport.newClient(any())).thenReturn(mockDynamoDB);
            dynamoSupportMock.when(() -> DynamoSupport.newDynamoDBMapperConfig(any())).thenReturn(mockMapperConfig);
            dynamoSupportMock.when(() -> DynamoSupport.newMapper(any(AmazonDynamoDB.class), any(DynamoDbConfig.class), any(DynamoDBMapperConfig.class))).thenReturn(mockMapper);
            when(mockPublisherInit.initializeChannel(any())).thenReturn(mockChannel);
            publisherInitializerMock.when(PublisherInitializer::getPublisherInitSingleton).thenReturn(mockPublisherInit);

            WatermillCargoVisibilitySubscriptionApplicationInjectorWrapper moduleInjector =
                    new WatermillCargoVisibilitySubscriptionApplicationInjectorWrapper(config, environment);

            // Should throw exception because required service definitions are not bound
            assertThrows(Exception.class, () -> Guice.createInjector(moduleInjector));

            verify(config, times(1)).getServiceDefinitions();
        }
    }

    @Test
    void getSQSListener_shouldUseCorrectSQSConfig() {
        // Given
        WatermillCargoVisibilitySubscriptionApplicationInjector injector =
                new WatermillCargoVisibilitySubscriptionApplicationInjector(config, environment);
        when(config.getListenerThreads()).thenReturn(2);
        when(sqsConfig.getWaitTimeSeconds()).thenReturn(30);
        when(sqsConfig.getMaxNumberOfMessages()).thenReturn(5);
        when(sqsConfig.getQueueUrl()).thenReturn("https://test-queue-url");

        // When
        List<SQSListener> listeners = injector.getSQSListener(taskProvider, sqsListenerClient);

        // Then
        assertThat(listeners).isNotNull();
        assertThat(listeners).hasSize(2);
        verify(sqsConfig, times(2)).getWaitTimeSeconds();
        verify(sqsConfig, times(4)).getMaxNumberOfMessages(); // 2 calls per listener
        verify(sqsConfig, times(2)).getQueueUrl();
    }

    @Test
    void getSQSListener_shouldHandleZeroThreads() {
        // Given
        WatermillCargoVisibilitySubscriptionApplicationInjector injector =
                new WatermillCargoVisibilitySubscriptionApplicationInjector(config, environment);
        when(config.getListenerThreads()).thenReturn(0);

        // When
        List<SQSListener> listeners = injector.getSQSListener(taskProvider, sqsListenerClient);

        // Then
        assertThat(listeners).isNotNull();
        assertThat(listeners).isEmpty();
        verify(taskProvider, times(0)).get();
    }

    private static class WatermillCargoVisibilitySubscriptionApplicationInjectorWrapper
            extends WatermillCargoVisibilitySubscriptionApplicationInjector {
        public WatermillCargoVisibilitySubscriptionApplicationInjectorWrapper(
                CargoVisibilitySubscriptionConfig applicationConfig, Environment environment) {
            super(applicationConfig, environment);
        }

        @Override
        public void configure() {
            super.configure();
            bind(Client.class).toInstance(Mockito.mock(Client.class));
        }
    }
}

