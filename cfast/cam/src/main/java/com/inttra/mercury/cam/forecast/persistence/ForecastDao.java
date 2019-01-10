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
import com.inttra.mercury.cam.core.tenant.TenantContext;
import com.inttra.mercury.cam.forecast.model.Forecast;
import com.inttra.mercury.cam.forecast.model.ForecastHeaderMapper;

import javax.inject.Inject;
import javax.inject.Singleton;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@Singleton
public class ForecastDao extends AbstractDynamoDBRepository<Forecast, String> {
    private final AllocationDao allocationDao;
    private final DynamoDBMapper dynamoDBMapper;
    private final ForecastHeaderKeyFactory forecastHeaderKeyFactory;
    private final ForecastHeaderMapper forecastHeaderMapper;

    @Inject
    public ForecastDao(
            DynamoDBMapper dynamoDBMapper,
            AllocationDao allocationDao,
            ForecastHeaderKeyFactory forecastHeaderKeyFactory,
            ForecastHeaderMapper forecastHeaderMapper) {
        super(dynamoDBMapper.newTableMapper(Forecast.class));

        this.allocationDao = allocationDao;
        this.dynamoDBMapper = dynamoDBMapper;
        this.forecastHeaderKeyFactory = forecastHeaderKeyFactory;
        this.forecastHeaderMapper = forecastHeaderMapper;
    }

    public List<Forecast> saveAll(TenantContext tenantContext, List<Forecast> forecasts) {
        for (Forecast forecast : forecasts) {
            populateHeaderHashKey(tenantContext, forecast);
        }
        return super.saveAll(forecasts);
    }

    public Forecast save(TenantContext tenantContext, Forecast forecast) {
        populateHeaderHashKey(tenantContext, forecast);
        return super.save(forecast);
    }

    private void populateHeaderHashKey(TenantContext tenantContext, Forecast forecast) {
        forecast.setHeaderHashKey(
                forecastHeaderKeyFactory.createHeaderHashKey(
                        tenantContext, forecastHeaderMapper.toHeader(forecast)
                )
        );
    }

    @Override
    public Optional<Forecast> findOne(final String forecastId) {
        Forecast forecast = dynamoDBMapper.load(Forecast.class, forecastId, TypedEntity.MAIN_ENTITY_TYPE);
        Optional<Forecast> optionalForecast = Optional.ofNullable(forecast);
        List<Allocation> allocations = allocationDao.findAllocationsByForecastId(forecastId);
        optionalForecast.ifPresent(f -> f.setAllocations(allocations));
        return optionalForecast;
    }

    @Override
    public List<Forecast> query(final DynamoDBQueryExpression<Forecast> queryExpression) {
        // override query to make GSI to return ALL attribute
        final PaginatedQueryList<Forecast> queryResult = tableMapper.query(queryExpression);
        queryResult.loadAllResults();
        return new ArrayList<>(queryResult);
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
        final List<Allocation> allocations = this.allocationDao.findAllocations(globalParticipantId, from, to);

        return this.enrichForecastWithAllocations(forecasts, allocations);
    }

    public List<Forecast> findAllocatedForecasts(final int globalParticipantId, final YearAndWeek from, final YearAndWeek to) {
        final List<Allocation> allocations = allocationDao.findAllocations(globalParticipantId, from, to);
        final Set<Forecast> forecastToLoad = allocations.stream()
                .map(a -> {
                    Forecast forecast = new Forecast();
                    forecast.setUniqueId(a.getForecastId());
                    return forecast;
                })
                .collect(Collectors.toSet());
        final List<Forecast> forecasts = tableMapper.batchLoad(forecastToLoad);
        return enrichForecastWithAllocations(forecasts, allocations);
    }

    private List<Forecast> enrichForecastWithAllocations(final List<Forecast> forecasts,
                                                         final List<Allocation> allocations) {
        final Map<String, List<Allocation>> groupedAllocations = this.groupByForecastId(allocations);
        return forecasts.stream()
                .filter(forecast -> forecast.getDistinguishedName().startsWith(TypedEntity.MAIN_ENTITY_TYPE))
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

    public List<Forecast> findBatch(TenantContext tenantContext, List<String> forecastIds) {
        final Set<Forecast> forecastToLoad = forecastIds.stream()
                .map(forecastId -> Forecast.builder()
                        .uniqueId(forecastId)
                        .build())
                .collect(Collectors.toSet());
        return tableMapper.batchLoad(forecastToLoad).stream()
                .filter(tenantContext)
                .collect(Collectors.toList());
    }
}
