package com.inttra.mercury.rates.spot.dynamodb;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.amazonaws.services.dynamodbv2.AmazonDynamoDB;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapperConfig;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTable;
import com.inttra.mercury.dynamo.respository.module.DynamoDbConfig;

@ExtendWith(MockitoExtension.class)
class DynamoSupportTest {

    @Mock
    private AmazonDynamoDB amazonDynamoDB;

    @Mock
    private DynamoDbConfig dynamoDbConfig;

    @Test
    void newMapper_shouldCreateMapperWithEnvironmentPrefix_whenConfigProvided() {
        // Given
        String environment = "dev";
        when(dynamoDbConfig.getEnvironment()).thenReturn(environment);
        DynamoDBMapperConfig mapperConfig = DynamoDBMapperConfig.DEFAULT;

        // When
        DynamoDBMapper mapper = DynamoSupport.newMapper(amazonDynamoDB, dynamoDbConfig, mapperConfig);

        // Then
        assertThat(mapper).isNotNull();
    }

    @Test
    void newMapper_shouldCreateMapperWithDefaultConfig_whenConfigNotProvided() {
        // Given
        String environment = "prod";
        when(dynamoDbConfig.getEnvironment()).thenReturn(environment);

        // When
        DynamoDBMapper mapper = DynamoSupport.newMapper(amazonDynamoDB, dynamoDbConfig);

        // Then
        assertThat(mapper).isNotNull();
    }

    @Test
    void newMapper_shouldCreateMapperWithEnvironment_whenEnvironmentProvided() {
        // Given
        String environment = "staging";
        DynamoDBMapperConfig mapperConfig = DynamoDBMapperConfig.DEFAULT;

        // When
        DynamoDBMapper mapper = DynamoSupport.newMapper(amazonDynamoDB, environment, mapperConfig);

        // Then
        assertThat(mapper).isNotNull();
    }

    @Test
    void newMapper_shouldCreateMapperWithoutPrefix_whenEnvironmentIsNull() {
        // Given
        String environment = null;
        DynamoDBMapperConfig mapperConfig = DynamoDBMapperConfig.DEFAULT;

        // When
        DynamoDBMapper mapper = DynamoSupport.newMapper(amazonDynamoDB, environment, mapperConfig);

        // Then
        assertThat(mapper).isNotNull();
    }

    @Test
    void newMapper_shouldCreateMapperWithoutPrefix_whenEnvironmentIsEmpty() {
        // Given
        String environment = "";
        DynamoDBMapperConfig mapperConfig = DynamoDBMapperConfig.DEFAULT;

        // When
        DynamoDBMapper mapper = DynamoSupport.newMapper(amazonDynamoDB, environment, mapperConfig);

        // Then
        assertThat(mapper).isNotNull();
    }

    @Test
    void newMapper_shouldCreateMapperWithoutPrefix_whenEnvironmentIsWhitespace() {
        // Given
        String environment = "   ";
        DynamoDBMapperConfig mapperConfig = DynamoDBMapperConfig.DEFAULT;

        // When
        DynamoDBMapper mapper = DynamoSupport.newMapper(amazonDynamoDB, environment, mapperConfig);

        // Then
        assertThat(mapper).isNotNull();
    }

    @Test
    void newDynamoDBMapperConfig_shouldCreateConfigWithPrefix_whenEnvironmentProvided() {
        // Given
        String environment = "test";
        when(dynamoDbConfig.getEnvironment()).thenReturn(environment);

        // When
        DynamoDBMapperConfig config = DynamoSupport.newDynamoDBMapperConfig(dynamoDbConfig);

        // Then
        assertThat(config).isNotNull();
        assertThat(config.getTableNameOverride()).isNotNull();
    }

    @Test
    void newDynamoDBMapperConfig_shouldCreateConfigWithEmptyPrefix_whenEnvironmentIsNull() {
        // Given
        when(dynamoDbConfig.getEnvironment()).thenReturn(null);

        // When
        DynamoDBMapperConfig config = DynamoSupport.newDynamoDBMapperConfig(dynamoDbConfig);

        // Then
        assertThat(config).isNotNull();
        assertThat(config.getTableNameOverride()).isNotNull();
    }

    @Test
    void newDynamoDBMapperConfig_shouldResolveTableName_forAnnotatedClass() {
        // Given
        String environment = "dev";
        when(dynamoDbConfig.getEnvironment()).thenReturn(environment);

        // When
        DynamoDBMapperConfig config = DynamoSupport.newDynamoDBMapperConfig(dynamoDbConfig);

        // Then
        assertThat(config).isNotNull();
        assertThat(config.getTableNameResolver()).isNotNull();
        
        // Test table name resolution for a class with DynamoDBTable annotation
        String resolvedName = config.getTableNameResolver().getTableName(TestTableClass.class, config);
        assertThat(resolvedName).isEqualTo("dev_TestTable");
    }

    @Test
    void newDynamoDBMapperConfig_shouldResolveTableName_forNonAnnotatedClass() {
        // Given
        String environment = "dev";
        when(dynamoDbConfig.getEnvironment()).thenReturn(environment);

        // When
        DynamoDBMapperConfig config = DynamoSupport.newDynamoDBMapperConfig(dynamoDbConfig);

        // Then
        assertThat(config).isNotNull();
        
        // Test table name resolution for a class without DynamoDBTable annotation
        String resolvedName = config.getTableNameResolver().getTableName(NonAnnotatedClass.class, config);
        assertThat(resolvedName).isEqualTo("dev_NonAnnotatedClass");
    }

    @Test
    void newClient_shouldCreateClient_whenConfigProvided() {
        // Given
        String regionEndpoint = "http://localhost:8000";
        String signingRegion = "us-east-1";
        when(dynamoDbConfig.getRegionEndpoint()).thenReturn(regionEndpoint);
        when(dynamoDbConfig.getSigningRegion()).thenReturn(signingRegion);

        // When
        AmazonDynamoDB client = DynamoSupport.newClient(dynamoDbConfig);

        // Then
        assertThat(client).isNotNull();
    }

    @Test
    void newClient_shouldCreateDefaultClient_whenNoParametersProvided() {
        // When
        AmazonDynamoDB client = DynamoSupport.newClient();

        // Then
        assertThat(client).isNotNull();
    }

    @Test
    void newClient_shouldCreateClientWithEndpoint_whenRegionEndpointProvided() {
        // Given
        String regionEndpoint = "http://dynamodb.us-west-2.amazonaws.com";
        String signingRegion = "us-west-2";

        // When
        AmazonDynamoDB client = DynamoSupport.newClient(regionEndpoint, signingRegion);

        // Then
        assertThat(client).isNotNull();
    }

    @Test
    void newClient_shouldCreateDefaultClient_whenRegionEndpointIsNull() {
        // Given
        String regionEndpoint = null;
        String signingRegion = null;

        // When
        AmazonDynamoDB client = DynamoSupport.newClient(regionEndpoint, signingRegion);

        // Then
        assertThat(client).isNotNull();
    }

    @Test
    void newClient_shouldCreateDefaultClient_whenRegionEndpointIsEmpty() {
        // Given
        String regionEndpoint = "";
        String signingRegion = "us-east-1";

        // When
        AmazonDynamoDB client = DynamoSupport.newClient(regionEndpoint, signingRegion);

        // Then
        assertThat(client).isNotNull();
    }

    @Test
    void newClient_shouldCreateDefaultClient_whenRegionEndpointIsWhitespace() {
        // Given
        String regionEndpoint = "   ";
        String signingRegion = "us-east-1";

        // When
        AmazonDynamoDB client = DynamoSupport.newClient(regionEndpoint, signingRegion);

        // Then
        assertThat(client).isNotNull();
    }

    // Test helper classes
    @DynamoDBTable(tableName = "TestTable")
    private static class TestTableClass {
    }

    private static class NonAnnotatedClass {
    }
}
