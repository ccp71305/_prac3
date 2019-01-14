package com.inttra.mercury.cam.supply.persistence;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBQueryExpression;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTableMapper;
import com.amazonaws.services.dynamodbv2.datamodeling.QueryResultPage;
import com.amazonaws.services.dynamodbv2.model.AttributeValue;
import com.google.common.collect.ImmutableMap;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.cam.allocation.persistence.AllocationEnricher;
import com.inttra.mercury.cam.core.tenant.TenantContext;
import com.inttra.mercury.cam.supply.model.Supply;
import com.inttra.mercury.cam.supply.model.SupplyHeader;

import java.util.List;

@Singleton
public final class SupplySearcher {
    private final DynamoDBTableMapper<Supply, String, ?> tableMapper;
    private final SupplyHeaderKeyFactory supplyHeaderKeyFactory;
    private final AllocationEnricher allocationEnricher;

    @Inject
    public SupplySearcher(
            DynamoDBTableMapper<Supply, String, ?> tableMapper,
            SupplyHeaderKeyFactory supplyHeaderKeyFactory, AllocationEnricher allocationEnricher) {
        this.tableMapper = tableMapper;
        this.supplyHeaderKeyFactory = supplyHeaderKeyFactory;
        this.allocationEnricher = allocationEnricher;
    }

    public List<Supply> suppliesByHeaderAndWeekRange(
            TenantContext tenantContext,
            SupplyHeader header,
            Integer yearAndWeekFrom,
            Integer yearAndWeekTo) {
        String headerHashKey = supplyHeaderKeyFactory.createHeaderHashKey(tenantContext, header);

        DynamoDBQueryExpression<Supply> queryExpression = new DynamoDBQueryExpression<Supply>()
                .withIndexName(Supply.HEADER_INDEX)
                .withConsistentRead(false)
                .withKeyConditionExpression("headerHashKey = :hashKey and yearAndWeek between :rangeKeyFrom and :rangeKeyTo")
                .withExpressionAttributeValues(
                        ImmutableMap.of(
                                ":hashKey", new AttributeValue().withS(headerHashKey),
                                ":rangeKeyFrom", new AttributeValue().withN(yearAndWeekFrom.toString()),
                                ":rangeKeyTo", new AttributeValue().withN(yearAndWeekTo.toString())
                        )
                );

        QueryResultPage<Supply> queryResultPage = tableMapper.queryPage(queryExpression);
        List<Supply> supplies = tableMapper.batchLoad(queryResultPage.getResults());
        return allocationEnricher.enrichSupplies(supplies);
    }
}
