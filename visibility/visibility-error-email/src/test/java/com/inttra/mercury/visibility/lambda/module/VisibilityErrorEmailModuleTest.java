package com.inttra.mercury.visibility.lambda.module;

import com.google.inject.Guice;
import com.google.inject.Injector;
import com.google.inject.Key;
import com.google.inject.name.Names;
import com.inttra.mercury.config.ServiceDefinition;
import com.inttra.mercury.visibility.lambda.model.VisibilityErrorEmailConfig;
import jakarta.ws.rs.client.Client;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.mockito.Spy;

import java.time.Clock;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertNotNull;

class VisibilityErrorEmailModuleTest {

    @Spy
    static InjectorTest injectorTest = new InjectorTest(null);
    static Injector injector;

    @BeforeAll
    public static void setUp(){
        injector = Guice.createInjector(injectorTest);
    }

    @Test
    void configure() {
        assertNotNull(injector.getInstance(VisibilityErrorEmailConfig.class));
        assertNotNull(injector.getInstance(Clock.class));
        assertNotNull(injector.getInstance(Client.class));
        assertNotNull(injector.getInstance(Key.get(ServiceDefinition.class, Names.named("test_service"))));
    }


    private static class InjectorTest extends VisibilityErrorEmailModule {

        static VisibilityErrorEmailConfig config;
        static {
            config = new VisibilityErrorEmailConfig();
            ServiceDefinition serviceDef = new ServiceDefinition();
            serviceDef.setUri("http://localhost:9200");
            serviceDef.setName("test_service");
            config.setServiceDefinitions(List.of(serviceDef));
        }

        public InjectorTest(VisibilityErrorEmailConfig config) {
            super(InjectorTest.config);
        }

        @Override
        public void configure(){
            super.configure();
            bind(VisibilityErrorEmailConfig.class).toInstance(config);
            bind(Clock.class).toInstance(Clock.systemUTC());

            config.getServiceDefinitions().forEach(serviceDefinition -> {
                bind(ServiceDefinition.class)
                        .annotatedWith(Names.named(serviceDefinition.getName()))
                        .toInstance(serviceDefinition);
            });
        }
    }
}