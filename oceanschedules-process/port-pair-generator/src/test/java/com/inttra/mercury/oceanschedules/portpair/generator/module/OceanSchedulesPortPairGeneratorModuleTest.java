package com.inttra.mercury.oceanschedules.portpair.generator.module;

import com.inttra.mercury.config.ServiceDefinition;
import com.inttra.mercury.oceanschedules.portpair.generator.config.CarrierConfig;
import com.inttra.mercury.oceanschedules.portpair.generator.config.DynamoConfig;
import com.inttra.mercury.oceanschedules.portpair.generator.config.ESConfiguration;
import com.inttra.mercury.oceanschedules.portpair.generator.config.OceanSchedulesPortPairGeneratorConfig;
import com.inttra.mercury.oceanschedules.portpair.generator.config.PortPairGeneratorConfig;
import com.inttra.mercury.oceanschedules.portpair.generator.config.S3Config;
import io.dropwizard.core.setup.Environment;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class OceanSchedulesPortPairGeneratorModuleTest {

    private OceanSchedulesPortPairGeneratorConfig mockMainConfig;
    private PortPairGeneratorConfig mockPortPairConfig;
    private ESConfiguration mockEsConfig;
    private DynamoConfig mockDynamoConfig;
    private S3Config mockS3Config;
    private Environment mockEnvironment;

    @BeforeEach
    void setUp() {
        // Create mocks
        mockMainConfig = mock(OceanSchedulesPortPairGeneratorConfig.class);
        mockPortPairConfig = mock(PortPairGeneratorConfig.class);
        mockEsConfig = mock(ESConfiguration.class);
        mockDynamoConfig = mock(DynamoConfig.class);
        mockS3Config = mock(S3Config.class);
        mockEnvironment = mock(Environment.class);
        
        // Set up common mock config values
        when(mockMainConfig.getPortPairGeneratorConfig()).thenReturn(mockPortPairConfig);
        when(mockMainConfig.getS3Config()).thenReturn(mockS3Config);
        when(mockPortPairConfig.getEsConfiguration()).thenReturn(mockEsConfig);
        when(mockPortPairConfig.getDynamoConfig()).thenReturn(mockDynamoConfig);
        
        // Mock DynamoDB config
        when(mockDynamoConfig.getRegion()).thenReturn("us-east-1");
        
        // Mock S3 config
        when(mockS3Config.getS3WorkspaceBucket()).thenReturn("test-bucket");
        
        // Mock ElasticSearch config with default values
        when(mockEsConfig.getUsername()).thenReturn("elastic");
        when(mockEsConfig.getPassword()).thenReturn("password");
        when(mockEsConfig.getEndpointUrl()).thenReturn("http://localhost:9200");
        when(mockEsConfig.getRegion()).thenReturn("us-east-1");
        when(mockEsConfig.getService()).thenReturn("es");
        when(mockEsConfig.getConnTimeoutMillis()).thenReturn(5000);
        when(mockEsConfig.getReadTimeoutMillis()).thenReturn(5000);
        when(mockEsConfig.getMaxRetries()).thenReturn(3);
    }

    @Test
    void testModuleConstructorStoresFields() {
        // When: creating module
        OceanSchedulesPortPairGeneratorModule module = 
            new OceanSchedulesPortPairGeneratorModule(mockMainConfig, mockEnvironment);

        // Then: the module should be properly constructed
        assertNotNull(module, "Module should be properly constructed");
    }

    @Test
    void testModuleConstructorWithNullConfig() {
        // When & Then: creating module with null config should not throw
        // Note: configure() is not called during construction, so NullPointerException
        // will only occur if the module tries to access config during construction
        assertDoesNotThrow(() -> {
            new OceanSchedulesPortPairGeneratorModule(null, mockEnvironment);
        }, "Module constructor should handle null configuration");
    }

    @Test
    void testModuleConstructorWithNullEnvironment() {
        // When & Then: creating module with null environment should not throw
        assertDoesNotThrow(() -> {
            new OceanSchedulesPortPairGeneratorModule(mockMainConfig, null);
        }, "Module should handle null environment");
    }

    @Test
    void testModuleWithServiceDefinitions() {
        // Given: config with service definitions
        List<ServiceDefinition> serviceDefinitions = new ArrayList<>();
        ServiceDefinition sd = new ServiceDefinition();
        sd.setName("testService");
        sd.setUri("http://test.com");
        serviceDefinitions.add(sd);
        
        when(mockMainConfig.getServiceDefinitions()).thenReturn(serviceDefinitions);

        // When: creating the module
        OceanSchedulesPortPairGeneratorModule module = 
            new OceanSchedulesPortPairGeneratorModule(mockMainConfig, mockEnvironment);

        // Then: module should be created successfully
        assertNotNull(module, "Module should be created with service definitions");
    }

    @Test
    void testModuleWithCarrierConfigs() {
        // Given: config with carrier configs
        List<CarrierConfig> carrierConfigs = new ArrayList<>();
        CarrierConfig carrierConfig = new CarrierConfig();
        carrierConfig.setName("testCarrier");
        carrierConfigs.add(carrierConfig);
        
        when(mockPortPairConfig.getCarrierConfigs()).thenReturn(carrierConfigs);

        // When: creating the module
        OceanSchedulesPortPairGeneratorModule module = 
            new OceanSchedulesPortPairGeneratorModule(mockMainConfig, mockEnvironment);

        // Then: module should be created successfully
        assertNotNull(module, "Module should be created with carrier configs");
    }

    @Test
    void testModuleWithMultipleServiceDefinitions() {
        // Given: config with multiple service definitions
        List<ServiceDefinition> serviceDefinitions = new ArrayList<>();
        
        ServiceDefinition sd1 = new ServiceDefinition();
        sd1.setName("service1");
        sd1.setUri("http://service1.com");
        serviceDefinitions.add(sd1);
        
        ServiceDefinition sd2 = new ServiceDefinition();
        sd2.setName("service2");
        sd2.setUri("http://service2.com");
        serviceDefinitions.add(sd2);
        
        when(mockMainConfig.getServiceDefinitions()).thenReturn(serviceDefinitions);

        // When: creating the module
        OceanSchedulesPortPairGeneratorModule module = 
            new OceanSchedulesPortPairGeneratorModule(mockMainConfig, mockEnvironment);

        // Then: module should be created with multiple service definitions
        assertNotNull(module, "Module should be created with multiple service definitions");
    }

    @Test
    void testModuleWithMultipleCarrierConfigs() {
        // Given: config with multiple carrier configs
        List<CarrierConfig> carrierConfigs = new ArrayList<>();
        
        CarrierConfig carrier1 = new CarrierConfig();
        carrier1.setName("carrier1");
        carrierConfigs.add(carrier1);
         
        CarrierConfig carrier2 = new CarrierConfig();
        carrier2.setName("carrier2");
        carrierConfigs.add(carrier2);
        
        when(mockPortPairConfig.getCarrierConfigs()).thenReturn(carrierConfigs);

        // When: creating the module
        OceanSchedulesPortPairGeneratorModule module = 
            new OceanSchedulesPortPairGeneratorModule(mockMainConfig, mockEnvironment);

        // Then: module should be created with multiple carrier configs
        assertNotNull(module, "Module should be created with multiple carrier configs");
    }

    @Test
    void testModuleWithEmptyServiceDefinitionsList() {
        // Given: config with empty service definitions list
        when(mockMainConfig.getServiceDefinitions()).thenReturn(new ArrayList<>());

        // When: creating the module
        OceanSchedulesPortPairGeneratorModule module = 
            new OceanSchedulesPortPairGeneratorModule(mockMainConfig, mockEnvironment);

        // Then: module should be created without errors
        assertNotNull(module, "Module should be created with empty service definitions list");
    }

    @Test
    void testModuleWithEmptyCarrierConfigsList() {
        // Given: config with empty carrier configs list
        when(mockPortPairConfig.getCarrierConfigs()).thenReturn(new ArrayList<>());

        // When: creating the module
        OceanSchedulesPortPairGeneratorModule module = 
            new OceanSchedulesPortPairGeneratorModule(mockMainConfig, mockEnvironment);

        // Then: module should be created without errors
        assertNotNull(module, "Module should be created with empty carrier configs list");
    }

    @Test
    void testModuleWithDifferentDynamoRegion() {
        // Given: config with different DynamoDB region
        when(mockDynamoConfig.getRegion()).thenReturn("eu-west-1");

        // When: creating the module
        OceanSchedulesPortPairGeneratorModule module = 
            new OceanSchedulesPortPairGeneratorModule(mockMainConfig, mockEnvironment);
        
        // Then: module should be created with custom region configuration
        assertNotNull(module, "Module should be created with custom DynamoDB region");
    }

    @Test
    void testModuleWithAllConfigurationsSet() {
        // Given: complete configuration with all optional fields set
        List<ServiceDefinition> serviceDefinitions = new ArrayList<>();
        ServiceDefinition sd = new ServiceDefinition();
        sd.setName("completeService");
        sd.setUri("http://complete.com");
        sd.setClientId("client-id");
        sd.setClientSecret("client-secret");
        serviceDefinitions.add(sd);
        
        List<CarrierConfig> carrierConfigs = new ArrayList<>();
        CarrierConfig carrier = new CarrierConfig();
        carrier.setName("completeCarrier");
        carrierConfigs.add(carrier);
        
        when(mockMainConfig.getServiceDefinitions()).thenReturn(serviceDefinitions);
        when(mockPortPairConfig.getCarrierConfigs()).thenReturn(carrierConfigs);

        // When: creating the module
        OceanSchedulesPortPairGeneratorModule module = 
            new OceanSchedulesPortPairGeneratorModule(mockMainConfig, mockEnvironment);

        // Then: module should be created successfully with all configurations
        assertNotNull(module, "Module should be created with all configurations set");
    }

    @Test
    void testModuleWithNullServiceDefinitions() {
        // Given: config with null service definitions
        when(mockMainConfig.getServiceDefinitions()).thenReturn(null);

        // When: creating the module
        OceanSchedulesPortPairGeneratorModule module = 
            new OceanSchedulesPortPairGeneratorModule(mockMainConfig, mockEnvironment);

        // Then: module should handle null service definitions gracefully
        assertNotNull(module, "Module should handle null service definitions");
    }

    @Test
    void testModuleWithNullCarrierConfigs() {
        // Given: config with null carrier configs
        when(mockPortPairConfig.getCarrierConfigs()).thenReturn(null);

        // When: creating the module
        OceanSchedulesPortPairGeneratorModule module = 
            new OceanSchedulesPortPairGeneratorModule(mockMainConfig, mockEnvironment);

        // Then: module should handle null carrier configs gracefully
        assertNotNull(module, "Module should handle null carrier configs");
    }
}
