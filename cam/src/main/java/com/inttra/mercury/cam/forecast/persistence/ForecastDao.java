package com.inttra.mercury.cam.forecast.persistence;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBQueryExpression;
import com.amazonaws.services.dynamodbv2.datamodeling.PaginatedQueryList;
import com.amazonaws.services.dynamodbv2.model.AttributeValue;
import com.inttra.mercury.cam.allocation.model.Allocation;
import com.inttra.mercury.cam.core.model.TypedEntity;
import com.inttra.mercury.cam.core.model.YearAndWeek;
import com.inttra.mercury.cam.core.repository.AbstractOneToManySupportedDynamoDBSupportedRepository;
import com.inttra.mercury.cam.forecast.exception.AllocationIndexValueMissingException;
import com.inttra.mercury.cam.forecast.model.Forecast;

import javax.inject.Inject;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Deprecated
public class ForecastDao extends AbstractOneToManySupportedDynamoDBSupportedRepository<Forecast, Allocation> {

    @Inject
    public ForecastDao(final DynamoDBMapper dynamoDBMapper) {
        super(dynamoDBMapper.newTableMapper(Forecast.class), dynamoDBMapper.newTableMapper(Allocation.class));
    }

    /**
     * NOTE: This can be optimized by using lower level api to reduce number of requests to one
     */
    public List<Forecast> findForecasts(final int globalParticipantId,
                                        final YearAndWeek from,
                                        final YearAndWeek to) {
        final Map<String, AttributeValue> eav = new HashMap<>();
        eav.put(":participantId", new AttributeValue().withN(Integer.toString(globalParticipantId)));
        eav.put(":from", new AttributeValue().withN(from.toString()));
        eav.put(":to", new AttributeValue().withN(to.toString()));
        eav.put(":entityType", new AttributeValue().withS(TypedEntity.MAIN_ENTITY_TYPE));

        final DynamoDBQueryExpression<Forecast> queryExpression = new DynamoDBQueryExpression<Forecast>()
                .withIndexName("globalParticipantId-index")
                .withConsistentRead(false)
                .withKeyConditionExpression("globalParticipantId = :participantId and yearAndWeek between :from and :to")
                .withFilterExpression("distinguishedName = :entityType")
                .withExpressionAttributeValues(eav);

        final List<Forecast> forecasts = this.query(queryExpression);
        final List<Allocation> allocations = this.findAllocations(globalParticipantId, from, to);

        return this.enrichForecastWithAllocations(forecasts, allocations);
    }

    public List<Forecast> findAllocatedForecasts(final int globalParticipantId, final YearAndWeek from, final YearAndWeek to) {
        List<Allocation> allocations = this.findAllocations(globalParticipantId, from, to);
        List<Forecast> forecastToLoad = allocations.stream()
                .map(a -> {
                    Forecast forecast = new Forecast();
                    forecast.setUniqueId(a.getForecastId());
                    return forecast;
                })
                .collect(Collectors.toList());
        return this.mainRecordMapper.batchLoad(forecastToLoad);
    }

    @Override
    public Optional<Forecast> findOne(final String forecastId) {
        Optional<Forecast> optionalForecast = super.findOne(forecastId);
        List<Allocation> allocations = this.findAllocationsByForecastId(forecastId);
        optionalForecast.ifPresent(forecast -> forecast.setAllocations(allocations));
        return optionalForecast;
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

        return this.queryRelationRecords(queryExpression);
    }

    public List<Allocation> findAllocationsByForecastId(final String forecastId) {
        final Map<String, AttributeValue> eav = new HashMap<>();
        eav.put(":uniqueId", new AttributeValue().withS(forecastId));
        eav.put(":distinguishedName", new AttributeValue().withS(TypedEntity.ALLOCATION_ENTITY_TYPE));

        final DynamoDBQueryExpression<Allocation> queryExpression = new DynamoDBQueryExpression<Allocation>()
                .withConsistentRead(false)
                .withKeyConditionExpression("uniqueId = :uniqueId and begins_with(distinguishedName, :distinguishedName)")
                .withExpressionAttributeValues(eav);

        final PaginatedQueryList<Allocation> queryResult = relationRecordsMapper.query(queryExpression);
        queryResult.loadAllResults();
        return new ArrayList<>(queryResult);
    }

    public List<Allocation> findAllocationsBySupplyId(final String supplyId) {
        final Map<String, AttributeValue> eav = new HashMap<>();
        eav.put(":supplyId", new AttributeValue().withS(supplyId));

        final DynamoDBQueryExpression<Allocation> queryExpression = new DynamoDBQueryExpression<Allocation>()
                .withIndexName("supplyId-index")
                .withConsistentRead(false)
                .withKeyConditionExpression("supplyId = :supplyId")
                .withExpressionAttributeValues(eav);

        final PaginatedQueryList<Allocation> queryResult = this.relationRecordsMapper.query(queryExpression);
        queryResult.loadAllResults();
        return new ArrayList<>(queryResult);
    }

    public Allocation saveAllocation(final Allocation allocation) {
        if (allocation.getGlobalParticipantId() == 0 || allocation.getYearAndWeek() == 0) {
            throw new AllocationIndexValueMissingException();
        }
        this.saveRelationRecord(allocation);
        return allocation;
    }

    public void deleteAllocation(final Allocation allocation) {
        relationRecordsMapper.delete(allocation);
    }

    private List<Forecast> enrichForecastWithAllocations(final List<Forecast> forecasts,
                                                         final List<Allocation> allocations) {
        final Map<String, List<Allocation>> groupedAllocations = this.groupByForecastId(allocations);
        return forecasts.stream()
                .filter(forecast -> TypedEntity.MAIN_ENTITY_TYPE.equals(forecast.getEntityType()))
                .map(forecast -> {
                    if (groupedAllocations.containsKey(forecast.getUniqueId())) {
                        forecast.setAllocations(groupedAllocations.get(forecast.getUniqueId()));
                    }
                    return forecast;
                }).collect(Collectors.toList());
    }

    private Map<String, List<Allocation>> groupByForecastId(final List<Allocation> allocations) {
        return allocations.stream()
                .collect(Collectors.groupingBy(Allocation::getForecastId, Collectors.toList()));
    }
}
