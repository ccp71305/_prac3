package com.inttra.mercury.sifeed.outprocessor.command;

import com.amazonaws.services.dynamodbv2.AmazonDynamoDB;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTableMapper;
import com.amazonaws.services.dynamodbv2.model.*;
import com.amazonaws.services.dynamodbv2.util.TableUtils;
import com.inttra.mercury.common.dynamodb.DynamoSupport;
import com.inttra.mercury.common.vo.Expires;
import com.inttra.mercury.dynamo.respository.module.DynamoDbConfig;
import com.inttra.mercury.sifeed.outprocessor.config.SIFeedApplicationConfig;
import com.inttra.mercury.common.vo.SI;
import com.inttra.mercury.util.CollectionSupport;
import io.dropwizard.core.setup.Bootstrap;
import net.sourceforge.argparse4j.inf.Namespace;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.MockedStatic;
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
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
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

    @Mock
    private DynamoDBTableMapper<?, ?, ?> mockTableMapper;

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

    @Test
    void run_ShouldCreateTable_WhenTableDoesNotExist() throws Exception {
        // Arrange
        when(mockConfig.getDynamoDbConfig()).thenReturn(mockDynamoDbConfig);
        when(mockDynamoDbConfig.getReadCapacityUnits()).thenReturn(5L);
        when(mockDynamoDbConfig.getWriteCapacityUnits()).thenReturn(5L);
        when(mockDynamoDbConfig.isSseEnabled()).thenReturn(true);
        
        List<Class<?>> tables = Collections.singletonList(SI.class);
        
        CreateTableRequest createTableRequest = new CreateTableRequest()
                .withTableName("SI-Table");
        
        TableDescription tableDescription = new TableDescription()
                .withTableName("SI-Table");
        
        when(mockMapper.generateCreateTableRequest(SI.class)).thenReturn(createTableRequest);
        when(mockMapper.newTableMapper(SI.class)).thenReturn((DynamoDBTableMapper) mockTableMapper);
        when(mockTableMapper.describeTable()).thenReturn(tableDescription);

        try (MockedStatic<DynamoSupport> dynamoSupportMock = mockStatic(DynamoSupport.class);
             MockedStatic<CollectionSupport> collectionSupportMock = mockStatic(CollectionSupport.class);
             MockedStatic<TableUtils> tableUtilsMock = mockStatic(TableUtils.class)) {
            
            dynamoSupportMock.when(() -> DynamoSupport.newClient(mockDynamoDbConfig))
                    .thenReturn(mockClient);
            dynamoSupportMock.when(() -> DynamoSupport.newMapper(mockClient, mockDynamoDbConfig))
                    .thenReturn(mockMapper);
            collectionSupportMock.when(() -> CollectionSupport.list(SI.class))
                    .thenReturn(tables);
            tableUtilsMock.when(() -> TableUtils.createTableIfNotExists(eq(mockClient), any(CreateTableRequest.class)))
                    .thenReturn(true);
            tableUtilsMock.when(() -> TableUtils.waitUntilActive(mockClient, "SI-Table"))
                    .thenAnswer(invocation -> null);

            // Act
            createTables.run(mockBootstrap, mockNamespace, mockConfig);

            // Assert
            verify(mockConfig).getDynamoDbConfig();
            verify(mockMapper).generateCreateTableRequest(SI.class);
            verify(mockMapper).newTableMapper(SI.class);
            verify(mockTableMapper).describeTable();
            dynamoSupportMock.verify(() -> DynamoSupport.newClient(mockDynamoDbConfig), times(1));
            dynamoSupportMock.verify(() -> DynamoSupport.newMapper(mockClient, mockDynamoDbConfig), times(1));
            collectionSupportMock.verify(() -> CollectionSupport.list(SI.class), times(1));
            tableUtilsMock.verify(() -> TableUtils.createTableIfNotExists(eq(mockClient), any(CreateTableRequest.class)), times(1));
            tableUtilsMock.verify(() -> TableUtils.waitUntilActive(mockClient, "SI-Table"), times(1));
        }
    }

    @Test
    void run_ShouldSkipTable_WhenTableAlreadyExists() throws Exception {
        // Arrange
        when(mockConfig.getDynamoDbConfig()).thenReturn(mockDynamoDbConfig);
        when(mockDynamoDbConfig.getReadCapacityUnits()).thenReturn(5L);
        when(mockDynamoDbConfig.getWriteCapacityUnits()).thenReturn(5L);
        when(mockDynamoDbConfig.isSseEnabled()).thenReturn(true);
        
        List<Class<?>> tables = Collections.singletonList(SI.class);
        
        CreateTableRequest createTableRequest = new CreateTableRequest()
                .withTableName("SI-Table")
                .withGlobalSecondaryIndexes((List<GlobalSecondaryIndex>) null);
        
        DescribeTableResult describeTableResult = new DescribeTableResult()
                .withTable(new TableDescription().withTableName("SI-Table"));
        
        when(mockMapper.generateCreateTableRequest(SI.class)).thenReturn(createTableRequest);
        when(mockMapper.newTableMapper(SI.class)).thenReturn((DynamoDBTableMapper) mockTableMapper);
        when(mockClient.describeTable("SI-Table")).thenReturn(describeTableResult);

        try (MockedStatic<DynamoSupport> dynamoSupportMock = mockStatic(DynamoSupport.class);
             MockedStatic<CollectionSupport> collectionSupportMock = mockStatic(CollectionSupport.class);
             MockedStatic<TableUtils> tableUtilsMock = mockStatic(TableUtils.class)) {
            
            dynamoSupportMock.when(() -> DynamoSupport.newClient(mockDynamoDbConfig))
                    .thenReturn(mockClient);
            dynamoSupportMock.when(() -> DynamoSupport.newMapper(mockClient, mockDynamoDbConfig))
                    .thenReturn(mockMapper);
            collectionSupportMock.when(() -> CollectionSupport.list(SI.class))
                    .thenReturn(tables);
            tableUtilsMock.when(() -> TableUtils.createTableIfNotExists(eq(mockClient), any(CreateTableRequest.class)))
                    .thenReturn(false);

            // Act
            createTables.run(mockBootstrap, mockNamespace, mockConfig);

            // Assert
            verify(mockConfig).getDynamoDbConfig();
            verify(mockMapper).generateCreateTableRequest(SI.class);
            verify(mockMapper).newTableMapper(SI.class);
            verify(mockTableMapper, never()).describeTable();
            dynamoSupportMock.verify(() -> DynamoSupport.newClient(mockDynamoDbConfig), times(1));
            tableUtilsMock.verify(() -> TableUtils.createTableIfNotExists(eq(mockClient), any(CreateTableRequest.class)), times(1));
            tableUtilsMock.verify(() -> TableUtils.waitUntilActive(any(), anyString()), never());
        }
    }

    @Test
    void run_ShouldSetTTL_WhenTableImplementsExpiresInterface() throws Exception {
        // Arrange
        when(mockConfig.getDynamoDbConfig()).thenReturn(mockDynamoDbConfig);
        when(mockDynamoDbConfig.getReadCapacityUnits()).thenReturn(5L);
        when(mockDynamoDbConfig.getWriteCapacityUnits()).thenReturn(5L);
        when(mockDynamoDbConfig.isSseEnabled()).thenReturn(true);
        
        // SI implements Expires interface
        List<Class<?>> tables = Collections.singletonList(SI.class);
        
        CreateTableRequest createTableRequest = new CreateTableRequest()
                .withTableName("SI-Table");
        
        TableDescription tableDescription = new TableDescription()
                .withTableName("SI-Table");
        
        when(mockMapper.generateCreateTableRequest(SI.class)).thenReturn(createTableRequest);
        when(mockMapper.newTableMapper(SI.class)).thenReturn((DynamoDBTableMapper) mockTableMapper);
        when(mockTableMapper.describeTable()).thenReturn(tableDescription);
        when(mockClient.updateTimeToLive(any(UpdateTimeToLiveRequest.class)))
                .thenReturn(new UpdateTimeToLiveResult());

        try (MockedStatic<DynamoSupport> dynamoSupportMock = mockStatic(DynamoSupport.class);
             MockedStatic<CollectionSupport> collectionSupportMock = mockStatic(CollectionSupport.class);
             MockedStatic<TableUtils> tableUtilsMock = mockStatic(TableUtils.class)) {
            
            dynamoSupportMock.when(() -> DynamoSupport.newClient(mockDynamoDbConfig))
                    .thenReturn(mockClient);
            dynamoSupportMock.when(() -> DynamoSupport.newMapper(mockClient, mockDynamoDbConfig))
                    .thenReturn(mockMapper);
            collectionSupportMock.when(() -> CollectionSupport.list(SI.class))
                    .thenReturn(tables);
            tableUtilsMock.when(() -> TableUtils.createTableIfNotExists(eq(mockClient), any(CreateTableRequest.class)))
                    .thenReturn(true);
            tableUtilsMock.when(() -> TableUtils.waitUntilActive(mockClient, "SI-Table"))
                    .thenAnswer(invocation -> null);

            // Act
            createTables.run(mockBootstrap, mockNamespace, mockConfig);

            // Assert
            ArgumentCaptor<UpdateTimeToLiveRequest> ttlCaptor = ArgumentCaptor.forClass(UpdateTimeToLiveRequest.class);
            verify(mockClient).updateTimeToLive(ttlCaptor.capture());
            
            UpdateTimeToLiveRequest capturedRequest = ttlCaptor.getValue();
            assertEquals("SI-Table", capturedRequest.getTableName());
            assertNotNull(capturedRequest.getTimeToLiveSpecification());
            assertTrue(capturedRequest.getTimeToLiveSpecification().getEnabled());
            assertEquals(Expires.EXPIRES_ON_ATTRIBUTE_NAME, capturedRequest.getTimeToLiveSpecification().getAttributeName());
        }
    }

    @Test
    void run_ShouldHandleTTLException_WhenUpdateTimeToLiveFails() throws Exception {
        // Arrange
        when(mockConfig.getDynamoDbConfig()).thenReturn(mockDynamoDbConfig);
        when(mockDynamoDbConfig.getReadCapacityUnits()).thenReturn(5L);
        when(mockDynamoDbConfig.getWriteCapacityUnits()).thenReturn(5L);
        when(mockDynamoDbConfig.isSseEnabled()).thenReturn(true);
        
        // SI implements Expires interface
        List<Class<?>> tables = Collections.singletonList(SI.class);
        
        CreateTableRequest createTableRequest = new CreateTableRequest()
                .withTableName("SI-Table");
        
        TableDescription tableDescription = new TableDescription()
                .withTableName("SI-Table");
        
        when(mockMapper.generateCreateTableRequest(SI.class)).thenReturn(createTableRequest);
        when(mockMapper.newTableMapper(SI.class)).thenReturn((DynamoDBTableMapper) mockTableMapper);
        when(mockTableMapper.describeTable()).thenReturn(tableDescription);
        when(mockClient.updateTimeToLive(any(UpdateTimeToLiveRequest.class)))
                .thenThrow(new AmazonDynamoDBException("TTL update failed"));

        try (MockedStatic<DynamoSupport> dynamoSupportMock = mockStatic(DynamoSupport.class);
             MockedStatic<CollectionSupport> collectionSupportMock = mockStatic(CollectionSupport.class);
             MockedStatic<TableUtils> tableUtilsMock = mockStatic(TableUtils.class)) {
            
            dynamoSupportMock.when(() -> DynamoSupport.newClient(mockDynamoDbConfig))
                    .thenReturn(mockClient);
            dynamoSupportMock.when(() -> DynamoSupport.newMapper(mockClient, mockDynamoDbConfig))
                    .thenReturn(mockMapper);
            collectionSupportMock.when(() -> CollectionSupport.list(SI.class))
                    .thenReturn(tables);
            tableUtilsMock.when(() -> TableUtils.createTableIfNotExists(eq(mockClient), any(CreateTableRequest.class)))
                    .thenReturn(true);
            tableUtilsMock.when(() -> TableUtils.waitUntilActive(mockClient, "SI-Table"))
                    .thenAnswer(invocation -> null);

            // Act - should not throw exception
            createTables.run(mockBootstrap, mockNamespace, mockConfig);

            // Assert - exception was caught and logged
            verify(mockClient).updateTimeToLive(any(UpdateTimeToLiveRequest.class));
            verify(mockTableMapper).describeTable();
        }
    }

    @Test
    void run_ShouldProcessMultipleTables() throws Exception {
        // Arrange
        when(mockConfig.getDynamoDbConfig()).thenReturn(mockDynamoDbConfig);
        when(mockDynamoDbConfig.getReadCapacityUnits()).thenReturn(5L);
        when(mockDynamoDbConfig.getWriteCapacityUnits()).thenReturn(5L);
        when(mockDynamoDbConfig.isSseEnabled()).thenReturn(true);
        
        List<Class<?>> tables = Arrays.asList(SI.class, SI.class);
        
        CreateTableRequest createTableRequest1 = new CreateTableRequest()
                .withTableName("SI-Table-1");
        CreateTableRequest createTableRequest2 = new CreateTableRequest()
                .withTableName("SI-Table-2");
        
        TableDescription tableDescription1 = new TableDescription()
                .withTableName("SI-Table-1");
        TableDescription tableDescription2 = new TableDescription()
                .withTableName("SI-Table-2");
        
        DynamoDBTableMapper<?, ?, ?> mockTableMapper1 = mock(DynamoDBTableMapper.class);
        DynamoDBTableMapper<?, ?, ?> mockTableMapper2 = mock(DynamoDBTableMapper.class);
        
        when(mockMapper.generateCreateTableRequest(SI.class))
                .thenReturn(createTableRequest1)
                .thenReturn(createTableRequest2);
        when(mockMapper.newTableMapper(SI.class))
                .thenReturn((DynamoDBTableMapper) mockTableMapper1)
                .thenReturn((DynamoDBTableMapper) mockTableMapper2);
        when(mockTableMapper1.describeTable()).thenReturn(tableDescription1);
        when(mockTableMapper2.describeTable()).thenReturn(tableDescription2);

        try (MockedStatic<DynamoSupport> dynamoSupportMock = mockStatic(DynamoSupport.class);
             MockedStatic<CollectionSupport> collectionSupportMock = mockStatic(CollectionSupport.class);
             MockedStatic<TableUtils> tableUtilsMock = mockStatic(TableUtils.class)) {
            
            dynamoSupportMock.when(() -> DynamoSupport.newClient(mockDynamoDbConfig))
                    .thenReturn(mockClient);
            dynamoSupportMock.when(() -> DynamoSupport.newMapper(mockClient, mockDynamoDbConfig))
                    .thenReturn(mockMapper);
            collectionSupportMock.when(() -> CollectionSupport.list(SI.class))
                    .thenReturn(tables);
            tableUtilsMock.when(() -> TableUtils.createTableIfNotExists(eq(mockClient), any(CreateTableRequest.class)))
                    .thenReturn(true);
            tableUtilsMock.when(() -> TableUtils.waitUntilActive(eq(mockClient), anyString()))
                    .thenAnswer(invocation -> null);

            // Act
            createTables.run(mockBootstrap, mockNamespace, mockConfig);

            // Assert
            verify(mockMapper, times(2)).generateCreateTableRequest(SI.class);
            verify(mockMapper, times(2)).newTableMapper(SI.class);
            verify(mockTableMapper1).describeTable();
            verify(mockTableMapper2).describeTable();
            tableUtilsMock.verify(() -> TableUtils.createTableIfNotExists(eq(mockClient), any(CreateTableRequest.class)), times(2));
            tableUtilsMock.verify(() -> TableUtils.waitUntilActive(mockClient, "SI-Table-1"), times(1));
            tableUtilsMock.verify(() -> TableUtils.waitUntilActive(mockClient, "SI-Table-2"), times(1));
        }
    }
}
