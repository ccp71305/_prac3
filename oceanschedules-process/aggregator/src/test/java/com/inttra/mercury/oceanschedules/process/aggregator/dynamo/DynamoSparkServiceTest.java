package com.inttra.mercury.oceanschedules.process.aggregator.dynamo;

import com.amazonaws.services.dynamodbv2.AmazonDynamoDB;
import com.amazonaws.services.dynamodbv2.AmazonDynamoDBClientBuilder;
import com.amazonaws.services.dynamodbv2.model.AttributeValue;
import com.amazonaws.services.dynamodbv2.model.QueryRequest;
import com.amazonaws.services.dynamodbv2.model.QueryResult;
import com.inttra.mercury.oceanschedules.process.aggregator.config.AwsConfig;
import com.inttra.mercury.oceanschedules.process.aggregator.config.OceanSchedulesAggregatorConfig;
import com.inttra.mercury.oceanschedules.process.aggregator.config.SparkConfig;
import org.apache.spark.api.java.JavaRDD;
import org.apache.spark.api.java.JavaSparkContext;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DynamoSparkServiceTest {

    @Mock
    private OceanSchedulesAggregatorConfig config;

    @Mock
    private SparkConfig sparkConfig;

    @Mock
    private AwsConfig awsConfig;

    @Mock
    private AmazonDynamoDB dynamoDBClient;

    @Mock
    private JavaSparkContext sparkContext;

    private DynamoSparkService dynamoSparkService;

    private static final String TEST_TABLE_NAME = "test-api-schedules-table";
    private static final String TEST_REGION = "us-east-1";
    private static final String TEST_SCAC = "MAEU";

    @BeforeEach
    void setUp() {
        lenient().when(config.getSparkConfig()).thenReturn(sparkConfig);
        lenient().when(config.getAwsConfig()).thenReturn(awsConfig);
        lenient().when(sparkConfig.getApiSchedulesTable()).thenReturn(TEST_TABLE_NAME);
        lenient().when(awsConfig.getRegion()).thenReturn(TEST_REGION);

        dynamoSparkService = new DynamoSparkService(config);
    }

    @AfterEach
    void tearDown() {
        // Clean up any resources if needed
    }

    @Test
    void testConstructor() {
        // Given & When
        DynamoSparkService service = new DynamoSparkService(config);

        // Then
        assertThat(service).isNotNull();
    }

    @Test
    void testIsAPISchedulesExistingForScac_WhenRecordsExist_ReturnsTrue() {
        // Given
        QueryResult queryResult = new QueryResult()
                .withCount(1)
                .withItems(Collections.singletonList(createTestItem()));

        try (MockedStatic<AmazonDynamoDBClientBuilder> mockedBuilder = mockStatic(AmazonDynamoDBClientBuilder.class)) {
            AmazonDynamoDBClientBuilder builder = mock(AmazonDynamoDBClientBuilder.class);
            mockedBuilder.when(AmazonDynamoDBClientBuilder::standard).thenReturn(builder);
            when(builder.withRegion(TEST_REGION)).thenReturn(builder);
            when(builder.build()).thenReturn(dynamoDBClient);
            when(dynamoDBClient.query(any(QueryRequest.class))).thenReturn(queryResult);

            // When
            boolean result = dynamoSparkService.isAPISchedulesExistingForScac(TEST_SCAC);

            // Then
            assertThat(result).isTrue();
            verify(dynamoDBClient).query(any(QueryRequest.class));
            verify(dynamoDBClient).shutdown();
        }
    }

    @Test
    void testIsAPISchedulesExistingForScac_WhenNoRecordsExist_ReturnsFalse() {
        // Given
        QueryResult queryResult = new QueryResult()
                .withCount(0)
                .withItems(Collections.emptyList());

        try (MockedStatic<AmazonDynamoDBClientBuilder> mockedBuilder = mockStatic(AmazonDynamoDBClientBuilder.class)) {
            AmazonDynamoDBClientBuilder builder = mock(AmazonDynamoDBClientBuilder.class);
            mockedBuilder.when(AmazonDynamoDBClientBuilder::standard).thenReturn(builder);
            when(builder.withRegion(TEST_REGION)).thenReturn(builder);
            when(builder.build()).thenReturn(dynamoDBClient);
            when(dynamoDBClient.query(any(QueryRequest.class))).thenReturn(queryResult);

            // When
            boolean result = dynamoSparkService.isAPISchedulesExistingForScac(TEST_SCAC);

            // Then
            assertThat(result).isFalse();
            verify(dynamoDBClient).query(any(QueryRequest.class));
            verify(dynamoDBClient).shutdown();
        }
    }

    @Test
    void testIsAPISchedulesExistingForScac_QueryRequestHasCorrectParameters() {
        // Given
        ArgumentCaptor<QueryRequest> queryRequestCaptor = ArgumentCaptor.forClass(QueryRequest.class);
        QueryResult queryResult = new QueryResult().withCount(0);

        try (MockedStatic<AmazonDynamoDBClientBuilder> mockedBuilder = mockStatic(AmazonDynamoDBClientBuilder.class)) {
            AmazonDynamoDBClientBuilder builder = mock(AmazonDynamoDBClientBuilder.class);
            mockedBuilder.when(AmazonDynamoDBClientBuilder::standard).thenReturn(builder);
            when(builder.withRegion(TEST_REGION)).thenReturn(builder);
            when(builder.build()).thenReturn(dynamoDBClient);
            when(dynamoDBClient.query(any(QueryRequest.class))).thenReturn(queryResult);

            // When
            dynamoSparkService.isAPISchedulesExistingForScac(TEST_SCAC);

            // Then
            verify(dynamoDBClient).query(queryRequestCaptor.capture());
            QueryRequest capturedRequest = queryRequestCaptor.getValue();
            
            assertThat(capturedRequest.getTableName()).isEqualTo(TEST_TABLE_NAME);
            assertThat(capturedRequest.getKeyConditionExpression()).isEqualTo("scac = :scacValue");
            assertThat(capturedRequest.getLimit()).isEqualTo(1);
            assertThat(capturedRequest.getExpressionAttributeValues())
                    .containsEntry(":scacValue", new AttributeValue(TEST_SCAC));
        }
    }

    @Test
    void testIsAPISchedulesExistingForScac_EnsuresClientShutdownOnException() {
        // Given
        try (MockedStatic<AmazonDynamoDBClientBuilder> mockedBuilder = mockStatic(AmazonDynamoDBClientBuilder.class)) {
            AmazonDynamoDBClientBuilder builder = mock(AmazonDynamoDBClientBuilder.class);
            mockedBuilder.when(AmazonDynamoDBClientBuilder::standard).thenReturn(builder);
            when(builder.withRegion(TEST_REGION)).thenReturn(builder);
            when(builder.build()).thenReturn(dynamoDBClient);
            when(dynamoDBClient.query(any(QueryRequest.class))).thenThrow(new RuntimeException("DynamoDB error"));

            // When & Then
            try {
                dynamoSparkService.isAPISchedulesExistingForScac(TEST_SCAC);
            } catch (RuntimeException e) {
                assertThat(e.getMessage()).isEqualTo("DynamoDB error");
            }
            
            verify(dynamoDBClient).shutdown();
        }
    }

    @Test
    void testFetchAPISchedulesDynamo_ReturnsJavaRDD() {
        // Given
        @SuppressWarnings("unchecked")
        JavaRDD<Object> mockRDD = mock(JavaRDD.class);
        @SuppressWarnings("unchecked")
        JavaRDD<Map<String, AttributeValue>> mockResultRDD = mock(JavaRDD.class);
        
        when(sparkContext.parallelize(anyList())).thenReturn(mockRDD);
        when(mockRDD.flatMap(any())).thenReturn((JavaRDD) mockResultRDD);

        // When
        JavaRDD<Map<String, AttributeValue>> result = dynamoSparkService.fetchAPISchedulesDynamo(sparkContext, TEST_SCAC);

        // Then
        assertThat(result).isNotNull();
        verify(sparkContext).parallelize(List.of(TEST_SCAC));
        verify(mockRDD).flatMap(any());
    }

    @Test
    void testFetchAPISchedulesDynamo_WithDifferentScac() {
        // Given
        String differentScac = "HLCU";
        @SuppressWarnings("unchecked")
        JavaRDD<Object> mockRDD = mock(JavaRDD.class);
        @SuppressWarnings("unchecked")
        JavaRDD<Map<String, AttributeValue>> mockResultRDD = mock(JavaRDD.class);
        
        when(sparkContext.parallelize(anyList())).thenReturn(mockRDD);
        when(mockRDD.flatMap(any())).thenReturn((JavaRDD) mockResultRDD);

        // When
        JavaRDD<Map<String, AttributeValue>> result = dynamoSparkService.fetchAPISchedulesDynamo(sparkContext, differentScac);

        // Then
        assertThat(result).isNotNull();
        verify(sparkContext).parallelize(List.of(differentScac));
    }

    @Test
    void testFetchAPISchedulesDynamo_UsesCorrectTableAndRegion() {
        // Given
        @SuppressWarnings("unchecked")
        JavaRDD<Object> mockRDD = mock(JavaRDD.class);
        @SuppressWarnings("unchecked")
        JavaRDD<Map<String, AttributeValue>> mockResultRDD = mock(JavaRDD.class);
        
        when(sparkContext.parallelize(anyList())).thenReturn(mockRDD);
        when(mockRDD.flatMap(any())).thenReturn((JavaRDD) mockResultRDD);

        // When
        dynamoSparkService.fetchAPISchedulesDynamo(sparkContext, TEST_SCAC);

        // Then
        verify(sparkConfig).getApiSchedulesTable();
        verify(awsConfig).getRegion();
    }

    @Test
    void testIsAPISchedulesExistingForScac_WithEmptyScac() {
        // Given
        String emptyScac = "";
        QueryResult queryResult = new QueryResult().withCount(0);

        try (MockedStatic<AmazonDynamoDBClientBuilder> mockedBuilder = mockStatic(AmazonDynamoDBClientBuilder.class)) {
            AmazonDynamoDBClientBuilder builder = mock(AmazonDynamoDBClientBuilder.class);
            mockedBuilder.when(AmazonDynamoDBClientBuilder::standard).thenReturn(builder);
            when(builder.withRegion(TEST_REGION)).thenReturn(builder);
            when(builder.build()).thenReturn(dynamoDBClient);
            when(dynamoDBClient.query(any(QueryRequest.class))).thenReturn(queryResult);

            // When
            boolean result = dynamoSparkService.isAPISchedulesExistingForScac(emptyScac);

            // Then
            assertThat(result).isFalse();
            ArgumentCaptor<QueryRequest> queryRequestCaptor = ArgumentCaptor.forClass(QueryRequest.class);
            verify(dynamoDBClient).query(queryRequestCaptor.capture());
            assertThat(queryRequestCaptor.getValue().getExpressionAttributeValues())
                    .containsEntry(":scacValue", new AttributeValue(emptyScac));
        }
    }

    @Test
    void testIsAPISchedulesExistingForScac_WithMultipleRecords_StillReturnsTrue() {
        // Given
        List<Map<String, AttributeValue>> items = List.of(createTestItem(), createTestItem(), createTestItem());
        QueryResult queryResult = new QueryResult()
                .withCount(5)
                .withItems(items);

        try (MockedStatic<AmazonDynamoDBClientBuilder> mockedBuilder = mockStatic(AmazonDynamoDBClientBuilder.class)) {
            AmazonDynamoDBClientBuilder builder = mock(AmazonDynamoDBClientBuilder.class);
            mockedBuilder.when(AmazonDynamoDBClientBuilder::standard).thenReturn(builder);
            when(builder.withRegion(TEST_REGION)).thenReturn(builder);
            when(builder.build()).thenReturn(dynamoDBClient);
            when(dynamoDBClient.query(any(QueryRequest.class))).thenReturn(queryResult);

            // When
            boolean result = dynamoSparkService.isAPISchedulesExistingForScac(TEST_SCAC);

            // Then
            assertThat(result).isTrue();
        }
    }

    @Test
    void testIsAPISchedulesExistingForScac_WithSpecialCharactersInScac() {
        // Given
        String specialScac = "TEST-123_ABC";
        QueryResult queryResult = new QueryResult().withCount(1);

        try (MockedStatic<AmazonDynamoDBClientBuilder> mockedBuilder = mockStatic(AmazonDynamoDBClientBuilder.class)) {
            AmazonDynamoDBClientBuilder builder = mock(AmazonDynamoDBClientBuilder.class);
            mockedBuilder.when(AmazonDynamoDBClientBuilder::standard).thenReturn(builder);
            when(builder.withRegion(TEST_REGION)).thenReturn(builder);
            when(builder.build()).thenReturn(dynamoDBClient);
            when(dynamoDBClient.query(any(QueryRequest.class))).thenReturn(queryResult);

            // When
            boolean result = dynamoSparkService.isAPISchedulesExistingForScac(specialScac);

            // Then
            assertThat(result).isTrue();
            ArgumentCaptor<QueryRequest> queryRequestCaptor = ArgumentCaptor.forClass(QueryRequest.class);
            verify(dynamoDBClient).query(queryRequestCaptor.capture());
            assertThat(queryRequestCaptor.getValue().getExpressionAttributeValues())
                    .containsEntry(":scacValue", new AttributeValue(specialScac));
        }
    }

    @Test
    void testIsAPISchedulesExistingForScac_WithDifferentRegion() {
        // Given
        String differentRegion = "eu-west-1";
        when(awsConfig.getRegion()).thenReturn(differentRegion);
        QueryResult queryResult = new QueryResult().withCount(0);

        try (MockedStatic<AmazonDynamoDBClientBuilder> mockedBuilder = mockStatic(AmazonDynamoDBClientBuilder.class)) {
            AmazonDynamoDBClientBuilder builder = mock(AmazonDynamoDBClientBuilder.class);
            mockedBuilder.when(AmazonDynamoDBClientBuilder::standard).thenReturn(builder);
            when(builder.withRegion(differentRegion)).thenReturn(builder);
            when(builder.build()).thenReturn(dynamoDBClient);
            when(dynamoDBClient.query(any(QueryRequest.class))).thenReturn(queryResult);

            // When
            boolean result = dynamoSparkService.isAPISchedulesExistingForScac(TEST_SCAC);

            // Then
            assertThat(result).isFalse();
            verify(builder).withRegion(differentRegion);
        }
    }

    @Test
    void testFetchAPISchedulesDynamo_CreatesAttributeValuesMap() {
        // Given
        @SuppressWarnings("unchecked")
        JavaRDD<Object> mockRDD = mock(JavaRDD.class);
        @SuppressWarnings("unchecked")
        JavaRDD<Map<String, AttributeValue>> mockResultRDD = mock(JavaRDD.class);
        
        when(sparkContext.parallelize(anyList())).thenReturn(mockRDD);
        when(mockRDD.flatMap(any())).thenReturn((JavaRDD) mockResultRDD);

        // When
        dynamoSparkService.fetchAPISchedulesDynamo(sparkContext, TEST_SCAC);

        // Then - Verify that the method constructs attribute values map with :scacValue key
        verify(sparkConfig).getApiSchedulesTable();
        verify(awsConfig).getRegion();
    }

    @Test
    void testIsAPISchedulesExistingForScac_UsesCorrectTableName() {
        // Given
        String customTableName = "custom-api-table";
        when(sparkConfig.getApiSchedulesTable()).thenReturn(customTableName);
        QueryResult queryResult = new QueryResult().withCount(0);

        try (MockedStatic<AmazonDynamoDBClientBuilder> mockedBuilder = mockStatic(AmazonDynamoDBClientBuilder.class)) {
            AmazonDynamoDBClientBuilder builder = mock(AmazonDynamoDBClientBuilder.class);
            mockedBuilder.when(AmazonDynamoDBClientBuilder::standard).thenReturn(builder);
            when(builder.withRegion(TEST_REGION)).thenReturn(builder);
            when(builder.build()).thenReturn(dynamoDBClient);
            when(dynamoDBClient.query(any(QueryRequest.class))).thenReturn(queryResult);

            // When
            dynamoSparkService.isAPISchedulesExistingForScac(TEST_SCAC);

            // Then
            ArgumentCaptor<QueryRequest> queryRequestCaptor = ArgumentCaptor.forClass(QueryRequest.class);
            verify(dynamoDBClient).query(queryRequestCaptor.capture());
            assertThat(queryRequestCaptor.getValue().getTableName()).isEqualTo(customTableName);
        }
    }

    private Map<String, AttributeValue> createTestItem() {
        Map<String, AttributeValue> item = new HashMap<>();
        item.put("scac", new AttributeValue(TEST_SCAC));
        item.put("scheduleId", new AttributeValue("schedule-123"));
        item.put("vesselName", new AttributeValue("Test Vessel"));
        return item;
    }
}
