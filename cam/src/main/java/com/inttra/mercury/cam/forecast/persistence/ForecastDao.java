package com.inttra.mercury.cam.forecast.persistence;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBQueryExpression;
import com.amazonaws.services.dynamodbv2.datamodeling.PaginatedQueryList;
import com.amazonaws.services.dynamodbv2.model.AttributeValue;
import com.inttra.mercury.cam.allocation.model.Allocation;
import com.inttra.mercury.cam.allocation.persistence.AllocationDao;
import com.inttra.mercury.cam.core.model.TypedEntity;
import com.inttra.mercury.cam.core.model.YearAndWeek;
import com.inttra.mercury.cam.core.repository.AbstractDynamoDBRepository;
import com.inttra.mercury.cam.forecast.model.Forecast;

import javax.inject.Inject;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

public class ForecastDao extends AbstractDynamoDBRepository<Forecast, String> {
    private AllocationDao allocationDao;
    private DynamoDBMapper dynamoDBMapper;

    @Inject
    public ForecastDao(final DynamoDBMapper dynamoDBMapper, final AllocationDao allocationDao) {
        super(dynamoDBMapper.newTableMapper(Forecast.class));
        this.allocationDao = allocationDao;
        this.dynamoDBMapper = dynamoDBMapper;
    }

    @Override
    public Optional<Forecast> findOne(final String forecastId) {
        Forecast forecast = dynamoDBMapper.load(Forecast.class, forecastId, TypedEntity.MAIN_ENTITY_TYPE);
        Optional<Forecast> optionalForecast = Optional.ofNullable(forecast);
        List<Allocation> allocations = this.allocationDao.findAllocationsByForecastId(forecastId);
        optionalForecast.ifPresent(f -> f.setAllocations(allocations));
        return optionalForecast;
    }

    // TODO : need to optimize by projecting ALL attributes for GSI
//    @Override
//    public List<Forecast> query(final DynamoDBQueryExpression<Forecast> queryExpression) {
//        // override query to make GSI to return ALL attribute
//        final PaginatedQueryList<Forecast> queryResult = tableMapper.query(queryExpression);
//        queryResult.loadAllResults();
//        return new ArrayList<>(queryResult);
//    }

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
        final List<Allocation> allocations = this.allocationDao.findAllocations(globalParticipantId, from, to);

        return this.enrichForecastWithAllocations(forecasts, allocations);
    }

    public List<Forecast> findAllocatedForecasts(final int globalParticipantId, final YearAndWeek from, final YearAndWeek to) {
        final List<Allocation> allocations = this.allocationDao.findAllocations(globalParticipantId, from, to);
        final List<Forecast> forecastToLoad = allocations.stream()
                .map(a -> {
                    Forecast forecast = new Forecast();
                    forecast.setUniqueId(a.getForecastId());
                    return forecast;
                })
                .collect(Collectors.toList());
        final List<Forecast> forecasts = this.tableMapper.batchLoad(forecastToLoad);
        return this.enrichForecastWithAllocations(forecasts, allocations);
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
