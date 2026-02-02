package com.inttra.mercury.blfeed.command;

import com.amazonaws.services.dynamodbv2.AmazonDynamoDB;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTableMapper;
import com.amazonaws.services.dynamodbv2.model.*;
import com.amazonaws.services.dynamodbv2.util.TableUtils;
import com.inttra.mercury.blfeed.config.BLApplicationConfig;
import com.inttra.mercury.blfeed.model.BLVersion;
import com.inttra.mercury.common.dynamodb.DynamoSupport;
import com.inttra.mercury.common.vo.Expires;
import com.inttra.mercury.dynamo.respository.module.DynamoDbConfig;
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

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CreateTablesTest {

    @Mock
    private Bootstrap<BLApplicationConfig> mockBootstrap;

    @Mock
    private Namespace mockNamespace;

    @Mock
    private BLApplicationConfig mockConfig;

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
        assertThat(createTables.getName()).isEqualTo("create-tables");
        assertThat(createTables.getDescription()).isEqualTo("Create all of the bl DynamoDB tables");
    }

    @Test
    void run_ShouldCreateTable_WhenTableDoesNotExist() throws Exception {
        // Arrange
        when(mockConfig.getDynamoDbConfig()).thenReturn(mockDynamoDbConfig);
        when(mockDynamoDbConfig.getReadCapacityUnits()).thenReturn(5L);
        when(mockDynamoDbConfig.getWriteCapacityUnits()).thenReturn(5L);
        when(mockDynamoDbConfig.isSseEnabled()).thenReturn(true);
        
        List<Class<?>> tables = Collections.singletonList(BLVersion.class);
        
        CreateTableRequest createTableRequest = new CreateTableRequest()
                .withTableName("BLVersion-Table");
        
        TableDescription tableDescription = new TableDescription()
                .withTableName("BLVersion-Table");
        
        when(mockMapper.generateCreateTableRequest(BLVersion.class)).thenReturn(createTableRequest);
        when(mockMapper.newTableMapper(BLVersion.class)).thenReturn((DynamoDBTableMapper) mockTableMapper);
        when(mockTableMapper.describeTable()).thenReturn(tableDescription);

        try (MockedStatic<DynamoSupport> dynamoSupportMock = mockStatic(DynamoSupport.class);
             MockedStatic<CollectionSupport> collectionSupportMock = mockStatic(CollectionSupport.class);
             MockedStatic<TableUtils> tableUtilsMock = mockStatic(TableUtils.class)) {
            
            dynamoSupportMock.when(() -> DynamoSupport.newClient(mockDynamoDbConfig))
                    .thenReturn(mockClient);
            dynamoSupportMock.when(() -> DynamoSupport.newMapper(mockClient, mockDynamoDbConfig))
                    .thenReturn(mockMapper);
            collectionSupportMock.when(() -> CollectionSupport.list(BLVersion.class))
                    .thenReturn(tables);
            tableUtilsMock.when(() -> TableUtils.createTableIfNotExists(eq(mockClient), any(CreateTableRequest.class)))
                    .thenReturn(true);
            tableUtilsMock.when(() -> TableUtils.waitUntilActive(mockClient, "BLVersion-Table"))
                    .thenAnswer(invocation -> null);

            // Act
            createTables.run(mockBootstrap, mockNamespace, mockConfig);

            // Assert
            verify(mockConfig).getDynamoDbConfig();
            verify(mockMapper).generateCreateTableRequest(BLVersion.class);
            verify(mockMapper).newTableMapper(BLVersion.class);
            verify(mockTableMapper).describeTable();
            dynamoSupportMock.verify(() -> DynamoSupport.newClient(mockDynamoDbConfig), times(1));
            dynamoSupportMock.verify(() -> DynamoSupport.newMapper(mockClient, mockDynamoDbConfig), times(1));
            collectionSupportMock.verify(() -> CollectionSupport.list(BLVersion.class), times(1));
            tableUtilsMock.verify(() -> TableUtils.createTableIfNotExists(eq(mockClient), any(CreateTableRequest.class)), times(1));
            tableUtilsMock.verify(() -> TableUtils.waitUntilActive(mockClient, "BLVersion-Table"), times(1));
        }
    }

    @Test
    void run_ShouldSkipTable_WhenTableAlreadyExists() throws Exception {
        // Arrange
        when(mockConfig.getDynamoDbConfig()).thenReturn(mockDynamoDbConfig);
        when(mockDynamoDbConfig.getReadCapacityUnits()).thenReturn(5L);
        when(mockDynamoDbConfig.getWriteCapacityUnits()).thenReturn(5L);
        when(mockDynamoDbConfig.isSseEnabled()).thenReturn(true);
        
        List<Class<?>> tables = Collections.singletonList(BLVersion.class);
        
        CreateTableRequest createTableRequest = new CreateTableRequest()
                .withTableName("BLVersion-Table")
                .withGlobalSecondaryIndexes((List<GlobalSecondaryIndex>) null);
        
        DescribeTableResult describeTableResult = new DescribeTableResult()
                .withTable(new TableDescription().withTableName("BLVersion-Table"));
        
        when(mockMapper.generateCreateTableRequest(BLVersion.class)).thenReturn(createTableRequest);
        when(mockMapper.newTableMapper(BLVersion.class)).thenReturn((DynamoDBTableMapper) mockTableMapper);
        when(mockClient.describeTable("BLVersion-Table")).thenReturn(describeTableResult);

        try (MockedStatic<DynamoSupport> dynamoSupportMock = mockStatic(DynamoSupport.class);
             MockedStatic<CollectionSupport> collectionSupportMock = mockStatic(CollectionSupport.class);
             MockedStatic<TableUtils> tableUtilsMock = mockStatic(TableUtils.class)) {
            
            dynamoSupportMock.when(() -> DynamoSupport.newClient(mockDynamoDbConfig))
                    .thenReturn(mockClient);
            dynamoSupportMock.when(() -> DynamoSupport.newMapper(mockClient, mockDynamoDbConfig))
                    .thenReturn(mockMapper);
            collectionSupportMock.when(() -> CollectionSupport.list(BLVersion.class))
                    .thenReturn(tables);
            tableUtilsMock.when(() -> TableUtils.createTableIfNotExists(eq(mockClient), any(CreateTableRequest.class)))
                    .thenReturn(false);

            // Act
            createTables.run(mockBootstrap, mockNamespace, mockConfig);

            // Assert
            verify(mockConfig).getDynamoDbConfig();
            verify(mockMapper).generateCreateTableRequest(BLVersion.class);
            verify(mockMapper).newTableMapper(BLVersion.class);
            verify(mockTableMapper, never()).describeTable();
            dynamoSupportMock.verify(() -> DynamoSupport.newClient(mockDynamoDbConfig), times(1));
            tableUtilsMock.verify(() -> TableUtils.createTableIfNotExists(eq(mockClient), any(CreateTableRequest.class)), times(1));
            tableUtilsMock.verify(() -> TableUtils.waitUntilActive(any(), anyString()), never());
        }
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
                .withTableName("BLVersion")
                .withGlobalSecondaryIndexes(gsi)
                .withAttributeDefinitions(new AttributeDefinition("TestKey", "S"));
        
        TableDescription tableDescription = new TableDescription()
                .withTableName("BLVersion")
                .withGlobalSecondaryIndexes(Collections.emptyList());
        
        DescribeTableResult describeTableResult = new DescribeTableResult()
                .withTable(tableDescription);
        
        when(mockClient.describeTable("BLVersion")).thenReturn(describeTableResult);
        when(mockClient.updateTable(any(UpdateTableRequest.class))).thenReturn(new UpdateTableResult());

        // Act
        Method method = CreateTables.class.getDeclaredMethod("createGlobalSecondaryIndexesIfNotExists", 
                AmazonDynamoDB.class, DynamoDBMapper.class, Class.class, CreateTableRequest.class);
        method.setAccessible(true);
        boolean result = (boolean) method.invoke(createTables, mockClient, mockMapper, BLVersion.class, createTableRequest);

        // Assert
        assertThat(result).isTrue();
        ArgumentCaptor<UpdateTableRequest> captor = ArgumentCaptor.forClass(UpdateTableRequest.class);
        verify(mockClient).updateTable(captor.capture());
        
        UpdateTableRequest capturedRequest = captor.getValue();
        assertThat(capturedRequest.getTableName()).isEqualTo("BLVersion");
        assertThat(capturedRequest.getGlobalSecondaryIndexUpdates()).hasSize(1);
        assertThat(capturedRequest.getGlobalSecondaryIndexUpdates().get(0).getCreate()).isNotNull();
        assertThat(capturedRequest.getGlobalSecondaryIndexUpdates().get(0).getCreate().getIndexName()).isEqualTo("NewIndex");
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
                .withTableName("BLVersion")
                .withGlobalSecondaryIndexes(gsi);
        
        GlobalSecondaryIndexDescription existingGsiDesc = new GlobalSecondaryIndexDescription()
                .withIndexName("ExistingIndex");
        
        TableDescription tableDescription = new TableDescription()
                .withTableName("BLVersion")
                .withGlobalSecondaryIndexes(existingGsiDesc);
        
        DescribeTableResult describeTableResult = new DescribeTableResult()
                .withTable(tableDescription);
        
        when(mockClient.describeTable("BLVersion")).thenReturn(describeTableResult);

        // Act
        Method method = CreateTables.class.getDeclaredMethod("createGlobalSecondaryIndexesIfNotExists", 
                AmazonDynamoDB.class, DynamoDBMapper.class, Class.class, CreateTableRequest.class);
        method.setAccessible(true);
        boolean result = (boolean) method.invoke(createTables, mockClient, mockMapper, BLVersion.class, createTableRequest);

        // Assert
        assertThat(result).isFalse();
        verify(mockClient, never()).updateTable(any(UpdateTableRequest.class));
    }

    @Test
    void createGlobalSecondaryIndexesIfNotExists_WithNoGlobalSecondaryIndexes_ShouldReturnFalse() throws Exception {
        // Arrange
        CreateTableRequest createTableRequest = new CreateTableRequest()
                .withTableName("BLVersion")
                .withGlobalSecondaryIndexes((List<GlobalSecondaryIndex>) null);
        
        TableDescription tableDescription = new TableDescription()
                .withTableName("BLVersion");
        
        DescribeTableResult describeTableResult = new DescribeTableResult()
                .withTable(tableDescription);
        
        when(mockClient.describeTable("BLVersion")).thenReturn(describeTableResult);

        // Act
        Method method = CreateTables.class.getDeclaredMethod("createGlobalSecondaryIndexesIfNotExists", 
                AmazonDynamoDB.class, DynamoDBMapper.class, Class.class, CreateTableRequest.class);
        method.setAccessible(true);
        boolean result = (boolean) method.invoke(createTables, mockClient, mockMapper, BLVersion.class, createTableRequest);

        // Assert
        assertThat(result).isFalse();
        verify(mockClient, never()).updateTable(any(UpdateTableRequest.class));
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
                .withTableName("BLVersion")
                .withGlobalSecondaryIndexes(Arrays.asList(gsi1, gsi2))
                .withAttributeDefinitions(
                        new AttributeDefinition("Key1", "S"),
                        new AttributeDefinition("Key2", "S"));
        
        TableDescription tableDescription = new TableDescription()
                .withTableName("BLVersion")
                .withGlobalSecondaryIndexes(Collections.emptyList());
        
        DescribeTableResult describeTableResult = new DescribeTableResult()
                .withTable(tableDescription);
        
        when(mockClient.describeTable("BLVersion")).thenReturn(describeTableResult);
        when(mockClient.updateTable(any(UpdateTableRequest.class))).thenReturn(new UpdateTableResult());

        // Act
        Method method = CreateTables.class.getDeclaredMethod("createGlobalSecondaryIndexesIfNotExists", 
                AmazonDynamoDB.class, DynamoDBMapper.class, Class.class, CreateTableRequest.class);
        method.setAccessible(true);
        boolean result = (boolean) method.invoke(createTables, mockClient, mockMapper, BLVersion.class, createTableRequest);

        // Assert
        assertThat(result).isTrue();
        verify(mockClient, times(2)).updateTable(any(UpdateTableRequest.class));
    }

    @Test
    void run_ShouldHandleThroughputSettings_WhenCreatingTable() throws Exception {
        // Arrange
        when(mockConfig.getDynamoDbConfig()).thenReturn(mockDynamoDbConfig);
        when(mockDynamoDbConfig.getReadCapacityUnits()).thenReturn(10L);
        when(mockDynamoDbConfig.getWriteCapacityUnits()).thenReturn(15L);
        when(mockDynamoDbConfig.isSseEnabled()).thenReturn(false);
        
        List<Class<?>> tables = Collections.singletonList(BLVersion.class);
        
        CreateTableRequest createTableRequest = new CreateTableRequest()
                .withTableName("BLVersion-Table")
                .withProvisionedThroughput(new ProvisionedThroughput(5L, 5L));
        
        TableDescription tableDescription = new TableDescription()
                .withTableName("BLVersion-Table");
        
        when(mockMapper.generateCreateTableRequest(BLVersion.class)).thenReturn(createTableRequest);
        when(mockMapper.newTableMapper(BLVersion.class)).thenReturn((DynamoDBTableMapper) mockTableMapper);
        when(mockTableMapper.describeTable()).thenReturn(tableDescription);

        try (MockedStatic<DynamoSupport> dynamoSupportMock = mockStatic(DynamoSupport.class);
             MockedStatic<CollectionSupport> collectionSupportMock = mockStatic(CollectionSupport.class);
             MockedStatic<TableUtils> tableUtilsMock = mockStatic(TableUtils.class)) {
            
            dynamoSupportMock.when(() -> DynamoSupport.newClient(mockDynamoDbConfig))
                    .thenReturn(mockClient);
            dynamoSupportMock.when(() -> DynamoSupport.newMapper(mockClient, mockDynamoDbConfig))
                    .thenReturn(mockMapper);
            collectionSupportMock.when(() -> CollectionSupport.list(BLVersion.class))
                    .thenReturn(tables);
            tableUtilsMock.when(() -> TableUtils.createTableIfNotExists(eq(mockClient), any(CreateTableRequest.class)))
                    .thenReturn(true);
            tableUtilsMock.when(() -> TableUtils.waitUntilActive(mockClient, "BLVersion-Table"))
                    .thenAnswer(invocation -> null);

            // Act
            createTables.run(mockBootstrap, mockNamespace, mockConfig);

            // Assert
            ArgumentCaptor<CreateTableRequest> captor = ArgumentCaptor.forClass(CreateTableRequest.class);
            tableUtilsMock.verify(() -> TableUtils.createTableIfNotExists(eq(mockClient), captor.capture()), times(1));
            
            CreateTableRequest capturedRequest = captor.getValue();
            assertThat(capturedRequest.getProvisionedThroughput()).isNotNull();
            assertThat(capturedRequest.getProvisionedThroughput().getReadCapacityUnits()).isEqualTo(10L);
            assertThat(capturedRequest.getProvisionedThroughput().getWriteCapacityUnits()).isEqualTo(15L);
        }
    }

    @Test
    void run_ShouldEnableSSE_WhenSSEIsConfigured() throws Exception {
        // Arrange
        when(mockConfig.getDynamoDbConfig()).thenReturn(mockDynamoDbConfig);
        when(mockDynamoDbConfig.getReadCapacityUnits()).thenReturn(5L);
        when(mockDynamoDbConfig.getWriteCapacityUnits()).thenReturn(5L);
        when(mockDynamoDbConfig.isSseEnabled()).thenReturn(true);
        
        List<Class<?>> tables = Collections.singletonList(BLVersion.class);
        
        CreateTableRequest createTableRequest = new CreateTableRequest()
                .withTableName("BLVersion-Table");
        
        TableDescription tableDescription = new TableDescription()
                .withTableName("BLVersion-Table");
        
        when(mockMapper.generateCreateTableRequest(BLVersion.class)).thenReturn(createTableRequest);
        when(mockMapper.newTableMapper(BLVersion.class)).thenReturn((DynamoDBTableMapper) mockTableMapper);
        when(mockTableMapper.describeTable()).thenReturn(tableDescription);

        try (MockedStatic<DynamoSupport> dynamoSupportMock = mockStatic(DynamoSupport.class);
             MockedStatic<CollectionSupport> collectionSupportMock = mockStatic(CollectionSupport.class);
             MockedStatic<TableUtils> tableUtilsMock = mockStatic(TableUtils.class)) {
            
            dynamoSupportMock.when(() -> DynamoSupport.newClient(mockDynamoDbConfig))
                    .thenReturn(mockClient);
            dynamoSupportMock.when(() -> DynamoSupport.newMapper(mockClient, mockDynamoDbConfig))
                    .thenReturn(mockMapper);
            collectionSupportMock.when(() -> CollectionSupport.list(BLVersion.class))
                    .thenReturn(tables);
            tableUtilsMock.when(() -> TableUtils.createTableIfNotExists(eq(mockClient), any(CreateTableRequest.class)))
                    .thenReturn(true);
            tableUtilsMock.when(() -> TableUtils.waitUntilActive(mockClient, "BLVersion-Table"))
                    .thenAnswer(invocation -> null);

            // Act
            createTables.run(mockBootstrap, mockNamespace, mockConfig);

            // Assert
            ArgumentCaptor<CreateTableRequest> captor = ArgumentCaptor.forClass(CreateTableRequest.class);
            tableUtilsMock.verify(() -> TableUtils.createTableIfNotExists(eq(mockClient), captor.capture()), times(1));
            
            CreateTableRequest capturedRequest = captor.getValue();
            assertThat(capturedRequest.getSSESpecification()).isNotNull();
            assertThat(capturedRequest.getSSESpecification().getEnabled()).isTrue();
        }
    }

    @Test
    void run_ShouldProcessMultipleTables_WhenMultipleTablesExist() throws Exception {
        // Arrange
        when(mockConfig.getDynamoDbConfig()).thenReturn(mockDynamoDbConfig);
        when(mockDynamoDbConfig.getReadCapacityUnits()).thenReturn(5L);
        when(mockDynamoDbConfig.getWriteCapacityUnits()).thenReturn(5L);
        when(mockDynamoDbConfig.isSseEnabled()).thenReturn(false);
        
        List<Class<?>> tables = Arrays.asList(BLVersion.class, Expires.class);
        
        CreateTableRequest blVersionRequest = new CreateTableRequest()
                .withTableName("BLVersion-Table");
        CreateTableRequest expiresRequest = new CreateTableRequest()
                .withTableName("Expires-Table");
        
        TableDescription blVersionDesc = new TableDescription()
                .withTableName("BLVersion-Table");
        TableDescription expiresDesc = new TableDescription()
                .withTableName("Expires-Table");
        
        when(mockMapper.generateCreateTableRequest(BLVersion.class)).thenReturn(blVersionRequest);
        when(mockMapper.generateCreateTableRequest(Expires.class)).thenReturn(expiresRequest);
        when(mockMapper.newTableMapper(BLVersion.class)).thenReturn((DynamoDBTableMapper) mockTableMapper);
        when(mockMapper.newTableMapper(Expires.class)).thenReturn((DynamoDBTableMapper) mockTableMapper);
        when(mockTableMapper.describeTable()).thenReturn(blVersionDesc, expiresDesc);

        try (MockedStatic<DynamoSupport> dynamoSupportMock = mockStatic(DynamoSupport.class);
             MockedStatic<CollectionSupport> collectionSupportMock = mockStatic(CollectionSupport.class);
             MockedStatic<TableUtils> tableUtilsMock = mockStatic(TableUtils.class)) {
            
            dynamoSupportMock.when(() -> DynamoSupport.newClient(mockDynamoDbConfig))
                    .thenReturn(mockClient);
            dynamoSupportMock.when(() -> DynamoSupport.newMapper(mockClient, mockDynamoDbConfig))
                    .thenReturn(mockMapper);
            collectionSupportMock.when(() -> CollectionSupport.list(BLVersion.class))
                    .thenReturn(tables);
            tableUtilsMock.when(() -> TableUtils.createTableIfNotExists(eq(mockClient), any(CreateTableRequest.class)))
                    .thenReturn(true);
            tableUtilsMock.when(() -> TableUtils.waitUntilActive(eq(mockClient), anyString()))
                    .thenAnswer(invocation -> null);

            // Act
            createTables.run(mockBootstrap, mockNamespace, mockConfig);

            // Assert
            verify(mockMapper).generateCreateTableRequest(BLVersion.class);
            verify(mockMapper).generateCreateTableRequest(Expires.class);
            tableUtilsMock.verify(() -> TableUtils.createTableIfNotExists(eq(mockClient), any(CreateTableRequest.class)), times(2));
            tableUtilsMock.verify(() -> TableUtils.waitUntilActive(eq(mockClient), anyString()), times(2));
        }
    }

    @Test
    void createGlobalSecondaryIndexesIfNotExists_WithPartiallyExistingIndexes_ShouldCreateOnlyMissingIndexes() throws Exception {
        // Arrange
        GlobalSecondaryIndex gsi1 = new GlobalSecondaryIndex()
                .withIndexName("ExistingIndex")
                .withKeySchema(new KeySchemaElement("Key1", KeyType.HASH))
                .withProjection(new Projection().withProjectionType(ProjectionType.ALL))
                .withProvisionedThroughput(new ProvisionedThroughput(10L, 10L));
        
        GlobalSecondaryIndex gsi2 = new GlobalSecondaryIndex()
                .withIndexName("NewIndex")
                .withKeySchema(new KeySchemaElement("Key2", KeyType.HASH))
                .withProjection(new Projection().withProjectionType(ProjectionType.ALL))
                .withProvisionedThroughput(new ProvisionedThroughput(10L, 10L));
        
        CreateTableRequest createTableRequest = new CreateTableRequest()
                .withTableName("BLVersion")
                .withGlobalSecondaryIndexes(Arrays.asList(gsi1, gsi2))
                .withAttributeDefinitions(
                        new AttributeDefinition("Key1", "S"),
                        new AttributeDefinition("Key2", "S"));
        
        GlobalSecondaryIndexDescription existingGsiDesc = new GlobalSecondaryIndexDescription()
                .withIndexName("ExistingIndex");
        
        TableDescription tableDescription = new TableDescription()
                .withTableName("BLVersion")
                .withGlobalSecondaryIndexes(existingGsiDesc);
        
        DescribeTableResult describeTableResult = new DescribeTableResult()
                .withTable(tableDescription);
        
        when(mockClient.describeTable("BLVersion")).thenReturn(describeTableResult);
        when(mockClient.updateTable(any(UpdateTableRequest.class))).thenReturn(new UpdateTableResult());

        // Act
        Method method = CreateTables.class.getDeclaredMethod("createGlobalSecondaryIndexesIfNotExists", 
                AmazonDynamoDB.class, DynamoDBMapper.class, Class.class, CreateTableRequest.class);
        method.setAccessible(true);
        boolean result = (boolean) method.invoke(createTables, mockClient, mockMapper, BLVersion.class, createTableRequest);

        // Assert
        assertThat(result).isTrue();
        ArgumentCaptor<UpdateTableRequest> captor = ArgumentCaptor.forClass(UpdateTableRequest.class);
        verify(mockClient, times(1)).updateTable(captor.capture());
        
        UpdateTableRequest capturedRequest = captor.getValue();
        assertThat(capturedRequest.getGlobalSecondaryIndexUpdates()).hasSize(1);
        assertThat(capturedRequest.getGlobalSecondaryIndexUpdates().get(0).getCreate().getIndexName()).isEqualTo("NewIndex");
    }

    @Test
    void createGlobalSecondaryIndexesIfNotExists_ShouldHandleAttributeDefinitions_WhenCreatingIndex() throws Exception {
        // Arrange
        GlobalSecondaryIndex gsi = new GlobalSecondaryIndex()
                .withIndexName("NewIndex")
                .withKeySchema(
                        new KeySchemaElement("HashKey", KeyType.HASH),
                        new KeySchemaElement("RangeKey", KeyType.RANGE))
                .withProjection(new Projection().withProjectionType(ProjectionType.KEYS_ONLY))
                .withProvisionedThroughput(new ProvisionedThroughput(10L, 10L));
        
        CreateTableRequest createTableRequest = new CreateTableRequest()
                .withTableName("BLVersion")
                .withGlobalSecondaryIndexes(gsi)
                .withAttributeDefinitions(
                        new AttributeDefinition("HashKey", "S"),
                        new AttributeDefinition("RangeKey", "N"));
        
        TableDescription tableDescription = new TableDescription()
                .withTableName("BLVersion")
                .withGlobalSecondaryIndexes(Collections.emptyList());
        
        DescribeTableResult describeTableResult = new DescribeTableResult()
                .withTable(tableDescription);
        
        when(mockClient.describeTable("BLVersion")).thenReturn(describeTableResult);
        when(mockClient.updateTable(any(UpdateTableRequest.class))).thenReturn(new UpdateTableResult());

        // Act
        Method method = CreateTables.class.getDeclaredMethod("createGlobalSecondaryIndexesIfNotExists", 
                AmazonDynamoDB.class, DynamoDBMapper.class, Class.class, CreateTableRequest.class);
        method.setAccessible(true);
        boolean result = (boolean) method.invoke(createTables, mockClient, mockMapper, BLVersion.class, createTableRequest);

        // Assert
        assertThat(result).isTrue();
        ArgumentCaptor<UpdateTableRequest> captor = ArgumentCaptor.forClass(UpdateTableRequest.class);
        verify(mockClient).updateTable(captor.capture());
        
        UpdateTableRequest capturedRequest = captor.getValue();
        assertThat(capturedRequest.getAttributeDefinitions()).hasSize(2);
        assertThat(capturedRequest.getAttributeDefinitions())
                .extracting(AttributeDefinition::getAttributeName)
                .containsExactlyInAnyOrder("HashKey", "RangeKey");
    }
}
