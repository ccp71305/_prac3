package com.inttra.mercury.visibility.common.config;

import com.amazonaws.services.sns.AbstractAmazonSNS;
import com.amazonaws.services.sns.AmazonSNS;
import com.amazonaws.services.sns.AmazonSNSClient;
import com.amazonaws.services.sns.AmazonSNSClientBuilder;
import com.google.inject.Guice;
import com.google.inject.Injector;
import com.google.inject.Key;
import com.google.inject.binder.AnnotatedBindingBuilder;
import com.google.inject.name.Names;
import com.inttra.mercury.config.ServiceDefinition;
import com.inttra.mercury.messaging.logging.EventPublisher;
import com.inttra.mercury.messaging.sns.SNSClient;
import com.inttra.mercury.messaging.util.RandomGenerator;
import org.elasticsearch.common.network.NetworkService;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Clock;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

class VisibilityApplicationInjectorTest {

    @Spy
    static InjectorTest injectorTest = new InjectorTest();
    static Injector injector;

    @BeforeAll
    public static void setUp(){
        injector = Guice.createInjector(injectorTest);
    }

    @Test
    void configure() {
        assertNotNull(injector.getInstance(RandomGenerator.class));
        assertNotNull(injector.getInstance(Clock.class));
        assertNotNull(injector.getInstance(AbstractAmazonSNS.class));
        assertNotNull(injector.getInstance(AmazonSNSClient.class));
        assertNotNull(injector.getInstance(AmazonSNS.class));
        assertNotNull(injector.getInstance(EventPublisher.class));
        assertNotNull(injector.getInstance(Key.get(ServiceDefinition.class, Names.named("test_service"))));
    }

    private static class InjectorTest extends VisibilityApplicationInjector {
        @Override
        public void configure(){
            super.configure();
            bind(AmazonSNS.class).toInstance(AmazonSNSClientBuilder.standard().build());
            ServiceDefinition serviceDefinition = new ServiceDefinition("test_service","uri");
            bindNetworkServices(List.of(serviceDefinition));
            ESConfiguration config = new ESConfiguration();
            config.setEndpointUrl("http://localhost:9200");
            bindJestClient(config);
            bindS3();
            EventLoggingConfig eventLoggingConfig = new EventLoggingConfig();
            eventLoggingConfig.setEnabled(true);
            eventLoggingConfig.setSnsEventTopicArn("sndArn");
            createEventLoggingPublisher(new SNSClient(AmazonSNSClientBuilder.defaultClient()), eventLoggingConfig);
        }
    }
}