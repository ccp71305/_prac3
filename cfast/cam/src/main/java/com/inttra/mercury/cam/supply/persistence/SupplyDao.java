package com.inttra.mercury.cam.supply.persistence;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBQueryExpression;
import com.amazonaws.services.dynamodbv2.model.AttributeValue;
import com.amazonaws.services.dynamodbv2.model.ConditionalCheckFailedException;
import com.inttra.mercury.cam.allocation.persistence.AllocationEnricher;
import com.inttra.mercury.cam.core.exceptions.StaleDataException;
import com.inttra.mercury.cam.core.model.YearAndWeek;
import com.inttra.mercury.cam.core.repository.AbstractDynamoDBRepository;
import com.inttra.mercury.cam.supply.model.Supply;

import javax.inject.Inject;
import javax.inject.Singleton;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Singleton
public class SupplyDao extends AbstractDynamoDBRepository<Supply, String> {
    private static final String STALE_SUPPLY_MESSAGE
            = "Failed to save the supply due to trying to update a stale version of the supply.";

    private final AllocationEnricher allocationEnricher;

    @Inject
    public SupplyDao(
            DynamoDBMapper dynamoDBMapper,
            AllocationEnricher allocationEnricher) {
        super(dynamoDBMapper.newTableMapper(Supply.class));
        this.allocationEnricher = allocationEnricher;
    }

    @Override
    public Supply save(Supply supply) {
        try {
            return super.save(supply);
        } catch (ConditionalCheckFailedException ex) {
            throw new StaleDataException(STALE_SUPPLY_MESSAGE);
        }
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
