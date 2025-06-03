// Java
package com.inttra.mercury.rates.spot.dynamodb;

import com.amazonaws.services.dynamodbv2.AmazonDynamoDB;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapperConfig;
import com.inttra.mercury.dynamo.respository.module.DynamoDbConfig;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.when;

class DynamoSupportTest {

    @Mock
    private AmazonDynamoDB mockClient;

    @Mock
    private DynamoDbConfig mockConfig;

    @Mock
    private DynamoDBMapperConfig mockMapperConfig;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        when(mockConfig.getEnvironment()).thenReturn("testEnv");
        when(mockConfig.getRegionEndpoint()).thenReturn("http://mock-endpoint");
        when(mockConfig.getSigningRegion()).thenReturn("mock-region");
    }

    @Test
    void testNewMapper_WithEnvironment() {
        DynamoDBMapper mapper = DynamoSupport.newMapper(mockClient, "testEnv", mockMapperConfig);
        assertNotNull(mapper);
    }

    @Test
    void testNewMapper_WithoutEnvironment() {
        DynamoDBMapper mapper = DynamoSupport.newMapper(mockClient, "", mockMapperConfig);
        assertNotNull(mapper);
    }

    @Test
    void testNewMapper_WithDynamoDbConfig() {
        DynamoDBMapper mapper = DynamoSupport.newMapper(mockClient, mockConfig);
        assertNotNull(mapper);
    }

    @Test
    void testNewDynamoDBMapperConfig() {
        DynamoDBMapperConfig config = DynamoSupport.newDynamoDBMapperConfig(mockConfig);
        assertNotNull(config);
        assertEquals("testEnv_", config.getTableNameOverride().getTableNamePrefix());
    }

    @Test
    void testNewClient_WithRegionEndpoint() {
        AmazonDynamoDB client = DynamoSupport.newClient("http://mock-endpoint", "mock-region");
        assertNotNull(client);
    }

    @Test
    void testNewClient_WithoutRegionEndpoint() {
        AmazonDynamoDB client = DynamoSupport.newClient(null, null);
        assertNotNull(client);
    }

    @Test
    void testNewClient_WithDynamoDbConfig() {
        AmazonDynamoDB client = DynamoSupport.newClient(mockConfig);
        assertNotNull(client);
    }

    @Test
    void testNewClient_Default() {
        AmazonDynamoDB client = DynamoSupport.newClient();
        assertNotNull(client);
    }
}