package com.inttra.mercury.booking.bridge.dynamodb;

import com.amazonaws.services.dynamodbv2.AmazonDynamoDB;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapperConfig;
import com.inttra.mercury.booking.bridge.dynamo.DynamoSupport;
import com.inttra.mercury.dynamo.respository.module.DynamoDbConfig;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class DynamoSupportTest {

    @Test
    void testNewMapper_withAllParams() {
        AmazonDynamoDB client = mock(AmazonDynamoDB.class);
        DynamoDbConfig config = mock(DynamoDbConfig.class);
        DynamoDBMapperConfig mapperConfig = DynamoDBMapperConfig.DEFAULT;
        when(config.getEnvironment()).thenReturn("dev");

        DynamoDBMapper mapper = DynamoSupport.newMapper(client, config, mapperConfig);
        assertNotNull(mapper);
    }

    @Test
    void testNewMapper_withConfigOnly() {
        AmazonDynamoDB client = mock(AmazonDynamoDB.class);
        DynamoDbConfig config = mock(DynamoDbConfig.class);
        when(config.getEnvironment()).thenReturn("test");

        DynamoDBMapper mapper = DynamoSupport.newMapper(client, config);
        assertNotNull(mapper);
    }

    @Test
    void testNewMapper_withEnvironment() {
        AmazonDynamoDB client = mock(AmazonDynamoDB.class);
        DynamoDBMapperConfig mapperConfig = DynamoDBMapperConfig.DEFAULT;

        DynamoDBMapper mapper = DynamoSupport.newMapper(client, "prod", mapperConfig);
        assertNotNull(mapper);
    }

    @Test
    void testNewMapper_withNullEnvironment() {
        AmazonDynamoDB client = mock(AmazonDynamoDB.class);
        DynamoDBMapperConfig mapperConfig = DynamoDBMapperConfig.DEFAULT;
        String test = null;
        DynamoDBMapper mapper = DynamoSupport.newMapper(client, test, mapperConfig);
        assertNotNull(mapper);
    }

    @Test
    void testNewMapper_withEmptyEnvironment() {
        AmazonDynamoDB client = mock(AmazonDynamoDB.class);
        DynamoDBMapperConfig mapperConfig = DynamoDBMapperConfig.DEFAULT;

        DynamoDBMapper mapper = DynamoSupport.newMapper(client, "", mapperConfig);
        assertNotNull(mapper);
    }

    @Test
    void testNewDynamoDBMapperConfig_withEnvironment() {
        DynamoDbConfig config = mock(DynamoDbConfig.class);
        when(config.getEnvironment()).thenReturn("qa");

        DynamoDBMapperConfig mapperConfig = DynamoSupport.newDynamoDBMapperConfig(config);
        assertNotNull(mapperConfig);
    }

    @Test
    void testNewDynamoDBMapperConfig_withNullEnvironment() {
        DynamoDbConfig config = mock(DynamoDbConfig.class);
        when(config.getEnvironment()).thenReturn(null);

        DynamoDBMapperConfig mapperConfig = DynamoSupport.newDynamoDBMapperConfig(config);
        assertNotNull(mapperConfig);
    }

    @Test
    void testNewClient_withConfig() {
        DynamoDbConfig config = mock(DynamoDbConfig.class);
        when(config.getRegionEndpoint()).thenReturn("http://localhost:8000");
        when(config.getSigningRegion()).thenReturn("us-west-2");

        AmazonDynamoDB client = DynamoSupport.newClient(config);
        assertNotNull(client);
    }

    @Test
    void testNewClient_withNoParams() {
        AmazonDynamoDB client = DynamoSupport.newClient();
        assertNotNull(client);
    }

    @Test
    void testNewClient_withRegionEndpoint() {
        AmazonDynamoDB client = DynamoSupport.newClient("http://localhost:8000", "us-west-2");
        assertNotNull(client);
    }

    @Test
    void testNewClient_withNullRegionEndpoint() {
        AmazonDynamoDB client = DynamoSupport.newClient(null, null);
        assertNotNull(client);
    }

    @Test
    void testNewClient_withEmptyRegionEndpoint() {
        AmazonDynamoDB client = DynamoSupport.newClient("", "");
        assertNotNull(client);
    }
}