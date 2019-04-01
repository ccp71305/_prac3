package com.inttra.mercury.kibisis.api.services;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBScanExpression;
import com.amazonaws.services.dynamodbv2.datamodeling.PaginatedScanList;
import com.google.common.collect.Lists;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.kibisis.api.model.Thing;

import java.util.List;
import java.util.Optional;

@Singleton
final class ThingsRepository {
    private final DynamoDBMapper dynamoDBMapper;

    @Inject
    ThingsRepository(DynamoDBMapper dynamoDBMapper) {
        this.dynamoDBMapper = dynamoDBMapper;
    }

    List<Thing> fetchAll() {
        PaginatedScanList<Thing> paginatedScanList = dynamoDBMapper.scan(Thing.class, new DynamoDBScanExpression());
        paginatedScanList.loadAllResults();
        return Lists.newArrayList(paginatedScanList);
    }

    Optional<Thing> getById(String thingId) {
        Thing thing = dynamoDBMapper.load(Thing.class, thingId);
        return Optional.ofNullable(thing);
    }

    Optional<Thing> deleteById(String thingId) {
        Thing thing = dynamoDBMapper.load(Thing.class, thingId);
        if (thing != null) {
            dynamoDBMapper.delete(thing);
        }
        return Optional.ofNullable(thing);
    }
}
