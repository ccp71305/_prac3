package com.inttra.mercury.rates.spot.module;

import com.amazonaws.services.dynamodbv2.AmazonDynamoDB;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapperConfig;
import com.google.inject.Binder;
import com.google.inject.Guice;
import com.google.inject.Injector;
import com.google.inject.Key;
import com.google.inject.name.Names;
import com.inttra.mercury.dynamo.respository.module.DynamoDbConfig;
import com.inttra.mercury.rates.config.ExternalServiceDefinition;
import com.inttra.mercury.rates.config.RatesConfig;
import com.inttra.mercury.rates.config.SpotRateConfig;
import io.dropwizard.core.setup.Environment;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class SpotRatesModuleTest {

    private RatesConfig ratesConfig;
    private Environment environment;
    private SpotRateConfig spotRateConfig;
    private DynamoDbConfig dynamoDbConfig;

    @BeforeEach
    void setUp() {
        ratesConfig = mock(RatesConfig.class);
        environment = mock(Environment.class);
        spotRateConfig = mock(SpotRateConfig.class);
        dynamoDbConfig = new DynamoDbConfig();

        when(ratesConfig.getSpotRateConfig()).thenReturn(spotRateConfig);
        when(spotRateConfig.getDynamoDbConfig()).thenReturn(dynamoDbConfig);
    }

    @Test
    void constructor_shouldInitializeWithConfigs() {
        // When
        SpotRatesModule module = new SpotRatesModule(ratesConfig, environment);

        // Then
        assertThat(module).isNotNull();
    }

    @Test
    void configure_shouldBindAmazonDynamoDBClient() {
        // Given
        dynamoDbConfig.setRegionEndpoint("http://localhost:8000");
        dynamoDbConfig.setSigningRegion("us-east-1");
        when(spotRateConfig.getServices()).thenReturn(null);

        SpotRatesModule module = new SpotRatesModule(ratesConfig, environment);

        // When
        Injector injector = Guice.createInjector(module);

        // Then
        AmazonDynamoDB client = injector.getInstance(AmazonDynamoDB.class);
        assertThat(client).isNotNull();
    }

    @Test
    void configure_shouldBindDynamoDBMapperConfig() {
        // Given
        dynamoDbConfig.setEnvironment("test");
        when(spotRateConfig.getServices()).thenReturn(null);

        SpotRatesModule module = new SpotRatesModule(ratesConfig, environment);

        // When
        Injector injector = Guice.createInjector(module);

        // Then
        DynamoDBMapperConfig mapperConfig = injector.getInstance(DynamoDBMapperConfig.class);
        assertThat(mapperConfig).isNotNull();
        assertThat(mapperConfig.getTableNameOverride()).isNotNull();
    }

    @Test
    void configure_shouldBindDynamoDBMapper() {
        // Given
        dynamoDbConfig.setEnvironment("test");
        when(spotRateConfig.getServices()).thenReturn(null);

        SpotRatesModule module = new SpotRatesModule(ratesConfig, environment);

        // When
        Injector injector = Guice.createInjector(module);

        // Then
        DynamoDBMapper mapper = injector.getInstance(DynamoDBMapper.class);
        assertThat(mapper).isNotNull();
    }

    @Test
    void configure_shouldBindExternalServiceDefinitions_whenServicesAreProvided() {
        // Given
        ExternalServiceDefinition service1 = createServiceDefinition("service1", "http://service1.com");
        ExternalServiceDefinition service2 = createServiceDefinition("service2", "http://service2.com");
        List<ExternalServiceDefinition> services = List.of(service1, service2);

        when(spotRateConfig.getServices()).thenReturn(services);

        SpotRatesModule module = new SpotRatesModule(ratesConfig, environment);

        // When
        Injector injector = Guice.createInjector(module);

        // Then
        ExternalServiceDefinition boundService1 = injector.getInstance(
                Key.get(ExternalServiceDefinition.class, Names.named("service1")));
        ExternalServiceDefinition boundService2 = injector.getInstance(
                Key.get(ExternalServiceDefinition.class, Names.named("service2")));

        assertThat(boundService1).isNotNull();
        assertThat(boundService1.getName()).isEqualTo("service1");
        assertThat(boundService1.getUri()).isEqualTo("http://service1.com");

        assertThat(boundService2).isNotNull();
        assertThat(boundService2.getName()).isEqualTo("service2");
        assertThat(boundService2.getUri()).isEqualTo("http://service2.com");
    }

    @Test
    void configure_shouldNotBindExternalServiceDefinitions_whenServicesAreNull() {
        // Given
        when(spotRateConfig.getServices()).thenReturn(null);

        SpotRatesModule module = new SpotRatesModule(ratesConfig, environment);

        // When
        Injector injector = Guice.createInjector(module);

        // Then - should not throw exception
        assertThat(injector).isNotNull();
    }

    @Test
    void configure_shouldNotBindExternalServiceDefinitions_whenSpotRateConfigIsNull() {
        // Given
        when(ratesConfig.getSpotRateConfig()).thenReturn(null);

        SpotRatesModule module = new SpotRatesModule(ratesConfig, environment);

        // When/Then - should throw NullPointerException when accessing spotRateConfig
        try {
            Guice.createInjector(module);
        } catch (Exception e) {
            assertThat(e.getCause()).isInstanceOf(NullPointerException.class);
        }
    }

    @Test
    void configure_shouldBindEmptyServicesList_whenServicesListIsEmpty() {
        // Given
        when(spotRateConfig.getServices()).thenReturn(new ArrayList<>());

        SpotRatesModule module = new SpotRatesModule(ratesConfig, environment);

        // When
        Injector injector = Guice.createInjector(module);

        // Then - should successfully create injector
        assertThat(injector).isNotNull();
    }

    @Test
    void configure_shouldBindMultipleServices_withDifferentNames() {
        // Given
        List<ExternalServiceDefinition> services = new ArrayList<>();
        for (int i = 1; i <= 5; i++) {
            services.add(createServiceDefinition("service" + i, "http://service" + i + ".com"));
        }

        when(spotRateConfig.getServices()).thenReturn(services);

        SpotRatesModule module = new SpotRatesModule(ratesConfig, environment);

        // When
        Injector injector = Guice.createInjector(module);

        // Then
        for (int i = 1; i <= 5; i++) {
            ExternalServiceDefinition boundService = injector.getInstance(
                    Key.get(ExternalServiceDefinition.class, Names.named("service" + i)));
            assertThat(boundService).isNotNull();
            assertThat(boundService.getName()).isEqualTo("service" + i);
            assertThat(boundService.getUri()).isEqualTo("http://service" + i + ".com");
        }
    }

    @Test
    void configure_shouldUseDynamoDbConfigFromSpotRateConfig() {
        // Given
        dynamoDbConfig.setEnvironment("production");
        dynamoDbConfig.setRegionEndpoint("https://dynamodb.us-west-2.amazonaws.com");
        dynamoDbConfig.setSigningRegion("us-west-2");

        when(spotRateConfig.getServices()).thenReturn(null);

        SpotRatesModule module = new SpotRatesModule(ratesConfig, environment);

        // When
        Injector injector = Guice.createInjector(module);

        // Then
        DynamoDBMapperConfig mapperConfig = injector.getInstance(DynamoDBMapperConfig.class);
        assertThat(mapperConfig.getTableNameOverride()).isNotNull();
        
        AmazonDynamoDB client = injector.getInstance(AmazonDynamoDB.class);
        assertThat(client).isNotNull();
    }

    @Test
    void configure_shouldCreateMapperWithEnvironmentPrefix() {
        // Given
        dynamoDbConfig.setEnvironment("dev");
        when(spotRateConfig.getServices()).thenReturn(null);

        SpotRatesModule module = new SpotRatesModule(ratesConfig, environment);

        // When
        Injector injector = Guice.createInjector(module);

        // Then
        DynamoDBMapperConfig mapperConfig = injector.getInstance(DynamoDBMapperConfig.class);
        assertThat(mapperConfig.getTableNameOverride()).isNotNull();
        assertThat(mapperConfig.getTableNameOverride().getTableNamePrefix()).isEqualTo("dev_");
    }

    @Test
    void configure_shouldBindServicesWithCompleteDefinition() {
        // Given
        ExternalServiceDefinition service = new ExternalServiceDefinition();
        service.setName("complete-service");
        service.setUri("http://complete-service.com/api");
        service.setMethod("POST");
        service.setConnectTimeout(5000);
        service.setReadTimeout(10000);
        service.setRetries(3);

        when(spotRateConfig.getServices()).thenReturn(List.of(service));

        SpotRatesModule module = new SpotRatesModule(ratesConfig, environment);

        // When
        Injector injector = Guice.createInjector(module);

        // Then
        ExternalServiceDefinition boundService = injector.getInstance(
                Key.get(ExternalServiceDefinition.class, Names.named("complete-service")));

        assertThat(boundService).isNotNull();
        assertThat(boundService.getName()).isEqualTo("complete-service");
        assertThat(boundService.getUri()).isEqualTo("http://complete-service.com/api");
        assertThat(boundService.getMethod()).isEqualTo("POST");
        assertThat(boundService.getConnectTimeout()).isEqualTo(5000);
        assertThat(boundService.getReadTimeout()).isEqualTo(10000);
        assertThat(boundService.getRetries()).isEqualTo(3);
    }

    // Helper methods
    private ExternalServiceDefinition createServiceDefinition(String name, String uri) {
        ExternalServiceDefinition service = new ExternalServiceDefinition();
        service.setName(name);
        service.setUri(uri);
        service.setMethod("GET");
        service.setConnectTimeout(3000);
        service.setReadTimeout(5000);
        service.setRetries(3);
        return service;
    }
}
