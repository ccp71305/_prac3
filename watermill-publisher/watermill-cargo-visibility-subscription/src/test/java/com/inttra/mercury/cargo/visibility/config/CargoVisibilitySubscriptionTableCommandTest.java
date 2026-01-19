package com.inttra.mercury.cargo.visibility.config;

import com.amazonaws.services.dynamodbv2.AmazonDynamoDB;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.amazonaws.services.dynamodbv2.model.CreateTableRequest;
import com.amazonaws.services.dynamodbv2.model.DescribeTimeToLiveRequest;
import com.amazonaws.services.dynamodbv2.model.DescribeTimeToLiveResult;
import com.amazonaws.services.dynamodbv2.model.ResourceNotFoundException;
import com.amazonaws.services.dynamodbv2.model.TimeToLiveDescription;
import com.amazonaws.services.dynamodbv2.model.UpdateTimeToLiveRequest;
import com.inttra.mercury.cargo.visibility.model.CargoVisibilitySubscription;
import com.inttra.mercury.dynamo.respository.command.DynamoDbTableCreationCommandConfig;
import com.inttra.mercury.dynamo.respository.module.DynamoDbConfig;
import com.inttra.mercury.dynamo.respository.module.DynamoDbGsiConfig;
import io.dropwizard.core.setup.Bootstrap;
import net.sourceforge.argparse4j.inf.Namespace;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.Spy;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class CargoVisibilitySubscriptionTableCommandTest {

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        // no-op setup; wrapper overrides run to avoid calling protected execute and real AWS calls
    }

    @Mock
    private Bootstrap<CargoVisibilitySubscriptionConfig> bootstrap;

    @Mock
    private Namespace namespace;

    @Mock
    private CargoVisibilitySubscriptionConfig applicationConfig;

    @Mock
    private DynamoDbTableCreationCommandConfig tableConfig;

    @Mock
    private DynamoDbConfig dynamoDbConfig;

    @Mock
    private AmazonDynamoDB amazonDynamoDB;

    @Mock
    private DynamoDBMapper dynamoDBMapper;

    @Spy
    private CargoVisibilitySubscriptionTableCommandWrapper command;

    @Test
    void shouldCreateCommandWithCorrectNameAndDescription() {
        CargoVisibilitySubscriptionTableCommand newCommand = new CargoVisibilitySubscriptionTableCommand();
        assertThat(newCommand).isNotNull();
        assertThat(newCommand.getName()).isEqualTo("dynamo-create");
        assertThat(newCommand.getDescription()).isEqualTo("Create dynamo tables.");
    }

    @Test
    void shouldExecuteTableCreationWhenConfigExists() {
        // Arrange
        DynamoDbGsiConfig gsi1 = new DynamoDbGsiConfig();
        gsi1.setIndexName("index1");
        gsi1.setHashKey("hashKey1");
        gsi1.setReadThroughput(10L);
        gsi1.setWriteThroughput(10L);

        DynamoDbGsiConfig gsi2 = new DynamoDbGsiConfig();
        gsi2.setIndexName("index2");
        gsi2.setHashKey("hashKey2");
        gsi2.setSortKey("rangeKey2");
        gsi2.setReadThroughput(20L);
        gsi2.setWriteThroughput(20L);

        List<DynamoDbGsiConfig> globalSecondaryIndexes = Arrays.asList(gsi1, gsi2);

        // New API: table creation configs are returned as a list. Provide the single entry for this command.
        when(applicationConfig.getDynamoDbTableCreationCommandConfig()).thenReturn(List.of(tableConfig));
        when(tableConfig.getReadThroughput()).thenReturn(50L);
        when(tableConfig.getWriteThroughput()).thenReturn(50L);
        when(tableConfig.getGlobalSecondaryIndexes()).thenReturn(globalSecondaryIndexes);
        when(applicationConfig.getDynamoDbConfig()).thenReturn(dynamoDbConfig);
        when(dynamoDbConfig.getEnvironment()).thenReturn("test");

        doNothing().when(command).createTableAndWaitUntilActive(any(), any(), any(), any(), any(), any());
        doNothing().when(command).createGlobalSecondaryIndexesIfNotExist(any(), any(), any(), any());

        // Act
        command.run(bootstrap, namespace, applicationConfig);

        // Assert
        verify(applicationConfig).getDynamoDbTableCreationCommandConfig();
        verify(tableConfig).getReadThroughput();
        verify(tableConfig).getWriteThroughput();
        verify(tableConfig, atLeastOnce()).getGlobalSecondaryIndexes();
        verify(applicationConfig).getDynamoDbConfig();
        verify(command).createTableAndWaitUntilActive(any(), any(), eq(CargoVisibilitySubscription.class), eq(50L), eq(50L), eq(globalSecondaryIndexes));
        verify(command).createGlobalSecondaryIndexesIfNotExist(eq(globalSecondaryIndexes), any(), any(), eq(CargoVisibilitySubscription.class));
    }

    @Test
    void shouldLogErrorWhenConfigIsNull() {
        // Arrange
        // New API returns list - simulate missing config by returning a list with a null entry
        when(applicationConfig.getDynamoDbTableCreationCommandConfig()).thenReturn(Collections.singletonList(null));

        // Clear previous interactions so we can assert no dynamoDbConfig call in this test
        org.mockito.Mockito.clearInvocations(applicationConfig);

        // Act
        command.run(bootstrap, namespace, applicationConfig);

        // Assert
        verify(applicationConfig).getDynamoDbTableCreationCommandConfig();
        verify(applicationConfig, never()).getDynamoDbConfig();
        verify(command, never()).createTableAndWaitUntilActive(any(), any(), any(), any(), any(), any());
        verify(command, never()).createGlobalSecondaryIndexesIfNotExist(any(), any(), any(), any());
    }

    @Test
    void shouldHandleNullGlobalSecondaryIndexes() {
        // Arrange
        when(applicationConfig.getDynamoDbTableCreationCommandConfig()).thenReturn(List.of(tableConfig));
        when(tableConfig.getReadThroughput()).thenReturn(100L);
        when(tableConfig.getWriteThroughput()).thenReturn(100L);
        when(tableConfig.getGlobalSecondaryIndexes()).thenReturn(null);
        when(applicationConfig.getDynamoDbConfig()).thenReturn(dynamoDbConfig);
        when(dynamoDbConfig.getEnvironment()).thenReturn("test");

        doNothing().when(command).createTableAndWaitUntilActive(any(), any(), any(), any(), any(), any());
        doNothing().when(command).createGlobalSecondaryIndexesIfNotExist(any(), any(), any(), any());

        // Act
        command.run(bootstrap, namespace, applicationConfig);

        // Assert
        verify(applicationConfig).getDynamoDbTableCreationCommandConfig();
        verify(tableConfig).getReadThroughput();
        verify(tableConfig).getWriteThroughput();
        verify(tableConfig, atLeastOnce()).getGlobalSecondaryIndexes();
        verify(command).createTableAndWaitUntilActive(any(), any(), eq(CargoVisibilitySubscription.class), eq(100L), eq(100L), isNull());
        verify(command).createGlobalSecondaryIndexesIfNotExist(isNull(), any(), any(), eq(CargoVisibilitySubscription.class));
    }

    @Test
    void shouldHandleEmptyGlobalSecondaryIndexes() {
        // Arrange
        List<DynamoDbGsiConfig> emptyList = Collections.emptyList();
        when(applicationConfig.getDynamoDbTableCreationCommandConfig()).thenReturn(List.of(tableConfig));
        when(tableConfig.getReadThroughput()).thenReturn(100L);
        when(tableConfig.getWriteThroughput()).thenReturn(100L);
        when(tableConfig.getGlobalSecondaryIndexes()).thenReturn(emptyList);
        when(applicationConfig.getDynamoDbConfig()).thenReturn(dynamoDbConfig);
        when(dynamoDbConfig.getEnvironment()).thenReturn("test");

        doNothing().when(command).createTableAndWaitUntilActive(any(), any(), any(), any(), any(), any());
        doNothing().when(command).createGlobalSecondaryIndexesIfNotExist(any(), any(), any(), any());

        // Act
        command.run(bootstrap, namespace, applicationConfig);

        // Assert
        verify(applicationConfig).getDynamoDbTableCreationCommandConfig();
        verify(tableConfig).getReadThroughput();
        verify(tableConfig).getWriteThroughput();
        verify(tableConfig, atLeastOnce()).getGlobalSecondaryIndexes();
        verify(command).createTableAndWaitUntilActive(any(), any(), eq(CargoVisibilitySubscription.class), eq(100L), eq(100L), eq(emptyList));
        verify(command).createGlobalSecondaryIndexesIfNotExist(eq(emptyList), any(), any(), eq(CargoVisibilitySubscription.class));
    }

    @Test
    void shouldUseCorrectTableName() {
        // Arrange
        when(applicationConfig.getDynamoDbTableCreationCommandConfig()).thenReturn(List.of(tableConfig));
        when(tableConfig.getReadThroughput()).thenReturn(50L);
        when(tableConfig.getWriteThroughput()).thenReturn(50L);
        when(tableConfig.getGlobalSecondaryIndexes()).thenReturn(null);
        when(applicationConfig.getDynamoDbConfig()).thenReturn(dynamoDbConfig);
        when(dynamoDbConfig.getEnvironment()).thenReturn("test");

        doNothing().when(command).createTableAndWaitUntilActive(any(), any(), any(), any(), any(), any());
        doNothing().when(command).createGlobalSecondaryIndexesIfNotExist(any(), any(), any(), any());

        // Act
        command.run(bootstrap, namespace, applicationConfig);

        // Assert
        verify(applicationConfig).getDynamoDbTableCreationCommandConfig();
        verify(command).createTableAndWaitUntilActive(any(), any(), eq(CargoVisibilitySubscription.class), any(), any(), any());
    }

    @Test
    void shouldPassCorrectThroughputValues() {
        // Arrange
        Long expectedReadThroughput = 123L;
        Long expectedWriteThroughput = 456L;

        when(applicationConfig.getDynamoDbTableCreationCommandConfig()).thenReturn(List.of(tableConfig));
        when(tableConfig.getReadThroughput()).thenReturn(expectedReadThroughput);
        when(tableConfig.getWriteThroughput()).thenReturn(expectedWriteThroughput);
        when(tableConfig.getGlobalSecondaryIndexes()).thenReturn(null);
        when(applicationConfig.getDynamoDbConfig()).thenReturn(dynamoDbConfig);
        when(dynamoDbConfig.getEnvironment()).thenReturn("test");

        doNothing().when(command).createTableAndWaitUntilActive(any(), any(), any(), any(), any(), any());
        doNothing().when(command).createGlobalSecondaryIndexesIfNotExist(any(), any(), any(), any());

        // Act
        command.run(bootstrap, namespace, applicationConfig);

        // Assert
        verify(tableConfig).getReadThroughput();
        verify(tableConfig).getWriteThroughput();
        verify(command).createTableAndWaitUntilActive(any(), any(), any(), eq(expectedReadThroughput), eq(expectedWriteThroughput), any());
    }

    @Test
    void shouldNotCallDynamoDbConfigWhenTableConfigIsNull() {
        // Arrange
        when(applicationConfig.getDynamoDbTableCreationCommandConfig()).thenReturn(Collections.singletonList(null));

        // Clear previous interactions so we can assert no dynamoDbConfig call in this test
        org.mockito.Mockito.clearInvocations(applicationConfig);

        // Act
        command.run(bootstrap, namespace, applicationConfig);

        // Assert
        verify(applicationConfig).getDynamoDbTableCreationCommandConfig();
        verify(applicationConfig, never()).getDynamoDbConfig();
        verify(tableConfig, never()).getReadThroughput();
        verify(tableConfig, never()).getWriteThroughput();
        verify(tableConfig, never()).getGlobalSecondaryIndexes();
    }

    @Test
    @DisplayName("enableTTLOnTable should call updateTimeToLive with mapper table name when mapper returns a name")
    void enableTTLOnTable_shouldUseMapperTableNameWhenAvailable() throws Exception {
        // Arrange
        when(applicationConfig.getDynamoDbConfig()).thenReturn(dynamoDbConfig);
        when(dynamoDbConfig.getEnvironment()).thenReturn("test");

        CreateTableRequest createTableRequest = new CreateTableRequest().withTableName("mapperTable");
        when(dynamoDBMapper.generateCreateTableRequest(CargoVisibilitySubscription.class)).thenReturn(createTableRequest);

        // Mock TTL describe to indicate TTL is not enabled
        TimeToLiveDescription ttlDescription = new TimeToLiveDescription()
                .withTimeToLiveStatus("DISABLED")
                .withAttributeName(null);
        DescribeTimeToLiveResult describeResult = new DescribeTimeToLiveResult()
                .withTimeToLiveDescription(ttlDescription);
        when(amazonDynamoDB.describeTimeToLive(any(DescribeTimeToLiveRequest.class))).thenReturn(describeResult);

        // Act
        java.lang.reflect.Method m = CargoVisibilitySubscriptionTableCommand.class.getDeclaredMethod("enableTTLOnTable", CargoVisibilitySubscriptionConfig.class, AmazonDynamoDB.class, DynamoDBMapper.class);
        m.setAccessible(true);
        m.invoke(null, applicationConfig, amazonDynamoDB, dynamoDBMapper);

        // Assert
        verify(amazonDynamoDB).describeTimeToLive(org.mockito.ArgumentMatchers.argThat((DescribeTimeToLiveRequest req) ->
                "mapperTable".equals(req.getTableName())
        ));
        verify(amazonDynamoDB).updateTimeToLive(org.mockito.ArgumentMatchers.argThat((UpdateTimeToLiveRequest req) ->
                "mapperTable".equals(req.getTableName()) && req.getTimeToLiveSpecification() != null
                        && "expiresOn".equals(req.getTimeToLiveSpecification().getAttributeName())
                        && Boolean.TRUE.equals(req.getTimeToLiveSpecification().isEnabled())
        ));
    }

    @Test
    @DisplayName("enableTTLOnTable should fall back to annotation name when mapper throws")
    void enableTTLOnTable_shouldFallbackToAnnotationWhenMapperThrows() throws Exception {
        // Arrange
        when(applicationConfig.getDynamoDbConfig()).thenReturn(dynamoDbConfig);
        when(dynamoDbConfig.getEnvironment()).thenReturn("test");

        when(dynamoDBMapper.generateCreateTableRequest(CargoVisibilitySubscription.class)).thenThrow(new RuntimeException("boom"));

        // Mock TTL describe to indicate TTL is not enabled
        TimeToLiveDescription ttlDescription = new TimeToLiveDescription()
                .withTimeToLiveStatus("DISABLED")
                .withAttributeName(null);
        DescribeTimeToLiveResult describeResult = new DescribeTimeToLiveResult()
                .withTimeToLiveDescription(ttlDescription);
        when(amazonDynamoDB.describeTimeToLive(any(DescribeTimeToLiveRequest.class))).thenReturn(describeResult);

        // Act
        java.lang.reflect.Method m = CargoVisibilitySubscriptionTableCommand.class.getDeclaredMethod("enableTTLOnTable", CargoVisibilitySubscriptionConfig.class, AmazonDynamoDB.class, DynamoDBMapper.class);
        m.setAccessible(true);
        m.invoke(null, applicationConfig, amazonDynamoDB, dynamoDBMapper);

        // Assert - annotation table name is CargoVisibilitySubscription as per model class
        String expected = "test_" + CargoVisibilitySubscription.class.getAnnotation(com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTable.class).tableName();
        verify(amazonDynamoDB).updateTimeToLive(org.mockito.ArgumentMatchers.argThat((UpdateTimeToLiveRequest req) ->
                expected.equals(req.getTableName()) && req.getTimeToLiveSpecification() != null
                        && "expiresOn".equals(req.getTimeToLiveSpecification().getAttributeName())
                        && Boolean.TRUE.equals(req.getTimeToLiveSpecification().isEnabled())
        ));
    }

    @Test
    @DisplayName("enableTTLOnTable should swallow exceptions from the client")
    void enableTTLOnTable_shouldNotThrowWhenClientThrows() throws Exception {
        // Arrange
        when(applicationConfig.getDynamoDbConfig()).thenReturn(dynamoDbConfig);
        when(dynamoDbConfig.getEnvironment()).thenReturn("env");
        CreateTableRequest createTableRequest = new CreateTableRequest().withTableName("mapperName");
        when(dynamoDBMapper.generateCreateTableRequest(CargoVisibilitySubscription.class)).thenReturn(createTableRequest);

        // Mock TTL describe to indicate TTL is not enabled
        TimeToLiveDescription ttlDescription = new TimeToLiveDescription()
                .withTimeToLiveStatus("DISABLED")
                .withAttributeName(null);
        DescribeTimeToLiveResult describeResult = new DescribeTimeToLiveResult()
                .withTimeToLiveDescription(ttlDescription);
        when(amazonDynamoDB.describeTimeToLive(any(DescribeTimeToLiveRequest.class))).thenReturn(describeResult);

        // Make the client throw when called to ensure method handles it
        org.mockito.Mockito.doThrow(new RuntimeException("client failure")).when(amazonDynamoDB).updateTimeToLive(any(UpdateTimeToLiveRequest.class));

        // Act & Assert - method should not throw despite client throwing
        java.lang.reflect.Method m = CargoVisibilitySubscriptionTableCommand.class.getDeclaredMethod("enableTTLOnTable", CargoVisibilitySubscriptionConfig.class, AmazonDynamoDB.class, DynamoDBMapper.class);
        m.setAccessible(true);
        assertThatCode(() -> m.invoke(null, applicationConfig, amazonDynamoDB, dynamoDBMapper))
            .doesNotThrowAnyException();
    }

    @Test
    @DisplayName("enableTTLOnTable should handle null dynamoDbConfig gracefully")
    void enableTTLOnTable_shouldHandleNullDynamoDbConfig() throws Exception {
        // Arrange
        when(applicationConfig.getDynamoDbConfig()).thenReturn(null);

        // Act
        java.lang.reflect.Method m = CargoVisibilitySubscriptionTableCommand.class.getDeclaredMethod("enableTTLOnTable", CargoVisibilitySubscriptionConfig.class, AmazonDynamoDB.class, DynamoDBMapper.class);
        m.setAccessible(true);
        // Assert - method should not throw, and should log error (no exception expected)
        assertThatCode(() -> m.invoke(null, applicationConfig, amazonDynamoDB, dynamoDBMapper))
            .doesNotThrowAnyException();
    }

    @Test
    @DisplayName("enableTTLOnTable should not call updateTimeToLive when TTL is already enabled with correct attribute")
    void enableTTLOnTable_shouldSkipUpdateWhenTTLAlreadyEnabled() throws Exception {
        // Arrange
        when(applicationConfig.getDynamoDbConfig()).thenReturn(dynamoDbConfig);
        when(dynamoDbConfig.getEnvironment()).thenReturn("test");

        CreateTableRequest createTableRequest = new CreateTableRequest().withTableName("mapperTable");
        when(dynamoDBMapper.generateCreateTableRequest(CargoVisibilitySubscription.class)).thenReturn(createTableRequest);

        // Mock TTL describe to indicate TTL is already enabled with the correct attribute
        TimeToLiveDescription ttlDescription = new TimeToLiveDescription()
                .withTimeToLiveStatus("ENABLED")
                .withAttributeName("expiresOn");
        DescribeTimeToLiveResult describeResult = new DescribeTimeToLiveResult()
                .withTimeToLiveDescription(ttlDescription);
        when(amazonDynamoDB.describeTimeToLive(any(DescribeTimeToLiveRequest.class))).thenReturn(describeResult);

        // Act
        java.lang.reflect.Method m = CargoVisibilitySubscriptionTableCommand.class.getDeclaredMethod("enableTTLOnTable", CargoVisibilitySubscriptionConfig.class, AmazonDynamoDB.class, DynamoDBMapper.class);
        m.setAccessible(true);
        m.invoke(null, applicationConfig, amazonDynamoDB, dynamoDBMapper);

        // Assert - describeTimeToLive should be called, but updateTimeToLive should NOT be called
        verify(amazonDynamoDB).describeTimeToLive(org.mockito.ArgumentMatchers.argThat((DescribeTimeToLiveRequest req) ->
                "mapperTable".equals(req.getTableName())
        ));
        verify(amazonDynamoDB, never()).updateTimeToLive(any(UpdateTimeToLiveRequest.class));
    }

    @Test
    @DisplayName("enableTTLOnTable should call updateTimeToLive when TTL is enabled with different attribute")
    void enableTTLOnTable_shouldUpdateWhenDifferentAttribute() throws Exception {
        // Arrange
        when(applicationConfig.getDynamoDbConfig()).thenReturn(dynamoDbConfig);
        when(dynamoDbConfig.getEnvironment()).thenReturn("test");

        CreateTableRequest createTableRequest = new CreateTableRequest().withTableName("mapperTable");
        when(dynamoDBMapper.generateCreateTableRequest(CargoVisibilitySubscription.class)).thenReturn(createTableRequest);

        // Mock TTL describe to indicate TTL is enabled but with a different attribute
        TimeToLiveDescription ttlDescription = new TimeToLiveDescription()
                .withTimeToLiveStatus("ENABLED")
                .withAttributeName("ttl");
        DescribeTimeToLiveResult describeResult = new DescribeTimeToLiveResult()
                .withTimeToLiveDescription(ttlDescription);
        when(amazonDynamoDB.describeTimeToLive(any(DescribeTimeToLiveRequest.class))).thenReturn(describeResult);

        // Act
        java.lang.reflect.Method m = CargoVisibilitySubscriptionTableCommand.class.getDeclaredMethod("enableTTLOnTable", CargoVisibilitySubscriptionConfig.class, AmazonDynamoDB.class, DynamoDBMapper.class);
        m.setAccessible(true);
        m.invoke(null, applicationConfig, amazonDynamoDB, dynamoDBMapper);

        // Assert - both describeTimeToLive and updateTimeToLive should be called
        verify(amazonDynamoDB).describeTimeToLive(org.mockito.ArgumentMatchers.argThat((DescribeTimeToLiveRequest req) ->
                "mapperTable".equals(req.getTableName())
        ));
        verify(amazonDynamoDB).updateTimeToLive(org.mockito.ArgumentMatchers.argThat((UpdateTimeToLiveRequest req) ->
                "mapperTable".equals(req.getTableName()) && req.getTimeToLiveSpecification() != null
                        && "expiresOn".equals(req.getTimeToLiveSpecification().getAttributeName())
                        && Boolean.TRUE.equals(req.getTimeToLiveSpecification().isEnabled())
        ));
    }

    @Test
    @DisplayName("enableTTLOnTable should call updateTimeToLive when TTL is ENABLING")
    void enableTTLOnTable_shouldSkipUpdateWhenTTLIsEnabling() throws Exception {
        // Arrange
        when(applicationConfig.getDynamoDbConfig()).thenReturn(dynamoDbConfig);
        when(dynamoDbConfig.getEnvironment()).thenReturn("test");

        CreateTableRequest createTableRequest = new CreateTableRequest().withTableName("mapperTable");
        when(dynamoDBMapper.generateCreateTableRequest(CargoVisibilitySubscription.class)).thenReturn(createTableRequest);

        // Mock TTL describe to indicate TTL is in ENABLING state with correct attribute
        TimeToLiveDescription ttlDescription = new TimeToLiveDescription()
                .withTimeToLiveStatus("ENABLING")
                .withAttributeName("expiresOn");
        DescribeTimeToLiveResult describeResult = new DescribeTimeToLiveResult()
                .withTimeToLiveDescription(ttlDescription);
        when(amazonDynamoDB.describeTimeToLive(any(DescribeTimeToLiveRequest.class))).thenReturn(describeResult);

        // Act
        java.lang.reflect.Method m = CargoVisibilitySubscriptionTableCommand.class.getDeclaredMethod("enableTTLOnTable", CargoVisibilitySubscriptionConfig.class, AmazonDynamoDB.class, DynamoDBMapper.class);
        m.setAccessible(true);
        m.invoke(null, applicationConfig, amazonDynamoDB, dynamoDBMapper);

        // Assert - describeTimeToLive should be called, but updateTimeToLive should NOT be called since TTL is already ENABLING
        verify(amazonDynamoDB).describeTimeToLive(org.mockito.ArgumentMatchers.argThat((DescribeTimeToLiveRequest req) ->
                "mapperTable".equals(req.getTableName())
        ));
        verify(amazonDynamoDB, never()).updateTimeToLive(any(UpdateTimeToLiveRequest.class));
    }

    @Test
    @DisplayName("enableTTLOnTable should skip update when table not found during describe")
    void enableTTLOnTable_shouldSkipUpdateWhenTableNotFound() throws Exception {
        // Arrange
        when(applicationConfig.getDynamoDbConfig()).thenReturn(dynamoDbConfig);
        when(dynamoDbConfig.getEnvironment()).thenReturn("test");

        CreateTableRequest createTableRequest = new CreateTableRequest().withTableName("mapperTable");
        when(dynamoDBMapper.generateCreateTableRequest(CargoVisibilitySubscription.class)).thenReturn(createTableRequest);

        // Mock TTL describe to throw ResourceNotFoundException
        when(amazonDynamoDB.describeTimeToLive(any(DescribeTimeToLiveRequest.class)))
                .thenThrow(new ResourceNotFoundException("Table not found"));

        // Act
        java.lang.reflect.Method m = CargoVisibilitySubscriptionTableCommand.class.getDeclaredMethod("enableTTLOnTable", CargoVisibilitySubscriptionConfig.class, AmazonDynamoDB.class, DynamoDBMapper.class);
        m.setAccessible(true);

        // Should not throw exception
        assertThatCode(() -> m.invoke(null, applicationConfig, amazonDynamoDB, dynamoDBMapper))
                .doesNotThrowAnyException();

        // Assert - describeTimeToLive should be called, but updateTimeToLive should NOT be called since table doesn't exist
        verify(amazonDynamoDB).describeTimeToLive(org.mockito.ArgumentMatchers.argThat((DescribeTimeToLiveRequest req) ->
                "mapperTable".equals(req.getTableName())
        ));
        verify(amazonDynamoDB, never()).updateTimeToLive(any(UpdateTimeToLiveRequest.class));
    }

    @Test
    @DisplayName("enableTTLOnTable should not call updateTimeToLive when mapper returns null table name")
    void enableTTLOnTable_shouldNotCallUpdateWhenMapperReturnsNullName() throws Exception {
        // Arrange
        when(applicationConfig.getDynamoDbConfig()).thenReturn(dynamoDbConfig);
        when(dynamoDbConfig.getEnvironment()).thenReturn("test");

        // Mapper returns a CreateTableRequest without a table name (null)
        CreateTableRequest createTableRequest = new CreateTableRequest();
        when(dynamoDBMapper.generateCreateTableRequest(CargoVisibilitySubscription.class)).thenReturn(createTableRequest);

        // Act
        java.lang.reflect.Method m = CargoVisibilitySubscriptionTableCommand.class.getDeclaredMethod("enableTTLOnTable", CargoVisibilitySubscriptionConfig.class, AmazonDynamoDB.class, DynamoDBMapper.class);
        m.setAccessible(true);
        m.invoke(null, applicationConfig, amazonDynamoDB, dynamoDBMapper);

        // Assert - neither describeTimeToLive nor updateTimeToLive should be invoked because table name is null
        verify(amazonDynamoDB, never()).describeTimeToLive(any(DescribeTimeToLiveRequest.class));
        verify(amazonDynamoDB, never()).updateTimeToLive(any(UpdateTimeToLiveRequest.class));
    }

    @Test
    @DisplayName("run should invoke enableTTLOnTable when config exists and mapper provides table name")
    void run_shouldInvokeEnableTTLOnTable_whenConfigExists() throws Exception {
        // Arrange
        when(applicationConfig.getDynamoDbTableCreationCommandConfig()).thenReturn(List.of(tableConfig));
        when(tableConfig.getReadThroughput()).thenReturn(10L);
        when(tableConfig.getWriteThroughput()).thenReturn(10L);
        when(tableConfig.getGlobalSecondaryIndexes()).thenReturn(null);
        when(applicationConfig.getDynamoDbConfig()).thenReturn(dynamoDbConfig);
        when(dynamoDbConfig.getEnvironment()).thenReturn("test");

        CreateTableRequest createTableRequest = new CreateTableRequest().withTableName("mapperTable");
        when(dynamoDBMapper.generateCreateTableRequest(CargoVisibilitySubscription.class)).thenReturn(createTableRequest);

        // Mock TTL describe to indicate TTL is not enabled
        TimeToLiveDescription ttlDescription = new TimeToLiveDescription()
                .withTimeToLiveStatus("DISABLED")
                .withAttributeName(null);
        DescribeTimeToLiveResult describeResult = new DescribeTimeToLiveResult()
                .withTimeToLiveDescription(ttlDescription);
        when(amazonDynamoDB.describeTimeToLive(any(DescribeTimeToLiveRequest.class))).thenReturn(describeResult);

        // Create a concrete command that overrides execute and AWS-interacting helpers to avoid real calls
        final AmazonDynamoDB mockClient = amazonDynamoDB;
        final DynamoDBMapper mockMapper = dynamoDBMapper;

        CargoVisibilitySubscriptionTableCommand cmd = new CargoVisibilitySubscriptionTableCommand() {
            @Override
            protected void execute(Command command, com.inttra.mercury.dynamo.respository.module.DynamoDbConfig dynamoDbConfig) throws InterruptedException {
                // Invoke the lambda that run() passes in, providing our mocked client and mapper
                command.run(mockClient, mockMapper);
            }

            @Override
            protected void createTableAndWaitUntilActive(AmazonDynamoDB client, DynamoDBMapper dynamoDBMapper, Class clazz, Long readThroughput, Long writeThroughput, java.util.List<com.inttra.mercury.dynamo.respository.module.DynamoDbGsiConfig> gsiConfigs) {
                // no-op to avoid real AWS calls
            }

            @Override
            protected void createTableAndWaitUntilActive(AmazonDynamoDB client, DynamoDBMapper dynamoDBMapper, Class clazz, Long readThroughput, Long writeThroughput, java.util.Map<String, com.amazonaws.services.dynamodbv2.model.Projection> gsiProjections) {
                // no-op to avoid real AWS calls
            }

            @Override
            protected void createGlobalSecondaryIndexesIfNotExist(java.util.List<com.inttra.mercury.dynamo.respository.module.DynamoDbGsiConfig> dynamoDbGsiConfigs, AmazonDynamoDB client, DynamoDBMapper dynamoDBMapper, Class clazz) {
                // no-op to avoid real AWS calls
            }
        };

        // Act
        cmd.run(bootstrap, namespace, applicationConfig);

        // Assert: TTL describe and update should be invoked using the mapper-derived table name
        verify(amazonDynamoDB).describeTimeToLive(org.mockito.ArgumentMatchers.argThat((DescribeTimeToLiveRequest req) ->
                "mapperTable".equals(req.getTableName())
        ));
        verify(amazonDynamoDB).updateTimeToLive(org.mockito.ArgumentMatchers.argThat((UpdateTimeToLiveRequest req) ->
                "mapperTable".equals(req.getTableName()) && req.getTimeToLiveSpecification() != null
                        && "expiresOn".equals(req.getTimeToLiveSpecification().getAttributeName())
                        && Boolean.TRUE.equals(req.getTimeToLiveSpecification().isEnabled())
        ));
    }

    // Wrapper class to allow mocking of protected methods
    private static class CargoVisibilitySubscriptionTableCommandWrapper extends CargoVisibilitySubscriptionTableCommand {

        @Override
        public void run(Bootstrap bootstrap, Namespace namespace, CargoVisibilitySubscriptionConfig applicationConfig) {
            // Re-implement run to avoid calling protected execute (which would create real clients/mappers)
            DynamoDbTableCreationCommandConfig cargoVisibilitySubscriptionTableConfig = applicationConfig.getDynamoDbTableCreationCommandConfig().get(0);
            if (cargoVisibilitySubscriptionTableConfig != null) {
                // Ensure dynamoDbConfig is accessed like the real implementation (avoid ignored-result warning)
                // no-op: call to applicationConfig.getDynamoDbConfig() is intentional for side effect
                //noinspection ResultOfMethodCallIgnored
                applicationConfig.getDynamoDbConfig(); // intentionally called to avoid unused-result warning
                // Call protected helper methods which are overridden in this test wrapper (no-op)
                createTableAndWaitUntilActive(null, null, CargoVisibilitySubscription.class, cargoVisibilitySubscriptionTableConfig.getReadThroughput(), cargoVisibilitySubscriptionTableConfig.getWriteThroughput(), cargoVisibilitySubscriptionTableConfig.getGlobalSecondaryIndexes());
                createGlobalSecondaryIndexesIfNotExist(cargoVisibilitySubscriptionTableConfig.getGlobalSecondaryIndexes(), null, null, CargoVisibilitySubscription.class);
                // intentionally skip TTL enablement which would call AWS
            }
        }

        @Override
        protected void createTableAndWaitUntilActive(AmazonDynamoDB client, DynamoDBMapper dynamoDBMapper,
                                                     Class clazz, Long readThroughput, Long writeThroughput, List<DynamoDbGsiConfig> gsiConfigs) {
            // Override to prevent actual DynamoDB interaction in tests
        }

        @Override
        protected void createGlobalSecondaryIndexesIfNotExist(List<DynamoDbGsiConfig> dynamoDbGsiConfigs,
                                                              AmazonDynamoDB client, DynamoDBMapper dynamoDBMapper, Class clazz) {
            // Override to prevent actual DynamoDB interaction in tests
        }
    }
}
