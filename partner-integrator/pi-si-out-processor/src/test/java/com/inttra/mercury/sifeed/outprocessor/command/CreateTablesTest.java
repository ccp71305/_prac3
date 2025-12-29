package com.inttra.mercury.sifeed.outprocessor.command;

import com.amazonaws.services.dynamodbv2.AmazonDynamoDB;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.amazonaws.services.dynamodbv2.model.*;
import com.inttra.mercury.dynamo.respository.module.DynamoDbConfig;
import com.inttra.mercury.sifeed.outprocessor.config.SIFeedApplicationConfig;
import com.inttra.mercury.common.vo.SI;
import io.dropwizard.core.setup.Bootstrap;
import net.sourceforge.argparse4j.inf.Namespace;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CreateTablesTest {

    @Mock
    private Bootstrap<SIFeedApplicationConfig> mockBootstrap;

    @Mock
    private Namespace mockNamespace;

    @Mock
    private SIFeedApplicationConfig mockConfig;

    @Mock
    private DynamoDbConfig mockDynamoDbConfig;

    @Mock
    private AmazonDynamoDB mockClient;

    @Mock
    private DynamoDBMapper mockMapper;

    private CreateTables createTables;

    @BeforeEach
    void setUp() {
        createTables = new CreateTables();
    }

    @Test
    void constructor_ShouldSetCorrectNameAndDescription() {
        // Assert
        assertEquals("create-tables", createTables.getName());
        assertEquals("Create all of the si DynamoDB tables", createTables.getDescription());
    }

    @Test
    void createGlobalSecondaryIndexesIfNotExists_WithMissingIndex_ShouldCreateIndex() throws Exception {
        // Arrange
        GlobalSecondaryIndex gsi = new GlobalSecondaryIndex()
                .withIndexName("NewIndex")
                .withKeySchema(new KeySchemaElement("TestKey", KeyType.HASH))
                .withProjection(new Projection().withProjectionType(ProjectionType.ALL))
                .withProvisionedThroughput(new ProvisionedThroughput(10L, 10L));
        
        CreateTableRequest createTableRequest = new CreateTableRequest()
                .withTableName("SI")
                .withGlobalSecondaryIndexes(gsi)
                .withAttributeDefinitions(new AttributeDefinition("TestKey", "S"));
        
        TableDescription tableDescription = new TableDescription()
                .withTableName("SI")
                .withGlobalSecondaryIndexes(Collections.emptyList());
        
        DescribeTableResult describeTableResult = new DescribeTableResult()
                .withTable(tableDescription);
        
        when(mockClient.describeTable("SI")).thenReturn(describeTableResult);
        when(mockClient.updateTable(any(UpdateTableRequest.class))).thenReturn(new UpdateTableResult());

        // Act
        Method method = CreateTables.class.getDeclaredMethod("createGlobalSecondaryIndexesIfNotExists", 
                AmazonDynamoDB.class, DynamoDBMapper.class, Class.class, CreateTableRequest.class);
        method.setAccessible(true);
        boolean result = (boolean) method.invoke(createTables, mockClient, mockMapper, SI.class, createTableRequest);

        // Assert
        assertTrue(result);
        ArgumentCaptor<UpdateTableRequest> captor = ArgumentCaptor.forClass(UpdateTableRequest.class);
        verify(mockClient).updateTable(captor.capture());
        
        UpdateTableRequest capturedRequest = captor.getValue();
        assertEquals("SI", capturedRequest.getTableName());
        assertEquals(1, capturedRequest.getGlobalSecondaryIndexUpdates().size());
        assertNotNull(capturedRequest.getGlobalSecondaryIndexUpdates().get(0).getCreate());
        assertEquals("NewIndex", capturedRequest.getGlobalSecondaryIndexUpdates().get(0).getCreate().getIndexName());
    }

    @Test
    void createGlobalSecondaryIndexesIfNotExists_WithExistingIndex_ShouldNotCreateIndex() throws Exception {
        // Arrange
        GlobalSecondaryIndex gsi = new GlobalSecondaryIndex()
                .withIndexName("ExistingIndex")
                .withKeySchema(new KeySchemaElement("TestKey", KeyType.HASH))
                .withProjection(new Projection().withProjectionType(ProjectionType.ALL))
                .withProvisionedThroughput(new ProvisionedThroughput(10L, 10L));
        
        CreateTableRequest createTableRequest = new CreateTableRequest()
                .withTableName("SI")
                .withGlobalSecondaryIndexes(gsi);
        
        GlobalSecondaryIndexDescription existingGsiDesc = new GlobalSecondaryIndexDescription()
                .withIndexName("ExistingIndex");
        
        TableDescription tableDescription = new TableDescription()
                .withTableName("SI")
                .withGlobalSecondaryIndexes(existingGsiDesc);
        
        DescribeTableResult describeTableResult = new DescribeTableResult()
                .withTable(tableDescription);
        
        when(mockClient.describeTable("SI")).thenReturn(describeTableResult);

        // Act
        Method method = CreateTables.class.getDeclaredMethod("createGlobalSecondaryIndexesIfNotExists", 
                AmazonDynamoDB.class, DynamoDBMapper.class, Class.class, CreateTableRequest.class);
        method.setAccessible(true);
        boolean result = (boolean) method.invoke(createTables, mockClient, mockMapper, SI.class, createTableRequest);

        // Assert
        assertFalse(result);
        verify(mockClient, never()).updateTable(any(UpdateTableRequest.class));
    }

    @Test
    void createGlobalSecondaryIndexesIfNotExists_WithNoGlobalSecondaryIndexes_ShouldReturnFalse() throws Exception {
        // Arrange
        CreateTableRequest createTableRequest = new CreateTableRequest()
                .withTableName("SI")
                .withGlobalSecondaryIndexes((List<GlobalSecondaryIndex>) null);
        
        TableDescription tableDescription = new TableDescription()
                .withTableName("SI");
        
        DescribeTableResult describeTableResult = new DescribeTableResult()
                .withTable(tableDescription);
        
        when(mockClient.describeTable("SI")).thenReturn(describeTableResult);

        // Act
        Method method = CreateTables.class.getDeclaredMethod("createGlobalSecondaryIndexesIfNotExists", 
                AmazonDynamoDB.class, DynamoDBMapper.class, Class.class, CreateTableRequest.class);
        method.setAccessible(true);
        boolean result = (boolean) method.invoke(createTables, mockClient, mockMapper, SI.class, createTableRequest);

        // Assert
        assertFalse(result);
        verify(mockClient, never()).updateTable(any(UpdateTableRequest.class));
    }

    @Test
    void createGlobalSecondaryIndexesIfNotExists_WithNullExistingIndexes_ShouldHandleGracefully() throws Exception {
        // Arrange
        GlobalSecondaryIndex gsi = new GlobalSecondaryIndex()
                .withIndexName("NewIndex")
                .withKeySchema(new KeySchemaElement("TestKey", KeyType.HASH))
                .withProjection(new Projection().withProjectionType(ProjectionType.ALL))
                .withProvisionedThroughput(new ProvisionedThroughput(10L, 10L));
        
        CreateTableRequest createTableRequest = new CreateTableRequest()
                .withTableName("SI")
                .withGlobalSecondaryIndexes(gsi)
                .withAttributeDefinitions(new AttributeDefinition("TestKey", "S"));
        
        TableDescription tableDescription = new TableDescription()
                .withTableName("SI")
                .withGlobalSecondaryIndexes((List<GlobalSecondaryIndexDescription>) null);
        
        DescribeTableResult describeTableResult = new DescribeTableResult()
                .withTable(tableDescription);
        
        when(mockClient.describeTable("SI")).thenReturn(describeTableResult);
        when(mockClient.updateTable(any(UpdateTableRequest.class))).thenReturn(new UpdateTableResult());

        // Act
        Method method = CreateTables.class.getDeclaredMethod("createGlobalSecondaryIndexesIfNotExists", 
                AmazonDynamoDB.class, DynamoDBMapper.class, Class.class, CreateTableRequest.class);
        method.setAccessible(true);
        boolean result = (boolean) method.invoke(createTables, mockClient, mockMapper, SI.class, createTableRequest);

        // Assert
        assertTrue(result);
        verify(mockClient).updateTable(any(UpdateTableRequest.class));
    }

    @Test
    void createGlobalSecondaryIndexesIfNotExists_WithMultipleIndexes_ShouldCreateAllMissingIndexes() throws Exception {
        // Arrange
        GlobalSecondaryIndex gsi1 = new GlobalSecondaryIndex()
                .withIndexName("Index1")
                .withKeySchema(new KeySchemaElement("Key1", KeyType.HASH))
                .withProjection(new Projection().withProjectionType(ProjectionType.ALL))
                .withProvisionedThroughput(new ProvisionedThroughput(10L, 10L));
        
        GlobalSecondaryIndex gsi2 = new GlobalSecondaryIndex()
                .withIndexName("Index2")
                .withKeySchema(new KeySchemaElement("Key2", KeyType.HASH))
                .withProjection(new Projection().withProjectionType(ProjectionType.ALL))
                .withProvisionedThroughput(new ProvisionedThroughput(10L, 10L));
        
        CreateTableRequest createTableRequest = new CreateTableRequest()
                .withTableName("SI")
                .withGlobalSecondaryIndexes(Arrays.asList(gsi1, gsi2))
                .withAttributeDefinitions(
                        new AttributeDefinition("Key1", "S"),
                        new AttributeDefinition("Key2", "S"));
        
        TableDescription tableDescription = new TableDescription()
                .withTableName("SI")
                .withGlobalSecondaryIndexes(Collections.emptyList());
        
        DescribeTableResult describeTableResult = new DescribeTableResult()
                .withTable(tableDescription);
        
        when(mockClient.describeTable("SI")).thenReturn(describeTableResult);
        when(mockClient.updateTable(any(UpdateTableRequest.class))).thenReturn(new UpdateTableResult());

        // Act
        Method method = CreateTables.class.getDeclaredMethod("createGlobalSecondaryIndexesIfNotExists", 
                AmazonDynamoDB.class, DynamoDBMapper.class, Class.class, CreateTableRequest.class);
        method.setAccessible(true);
        boolean result = (boolean) method.invoke(createTables, mockClient, mockMapper, SI.class, createTableRequest);

        // Assert
        assertTrue(result);
        verify(mockClient, times(2)).updateTable(any(UpdateTableRequest.class));
    }

    @Test
    void createGlobalSecondaryIndexesIfNotExists_WithEmptyConfiguredIndexes_ShouldReturnFalse() throws Exception {
        // Arrange
        CreateTableRequest createTableRequest = new CreateTableRequest()
                .withTableName("SI")
                .withGlobalSecondaryIndexes(Collections.emptyList());
        
        TableDescription tableDescription = new TableDescription()
                .withTableName("SI");
        
        DescribeTableResult describeTableResult = new DescribeTableResult()
                .withTable(tableDescription);
        
        when(mockClient.describeTable("SI")).thenReturn(describeTableResult);

        // Act
        Method method = CreateTables.class.getDeclaredMethod("createGlobalSecondaryIndexesIfNotExists", 
                AmazonDynamoDB.class, DynamoDBMapper.class, Class.class, CreateTableRequest.class);
        method.setAccessible(true);
        boolean result = (boolean) method.invoke(createTables, mockClient, mockMapper, SI.class, createTableRequest);

        // Assert
        assertFalse(result);
        verify(mockClient, never()).updateTable(any(UpdateTableRequest.class));
    }
}
