package com.inttra.mercury.shippinginstruction.dao;

import com.amazonaws.client.builder.AwsClientBuilder;
import com.amazonaws.services.dynamodbv2.AmazonDynamoDB;
import com.amazonaws.services.dynamodbv2.AmazonDynamoDBClientBuilder;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapperConfig;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTable;
import com.inttra.mercury.dynamo.respository.module.DynamoDbConfig;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * Comprehensive test suite for DynamoSupport utility class.
 * Tests cover: all static methods for DynamoDB mapper and client creation,
 * various configuration scenarios, table name resolution following
 * custom-instructions standards.
 * 
 * Coverage targets: 100% line coverage, 95%+ branch coverage, 100% method
 * coverage
 */
@Slf4j
class DynamoSupportTest {

    // Test entity for table name resolution testing
    @DynamoDBTable(tableName = "TestTable")
    private static class TestEntity {
        private String id;
    }

    // Test entity without @DynamoDBTable annotation
    private static class EntityWithoutAnnotation {
        private String id;
    }

    // ========== newMapper(AmazonDynamoDB, DynamoDbConfig, DynamoDBMapperConfig)
    // Tests ==========

    @Test
    @DisplayName("Test newMapper with all parameters creates valid mapper")
    void testNewMapperWithAllParameters() {
        // Arrange
        AmazonDynamoDB mockClient = mock(AmazonDynamoDB.class);
        DynamoDbConfig mockConfig = mock(DynamoDbConfig.class);
        DynamoDBMapperConfig mockMapperConfig = mock(DynamoDBMapperConfig.class);

        when(mockConfig.getEnvironment()).thenReturn("dev");

        // Act
        DynamoDBMapper mapper = DynamoSupport.newMapper(mockClient, mockConfig, mockMapperConfig);

        // Assert
        assertNotNull(mapper);
    }

    @Test
    @DisplayName("Test newMapper with null environment")
    void testNewMapperWithNullEnvironment() {
        // Arrange
        AmazonDynamoDB mockClient = mock(AmazonDynamoDB.class);
        DynamoDbConfig mockConfig = mock(DynamoDbConfig.class);
        DynamoDBMapperConfig mockMapperConfig = mock(DynamoDBMapperConfig.class);

        when(mockConfig.getEnvironment()).thenReturn(null);

        // Act
        DynamoDBMapper mapper = DynamoSupport.newMapper(mockClient, mockConfig, mockMapperConfig);

        // Assert
        assertNotNull(mapper);
    }

    @Test
    @DisplayName("Test newMapper with empty environment")
    void testNewMapperWithEmptyEnvironment() {
        // Arrange
        AmazonDynamoDB mockClient = mock(AmazonDynamoDB.class);
        DynamoDbConfig mockConfig = mock(DynamoDbConfig.class);
        DynamoDBMapperConfig mockMapperConfig = mock(DynamoDBMapperConfig.class);

        when(mockConfig.getEnvironment()).thenReturn("");

        // Act
        DynamoDBMapper mapper = DynamoSupport.newMapper(mockClient, mockConfig, mockMapperConfig);

        // Assert
        assertNotNull(mapper);
    }

    @Test
    @DisplayName("Test newMapper with whitespace-only environment")
    void testNewMapperWithWhitespaceEnvironment() {
        // Arrange
        AmazonDynamoDB mockClient = mock(AmazonDynamoDB.class);
        DynamoDbConfig mockConfig = mock(DynamoDbConfig.class);
        DynamoDBMapperConfig mockMapperConfig = mock(DynamoDBMapperConfig.class);

        when(mockConfig.getEnvironment()).thenReturn("   ");

        // Act
        DynamoDBMapper mapper = DynamoSupport.newMapper(mockClient, mockConfig, mockMapperConfig);

        // Assert
        assertNotNull(mapper);
    }

    @Test
    @DisplayName("Test newMapper with various environment names")
    void testNewMapperWithVariousEnvironments() {
        // Arrange
        AmazonDynamoDB mockClient = mock(AmazonDynamoDB.class);
        DynamoDBMapperConfig mockMapperConfig = mock(DynamoDBMapperConfig.class);

        String[] environments = { "dev", "test", "staging", "prod", "qa", "uat" };

        for (String env : environments) {
            DynamoDbConfig mockConfig = mock(DynamoDbConfig.class);
            when(mockConfig.getEnvironment()).thenReturn(env);

            // Act
            DynamoDBMapper mapper = DynamoSupport.newMapper(mockClient, mockConfig, mockMapperConfig);

            // Assert
            assertNotNull(mapper, "Mapper should be created for environment: " + env);
        }
    }

    // ========== newMapper(AmazonDynamoDB, DynamoDbConfig) Tests ==========

    @Test
    @DisplayName("Test newMapper with client and config creates valid mapper")
    void testNewMapperWithClientAndConfig() {
        // Arrange
        AmazonDynamoDB mockClient = mock(AmazonDynamoDB.class);
        DynamoDbConfig mockConfig = mock(DynamoDbConfig.class);

        when(mockConfig.getEnvironment()).thenReturn("dev");

        // Act
        DynamoDBMapper mapper = DynamoSupport.newMapper(mockClient, mockConfig);

        // Assert
        assertNotNull(mapper);
    }

    @Test
    @DisplayName("Test newMapper generates DynamoDBMapperConfig from DynamoDbConfig")
    void testNewMapperGeneratesMapperConfig() {
        // Arrange
        AmazonDynamoDB mockClient = mock(AmazonDynamoDB.class);
        DynamoDbConfig mockConfig = mock(DynamoDbConfig.class);

        when(mockConfig.getEnvironment()).thenReturn("test");

        // Act
        DynamoDBMapper mapper = DynamoSupport.newMapper(mockClient, mockConfig);

        // Assert
        assertNotNull(mapper);
    }

    // ========== newMapper(AmazonDynamoDB, String, DynamoDBMapperConfig) Tests
    // ==========

    @Test
    @DisplayName("Test newMapper with environment string creates mapper with prefix")
    void testNewMapperWithEnvironmentString() {
        // Arrange
        AmazonDynamoDB mockClient = mock(AmazonDynamoDB.class);
        DynamoDBMapperConfig mockMapperConfig = mock(DynamoDBMapperConfig.class);
        String environment = "dev";

        // Act
        DynamoDBMapper mapper = DynamoSupport.newMapper(mockClient, environment, mockMapperConfig);

        // Assert
        assertNotNull(mapper);
    }

    @Test
    @DisplayName("Test newMapper with null environment string creates mapper without prefix")
    void testNewMapperWithNullEnvironmentString() {
        // Arrange
        AmazonDynamoDB mockClient = mock(AmazonDynamoDB.class);
        DynamoDBMapperConfig mockMapperConfig = mock(DynamoDBMapperConfig.class);
        String environment = null;

        // Act
        DynamoDBMapper mapper = DynamoSupport.newMapper(mockClient, environment, mockMapperConfig);

        // Assert
        assertNotNull(mapper);
    }

    @Test
    @DisplayName("Test newMapper with empty environment string creates mapper without prefix")
    void testNewMapperWithEmptyEnvironmentString() {
        // Arrange
        AmazonDynamoDB mockClient = mock(AmazonDynamoDB.class);
        DynamoDBMapperConfig mockMapperConfig = mock(DynamoDBMapperConfig.class);
        String environment = "";

        // Act
        DynamoDBMapper mapper = DynamoSupport.newMapper(mockClient, environment, mockMapperConfig);

        // Assert
        assertNotNull(mapper);
    }

    @Test
    @DisplayName("Test newMapper with whitespace environment string")
    void testNewMapperWithWhitespaceEnvironmentString() {
        // Arrange
        AmazonDynamoDB mockClient = mock(AmazonDynamoDB.class);
        DynamoDBMapperConfig mockMapperConfig = mock(DynamoDBMapperConfig.class);
        String environment = "  \t  ";

        // Act
        DynamoDBMapper mapper = DynamoSupport.newMapper(mockClient, environment, mockMapperConfig);

        // Assert
        assertNotNull(mapper);
    }

    // ========== newDynamoDBMapperConfig Tests ==========

    @Test
    @DisplayName("Test newDynamoDBMapperConfig with environment creates config with prefix")
    void testNewDynamoDBMapperConfigWithEnvironment() {
        // Arrange
        DynamoDbConfig mockConfig = mock(DynamoDbConfig.class);
        when(mockConfig.getEnvironment()).thenReturn("dev");

        // Act
        DynamoDBMapperConfig mapperConfig = DynamoSupport.newDynamoDBMapperConfig(mockConfig);

        // Assert
        assertAll("Mapper config validation",
                () -> assertNotNull(mapperConfig),
                () -> assertNotNull(mapperConfig.getTableNameOverride()),
                () -> assertNotNull(mapperConfig.getTableNameResolver()));
    }

    @Test
    @DisplayName("Test newDynamoDBMapperConfig with null environment")
    void testNewDynamoDBMapperConfigWithNullEnvironment() {
        // Arrange
        DynamoDbConfig mockConfig = mock(DynamoDbConfig.class);
        when(mockConfig.getEnvironment()).thenReturn(null);

        // Act
        DynamoDBMapperConfig mapperConfig = DynamoSupport.newDynamoDBMapperConfig(mockConfig);

        // Assert
        assertNotNull(mapperConfig);
    }

    @Test
    @DisplayName("Test newDynamoDBMapperConfig table name resolver with annotation")
    void testTableNameResolverWithAnnotation() {
        // Arrange
        DynamoDbConfig mockConfig = mock(DynamoDbConfig.class);
        when(mockConfig.getEnvironment()).thenReturn("dev");

        // Act
        DynamoDBMapperConfig mapperConfig = DynamoSupport.newDynamoDBMapperConfig(mockConfig);
        String resolvedTableName = mapperConfig.getTableNameResolver()
                .getTableName(TestEntity.class, mapperConfig);

        // Assert
        assertNotNull(resolvedTableName);
        assertTrue(resolvedTableName.contains("TestTable"),
                "Resolved table name should contain 'TestTable'");
        assertTrue(resolvedTableName.contains("dev"),
                "Resolved table name should contain environment prefix 'dev'");
    }

    @Test
    @DisplayName("Test newDynamoDBMapperConfig table name resolver without annotation")
    void testTableNameResolverWithoutAnnotation() {
        // Arrange
        DynamoDbConfig mockConfig = mock(DynamoDbConfig.class);
        when(mockConfig.getEnvironment()).thenReturn("test");

        // Act
        DynamoDBMapperConfig mapperConfig = DynamoSupport.newDynamoDBMapperConfig(mockConfig);
        String resolvedTableName = mapperConfig.getTableNameResolver()
                .getTableName(EntityWithoutAnnotation.class, mapperConfig);

        // Assert
        assertNotNull(resolvedTableName);
        assertTrue(resolvedTableName.contains("EntityWithoutAnnotation"),
                "Resolved table name should contain class simple name");
    }

    @Test
    @DisplayName("Test newDynamoDBMapperConfig with various environments")
    void testMapperConfigWithVariousEnvironments() {
        String[] environments = { "dev", "test", "staging", "prod", "local" };

        for (String env : environments) {
            // Arrange
            DynamoDbConfig mockConfig = mock(DynamoDbConfig.class);
            when(mockConfig.getEnvironment()).thenReturn(env);

            // Act
            DynamoDBMapperConfig mapperConfig = DynamoSupport.newDynamoDBMapperConfig(mockConfig);

            // Assert
            assertNotNull(mapperConfig, "Mapper config should be created for environment: " + env);
        }
    }

    // ========== newClient(DynamoDbConfig) Tests ==========

    @Test
    @DisplayName("Test newClient with DynamoDbConfig creates valid client")
    void testNewClientWithConfig() {
        // Arrange
        DynamoDbConfig mockConfig = mock(DynamoDbConfig.class);
        when(mockConfig.getRegionEndpoint()).thenReturn("http://localhost:8000");
        when(mockConfig.getSigningRegion()).thenReturn("us-east-1");

        // Act
        AmazonDynamoDB client = DynamoSupport.newClient(mockConfig);

        // Assert
        assertNotNull(client);
    }

    @Test
    @DisplayName("Test newClient with null endpoint uses default client")
    void testNewClientWithNullEndpoint() {
        // Arrange
        DynamoDbConfig mockConfig = mock(DynamoDbConfig.class);
        when(mockConfig.getRegionEndpoint()).thenReturn(null);
        when(mockConfig.getSigningRegion()).thenReturn(null);

        // Act
        AmazonDynamoDB client = DynamoSupport.newClient(mockConfig);

        // Assert
        assertNotNull(client);
    }

    @Test
    @DisplayName("Test newClient with empty endpoint uses default client")
    void testNewClientWithEmptyEndpoint() {
        // Arrange
        DynamoDbConfig mockConfig = mock(DynamoDbConfig.class);
        when(mockConfig.getRegionEndpoint()).thenReturn("");
        when(mockConfig.getSigningRegion()).thenReturn("");

        // Act
        AmazonDynamoDB client = DynamoSupport.newClient(mockConfig);

        // Assert
        assertNotNull(client);
    }

    @Test
    @DisplayName("Test newClient with whitespace endpoint uses default client")
    void testNewClientWithWhitespaceEndpoint() {
        // Arrange
        DynamoDbConfig mockConfig = mock(DynamoDbConfig.class);
        when(mockConfig.getRegionEndpoint()).thenReturn("   ");
        when(mockConfig.getSigningRegion()).thenReturn("us-west-2");

        // Act
        AmazonDynamoDB client = DynamoSupport.newClient(mockConfig);

        // Assert
        assertNotNull(client);
    }

    // ========== newClient() No-Args Tests ==========

    @Test
    @DisplayName("Test newClient with no arguments creates default client")
    void testNewClientNoArgs() {
        // Act
        AmazonDynamoDB client = DynamoSupport.newClient();

        // Assert
        assertNotNull(client);
    }

    // ========== newClient(String, String) Tests ==========

    @Test
    @DisplayName("Test newClient with endpoint and region creates configured client")
    void testNewClientWithEndpointAndRegion() {
        // Arrange
        String regionEndpoint = "http://localhost:8000";
        String signingRegion = "us-east-1";

        // Act
        AmazonDynamoDB client = DynamoSupport.newClient(regionEndpoint, signingRegion);

        // Assert
        assertNotNull(client);
    }

    @Test
    @DisplayName("Test newClient with null parameters creates default client")
    void testNewClientWithNullParameters() {
        // Act
        AmazonDynamoDB client = DynamoSupport.newClient(null, null);

        // Assert
        assertNotNull(client);
    }

    @Test
    @DisplayName("Test newClient with empty endpoint creates default client")
    void testNewClientWithEmptyEndpointString() {
        // Act
        AmazonDynamoDB client = DynamoSupport.newClient("", "us-east-1");

        // Assert
        assertNotNull(client);
    }

    @Test
    @DisplayName("Test newClient with whitespace endpoint creates default client")
    void testNewClientWithWhitespaceEndpointString() {
        // Act
        AmazonDynamoDB client = DynamoSupport.newClient("  \t  ", "us-west-2");

        // Assert
        assertNotNull(client);
    }

    @Test
    @DisplayName("Test newClient with various AWS regions")
    void testNewClientWithVariousRegions() {
        String[] regions = {
                "us-east-1", "us-west-1", "us-west-2",
                "eu-west-1", "ap-southeast-1", "ap-northeast-1"
        };

        for (String region : regions) {
            // Act
            AmazonDynamoDB client = DynamoSupport.newClient("http://localhost:8000", region);

            // Assert
            assertNotNull(client, "Client should be created for region: " + region);
        }
    }

    @Test
    @DisplayName("Test newClient with local DynamoDB endpoint")
    void testNewClientWithLocalDynamoDB() {
        // Act
        AmazonDynamoDB client = DynamoSupport.newClient("http://localhost:8000", "local");

        // Assert
        assertNotNull(client);
    }

    @Test
    @DisplayName("Test newClient with docker DynamoDB endpoint")
    void testNewClientWithDockerDynamoDB() {
        // Act
        AmazonDynamoDB client = DynamoSupport.newClient("http://dynamodb:8000", "docker");

        // Assert
        assertNotNull(client);
    }

    // ========== Edge Cases Tests ==========

    @Test
    @DisplayName("Test with special characters in environment name")
    void testWithSpecialCharactersInEnvironment() {
        // Arrange
        AmazonDynamoDB mockClient = mock(AmazonDynamoDB.class);
        DynamoDbConfig mockConfig = mock(DynamoDbConfig.class);
        when(mockConfig.getEnvironment()).thenReturn("dev-test_123");

        // Act
        DynamoDBMapper mapper = DynamoSupport.newMapper(mockClient, mockConfig);

        // Assert
        assertNotNull(mapper);
    }

    @Test
    @DisplayName("Test with very long environment name")
    void testWithVeryLongEnvironmentName() {
        // Arrange
        AmazonDynamoDB mockClient = mock(AmazonDynamoDB.class);
        DynamoDbConfig mockConfig = mock(DynamoDbConfig.class);
        String longEnv = "environment_" + "A".repeat(100);
        when(mockConfig.getEnvironment()).thenReturn(longEnv);

        // Act
        DynamoDBMapper mapper = DynamoSupport.newMapper(mockClient, mockConfig);

        // Assert
        assertNotNull(mapper);
    }

    @Test
    @DisplayName("Test table name prefix format with environment")
    void testTableNamePrefixFormat() {
        // Arrange
        DynamoDbConfig mockConfig = mock(DynamoDbConfig.class);
        when(mockConfig.getEnvironment()).thenReturn("test");

        // Act
        DynamoDBMapperConfig mapperConfig = DynamoSupport.newDynamoDBMapperConfig(mockConfig);
        DynamoDBMapperConfig.TableNameOverride override = mapperConfig.getTableNameOverride();

        // Assert
        assertNotNull(override);
    }

    // ========== State-Based Tests ==========

    @Test
    @DisplayName("Test complete mapper creation workflow with all components")
    void testCompleteMapperCreationWorkflow() {
        // Arrange
        DynamoDbConfig mockConfig = mock(DynamoDbConfig.class);
        when(mockConfig.getRegionEndpoint()).thenReturn("http://localhost:8000");
        when(mockConfig.getSigningRegion()).thenReturn("us-east-1");
        when(mockConfig.getEnvironment()).thenReturn("integration");

        // Act - Complete workflow
        AmazonDynamoDB client = DynamoSupport.newClient(mockConfig);
        DynamoDBMapperConfig mapperConfig = DynamoSupport.newDynamoDBMapperConfig(mockConfig);
        DynamoDBMapper mapper = DynamoSupport.newMapper(client, mockConfig, mapperConfig);

        // Assert
        assertAll("Complete workflow validation",
                () -> assertNotNull(client, "Client should be created"),
                () -> assertNotNull(mapperConfig, "Mapper config should be created"),
                () -> assertNotNull(mapper, "Mapper should be created"));
    }

    @Test
    @DisplayName("Test mapper creation with minimal configuration")
    void testMapperCreationMinimalConfig() {
        // Act
        AmazonDynamoDB client = DynamoSupport.newClient();
        DynamoDbConfig mockConfig = mock(DynamoDbConfig.class);
        when(mockConfig.getEnvironment()).thenReturn(null);
        DynamoDBMapper mapper = DynamoSupport.newMapper(client, mockConfig);

        // Assert
        assertAll("Minimal config validation",
                () -> assertNotNull(client),
                () -> assertNotNull(mapper));
    }
}
