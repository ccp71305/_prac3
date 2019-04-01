package com.inttra.mercury.kibisis.api.services;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBQueryExpression;
import com.amazonaws.services.dynamodbv2.datamodeling.PaginatedQueryList;
import com.amazonaws.services.dynamodbv2.model.AttributeValue;
import com.google.common.collect.ImmutableMap;
import com.google.common.collect.Lists;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.kibisis.api.model.ThingData;
import lombok.extern.slf4j.Slf4j;

import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Singleton
final class ThingDataRepository {
    private final DynamoDBMapper dynamoDBMapper;

    @Inject
    ThingDataRepository(DynamoDBMapper dynamoDBMapper) {
        this.dynamoDBMapper = dynamoDBMapper;
    }

    List<ThingData> getThingData(String thingId, LocalDateTime from, LocalDateTime to) {
        long fromTimestamp = from.toEpochSecond(ZoneOffset.UTC);
        long toTimestamp = to.toEpochSecond(ZoneOffset.UTC);

        final Map<String, AttributeValue> eav = new HashMap<>();
        eav.put(":thingId", new AttributeValue().withS(thingId));
        eav.put(":from", new AttributeValue().withN(Long.toString(fromTimestamp)));
        eav.put(":to", new AttributeValue().withN(Long.toString(toTimestamp)));

        final DynamoDBQueryExpression<ThingData> queryExpression = new DynamoDBQueryExpression<ThingData>()
                .withKeyConditionExpression("thingId = :thingId and #t between :from and :to")
                .withExpressionAttributeNames(ImmutableMap.of("#t", "time"))
                .withExpressionAttributeValues(eav);
        final PaginatedQueryList<ThingData> queryResult = dynamoDBMapper.query(ThingData.class, queryExpression);
        queryResult.loadAllResults();
        return Lists.newArrayList(queryResult);
    }

    List<ThingData> getAllThingData(String thingId) {
        final Map<String, AttributeValue> eav = new HashMap<>();
        eav.put(":thingId", new AttributeValue().withS(thingId));

        final DynamoDBQueryExpression<ThingData> queryExpression = new DynamoDBQueryExpression<ThingData>()
                .withKeyConditionExpression("thingId = :thingId")
                .withExpressionAttributeValues(eav);
        final PaginatedQueryList<ThingData> queryResult = dynamoDBMapper.query(ThingData.class, queryExpression);
        queryResult.loadAllResults();
        return Lists.newArrayList(queryResult);
    }

    List<ThingData> delete(String thingId) {
        List<ThingData> allThingData = getAllThingData(thingId);
        List<DynamoDBMapper.FailedBatch> failedBatches = dynamoDBMapper.batchDelete(allThingData);
        if (!failedBatches.isEmpty()) {
            for (DynamoDBMapper.FailedBatch batch : failedBatches) {
                log.error("Failed to delete items: " + batch.getException());
                log.error("Unable to delete " + batch.getUnprocessedItems());
            }
            throw new RuntimeException(failedBatches.toString());
        }
        return allThingData;
    }
}
