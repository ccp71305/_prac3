package com.inttra.mercury.booking.dynamodb;

import com.amazonaws.services.dynamodbv2.AmazonDynamoDB;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.amazonaws.services.dynamodbv2.model.CreateTableRequest;
import com.amazonaws.services.dynamodbv2.model.DescribeTableRequest;
import com.amazonaws.services.dynamodbv2.model.DescribeTableResult;
import com.amazonaws.services.dynamodbv2.model.GlobalSecondaryIndex;
import com.amazonaws.services.dynamodbv2.model.GlobalSecondaryIndexDescription;
import com.amazonaws.services.dynamodbv2.model.KeySchemaElement;
import com.amazonaws.services.dynamodbv2.model.Projection;
import com.amazonaws.services.dynamodbv2.model.ProvisionedThroughput;
import com.amazonaws.services.dynamodbv2.model.ResourceNotFoundException;
import com.amazonaws.services.dynamodbv2.model.TableDescription;
import com.amazonaws.services.dynamodbv2.model.UpdateTableRequest;
import com.amazonaws.services.dynamodbv2.model.UpdateTableResult;
import com.inttra.mercury.booking.config.BookingConfig;
import com.inttra.mercury.booking.model.BookingDetail;
import com.inttra.mercury.dynamo.respository.module.DynamoDbConfig;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Unit tests for CreateTables command
 */
class CreateTablesTest {

    private CreateTables createTables;
    private BookingConfig bookingConfig;
    private DynamoDbConfig dynamoDbConfig;
    private AmazonDynamoDB mockClient;
    private DynamoDBMapper mockMapper;

    @BeforeEach
    void setUp() {
        createTables = spy(new CreateTables());
        bookingConfig = mock(BookingConfig.class);
        dynamoDbConfig = mock(DynamoDbConfig.class);
        mockClient = mock(AmazonDynamoDB.class);
        mockMapper = mock(DynamoDBMapper.class);

        when(bookingConfig.getDynamoDbConfig()).thenReturn(dynamoDbConfig);
        
        // Default config values
        when(dynamoDbConfig.getReadCapacityUnits()).thenReturn(10L);
        when(dynamoDbConfig.getWriteCapacityUnits()).thenReturn(10L);
        when(dynamoDbConfig.isSseEnabled()).thenReturn(true);
    }

    @Test
    void constructor_shouldSetCorrectNameAndDescription() {
        // When
        CreateTables cmd = new CreateTables();

        // Then
        assertThat(cmd).isNotNull();
        assertThat(cmd.getName()).isEqualTo("create-tables");
        assertThat(cmd.getDescription()).isEqualTo("Create all of the booking DynamoDB tables");
    }

    @Test
    void createTableIfNotExists_shouldCreateTableWithCorrectProvisionedThroughput() throws Exception {
        // Given
        Class<?> testClass = BookingDetail.class;
        CreateTableRequest createTableRequest = new CreateTableRequest()
                .withTableName("BookingDetail")
                .withProvisionedThroughput(new ProvisionedThroughput(1L, 1L));
        
        when(mockMapper.generateCreateTableRequest(testClass)).thenReturn(createTableRequest);
        when(mockClient.createTable(any(CreateTableRequest.class))).thenReturn(null);
        when(mockClient.describeTable(anyString())).thenThrow(new ResourceNotFoundException("Table not found"));

        // When
        Method method = CreateTables.class.getDeclaredMethod("createTableIfNotExists", 
                AmazonDynamoDB.class, DynamoDBMapper.class, Class.class, DynamoDbConfig.class);
        method.setAccessible(true);
        boolean result = (boolean) method.invoke(createTables, mockClient, mockMapper, testClass, dynamoDbConfig);

        // Then
        ArgumentCaptor<CreateTableRequest> captor = ArgumentCaptor.forClass(CreateTableRequest.class);
        verify(mockClient).createTable(captor.capture());
        
        CreateTableRequest capturedRequest = captor.getValue();
        assertThat(capturedRequest.getProvisionedThroughput().getReadCapacityUnits()).isEqualTo(10L);
        assertThat(capturedRequest.getProvisionedThroughput().getWriteCapacityUnits()).isEqualTo(10L);
        assertThat(result).isTrue();
    }

    @Test
    void createTableIfNotExists_shouldEnableSSEWhenConfigured() throws Exception {
        // Given
        Class<?> testClass = BookingDetail.class;
        CreateTableRequest createTableRequest = new CreateTableRequest()
                .withTableName("BookingDetail");
        
        when(mockMapper.generateCreateTableRequest(testClass)).thenReturn(createTableRequest);
        when(mockClient.createTable(any(CreateTableRequest.class))).thenReturn(null);
        when(mockClient.describeTable(anyString())).thenThrow(new ResourceNotFoundException("Table not found"));
        when(dynamoDbConfig.isSseEnabled()).thenReturn(true);

        // When
        Method method = CreateTables.class.getDeclaredMethod("createTableIfNotExists", 
                AmazonDynamoDB.class, DynamoDBMapper.class, Class.class, DynamoDbConfig.class);
        method.setAccessible(true);
        method.invoke(createTables, mockClient, mockMapper, testClass, dynamoDbConfig);

        // Then
        ArgumentCaptor<CreateTableRequest> captor = ArgumentCaptor.forClass(CreateTableRequest.class);
        verify(mockClient).createTable(captor.capture());
        
        CreateTableRequest capturedRequest = captor.getValue();
        assertThat(capturedRequest.getSSESpecification()).isNotNull();
        assertThat(capturedRequest.getSSESpecification().getEnabled()).isTrue();
    }

    @Test
    void createTableIfNotExists_shouldDisableSSEWhenNotConfigured() throws Exception {
        // Given
        Class<?> testClass = BookingDetail.class;
        CreateTableRequest createTableRequest = new CreateTableRequest()
                .withTableName("BookingDetail");
        
        when(mockMapper.generateCreateTableRequest(testClass)).thenReturn(createTableRequest);
        when(mockClient.createTable(any(CreateTableRequest.class))).thenReturn(null);
        when(mockClient.describeTable(anyString())).thenThrow(new ResourceNotFoundException("Table not found"));
        when(dynamoDbConfig.isSseEnabled()).thenReturn(false);

        // When
        Method method = CreateTables.class.getDeclaredMethod("createTableIfNotExists", 
                AmazonDynamoDB.class, DynamoDBMapper.class, Class.class, DynamoDbConfig.class);
        method.setAccessible(true);
        method.invoke(createTables, mockClient, mockMapper, testClass, dynamoDbConfig);

        // Then
        ArgumentCaptor<CreateTableRequest> captor = ArgumentCaptor.forClass(CreateTableRequest.class);
        verify(mockClient).createTable(captor.capture());
        
        CreateTableRequest capturedRequest = captor.getValue();
        assertThat(capturedRequest.getSSESpecification()).isNotNull();
        assertThat(capturedRequest.getSSESpecification().getEnabled()).isFalse();
    }

    @Test
    void createTableIfNotExists_shouldSetProvisionedThroughputForGlobalSecondaryIndexes() throws Exception {
        // Given
        Class<?> testClass = BookingDetail.class;
        GlobalSecondaryIndex gsi1 = new GlobalSecondaryIndex()
                .withIndexName("TestIndex1")
                .withProvisionedThroughput(new ProvisionedThroughput(1L, 1L));
        GlobalSecondaryIndex gsi2 = new GlobalSecondaryIndex()
                .withIndexName("TestIndex2")
                .withProvisionedThroughput(new ProvisionedThroughput(2L, 2L));
        
        CreateTableRequest createTableRequest = new CreateTableRequest()
                .withTableName("BookingDetail")
                .withGlobalSecondaryIndexes(Arrays.asList(gsi1, gsi2));
        
        when(mockMapper.generateCreateTableRequest(testClass)).thenReturn(createTableRequest);
        when(mockClient.createTable(any(CreateTableRequest.class))).thenReturn(null);
        when(mockClient.describeTable(anyString())).thenThrow(new ResourceNotFoundException("Table not found"));

        // When
        Method method = CreateTables.class.getDeclaredMethod("createTableIfNotExists", 
                AmazonDynamoDB.class, DynamoDBMapper.class, Class.class, DynamoDbConfig.class);
        method.setAccessible(true);
        method.invoke(createTables, mockClient, mockMapper, testClass, dynamoDbConfig);

        // Then
        ArgumentCaptor<CreateTableRequest> captor = ArgumentCaptor.forClass(CreateTableRequest.class);
        verify(mockClient).createTable(captor.capture());
        
        CreateTableRequest capturedRequest = captor.getValue();
        assertThat(capturedRequest.getGlobalSecondaryIndexes()).hasSize(2);
        capturedRequest.getGlobalSecondaryIndexes().forEach(gsi -> {
            assertThat(gsi.getProvisionedThroughput().getReadCapacityUnits()).isEqualTo(10L);
            assertThat(gsi.getProvisionedThroughput().getWriteCapacityUnits()).isEqualTo(10L);
        });
    }

    @Test
    void createTableIfNotExists_shouldReturnFalseWhenTableAlreadyExists() throws Exception {
        // Given
        Class<?> testClass = BookingDetail.class;
        CreateTableRequest createTableRequest = new CreateTableRequest()
                .withTableName("BookingDetail")
                .withGlobalSecondaryIndexes(Collections.emptyList());
        
        when(mockMapper.generateCreateTableRequest(testClass)).thenReturn(createTableRequest);
        
        // Mock table already exists - describeTable succeeds
        DescribeTableResult describeTableResult = new DescribeTableResult()
                .withTable(new TableDescription()
                        .withTableName("BookingDetail")
                        .withGlobalSecondaryIndexes(Collections.emptyList()));
        when(mockClient.describeTable(any(DescribeTableRequest.class))).thenReturn(describeTableResult);
        when(mockClient.describeTable("BookingDetail")).thenReturn(describeTableResult);

        // When
        Method method = CreateTables.class.getDeclaredMethod("createTableIfNotExists", 
                AmazonDynamoDB.class, DynamoDBMapper.class, Class.class, DynamoDbConfig.class);
        method.setAccessible(true);
        method.invoke(createTables, mockClient, mockMapper, testClass, dynamoDbConfig);

        // Then - verify no GSI updates when table exists with no new GSI
        verify(mockClient, never()).updateTable(any(UpdateTableRequest.class));
    }

    @Test
    void createGlobalSecondaryIndexesIfNotExists_shouldCreateMissingIndex() throws Exception {
        // Given
        String tableName = "TestTable";
        GlobalSecondaryIndex newIndex = new GlobalSecondaryIndex()
                .withIndexName("NewIndex")
                .withKeySchema(new KeySchemaElement("key", "HASH"))
                .withProjection(new Projection())
                .withProvisionedThroughput(new ProvisionedThroughput(10L, 10L));
        
        CreateTableRequest createTableRequest = new CreateTableRequest()
                .withTableName(tableName)
                .withGlobalSecondaryIndexes(Arrays.asList(newIndex));
        
        // Mock existing table with no GSI
        TableDescription tableDescription = new TableDescription()
                .withTableName(tableName)
                .withGlobalSecondaryIndexes(Collections.emptyList());
        DescribeTableResult describeTableResult = new DescribeTableResult()
                .withTable(tableDescription);
        
        when(mockClient.describeTable(tableName)).thenReturn(describeTableResult);
        when(mockClient.updateTable(any(UpdateTableRequest.class))).thenReturn(new UpdateTableResult());

        // When
        Method method = CreateTables.class.getDeclaredMethod("createGlobalSecondaryIndexesIfNotExists", 
                AmazonDynamoDB.class, DynamoDBMapper.class, Class.class, CreateTableRequest.class);
        method.setAccessible(true);
        boolean result = (boolean) method.invoke(createTables, mockClient, mockMapper, BookingDetail.class, createTableRequest);

        // Then
        assertThat(result).isTrue();
        ArgumentCaptor<UpdateTableRequest> captor = ArgumentCaptor.forClass(UpdateTableRequest.class);
        verify(mockClient).updateTable(captor.capture());
        
        UpdateTableRequest updateRequest = captor.getValue();
        assertThat(updateRequest.getTableName()).isEqualTo(tableName);
        assertThat(updateRequest.getGlobalSecondaryIndexUpdates()).hasSize(1);
        
        assertThat(updateRequest.getGlobalSecondaryIndexUpdates().get(0).getCreate()).isNotNull();
        assertThat(updateRequest.getGlobalSecondaryIndexUpdates().get(0).getCreate().getIndexName()).isEqualTo("NewIndex");
    }

    @Test
    void createGlobalSecondaryIndexesIfNotExists_shouldNotCreateExistingIndex() throws Exception {
        // Given
        String tableName = "TestTable";
        String existingIndexName = "ExistingIndex";
        
        GlobalSecondaryIndex configuredIndex = new GlobalSecondaryIndex()
                .withIndexName(existingIndexName)
                .withProvisionedThroughput(new ProvisionedThroughput(10L, 10L));
        
        CreateTableRequest createTableRequest = new CreateTableRequest()
                .withTableName(tableName)
                .withGlobalSecondaryIndexes(Arrays.asList(configuredIndex));
        
        // Mock existing table with the GSI already present
        GlobalSecondaryIndexDescription existingGsi = new GlobalSecondaryIndexDescription()
                .withIndexName(existingIndexName);
        TableDescription tableDescription = new TableDescription()
                .withTableName(tableName)
                .withGlobalSecondaryIndexes(Arrays.asList(existingGsi));
        DescribeTableResult describeTableResult = new DescribeTableResult()
                .withTable(tableDescription);
        
        when(mockClient.describeTable(tableName)).thenReturn(describeTableResult);

        // When
        Method method = CreateTables.class.getDeclaredMethod("createGlobalSecondaryIndexesIfNotExists", 
                AmazonDynamoDB.class, DynamoDBMapper.class, Class.class, CreateTableRequest.class);
        method.setAccessible(true);
        boolean result = (boolean) method.invoke(createTables, mockClient, mockMapper, BookingDetail.class, createTableRequest);

        // Then
        assertThat(result).isFalse();
        verify(mockClient, never()).updateTable(any(UpdateTableRequest.class));
    }

    @Test
    void createGlobalSecondaryIndexesIfNotExists_shouldHandleNullGlobalSecondaryIndexesInCreateRequest() throws Exception {
        // Given
        String tableName = "TestTable";
        CreateTableRequest createTableRequest = new CreateTableRequest()
                .withTableName(tableName)
                .withGlobalSecondaryIndexes((List<GlobalSecondaryIndex>) null);
        
        TableDescription tableDescription = new TableDescription()
                .withTableName(tableName);
        DescribeTableResult describeTableResult = new DescribeTableResult()
                .withTable(tableDescription);
        
        when(mockClient.describeTable(tableName)).thenReturn(describeTableResult);

        // When
        Method method = CreateTables.class.getDeclaredMethod("createGlobalSecondaryIndexesIfNotExists", 
                AmazonDynamoDB.class, DynamoDBMapper.class, Class.class, CreateTableRequest.class);
        method.setAccessible(true);
        boolean result = (boolean) method.invoke(createTables, mockClient, mockMapper, BookingDetail.class, createTableRequest);

        // Then
        assertThat(result).isFalse();
        verify(mockClient, never()).updateTable(any(UpdateTableRequest.class));
    }

    @Test
    void createGlobalSecondaryIndexesIfNotExists_shouldHandleNullGlobalSecondaryIndexesInDescribeResult() throws Exception {
        // Given
        String tableName = "TestTable";
        GlobalSecondaryIndex newIndex = new GlobalSecondaryIndex()
                .withIndexName("NewIndex")
                .withKeySchema(new KeySchemaElement("key", "HASH"))
                .withProjection(new Projection())
                .withProvisionedThroughput(new ProvisionedThroughput(10L, 10L));
        
        CreateTableRequest createTableRequest = new CreateTableRequest()
                .withTableName(tableName)
                .withGlobalSecondaryIndexes(Arrays.asList(newIndex));
        
        // Mock existing table with null GSI list
        TableDescription tableDescription = new TableDescription()
                .withTableName(tableName)
                .withGlobalSecondaryIndexes((List<GlobalSecondaryIndexDescription>) null);
        DescribeTableResult describeTableResult = new DescribeTableResult()
                .withTable(tableDescription);
        
        when(mockClient.describeTable(tableName)).thenReturn(describeTableResult);
        when(mockClient.updateTable(any(UpdateTableRequest.class))).thenReturn(new UpdateTableResult());

        // When
        Method method = CreateTables.class.getDeclaredMethod("createGlobalSecondaryIndexesIfNotExists", 
                AmazonDynamoDB.class, DynamoDBMapper.class, Class.class, CreateTableRequest.class);
        method.setAccessible(true);
        boolean result = (boolean) method.invoke(createTables, mockClient, mockMapper, BookingDetail.class, createTableRequest);

        // Then
        assertThat(result).isTrue();
        verify(mockClient).updateTable(any(UpdateTableRequest.class));
    }

    @Test
    void createGlobalSecondaryIndexesIfNotExists_shouldCreateMultipleMissingIndexes() throws Exception {
        // Given
        String tableName = "TestTable";
        GlobalSecondaryIndex newIndex1 = new GlobalSecondaryIndex()
                .withIndexName("NewIndex1")
                .withKeySchema(new KeySchemaElement("key1", "HASH"))
                .withProjection(new Projection())
                .withProvisionedThroughput(new ProvisionedThroughput(10L, 10L));
        GlobalSecondaryIndex newIndex2 = new GlobalSecondaryIndex()
                .withIndexName("NewIndex2")
                .withKeySchema(new KeySchemaElement("key2", "HASH"))
                .withProjection(new Projection())
                .withProvisionedThroughput(new ProvisionedThroughput(10L, 10L));
        
        CreateTableRequest createTableRequest = new CreateTableRequest()
                .withTableName(tableName)
                .withGlobalSecondaryIndexes(Arrays.asList(newIndex1, newIndex2));
        
        TableDescription tableDescription = new TableDescription()
                .withTableName(tableName)
                .withGlobalSecondaryIndexes(Collections.emptyList());
        DescribeTableResult describeTableResult = new DescribeTableResult()
                .withTable(tableDescription);
        
        when(mockClient.describeTable(tableName)).thenReturn(describeTableResult);
        when(mockClient.updateTable(any(UpdateTableRequest.class))).thenReturn(new UpdateTableResult());

        // When
        Method method = CreateTables.class.getDeclaredMethod("createGlobalSecondaryIndexesIfNotExists", 
                AmazonDynamoDB.class, DynamoDBMapper.class, Class.class, CreateTableRequest.class);
        method.setAccessible(true);
        boolean result = (boolean) method.invoke(createTables, mockClient, mockMapper, BookingDetail.class, createTableRequest);

        // Then
        assertThat(result).isTrue();
        verify(mockClient, times(2)).updateTable(any(UpdateTableRequest.class));
    }

    @Test
    void createGlobalSecondaryIndexesIfNotExists_shouldCreateOnlyMissingIndexes() throws Exception {
        // Given
        String tableName = "TestTable";
        GlobalSecondaryIndex existingIndex = new GlobalSecondaryIndex()
                .withIndexName("ExistingIndex")
                .withProvisionedThroughput(new ProvisionedThroughput(10L, 10L));
        GlobalSecondaryIndex newIndex = new GlobalSecondaryIndex()
                .withIndexName("NewIndex")
                .withKeySchema(new KeySchemaElement("key", "HASH"))
                .withProjection(new Projection())
                .withProvisionedThroughput(new ProvisionedThroughput(10L, 10L));
        
        CreateTableRequest createTableRequest = new CreateTableRequest()
                .withTableName(tableName)
                .withGlobalSecondaryIndexes(Arrays.asList(existingIndex, newIndex));
        
        GlobalSecondaryIndexDescription existingGsi = new GlobalSecondaryIndexDescription()
                .withIndexName("ExistingIndex");
        TableDescription tableDescription = new TableDescription()
                .withTableName(tableName)
                .withGlobalSecondaryIndexes(Arrays.asList(existingGsi));
        DescribeTableResult describeTableResult = new DescribeTableResult()
                .withTable(tableDescription);
        
        when(mockClient.describeTable(tableName)).thenReturn(describeTableResult);
        when(mockClient.updateTable(any(UpdateTableRequest.class))).thenReturn(new UpdateTableResult());

        // When
        Method method = CreateTables.class.getDeclaredMethod("createGlobalSecondaryIndexesIfNotExists", 
                AmazonDynamoDB.class, DynamoDBMapper.class, Class.class, CreateTableRequest.class);
        method.setAccessible(true);
        boolean result = (boolean) method.invoke(createTables, mockClient, mockMapper, BookingDetail.class, createTableRequest);

        // Then
        assertThat(result).isTrue();
        verify(mockClient, times(1)).updateTable(any(UpdateTableRequest.class));
    }
}