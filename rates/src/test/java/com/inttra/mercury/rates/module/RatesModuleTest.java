package com.inttra.mercury.rates.module;

import com.google.inject.Guice;
import com.google.inject.Injector;
import com.google.inject.Key;
import com.google.inject.name.Names;
import com.inttra.mercury.config.ServiceDefinition;
import com.inttra.mercury.rates.config.RatesConfig;
import io.dropwizard.core.setup.Environment;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class RatesModuleTest {

    private RatesConfig ratesConfig;
    private Environment environment;

    @BeforeEach
    void setUp() {
        ratesConfig = mock(RatesConfig.class);
        environment = mock(Environment.class);
    }

    @Test
    void constructor_shouldInitializeWithConfigAndEnvironment() {
        // When
        RatesModule module = new RatesModule(ratesConfig, environment);

        // Then
        assertThat(module).isNotNull();
    }

    @Test
    void configure_shouldBindRatesConfig() {
        // Given
        when(ratesConfig.getServiceDefinitions()).thenReturn(new ArrayList<>());

        RatesModule module = new RatesModule(ratesConfig, environment);

        // When
        Injector injector = Guice.createInjector(module);

        // Then
        RatesConfig boundConfig = injector.getInstance(RatesConfig.class);
        assertThat(boundConfig).isEqualTo(ratesConfig);
    }

    @Test
    void configure_shouldBindServiceDefinitions_whenProvided() {
        // Given
        ServiceDefinition service1 = createServiceDefinition("auth", "http://auth.service.com");
        ServiceDefinition service2 = createServiceDefinition("network", "http://network.service.com");
        List<ServiceDefinition> serviceDefinitions = Arrays.asList(service1, service2);

        when(ratesConfig.getServiceDefinitions()).thenReturn(serviceDefinitions);

        RatesModule module = new RatesModule(ratesConfig, environment);

        // When
        Injector injector = Guice.createInjector(module);

        // Then
        ServiceDefinition boundService1 = injector.getInstance(
                Key.get(ServiceDefinition.class, Names.named("auth")));
        ServiceDefinition boundService2 = injector.getInstance(
                Key.get(ServiceDefinition.class, Names.named("network")));

        assertThat(boundService1).isNotNull();
        assertThat(boundService1.getName()).isEqualTo("auth");
        assertThat(boundService1.getUri()).isEqualTo("http://auth.service.com");

        assertThat(boundService2).isNotNull();
        assertThat(boundService2.getName()).isEqualTo("network");
        assertThat(boundService2.getUri()).isEqualTo("http://network.service.com");
    }

    @Test
    void configure_shouldBindMultipleServiceDefinitions() {
        // Given
        List<ServiceDefinition> serviceDefinitions = new ArrayList<>();
        for (int i = 1; i <= 5; i++) {
            serviceDefinitions.add(createServiceDefinition("service" + i, "http://service" + i + ".com"));
        }

        when(ratesConfig.getServiceDefinitions()).thenReturn(serviceDefinitions);

        RatesModule module = new RatesModule(ratesConfig, environment);

        // When
        Injector injector = Guice.createInjector(module);

        // Then
        for (int i = 1; i <= 5; i++) {
            ServiceDefinition boundService = injector.getInstance(
                    Key.get(ServiceDefinition.class, Names.named("service" + i)));
            assertThat(boundService).isNotNull();
            assertThat(boundService.getName()).isEqualTo("service" + i);
            assertThat(boundService.getUri()).isEqualTo("http://service" + i + ".com");
        }
    }

    @Test
    void configure_shouldHandleEmptyServiceDefinitionsList() {
        // Given
        when(ratesConfig.getServiceDefinitions()).thenReturn(new ArrayList<>());

        RatesModule module = new RatesModule(ratesConfig, environment);

        // When
        Injector injector = Guice.createInjector(module);

        // Then
        assertThat(injector).isNotNull();
        RatesConfig boundConfig = injector.getInstance(RatesConfig.class);
        assertThat(boundConfig).isEqualTo(ratesConfig);
    }

    @Test
    void configure_shouldBindServiceDefinitionsWithCompleteDetails() {
        // Given
        ServiceDefinition service = new ServiceDefinition();
        service.setName("complete-service");
        service.setUri("http://complete.service.com/api");
        service.setClientId("client-123");
        service.setClientSecret("secret-456");
        service.setRetryCount(3);

        when(ratesConfig.getServiceDefinitions()).thenReturn(Arrays.asList(service));

        RatesModule module = new RatesModule(ratesConfig, environment);

        // When
        Injector injector = Guice.createInjector(module);

        // Then
        ServiceDefinition boundService = injector.getInstance(
                Key.get(ServiceDefinition.class, Names.named("complete-service")));

        assertThat(boundService).isNotNull();
        assertThat(boundService.getName()).isEqualTo("complete-service");
        assertThat(boundService.getUri()).isEqualTo("http://complete.service.com/api");
        assertThat(boundService.getClientId()).isEqualTo("client-123");
        assertThat(boundService.getClientSecret()).isEqualTo("secret-456");
        assertThat(boundService.getRetryCount()).isEqualTo(3);
    }

    @Test
    void configure_shouldBindServiceDefinitionsWithDifferentNames() {
        // Given
        ServiceDefinition authService = createServiceDefinition("auth", "http://auth.example.com");
        ServiceDefinition apiService = createServiceDefinition("api", "http://api.example.com");
        ServiceDefinition storageService = createServiceDefinition("storage", "http://storage.example.com");

        when(ratesConfig.getServiceDefinitions()).thenReturn(Arrays.asList(authService, apiService, storageService));

        RatesModule module = new RatesModule(ratesConfig, environment);

        // When
        Injector injector = Guice.createInjector(module);

        // Then
        ServiceDefinition boundAuth = injector.getInstance(
                Key.get(ServiceDefinition.class, Names.named("auth")));
        ServiceDefinition boundApi = injector.getInstance(
                Key.get(ServiceDefinition.class, Names.named("api")));
        ServiceDefinition boundStorage = injector.getInstance(
                Key.get(ServiceDefinition.class, Names.named("storage")));

        assertThat(boundAuth.getName()).isEqualTo("auth");
        assertThat(boundApi.getName()).isEqualTo("api");
        assertThat(boundStorage.getName()).isEqualTo("storage");
    }

    @Test
    void configure_shouldBindSingleServiceDefinition() {
        // Given
        ServiceDefinition service = createServiceDefinition("single-service", "http://single.service.com");

        when(ratesConfig.getServiceDefinitions()).thenReturn(Arrays.asList(service));

        RatesModule module = new RatesModule(ratesConfig, environment);

        // When
        Injector injector = Guice.createInjector(module);

        // Then
        ServiceDefinition boundService = injector.getInstance(
                Key.get(ServiceDefinition.class, Names.named("single-service")));

        assertThat(boundService).isNotNull();
        assertThat(boundService.getName()).isEqualTo("single-service");
        assertThat(boundService.getUri()).isEqualTo("http://single.service.com");
    }

    @Test
    void configure_shouldBindServiceDefinitionsWithHttpsUris() {
        // Given
        ServiceDefinition service1 = createServiceDefinition("secure-service", "https://secure.service.com");
        ServiceDefinition service2 = createServiceDefinition("api-service", "https://api.service.com/v1");

        when(ratesConfig.getServiceDefinitions()).thenReturn(Arrays.asList(service1, service2));

        RatesModule module = new RatesModule(ratesConfig, environment);

        // When
        Injector injector = Guice.createInjector(module);

        // Then
        ServiceDefinition boundService1 = injector.getInstance(
                Key.get(ServiceDefinition.class, Names.named("secure-service")));
        ServiceDefinition boundService2 = injector.getInstance(
                Key.get(ServiceDefinition.class, Names.named("api-service")));

        assertThat(boundService1.getUri()).isEqualTo("https://secure.service.com");
        assertThat(boundService2.getUri()).isEqualTo("https://api.service.com/v1");
    }

    @Test
    void configure_shouldBindServiceDefinitionsWithClientCredentials() {
        // Given
        ServiceDefinition service = createServiceDefinition("oauth-service", "http://oauth.service.com");
        service.setClientId("oauth-client-id");
        service.setClientSecret("oauth-client-secret");

        when(ratesConfig.getServiceDefinitions()).thenReturn(Arrays.asList(service));

        RatesModule module = new RatesModule(ratesConfig, environment);

        // When
        Injector injector = Guice.createInjector(module);

        // Then
        ServiceDefinition boundService = injector.getInstance(
                Key.get(ServiceDefinition.class, Names.named("oauth-service")));

        assertThat(boundService.getClientId()).isEqualTo("oauth-client-id");
        assertThat(boundService.getClientSecret()).isEqualTo("oauth-client-secret");
    }

    @Test
    void configure_shouldBindServiceDefinitionsWithRetryCount() {
        // Given
        ServiceDefinition service = createServiceDefinition("retry-service", "http://retry.service.com");
        service.setRetryCount(5);

        when(ratesConfig.getServiceDefinitions()).thenReturn(Arrays.asList(service));

        RatesModule module = new RatesModule(ratesConfig, environment);

        // When
        Injector injector = Guice.createInjector(module);

        // Then
        ServiceDefinition boundService = injector.getInstance(
                Key.get(ServiceDefinition.class, Names.named("retry-service")));

        assertThat(boundService.getRetryCount()).isEqualTo(5);
    }

    @Test
    void configure_shouldBindAllServiceDefinitionsIndependently() {
        // Given
        ServiceDefinition service1 = createServiceDefinition("service-a", "http://a.com");
        service1.setClientId("client-a");
        service1.setRetryCount(1);

        ServiceDefinition service2 = createServiceDefinition("service-b", "http://b.com");
        service2.setClientId("client-b");
        service2.setRetryCount(2);

        when(ratesConfig.getServiceDefinitions()).thenReturn(Arrays.asList(service1, service2));

        RatesModule module = new RatesModule(ratesConfig, environment);

        // When
        Injector injector = Guice.createInjector(module);

        // Then
        ServiceDefinition boundService1 = injector.getInstance(
                Key.get(ServiceDefinition.class, Names.named("service-a")));
        ServiceDefinition boundService2 = injector.getInstance(
                Key.get(ServiceDefinition.class, Names.named("service-b")));

        assertThat(boundService1.getClientId()).isEqualTo("client-a");
        assertThat(boundService1.getRetryCount()).isEqualTo(1);

        assertThat(boundService2.getClientId()).isEqualTo("client-b");
        assertThat(boundService2.getRetryCount()).isEqualTo(2);
    }

    // Helper method
    private ServiceDefinition createServiceDefinition(String name, String uri) {
        ServiceDefinition service = new ServiceDefinition();
        service.setName(name);
        service.setUri(uri);
        return service;
    }
}
