package com.inttra.mercury.cargo.visibility.dao;

import com.amazonaws.client.builder.AwsClientBuilder;
import com.amazonaws.services.dynamodbv2.AmazonDynamoDB;
import com.amazonaws.services.dynamodbv2.AmazonDynamoDBClientBuilder;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapperConfig;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTable;
import com.inttra.mercury.dynamo.respository.module.DynamoDbConfig;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.MockitoAnnotations;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class DynamoSupportTest {

    @Mock
    private AmazonDynamoDB mockClient;

    @Mock
    private DynamoDbConfig mockConfig;

    @Mock
    private DynamoDBMapperConfig mockMapperConfig;

    private AutoCloseable closeable;

    @BeforeEach
    void setUp() {
        closeable = MockitoAnnotations.openMocks(this);
    }

    @Test
    void shouldCreateMapperWithClientConfigAndMapperConfig() {
        // Arrange
        String environment = "test";
        when(mockConfig.getEnvironment()).thenReturn(environment);

        // Act
        DynamoDBMapper result = DynamoSupport.newMapper(mockClient, mockConfig, mockMapperConfig);

        // Assert
        assertThat(result).isNotNull();
        verify(mockConfig).getEnvironment();
    }

    @Test
    void shouldCreateMapperWithClientAndConfig() {
        // Arrange
        String environment = "dev";
        when(mockConfig.getEnvironment()).thenReturn(environment);

        // Act
        DynamoDBMapper result = DynamoSupport.newMapper(mockClient, mockConfig);

        // Assert
        assertThat(result).isNotNull();
        verify(mockConfig, times(3)).getEnvironment(); // Called in newDynamoDBMapperConfig and newMapper
    }

    @Test
    void shouldCreateMapperWithClientEnvironmentAndMapperConfigWhenEnvironmentNotEmpty() {
        // Arrange
        String environment = "prod";

        // Act
        DynamoDBMapper result = DynamoSupport.newMapper(mockClient, environment, mockMapperConfig);

        // Assert
        assertThat(result).isNotNull();
    }

    @Test
    void shouldCreateMapperWithClientEnvironmentAndMapperConfigWhenEnvironmentIsNull() {
        // Arrange
        String environment = null;

        // Act
        DynamoDBMapper result = DynamoSupport.newMapper(mockClient, environment, mockMapperConfig);

        // Assert
        assertThat(result).isNotNull();
    }

    @Test
    void shouldCreateMapperWithClientEnvironmentAndMapperConfigWhenEnvironmentIsEmpty() {
        // Arrange
        String environment = "";

        // Act
        DynamoDBMapper result = DynamoSupport.newMapper(mockClient, environment, mockMapperConfig);

        // Assert
        assertThat(result).isNotNull();
    }

    @Test
    void shouldCreateMapperWithClientEnvironmentAndMapperConfigWhenEnvironmentIsWhitespace() {
        // Arrange
        String environment = "   ";

        // Act
        DynamoDBMapper result = DynamoSupport.newMapper(mockClient, environment, mockMapperConfig);

        // Assert
        assertThat(result).isNotNull();
    }

    @Test
    void shouldCreateMapperConfigWithNonNullEnvironment() {
        // Arrange
        String environment = "staging";
        when(mockConfig.getEnvironment()).thenReturn(environment);

        // Act
        DynamoDBMapperConfig result = DynamoSupport.newDynamoDBMapperConfig(mockConfig);

        // Assert
        assertThat(result).isNotNull();
        assertThat(result.getTableNameOverride()).isNotNull();
        assertThat(result.getTableNameOverride().getTableNamePrefix()).isEqualTo("staging_");
        verify(mockConfig, times(2)).getEnvironment();
    }

    @Test
    void shouldCreateMapperConfigWithNullEnvironment() {
        // Arrange
        when(mockConfig.getEnvironment()).thenReturn(null);

        // Act
        DynamoDBMapperConfig result = DynamoSupport.newDynamoDBMapperConfig(mockConfig);

        // Assert
        assertThat(result).isNotNull();
        assertThat(result.getTableNameOverride()).isNotNull();
        assertThat(result.getTableNameOverride().getTableNamePrefix()).isEqualTo("_");
        verify(mockConfig, times(1)).getEnvironment();
    }

    @Test
    void shouldCreateMapperConfigWithTableNameResolver() {
        // Arrange
        String environment = "test";
        when(mockConfig.getEnvironment()).thenReturn(environment);

        // Act
        DynamoDBMapperConfig result = DynamoSupport.newDynamoDBMapperConfig(mockConfig);

        // Assert
        assertThat(result).isNotNull();
        assertThat(result.getTableNameResolver()).isNotNull();

        // Test table name resolver with annotated class
        @DynamoDBTable(tableName = "TestTable")
        class TestEntity {
        }

        String resolvedName = result.getTableNameResolver().getTableName(TestEntity.class, result);
        assertThat(resolvedName).isEqualTo("test_TestTable");
    }

    @Test
    void shouldCreateMapperConfigWithTableNameResolverForClassWithoutAnnotation() {
        // Arrange
        String environment = "dev";
        when(mockConfig.getEnvironment()).thenReturn(environment);

        // Act
        DynamoDBMapperConfig result = DynamoSupport.newDynamoDBMapperConfig(mockConfig);

        // Assert
        assertThat(result).isNotNull();
        assertThat(result.getTableNameResolver()).isNotNull();

        // Test table name resolver with non-annotated class
        class NonAnnotatedEntity {
        }

        String resolvedName = result.getTableNameResolver().getTableName(NonAnnotatedEntity.class, result);
        assertThat(resolvedName).isEqualTo("dev_NonAnnotatedEntity");
    }

    @Test
    void shouldCreateClientWithConfig() {
        // Arrange
        String regionEndpoint = "http://localhost:8000";
        String signingRegion = "us-east-1";
        when(mockConfig.getRegionEndpoint()).thenReturn(regionEndpoint);
        when(mockConfig.getSigningRegion()).thenReturn(signingRegion);

        try (MockedStatic<AmazonDynamoDBClientBuilder> mockedBuilder = mockStatic(AmazonDynamoDBClientBuilder.class)) {
            AmazonDynamoDBClientBuilder mockBuilder = mock(AmazonDynamoDBClientBuilder.class);
            AmazonDynamoDB mockClient = mock(AmazonDynamoDB.class);

            mockedBuilder.when(AmazonDynamoDBClientBuilder::standard).thenReturn(mockBuilder);
            when(mockBuilder.withEndpointConfiguration(any(AwsClientBuilder.EndpointConfiguration.class)))
                    .thenReturn(mockBuilder);
            when(mockBuilder.build()).thenReturn(mockClient);

            // Act
            AmazonDynamoDB result = DynamoSupport.newClient(mockConfig);

            // Assert
            assertThat(result).isNotNull();
            verify(mockConfig).getRegionEndpoint();
            verify(mockConfig).getSigningRegion();
            verify(mockBuilder).withEndpointConfiguration(any(AwsClientBuilder.EndpointConfiguration.class));
            verify(mockBuilder).build();
        }
    }

    @Test
    void shouldCreateClientWithoutParameters() {
        try (MockedStatic<AmazonDynamoDBClientBuilder> mockedBuilder = mockStatic(AmazonDynamoDBClientBuilder.class)) {
            AmazonDynamoDBClientBuilder mockBuilder = mock(AmazonDynamoDBClientBuilder.class);
            AmazonDynamoDB mockClient = mock(AmazonDynamoDB.class);

            mockedBuilder.when(AmazonDynamoDBClientBuilder::standard).thenReturn(mockBuilder);
            when(mockBuilder.build()).thenReturn(mockClient);

            // Act
            AmazonDynamoDB result = DynamoSupport.newClient();

            // Assert
            assertThat(result).isNotNull();
            verify(mockBuilder).build();
        }
    }

    @Test
    void shouldCreateClientWithRegionEndpointAndSigningRegion() {
        // Arrange
        String regionEndpoint = "http://dynamodb.local:8000";
        String signingRegion = "us-west-2";

        try (MockedStatic<AmazonDynamoDBClientBuilder> mockedBuilder = mockStatic(AmazonDynamoDBClientBuilder.class)) {
            AmazonDynamoDBClientBuilder mockBuilder = mock(AmazonDynamoDBClientBuilder.class);
            AmazonDynamoDB mockClient = mock(AmazonDynamoDB.class);

            mockedBuilder.when(AmazonDynamoDBClientBuilder::standard).thenReturn(mockBuilder);
            when(mockBuilder.withEndpointConfiguration(any(AwsClientBuilder.EndpointConfiguration.class)))
                    .thenReturn(mockBuilder);
            when(mockBuilder.build()).thenReturn(mockClient);

            // Act
            AmazonDynamoDB result = DynamoSupport.newClient(regionEndpoint, signingRegion);

            // Assert
            assertThat(result).isNotNull();
            verify(mockBuilder).withEndpointConfiguration(any(AwsClientBuilder.EndpointConfiguration.class));
            verify(mockBuilder).build();
        }
    }

    @Test
    void shouldCreateClientWithNullRegionEndpoint() {
        // Arrange
        String regionEndpoint = null;
        String signingRegion = "us-east-1";

        try (MockedStatic<AmazonDynamoDBClientBuilder> mockedBuilder = mockStatic(AmazonDynamoDBClientBuilder.class)) {
            AmazonDynamoDBClientBuilder mockBuilder = mock(AmazonDynamoDBClientBuilder.class);
            AmazonDynamoDB mockClient = mock(AmazonDynamoDB.class);

            mockedBuilder.when(AmazonDynamoDBClientBuilder::standard).thenReturn(mockBuilder);
            when(mockBuilder.build()).thenReturn(mockClient);

            // Act
            AmazonDynamoDB result = DynamoSupport.newClient(regionEndpoint, signingRegion);

            // Assert
            assertThat(result).isNotNull();
            verify(mockBuilder).build();
        }
    }

    @Test
    void shouldCreateClientWithEmptyRegionEndpoint() {
        // Arrange
        String regionEndpoint = "";
        String signingRegion = "us-east-1";

        try (MockedStatic<AmazonDynamoDBClientBuilder> mockedBuilder = mockStatic(AmazonDynamoDBClientBuilder.class)) {
            AmazonDynamoDBClientBuilder mockBuilder = mock(AmazonDynamoDBClientBuilder.class);
            AmazonDynamoDB mockClient = mock(AmazonDynamoDB.class);

            mockedBuilder.when(AmazonDynamoDBClientBuilder::standard).thenReturn(mockBuilder);
            when(mockBuilder.build()).thenReturn(mockClient);

            // Act
            AmazonDynamoDB result = DynamoSupport.newClient(regionEndpoint, signingRegion);

            // Assert
            assertThat(result).isNotNull();
            verify(mockBuilder).build();
        }
    }

    @Test
    void shouldCreateClientWithWhitespaceRegionEndpoint() {
        // Arrange
        String regionEndpoint = "   ";
        String signingRegion = "us-east-1";

        try (MockedStatic<AmazonDynamoDBClientBuilder> mockedBuilder = mockStatic(AmazonDynamoDBClientBuilder.class)) {
            AmazonDynamoDBClientBuilder mockBuilder = mock(AmazonDynamoDBClientBuilder.class);
            AmazonDynamoDB mockClient = mock(AmazonDynamoDB.class);

            mockedBuilder.when(AmazonDynamoDBClientBuilder::standard).thenReturn(mockBuilder);
            when(mockBuilder.build()).thenReturn(mockClient);

            // Act
            AmazonDynamoDB result = DynamoSupport.newClient(regionEndpoint, signingRegion);

            // Assert
            assertThat(result).isNotNull();
            verify(mockBuilder).build();
        }
    }

    @Test
    void shouldCreateMapperWithValidEnvironmentPrefix() {
        // Arrange
        String environment = "integration";

        // Act
        DynamoDBMapper result = DynamoSupport.newMapper(mockClient, environment, mockMapperConfig);

        // Assert
        assertThat(result).isNotNull();
    }

    @Test
    void shouldHandleComplexEnvironmentNames() {
        // Arrange
        String environment = "prod-east-1";
        when(mockConfig.getEnvironment()).thenReturn(environment);

        // Act
        DynamoDBMapperConfig result = DynamoSupport.newDynamoDBMapperConfig(mockConfig);

        // Assert
        assertThat(result).isNotNull();
        assertThat(result.getTableNameOverride().getTableNamePrefix()).isEqualTo("prod-east-1_");
    }

    @Test
    void shouldCreateMapperConfigForEmptyEnvironment() {
        // Arrange
        when(mockConfig.getEnvironment()).thenReturn("");

        // Act
        DynamoDBMapperConfig result = DynamoSupport.newDynamoDBMapperConfig(mockConfig);

        // Assert
        assertThat(result).isNotNull();
        assertThat(result.getTableNameOverride().getTableNamePrefix()).isEqualTo("_");
    }

    @Test
    void shouldVerifyTableNameResolverWithMultipleClasses() {
        // Arrange
        String environment = "qa";
        when(mockConfig.getEnvironment()).thenReturn(environment);

        // Act
        DynamoDBMapperConfig result = DynamoSupport.newDynamoDBMapperConfig(mockConfig);

        // Assert
        @DynamoDBTable(tableName = "Users")
        class User {
        }

        @DynamoDBTable(tableName = "Orders")
        class Order {
        }

        String userName = result.getTableNameResolver().getTableName(User.class, result);
        String orderName = result.getTableNameResolver().getTableName(Order.class, result);

        assertThat(userName).isEqualTo("qa_Users");
        assertThat(orderName).isEqualTo("qa_Orders");
    }

    @Test
    void shouldCreateClientWithConfigHavingNullValues() {
        // Arrange
        when(mockConfig.getRegionEndpoint()).thenReturn(null);
        when(mockConfig.getSigningRegion()).thenReturn(null);

        try (MockedStatic<AmazonDynamoDBClientBuilder> mockedBuilder = mockStatic(AmazonDynamoDBClientBuilder.class)) {
            AmazonDynamoDBClientBuilder mockBuilder = mock(AmazonDynamoDBClientBuilder.class);
            AmazonDynamoDB mockClient = mock(AmazonDynamoDB.class);

            mockedBuilder.when(AmazonDynamoDBClientBuilder::standard).thenReturn(mockBuilder);
            when(mockBuilder.build()).thenReturn(mockClient);

            // Act
            AmazonDynamoDB result = DynamoSupport.newClient(mockConfig);

            // Assert
            assertThat(result).isNotNull();
            verify(mockConfig).getRegionEndpoint();
            verify(mockBuilder).build();
        }
    }

    @Test
    void shouldHandleMapperCreationWithTrimmedEnvironment() {
        // Arrange
        String environment = "  test  ";
        when(mockConfig.getEnvironment()).thenReturn(environment);

        // Act
        DynamoDBMapper result = DynamoSupport.newMapper(mockClient, mockConfig);

        // Assert
        assertThat(result).isNotNull();
    }

    @Test
    void shouldCreateMapperDirectlyWithEnvironmentString() {
        // Arrange
        String environment = "local";

        // Act
        DynamoDBMapper result = DynamoSupport.newMapper(mockClient, environment, mockMapperConfig);

        // Assert
        assertThat(result).isNotNull();
    }

    @Test
    void shouldVerifyAllNewMapperOverloadsWorkCorrectly() {
        // Test all three overloaded versions

        // Version 1: client, config, mapperConfig
        when(mockConfig.getEnvironment()).thenReturn("env1");
        DynamoDBMapper mapper1 = DynamoSupport.newMapper(mockClient, mockConfig, mockMapperConfig);
        assertThat(mapper1).isNotNull();

        // Version 2: client, config
        when(mockConfig.getEnvironment()).thenReturn("env2");
        DynamoDBMapper mapper2 = DynamoSupport.newMapper(mockClient, mockConfig);
        assertThat(mapper2).isNotNull();

        // Version 3: client, environment, mapperConfig
        DynamoDBMapper mapper3 = DynamoSupport.newMapper(mockClient, "env3", mockMapperConfig);
        assertThat(mapper3).isNotNull();
    }
}

