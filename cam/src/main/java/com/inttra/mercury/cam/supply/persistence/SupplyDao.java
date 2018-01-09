package com.inttra.mercury.cam.supply.persistence;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBQueryExpression;
import com.amazonaws.services.dynamodbv2.model.AttributeValue;
import com.inttra.mercury.cam.allocation.model.Allocation;
import com.inttra.mercury.cam.core.model.TypedEntity;
import com.inttra.mercury.cam.core.model.YearAndWeek;
import com.inttra.mercury.cam.core.repository.AbstractDynamoDBRepository;
import com.inttra.mercury.cam.forecast.model.Forecast;
import com.inttra.mercury.cam.forecast.persistence.ForecastDao;
import com.inttra.mercury.cam.supply.model.Supply;

import javax.inject.Inject;
import javax.inject.Singleton;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Singleton
public class SupplyDao extends AbstractDynamoDBRepository<Supply, String> {

    final private ForecastDao forecastDao;

    @Inject
    public SupplyDao(final DynamoDBMapper dynamoDBMapper, ForecastDao forecastDao) {
        super(dynamoDBMapper.newTableMapper(Supply.class));
        this.forecastDao = forecastDao;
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
        List<Allocation> allocations = forecastDao.findAllocations(globalParticipantId, from, to);
        return enrichSupplyWithAllocations(supplies, allocations);
    }

    private List<Supply> enrichSupplyWithAllocations(final List<Supply> supplies,
                                                     final List<Allocation> allocations) {
        final Map<String, List<Allocation>> groupedAllocations = this.groupBySupplyId(allocations);
        return supplies.stream()
                .map(supply -> {
                    if (groupedAllocations.containsKey(supply.getUniqueId())) {
                        supply.setAllocations(groupedAllocations.get(supply.getUniqueId()));
                    }
                    return supply;
                }).collect(Collectors.toList());
    }

    private Map<String, List<Allocation>> groupBySupplyId(final List<Allocation> allocations) {
        return allocations.stream()
                .collect(Collectors.groupingBy(Allocation::getSupplyId, Collectors.toList()));
    }

    @Override
    public Optional<Supply> findOne(String supplyId) {
        Optional<Supply> optionalSupply = super.findOne(supplyId);
        optionalSupply.ifPresent(s -> s.setAllocations(forecastDao.findAllocationsBySupplyId(supplyId)));
        return optionalSupply;
    }

}
