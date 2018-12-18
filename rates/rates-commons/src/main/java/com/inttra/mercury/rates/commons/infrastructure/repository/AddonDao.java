package com.inttra.mercury.rates.commons.infrastructure.repository;


import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBQueryExpression;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTableMapper;
import com.amazonaws.services.dynamodbv2.datamodeling.PaginatedQueryList;
import com.amazonaws.services.dynamodbv2.model.AttributeValue;
import com.amazonaws.services.dynamodbv2.model.ConditionalCheckFailedException;
import com.inttra.mercury.rates.commons.domain.model.CanonicalAddon;
import lombok.extern.slf4j.Slf4j;

import javax.inject.Inject;
import javax.inject.Singleton;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;


@Slf4j
@Singleton
class AddonDao {
    private final DynamoDBMapper dynamoDBMapper;
    private final DynamoDBTableMapper<CanonicalAddon, String, ?> tableMapper;

    @Inject
    AddonDao(DynamoDBMapper dynamoDBMapper, DynamoDBTableMapper<CanonicalAddon, String, ?> tableMapper) {
        this.dynamoDBMapper = dynamoDBMapper;
        this.tableMapper = tableMapper;
    }

    CanonicalAddon save(CanonicalAddon addon) {
        try {
            dynamoDBMapper.save(addon);
        } catch (ConditionalCheckFailedException e) {
            throw new StaleDataException(e);
        }
        return addon;
    }

    List<CanonicalAddon> saveAll(List<CanonicalAddon> addons) {
        List<DynamoDBMapper.FailedBatch> failedBatches = dynamoDBMapper.batchSave(addons);

        if (!failedBatches.isEmpty()) {
            for (DynamoDBMapper.FailedBatch batch : failedBatches) {
                log.error("Failed to save addons: " + batch.getException());
                log.error("Unable to save " + batch.getUnprocessedItems());
            }
            throw new RuntimeException(failedBatches.toString());
        }
        return addons;
    }

    Optional<CanonicalAddon> findOne(String hashKey) {
        CanonicalAddon addon = dynamoDBMapper.load(CanonicalAddon.class, hashKey);
        return Optional.ofNullable(addon);
    }

    List<CanonicalAddon> findUpperRange(String hashKey, RangeKeyEffectiveUntil startingRangeKey) {
        final Map<String, AttributeValue> eav = new HashMap<>();
        eav.put(":hashKey", new AttributeValue().withS(hashKey));
        eav.put(":rangeKey", new AttributeValue().withS(startingRangeKey.getRangeKey()));

        DynamoDBQueryExpression<CanonicalAddon> queryExpression = new DynamoDBQueryExpression<CanonicalAddon>()
                .withIndexName("search-index")
                .withConsistentRead(false)
                .withKeyConditionExpression("searchHashKey = :hashKey and searchRangeKey >= :rangeKey")
                .withExpressionAttributeValues(eav);

        PaginatedQueryList<CanonicalAddon> queryList = dynamoDBMapper.query(CanonicalAddon.class, queryExpression);
        queryList.loadAllResults();
        return tableMapper.batchLoad(new ArrayList<>(queryList));
    }

    List<CanonicalAddon> findLandUpperRange(String hashKey, RangeKeyEffectiveUntil startingRangeKey) {
        final Map<String, AttributeValue> eav = new HashMap<>();
        eav.put(":hashKey", new AttributeValue().withS(hashKey));
        eav.put(":rangeKey", new AttributeValue().withS(startingRangeKey.getRangeKey()));

        DynamoDBQueryExpression<CanonicalAddon> queryExpression = new DynamoDBQueryExpression<CanonicalAddon>()
                .withIndexName("search-addon-index")
                .withConsistentRead(false)
                .withKeyConditionExpression("hashAddonLocationKey = :hashKey and searchAddonLocationKey >= :rangeKey")
                .withExpressionAttributeValues(eav);

        PaginatedQueryList<CanonicalAddon> queryList = dynamoDBMapper.query(CanonicalAddon.class, queryExpression);
        queryList.loadAllResults();
        return tableMapper.batchLoad(new ArrayList<>(queryList));
    }
}
