package com.inttra.mercury.oceanschedules.process.aggregator.dynamo;

import com.amazonaws.services.dynamodbv2.AmazonDynamoDB;
import com.amazonaws.services.dynamodbv2.AmazonDynamoDBClientBuilder;
import com.amazonaws.services.dynamodbv2.model.AttributeValue;
import com.amazonaws.services.dynamodbv2.model.QueryRequest;
import com.amazonaws.services.dynamodbv2.model.QueryResult;
import com.inttra.mercury.oceanschedules.process.aggregator.config.OceanSchedulesAggregatorConfig;
import org.apache.spark.api.java.JavaRDD;
import org.apache.spark.api.java.JavaSparkContext;

import java.util.Collections;
import java.util.Iterator;
import java.util.Map;
import java.util.NoSuchElementException;

import com.google.inject.Inject;


public class DynamoSparkService {
    private static final String ATTRIBUTE_SCAC_VALUE = ":scacValue";
    private static final String DYNAMO_FILTER_EXPRESSION = "scac = :scacValue";

    private final OceanSchedulesAggregatorConfig oceanSchedulesAggregatorConfig;
    @Inject
    public DynamoSparkService(OceanSchedulesAggregatorConfig oceanSchedulesAggregatorConfig) {
        this.oceanSchedulesAggregatorConfig = oceanSchedulesAggregatorConfig;

    }



    public boolean isAPISchedulesExistingForScac(String scac) {
        final String tableName = oceanSchedulesAggregatorConfig.getSparkConfig().getApiSchedulesTable();
        final String region = oceanSchedulesAggregatorConfig.getAwsConfig().getRegion();

        AmazonDynamoDB dynamoDBClient = null;
        try {
            dynamoDBClient = AmazonDynamoDBClientBuilder.standard().withRegion(region).build();
            Map<String, AttributeValue> attributeValues = Map.of(":scacValue", new AttributeValue(scac));
            QueryRequest queryRequest = new QueryRequest()
                    .withTableName(tableName)
                    .withKeyConditionExpression(DYNAMO_FILTER_EXPRESSION)
                    .withExpressionAttributeValues(attributeValues)
                    .withLimit(1); // Only need to check existence

            QueryResult queryResult = dynamoDBClient.query(queryRequest);
            return queryResult.getCount() > 0;
        } finally {
            if (dynamoDBClient != null) {
                dynamoDBClient.shutdown();
            }
        }
    }

    public JavaRDD<Map<String, AttributeValue>> fetchAPISchedulesDynamo(JavaSparkContext sc, String scac) {
        final String tableName = oceanSchedulesAggregatorConfig.getSparkConfig().getApiSchedulesTable();
        final String region = oceanSchedulesAggregatorConfig.getAwsConfig().getRegion();
        final Map<String, AttributeValue> attributeValues = Map.of(ATTRIBUTE_SCAC_VALUE, new AttributeValue(scac));

        return sc.parallelize(Collections.singletonList(scac))
                .flatMap(scacKey -> new DynamoDBBatchIterator(scacKey, tableName, region, attributeValues));
    }
    private static class DynamoDBBatchIterator implements Iterator<Map<String, AttributeValue>>, java.io.Serializable {
        private final String scac;
        private final String tableName;
        private final String region;
        private final Map<String, AttributeValue> attributeValues;
        private transient AmazonDynamoDB dynamoDBClient;
        private Map<String, AttributeValue> lastEvaluatedKey = null;
        private Iterator<Map<String, AttributeValue>> currentBatchIterator = Collections.emptyIterator();
        private boolean finished = false;

        DynamoDBBatchIterator(String scac, String tableName, String region, Map<String, AttributeValue> attributeValues) {
            this.scac = scac;
            this.tableName = tableName;
            this.region = region;
            this.attributeValues = attributeValues;
        }

        private void fetchNextBatch() {
            if (finished) return;
            if (dynamoDBClient == null) {
                dynamoDBClient = AmazonDynamoDBClientBuilder.standard().withRegion(region).build();
            }
            QueryRequest queryRequest = new QueryRequest()
                    .withTableName(tableName)
                    .withKeyConditionExpression(DYNAMO_FILTER_EXPRESSION)
                    .withExpressionAttributeValues(attributeValues)
                    .withExclusiveStartKey(lastEvaluatedKey)
                    .withLimit(1000);

            QueryResult queryResult = dynamoDBClient.query(queryRequest);
            currentBatchIterator = queryResult.getItems().iterator();
            lastEvaluatedKey = queryResult.getLastEvaluatedKey();
            if (lastEvaluatedKey == null || lastEvaluatedKey.isEmpty()) {
                finished = true;
                dynamoDBClient.shutdown();
            }
        }

        @Override
        public boolean hasNext() {
            while (!currentBatchIterator.hasNext() && !finished) {
                fetchNextBatch();
            }
            return currentBatchIterator.hasNext();
        }

        @Override
        public Map<String, AttributeValue> next() {
            if (!hasNext()) throw new NoSuchElementException();
            return currentBatchIterator.next();
        }
    }
}
