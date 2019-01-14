package com.inttra.mercury.cam.supply.persistence;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBQueryExpression;
import com.amazonaws.services.dynamodbv2.model.AttributeValue;
import com.inttra.mercury.cam.allocation.persistence.AllocationEnricher;
import com.inttra.mercury.cam.core.model.YearAndWeek;
import com.inttra.mercury.cam.core.repository.AbstractDynamoDBRepository;
import com.inttra.mercury.cam.core.tenant.TenantContext;
import com.inttra.mercury.cam.supply.model.Supply;
import com.inttra.mercury.cam.supply.model.SupplyHeaderMapper;

import javax.inject.Inject;
import javax.inject.Singleton;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Singleton
public class SupplyDao extends AbstractDynamoDBRepository<Supply, String> {
    private final SupplyHeaderKeyFactory supplyHeaderKeyFactory;
    private final SupplyHeaderMapper supplyHeaderMapper;
    private final AllocationEnricher allocationEnricher;

    @Inject
    public SupplyDao(
            DynamoDBMapper dynamoDBMapper,
            SupplyHeaderKeyFactory supplyHeaderKeyFactory,
            SupplyHeaderMapper supplyHeaderMapper,
            AllocationEnricher allocationEnricher) {
        super(dynamoDBMapper.newTableMapper(Supply.class));
        this.supplyHeaderKeyFactory = supplyHeaderKeyFactory;
        this.supplyHeaderMapper = supplyHeaderMapper;
        this.allocationEnricher = allocationEnricher;
    }

    public List<Supply> saveAll(TenantContext tenantContext, List<Supply> supplies) {
        for (Supply supply : supplies) {
            populateHeaderHashKey(tenantContext, supply);
        }
        return super.saveAll(supplies);
    }

    public Supply save(TenantContext tenantContext, Supply supply) {
        populateHeaderHashKey(tenantContext, supply);
        return super.save(supply);
    }

    private void populateHeaderHashKey(TenantContext tenantContext, Supply supply) {
        supply.setHeaderHashKey(
                supplyHeaderKeyFactory.createHeaderHashKey(
                        tenantContext, supplyHeaderMapper.toHeader(supply)
                )
        );
    }

    @Override
    public Optional<Supply> findOne(String supplyId) {
        Optional<Supply> optionalSupply = super.findOne(supplyId);
        optionalSupply.ifPresent(allocationEnricher::enrichOne);
        return optionalSupply;
    }

    public List<Supply> findSupplies(int globalParticipantId, YearAndWeek from, YearAndWeek to) {
        final Map<String, AttributeValue> eav = new HashMap<>();
        eav.put(":participantId", new AttributeValue().withN(Integer.toString(globalParticipantId)));
        eav.put(":from", new AttributeValue().withN(from.toString()));
        eav.put(":to", new AttributeValue().withN(to.toString()));

        final DynamoDBQueryExpression<Supply> queryExpression = new DynamoDBQueryExpression<Supply>()
                .withIndexName("globalParticipantId-index")
                .withConsistentRead(false)
                .withKeyConditionExpression("globalParticipantId = :participantId and yearAndWeek between :from and :to")
                .withExpressionAttributeValues(eav);
        List<Supply> supplies = query(queryExpression);
        return allocationEnricher.enrichSupplies(supplies);
    }
}
