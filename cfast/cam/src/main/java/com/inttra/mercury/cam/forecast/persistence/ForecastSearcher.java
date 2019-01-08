package com.inttra.mercury.cam.forecast.persistence;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBQueryExpression;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTableMapper;
import com.amazonaws.services.dynamodbv2.datamodeling.QueryResultPage;
import com.amazonaws.services.dynamodbv2.model.AttributeValue;
import com.google.common.collect.ImmutableMap;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.cam.core.model.TypedEntity;
import com.inttra.mercury.cam.forecast.model.Forecast;

import java.util.List;

@Singleton
public final class ForecastSearcher {
    private final DynamoDBTableMapper<Forecast, String, ?> tableMapper;
    private final ForecastHeaderKeyFactory forecastHeaderKeyFactory;

    @Inject
    public ForecastSearcher(
            DynamoDBTableMapper<Forecast, String, ?> tableMapper,
            ForecastHeaderKeyFactory forecastHeaderKeyFactory) {
        this.tableMapper = tableMapper;
        this.forecastHeaderKeyFactory = forecastHeaderKeyFactory;
    }

    public List<Forecast> forecastsByHeaderAndWeekRange(Forecast forecast, Integer yearAndWeekFrom, Integer yearAndWeekTo) {
        String headerHashKey = forecastHeaderKeyFactory.createHeaderHashKey(forecast);

        DynamoDBQueryExpression<Forecast> queryExpression = new DynamoDBQueryExpression<Forecast>()
                .withIndexName(Forecast.HEADER_INDEX)
                .withConsistentRead(false)
                .withKeyConditionExpression("headerHashKey = :hashKey and yearAndWeek between :rangeKeyFrom and :rangeKeyTo")
                .withFilterExpression("distinguishedName = :entityType")
                .withExpressionAttributeValues(
                        ImmutableMap.of(
                                ":hashKey", new AttributeValue().withS(headerHashKey),
                                ":rangeKeyFrom", new AttributeValue().withN(yearAndWeekFrom.toString()),
                                ":rangeKeyTo", new AttributeValue().withN(yearAndWeekTo.toString()),
                                ":entityType", new AttributeValue().withS(TypedEntity.MAIN_ENTITY_TYPE)
                        )
                );

        QueryResultPage<Forecast> queryResultPage = tableMapper.queryPage(queryExpression);
        return tableMapper.batchLoad(queryResultPage.getResults());
    }
}
