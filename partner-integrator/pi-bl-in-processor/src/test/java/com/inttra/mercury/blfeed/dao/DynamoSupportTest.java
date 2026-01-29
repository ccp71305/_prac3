package com.inttra.mercury.blfeed.dao;

import com.amazonaws.services.dynamodbv2.AmazonDynamoDB;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapperConfig;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTable;
import com.inttra.mercury.dynamo.respository.module.DynamoDbConfig;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.reset;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DynamoSupportTest {

    @Mock
    private AmazonDynamoDB mockClient;

    @Mock
    private DynamoDbConfig mockDynamoDbConfig;

    @Mock
    private DynamoDBMapperConfig mockMapperConfig;

    @BeforeEach
    void setUp() {
        // Reset mocks before each test
        reset(mockClient, mockDynamoDbConfig, mockMapperConfig);
    }

    @Test
    void newMapper_WithThreeParameters_WithEnvironment_ShouldCreateMapper() {
        // Arrange
        when(mockDynamoDbConfig.getEnvironment()).thenReturn("dev");

        // Act
        DynamoDBMapper mapper = DynamoSupport.newMapper(mockClient, mockDynamoDbConfig, mockMapperConfig);

        // Assert
        assertNotNull(mapper);
        verify(mockDynamoDbConfig, atLeastOnce()).getEnvironment();
    }

    @Test
    void newMapper_WithThreeParameters_WithoutEnvironment_ShouldCreateMapper() {
        // Arrange
        when(mockDynamoDbConfig.getEnvironment()).thenReturn(null);

        // Act
        DynamoDBMapper mapper = DynamoSupport.newMapper(mockClient, mockDynamoDbConfig, mockMapperConfig);

        // Assert
        assertNotNull(mapper);
        verify(mockDynamoDbConfig, atLeastOnce()).getEnvironment();
    }

    @Test
    void newMapper_WithTwoParameters_ShouldCreateMapperWithConfig() {
        // Arrange
        when(mockDynamoDbConfig.getEnvironment()).thenReturn("test");

        // Act
        DynamoDBMapper mapper = DynamoSupport.newMapper(mockClient, mockDynamoDbConfig);

        // Assert
        assertNotNull(mapper);
        verify(mockDynamoDbConfig, atLeastOnce()).getEnvironment();
    }

    @Test
    void newMapper_WithTwoParameters_WithNullEnvironment_ShouldCreateMapper() {
        // Arrange
        when(mockDynamoDbConfig.getEnvironment()).thenReturn(null);

        // Act
        DynamoDBMapper mapper = DynamoSupport.newMapper(mockClient, mockDynamoDbConfig);

        // Assert
        assertNotNull(mapper);
        verify(mockDynamoDbConfig, atLeastOnce()).getEnvironment();
    }

    @Test
    void newMapper_WithEnvironmentString_NonEmptyEnvironment_ShouldCreateMapperWithConfig() {
        // Arrange
        String environment = "staging";

        // Act
        DynamoDBMapper mapper = DynamoSupport.newMapper(mockClient, environment, mockMapperConfig);

        // Assert
        assertNotNull(mapper);
    }

    @Test
    void newMapper_WithEnvironmentString_EmptyEnvironment_ShouldCreateMapperWithoutConfig() {
        // Arrange
        String environment = "";

        // Act
        DynamoDBMapper mapper = DynamoSupport.newMapper(mockClient, environment, mockMapperConfig);

        // Assert
        assertNotNull(mapper);
    }

    @Test
    void newMapper_WithEnvironmentString_NullEnvironment_ShouldCreateMapperWithoutConfig() {
        // Arrange
        String environment = null;

        // Act
        DynamoDBMapper mapper = DynamoSupport.newMapper(mockClient, environment, mockMapperConfig);

        // Assert
        assertNotNull(mapper);
    }

    @Test
    void newMapper_WithEnvironmentString_WhitespaceEnvironment_ShouldCreateMapperWithoutConfig() {
        // Arrange
        String environment = "   ";

        // Act
        DynamoDBMapper mapper = DynamoSupport.newMapper(mockClient, environment, mockMapperConfig);

        // Assert
        assertNotNull(mapper);
    }

    @Test
    void newDynamoDBMapperConfig_WithNonNullEnvironment_ShouldCreateConfigWithPrefix() {
        // Arrange
        when(mockDynamoDbConfig.getEnvironment()).thenReturn("prod");

        // Act
        DynamoDBMapperConfig config = DynamoSupport.newDynamoDBMapperConfig(mockDynamoDbConfig);

        // Assert
        assertNotNull(config);
        assertNotNull(config.getTableNameOverride());
        verify(mockDynamoDbConfig, atLeastOnce()).getEnvironment();
    }

    @Test
    void newDynamoDBMapperConfig_WithNullEnvironment_ShouldCreateConfigWithEmptyPrefix() {
        // Arrange
        when(mockDynamoDbConfig.getEnvironment()).thenReturn(null);

        // Act
        DynamoDBMapperConfig config = DynamoSupport.newDynamoDBMapperConfig(mockDynamoDbConfig);

        // Assert
        assertNotNull(config);
        assertNotNull(config.getTableNameOverride());
        verify(mockDynamoDbConfig, atLeastOnce()).getEnvironment();
    }

    @Test
    void newDynamoDBMapperConfig_TableNameResolver_WithDynamoDBTableAnnotation_ShouldUseAnnotationTableName() {
        // Arrange
        when(mockDynamoDbConfig.getEnvironment()).thenReturn("dev");

        // Act
        DynamoDBMapperConfig config = DynamoSupport.newDynamoDBMapperConfig(mockDynamoDbConfig);

        // Assert
        assertNotNull(config);
        assertNotNull(config.getTableNameResolver());
        
        // Test with a class that has DynamoDBTable annotation
        String tableName = config.getTableNameResolver().getTableName(AnnotatedTestClass.class, config);
        assertEquals("dev_CustomTableName", tableName);
    }

    @Test
    void newDynamoDBMapperConfig_TableNameResolver_WithoutDynamoDBTableAnnotation_ShouldUseSimpleClassName() {
        // Arrange
        when(mockDynamoDbConfig.getEnvironment()).thenReturn("dev");

        // Act
        DynamoDBMapperConfig config = DynamoSupport.newDynamoDBMapperConfig(mockDynamoDbConfig);

        // Assert
        assertNotNull(config);
        assertNotNull(config.getTableNameResolver());
        
        // Test with a class without DynamoDBTable annotation
        String tableName = config.getTableNameResolver().getTableName(NonAnnotatedTestClass.class, config);
        assertEquals("dev_NonAnnotatedTestClass", tableName);
    }

    @Test
    void newClient_WithDynamoDbConfig_ShouldCreateClient() {
        // Arrange
        when(mockDynamoDbConfig.getRegionEndpoint()).thenReturn("http://localhost:8000");
        when(mockDynamoDbConfig.getSigningRegion()).thenReturn("us-east-1");

        // Act
        AmazonDynamoDB client = DynamoSupport.newClient(mockDynamoDbConfig);

        // Assert
        assertNotNull(client);
        verify(mockDynamoDbConfig).getRegionEndpoint();
        verify(mockDynamoDbConfig).getSigningRegion();
    }

    @Test
    void newClient_WithDynamoDbConfig_NullEndpoint_ShouldCreateClientWithDefaultConfig() {
        // Arrange
        when(mockDynamoDbConfig.getRegionEndpoint()).thenReturn(null);
        when(mockDynamoDbConfig.getSigningRegion()).thenReturn("us-east-1");

        // Act
        AmazonDynamoDB client = DynamoSupport.newClient(mockDynamoDbConfig);

        // Assert
        assertNotNull(client);
        verify(mockDynamoDbConfig).getRegionEndpoint();
    }

    @Test
    void newClient_NoParameters_ShouldCreateClientWithDefaultConfig() {
        // Act
        AmazonDynamoDB client = DynamoSupport.newClient();

        // Assert
        assertNotNull(client);
    }

    @Test
    void newClient_WithRegionEndpointAndSigningRegion_ShouldCreateClient() {
        // Arrange
        String regionEndpoint = "http://localhost:4566";
        String signingRegion = "us-west-2";

        // Act
        AmazonDynamoDB client = DynamoSupport.newClient(regionEndpoint, signingRegion);

        // Assert
        assertNotNull(client);
    }

    @Test
    void newClient_WithNullRegionEndpoint_ShouldCreateClientWithDefaultConfig() {
        // Arrange
        String regionEndpoint = null;
        String signingRegion = "us-west-2";

        // Act
        AmazonDynamoDB client = DynamoSupport.newClient(regionEndpoint, signingRegion);

        // Assert
        assertNotNull(client);
    }

    @Test
    void newClient_WithEmptyRegionEndpoint_ShouldCreateClientWithDefaultConfig() {
        // Arrange
        String regionEndpoint = "";
        String signingRegion = "us-west-2";

        // Act
        AmazonDynamoDB client = DynamoSupport.newClient(regionEndpoint, signingRegion);

        // Assert
        assertNotNull(client);
    }

    @Test
    void newClient_WithWhitespaceRegionEndpoint_ShouldCreateClientWithDefaultConfig() {
        // Arrange
        String regionEndpoint = "   ";
        String signingRegion = "us-west-2";

        // Act
        AmazonDynamoDB client = DynamoSupport.newClient(regionEndpoint, signingRegion);

        // Assert
        assertNotNull(client);
    }

    @Test
    void newClient_WithNullSigningRegion_ButValidEndpoint_ShouldCreateClient() {
        // Arrange
        String regionEndpoint = "http://localhost:8000";
        String signingRegion = null;

        // Act
        AmazonDynamoDB client = DynamoSupport.newClient(regionEndpoint, signingRegion);

        // Assert
        assertNotNull(client);
    }

    @Test
    void newMapper_WithEnvironmentPrefix_ShouldCreateMapperWithPrefix() {
        // Arrange
        when(mockDynamoDbConfig.getEnvironment()).thenReturn("qa");

        // Act
        DynamoDBMapper mapper = DynamoSupport.newMapper(mockClient, mockDynamoDbConfig);

        // Assert
        assertNotNull(mapper);
        verify(mockDynamoDbConfig, atLeastOnce()).getEnvironment();
    }

    @Test
    void newMapper_WithEmptyEnvironmentString_ShouldCreateMapperWithoutPrefix() {
        // Arrange
        when(mockDynamoDbConfig.getEnvironment()).thenReturn("");

        // Act
        DynamoDBMapper mapper = DynamoSupport.newMapper(mockClient, mockDynamoDbConfig);

        // Assert
        assertNotNull(mapper);
        verify(mockDynamoDbConfig, atLeastOnce()).getEnvironment();
    }

    @Test
    void newDynamoDBMapperConfig_WithEmptyEnvironment_ShouldCreateConfigWithEmptyPrefix() {
        // Arrange
        when(mockDynamoDbConfig.getEnvironment()).thenReturn("");

        // Act
        DynamoDBMapperConfig config = DynamoSupport.newDynamoDBMapperConfig(mockDynamoDbConfig);

        // Assert
        assertNotNull(config);
        assertNotNull(config.getTableNameOverride());
        verify(mockDynamoDbConfig, atLeastOnce()).getEnvironment();
    }

    @Test
    void newClient_WithValidEndpointAndRegion_ShouldLogCreation() {
        // Arrange
        String regionEndpoint = "https://dynamodb.us-east-1.amazonaws.com";
        String signingRegion = "us-east-1";

        // Act
        AmazonDynamoDB client = DynamoSupport.newClient(regionEndpoint, signingRegion);

        // Assert
        assertNotNull(client);
    }

    @Test
    void newMapper_WithValidEnvironment_ShouldLogCreation() {
        // Arrange
        String environment = "integration";

        // Act
        DynamoDBMapper mapper = DynamoSupport.newMapper(mockClient, environment, mockMapperConfig);

        // Assert
        assertNotNull(mapper);
    }

    /**
     * Test class with DynamoDBTable annotation
     */
    @DynamoDBTable(tableName = "CustomTableName")
    private static class AnnotatedTestClass {
    }

    /**
     * Test class without DynamoDBTable annotation
     */
    private static class NonAnnotatedTestClass {
    }
}
