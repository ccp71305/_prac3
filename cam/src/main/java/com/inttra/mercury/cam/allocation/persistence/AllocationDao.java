package com.inttra.mercury.cam.allocation.persistence;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBQueryExpression;
import com.amazonaws.services.dynamodbv2.datamodeling.PaginatedQueryList;
import com.amazonaws.services.dynamodbv2.model.AttributeValue;
import com.inttra.mercury.cam.allocation.model.Allocation;
import com.inttra.mercury.cam.core.model.TypedEntity;
import com.inttra.mercury.cam.core.model.YearAndWeek;
import com.inttra.mercury.cam.core.repository.AbstractDynamoDBRepository;
import com.inttra.mercury.cam.forecast.exception.AllocationIndexValueMissingException;
import com.inttra.mercury.cam.forecast.model.Forecast;

import javax.inject.Inject;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class AllocationDao extends AbstractDynamoDBRepository<Allocation, String> {

    @Inject
    public AllocationDao(final DynamoDBMapper dynamoDBMapper) {
        super(dynamoDBMapper.newTableMapper(Allocation.class));
    }

    @Override
    public List<Allocation> query(final DynamoDBQueryExpression<Allocation> queryExpression) {
        // override query() to make GSI to return ALL attribute
        final PaginatedQueryList<Allocation> queryResult = tableMapper.query(queryExpression);
        queryResult.loadAllResults();
        return new ArrayList<>(queryResult);
    }

    public List<Allocation> findAllocations(final int globalParticipantId,
                                            final YearAndWeek from,
                                            final YearAndWeek to) {
        final Map<String, AttributeValue> eav = new HashMap<>();
        eav.put(":participantId", new AttributeValue().withN(Integer.toString(globalParticipantId)));
        eav.put(":from", new AttributeValue().withN(from.toString()));
        eav.put(":to", new AttributeValue().withN(to.toString()));
        eav.put(":entityType", new AttributeValue().withS(TypedEntity.ALLOCATION_ENTITY_TYPE));

        final DynamoDBQueryExpression<Allocation> queryExpression = new DynamoDBQueryExpression<Allocation>()
                .withIndexName("globalParticipantId-index")
                .withConsistentRead(false)
                .withKeyConditionExpression("globalParticipantId = :participantId and yearAndWeek between :from and :to")
                .withFilterExpression("begins_with(distinguishedName, :entityType)")
                .withExpressionAttributeValues(eav);

        return this.query(queryExpression);
    }

    public List<Allocation> findAllocationsByForecastId(final String forecastId) {
        final Map<String, AttributeValue> eav = new HashMap<>();
        eav.put(":uniqueId", new AttributeValue().withS(forecastId));
        eav.put(":distinguishedName", new AttributeValue().withS(TypedEntity.ALLOCATION_ENTITY_TYPE));

        final DynamoDBQueryExpression<Allocation> queryExpression = new DynamoDBQueryExpression<Allocation>()
                .withConsistentRead(false)
                .withKeyConditionExpression("uniqueId = :uniqueId and begins_with(distinguishedName, :distinguishedName)")
                .withExpressionAttributeValues(eav);

        return this.query(queryExpression);
    }

    public List<Allocation> findAllocationsBySupplyId(final String supplyId) {
        final Map<String, AttributeValue> eav = new HashMap<>();
        eav.put(":supplyId", new AttributeValue().withS(supplyId));

        final DynamoDBQueryExpression<Allocation> queryExpression = new DynamoDBQueryExpression<Allocation>()
                .withIndexName("supplyId-index")
                .withConsistentRead(false)
                .withKeyConditionExpression("supplyId = :supplyId")
                .withExpressionAttributeValues(eav);

        return this.query(queryExpression);
    }

    public Allocation saveAllocation(final Allocation allocation) {
        if (allocation.getGlobalParticipantId() == 0 || allocation.getYearAndWeek() == 0) {
            throw new AllocationIndexValueMissingException();
        }
        this.save(allocation);
        return allocation;
    }

    public void deleteAllocation(final Allocation allocation) {
        this.tableMapper.delete(allocation);
    }

}
