package com.inttra.mercury.oceanschedules.process.aggregator.module;

import com.amazonaws.services.s3.AmazonS3;
import com.amazonaws.services.sns.AmazonSNS;
import com.amazonaws.services.sqs.AmazonSQS;
import com.google.inject.Guice;
import com.google.inject.Injector;
import com.google.inject.Key;
import com.google.inject.name.Names;
import com.inttra.mercury.config.ServiceDefinition;
import com.inttra.mercury.oceanschedules.process.aggregator.config.AwsConfig;
import com.inttra.mercury.oceanschedules.process.aggregator.config.ESConfiguration;
import com.inttra.mercury.oceanschedules.process.aggregator.config.OceanSchedulesAggregatorConfig;
import com.inttra.mercury.oceanschedules.process.aggregator.config.S3Config;
import com.inttra.mercury.oceanschedules.process.aggregator.config.SparkConfig;
import com.inttra.mercury.oceanschedules.process.aggregator.task.SchedulesAggregatorTask;
import com.inttra.mercury.oceanschedules.process.common.eventhandler.EventHandlerConfig;
import com.inttra.mercury.oceanschedules.process.common.eventhandler.exception.ExceptionEventHandler;
import com.inttra.mercury.oceanschedules.process.common.eventhandler.exception.QueueExceptionEventHandler;
import com.inttra.mercury.oceanschedules.process.common.eventhandler.logging.EventPublisher;
import com.inttra.mercury.oceanschedules.process.common.listener.Listener;
import com.inttra.mercury.oceanschedules.process.common.listener.SQSListener;
import com.inttra.mercury.oceanschedules.process.common.messaging.MessageSender;
import com.inttra.mercury.oceanschedules.process.common.messaging.SQSClient;
import jakarta.ws.rs.client.Client;
import org.elasticsearch.client.RestHighLevelClient;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class SchedulesAggregatorModuleTest {

    private OceanSchedulesAggregatorConfig config;
    private SchedulesAggregatorModule module;

    @BeforeEach
    void setUp() {
        config = createValidConfig();
        module = new SchedulesAggregatorModule(config);
    }

    @Test
    void testModuleCreation() {
        // Arrange & Act
        SchedulesAggregatorModule module = new SchedulesAggregatorModule(config);

        // Assert
        assertNotNull(module);
    }

    @Test
    void testAmazonSQSBinding() {
        // Arrange
        Injector injector = Guice.createInjector(module);

        // Act
        AmazonSQS sqs = injector.getInstance(AmazonSQS.class);

        // Assert
        assertNotNull(sqs);
    }

    @Test
    void testAmazonS3Binding() {
        // Arrange
        Injector injector = Guice.createInjector(module);

        // Act
        AmazonS3 s3 = injector.getInstance(AmazonS3.class);

        // Assert
        assertNotNull(s3);
    }

    @Test
    void testAmazonSNSBinding() {
        // Arrange
        Injector injector = Guice.createInjector(module);

        // Act
        AmazonSNS sns = injector.getInstance(AmazonSNS.class);

        // Assert
        assertNotNull(sns);
    }

    @Test
    void testOceanSchedulesAggregatorConfigBinding() {
        // Arrange
        Injector injector = Guice.createInjector(module);

        // Act
        OceanSchedulesAggregatorConfig boundConfig = injector.getInstance(OceanSchedulesAggregatorConfig.class);

        // Assert
        assertNotNull(boundConfig);
        assertSame(config, boundConfig);
    }

    @Test
    void testClientBinding() {
        // Arrange
        Injector injector = Guice.createInjector(module);

        // Act
        Client client = injector.getInstance(Client.class);

        // Assert
        assertNotNull(client);
    }

    @Test
    void testEventHandlerConfigBinding() {
        // Arrange
        Injector injector = Guice.createInjector(module);

        // Act
        EventHandlerConfig eventHandlerConfig = injector.getInstance(EventHandlerConfig.class);

        // Assert
        assertNotNull(eventHandlerConfig);
        assertSame(config.getEventHandlerConfig(), eventHandlerConfig);
    }

    @Test
    void testExceptionEventHandlerBinding() {
        // Arrange
        Injector injector = Guice.createInjector(module);

        // Act
        ExceptionEventHandler handler = injector.getInstance(ExceptionEventHandler.class);

        // Assert
        assertNotNull(handler);
        assertTrue(handler instanceof QueueExceptionEventHandler);
    }

    @Test
    void testMessageSenderBinding() {
        // Arrange
        Injector injector = Guice.createInjector(module);

        // Act
        MessageSender sender = injector.getInstance(MessageSender.class);

        // Assert
        assertNotNull(sender);
        assertTrue(sender instanceof SQSClient);
    }

    @Test
    void testListenerBinding() {
        // Arrange
        Injector injector = Guice.createInjector(module);

        // Act
        Listener listener = injector.getInstance(Listener.class);

        // Assert
        assertNotNull(listener);
        assertTrue(listener instanceof SQSListener);
    }

    @Test
    void testClockBinding() {
        // Arrange
        Injector injector = Guice.createInjector(module);

        // Act
        Clock clock = injector.getInstance(Clock.class);

        // Assert
        assertNotNull(clock);
        assertEquals(Clock.systemUTC().getZone(), clock.getZone());
    }

    @Test
    void testRestHighLevelClientBinding() {
        // Arrange
        Injector injector = Guice.createInjector(module);

        // Act
        RestHighLevelClient client = injector.getInstance(RestHighLevelClient.class);

        // Assert
        assertNotNull(client);
    }

    @Test
    void testServiceDefinitionBinding() {
        // Arrange
        ServiceDefinition serviceDef = new ServiceDefinition();
        serviceDef.setName("test-service");
        serviceDef.setUri("http://test-service");
        
        config.getServiceDefinitions().add(serviceDef);
        
        SchedulesAggregatorModule moduleWithService = new SchedulesAggregatorModule(config);
        Injector injector = Guice.createInjector(moduleWithService);

        // Act
        ServiceDefinition boundService = injector.getInstance(
                Key.get(ServiceDefinition.class, Names.named("test-service")));

        // Assert
        assertNotNull(boundService);
        assertEquals("test-service", boundService.getName());
    }

    @Test
    void testMultipleServiceDefinitionsBinding() {
        // Arrange
        ServiceDefinition service1 = new ServiceDefinition();
        service1.setName("service-1");
        service1.setUri("http://service-1");
        
        ServiceDefinition service2 = new ServiceDefinition();
        service2.setName("service-2");
        service2.setUri("http://service-2");
        
        config.getServiceDefinitions().add(service1);
        config.getServiceDefinitions().add(service2);
        
        SchedulesAggregatorModule moduleWithServices = new SchedulesAggregatorModule(config);
        Injector injector = Guice.createInjector(moduleWithServices);

        // Act
        ServiceDefinition boundService1 = injector.getInstance(
                Key.get(ServiceDefinition.class, Names.named("service-1")));
        ServiceDefinition boundService2 = injector.getInstance(
                Key.get(ServiceDefinition.class, Names.named("service-2")));

        // Assert
        assertNotNull(boundService1);
        assertNotNull(boundService2);
        assertEquals("service-1", boundService1.getName());
        assertEquals("service-2", boundService2.getName());
    }

    @Test
    void testEventPublisherProvider() {
        // Arrange
        Injector injector = Guice.createInjector(module);

        // Act
        EventPublisher publisher = injector.getInstance(EventPublisher.class);

        // Assert
        assertNotNull(publisher);
    }

    @Test
    void testEventPublisherIsSingleton() {
        // Arrange
        Injector injector = Guice.createInjector(module);

        // Act
        EventPublisher publisher1 = injector.getInstance(EventPublisher.class);
        EventPublisher publisher2 = injector.getInstance(EventPublisher.class);

        // Assert
        assertSame(publisher1, publisher2, "EventPublisher should be a singleton");
    }

    @Test
    void testSQSListenerIsSingleton() {
        // Arrange
        Injector injector = Guice.createInjector(module);

        // Act
        SQSListener listener1 = injector.getInstance(SQSListener.class);
        SQSListener listener2 = injector.getInstance(SQSListener.class);

        // Assert
        assertSame(listener1, listener2, "SQSListener should be a singleton");
    }

    @Test
    void testModuleWithNullESConfiguration() {
        // Arrange
        config.setEsConfiguration(null);
        SchedulesAggregatorModule moduleWithNullES = new SchedulesAggregatorModule(config);

        // Act & Assert
        // RestHighLevelClient creation will fail with null ES config
        assertThrows(com.google.inject.CreationException.class, 
            () -> Guice.createInjector(moduleWithNullES));
    }

    @Test
    void testModuleWithEmptyServiceDefinitions() {
        // Arrange
        // Even with "empty" concept, we need the required service definitions for DI to work
        // This tests that the module can handle a minimal set of service definitions
        List<ServiceDefinition> minimalServices = new ArrayList<>();
        
        // Add only the required services
        ServiceDefinition authService = new ServiceDefinition("auth", "http://auth");
        ServiceDefinition msgRegService = new ServiceDefinition("message-register", "http://msg-reg");
        ServiceDefinition osAggService = new ServiceDefinition("os-aggregator-process", "http://os-agg");
        ServiceDefinition osLoaderService = new ServiceDefinition("os-loader-process", "http://os-loader");
        ServiceDefinition osOutboundService = new ServiceDefinition("os-outbound-process", "http://os-outbound");
        
        minimalServices.add(authService);
        minimalServices.add(msgRegService);
        minimalServices.add(osAggService);
        minimalServices.add(osLoaderService);
        minimalServices.add(osOutboundService);
        
        config.setServiceDefinitions(minimalServices);
        SchedulesAggregatorModule moduleWithMinimal = new SchedulesAggregatorModule(config);
        
        // Act
        Injector injector = Guice.createInjector(moduleWithMinimal);

        // Assert
        assertNotNull(injector);
    }

    @Test
    void testAllBindingsAreAccessible() {
        // Arrange
        Injector injector = Guice.createInjector(module);

        // Act & Assert - verify all bindings are accessible
        assertNotNull(injector.getInstance(AmazonSQS.class));
        assertNotNull(injector.getInstance(AmazonS3.class));
        assertNotNull(injector.getInstance(AmazonSNS.class));
        assertNotNull(injector.getInstance(OceanSchedulesAggregatorConfig.class));
        assertNotNull(injector.getInstance(Client.class));
        assertNotNull(injector.getInstance(EventHandlerConfig.class));
        assertNotNull(injector.getInstance(ExceptionEventHandler.class));
        assertNotNull(injector.getInstance(MessageSender.class));
        assertNotNull(injector.getInstance(Listener.class));
        assertNotNull(injector.getInstance(Clock.class));
        assertNotNull(injector.getInstance(RestHighLevelClient.class));
        assertNotNull(injector.getInstance(EventPublisher.class));
        assertNotNull(injector.getInstance(SQSListener.class));
    }

    private OceanSchedulesAggregatorConfig createValidConfig() {
        OceanSchedulesAggregatorConfig config = new OceanSchedulesAggregatorConfig();
        
        List<ServiceDefinition> serviceDefinitions = new ArrayList<>();
        
        // Add required service definitions that Guice expects
        ServiceDefinition authService = new ServiceDefinition();
        authService.setName("auth");
        authService.setUri("http://auth-service");
        serviceDefinitions.add(authService);
        
        ServiceDefinition messageRegisterService = new ServiceDefinition();
        messageRegisterService.setName("message-register");
        messageRegisterService.setUri("http://message-register-service");
        serviceDefinitions.add(messageRegisterService);
        
        ServiceDefinition osAggregatorService = new ServiceDefinition();
        osAggregatorService.setName("os-aggregator-process");
        osAggregatorService.setUri("http://os-aggregator-process");
        serviceDefinitions.add(osAggregatorService);
        
        ServiceDefinition osLoaderService = new ServiceDefinition();
        osLoaderService.setName("os-loader-process");
        osLoaderService.setUri("http://os-loader-process");
        serviceDefinitions.add(osLoaderService);
        
        ServiceDefinition osOutboundService = new ServiceDefinition();
        osOutboundService.setName("os-outbound-process");
        osOutboundService.setUri("http://os-outbound-process");
        serviceDefinitions.add(osOutboundService);
        
        config.setServiceDefinitions(serviceDefinitions);
        
        S3Config s3Config = new S3Config();
        s3Config.setS3WorkspaceBucket("valid-bucket");
        s3Config.setCarrierCurrentPath("current/path");
        s3Config.setCarrierFullPath("full/path");
        s3Config.setCarrierDeltaPath("delta/path");
        config.setS3Config(s3Config);
        
        AwsConfig awsConfig = new AwsConfig();
        awsConfig.setRegion("us-east-1");
        awsConfig.setOsLoaderQueueUrl("https://sqs.us-east-1.amazonaws.com/123456789/queue");
        awsConfig.setDynamoSegments(10);
        awsConfig.setWaitTimeSeconds(20);
        awsConfig.setMaxNumberOfMessages(10);
        awsConfig.setInQueueUrl("https://sqs.us-east-1.amazonaws.com/123456789/in-queue");
        awsConfig.setExitOnEmptyQueue(false);
        awsConfig.setSnsTopicArn("arn:aws:sns:us-east-1:123456789:topic");
        awsConfig.setComponentName("aggregator");
        config.setAwsConfig(awsConfig);
        
        SparkConfig sparkConfig = new SparkConfig();
        sparkConfig.setDebugMaxToStringFields("100");
        sparkConfig.setDriverMaxResultSize("2g");
        sparkConfig.setDriverMemory("4g");
        sparkConfig.setExecutorMemory("8g");
        sparkConfig.setHadoopFsS3aAttemptsMaximum("10");
        sparkConfig.setHadoopFsS3aFastUpload("true");
        sparkConfig.setHadoopValidateOutputSpecs("false");
        sparkConfig.setKryoserializerBuffer("128m");
        sparkConfig.setExecutorInstance("2");
        sparkConfig.setExecutorCores("4");
        sparkConfig.setOutputPartitionCount(10);
        config.setSparkConfig(sparkConfig);
        
        EventHandlerConfig eventHandlerConfig = new EventHandlerConfig();
        config.setEventHandlerConfig(eventHandlerConfig);
        
        ESConfiguration esConfiguration = new ESConfiguration();
        esConfiguration.setService("es");
        esConfiguration.setRegion("us-east-1");
        esConfiguration.setEndpointUrl("https://search-domain.us-east-1.es.amazonaws.com");
        config.setEsConfiguration(esConfiguration);
        
        return config;
    }
}
