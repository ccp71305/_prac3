package com.inttra.mercury.cam.supply.persistence;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBQueryExpression;
import com.amazonaws.services.dynamodbv2.model.AttributeValue;
import com.inttra.mercury.cam.allocation.model.Allocation;
import com.inttra.mercury.cam.allocation.persistence.AllocationDao;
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
import java.util.stream.Collectors;

@Singleton
public class SupplyDao extends AbstractDynamoDBRepository<Supply, String> {
    private final AllocationDao allocationDao;
    private final SupplyHeaderKeyFactory supplyHeaderKeyFactory;
    private final SupplyHeaderMapper supplyHeaderMapper;

    @Inject
    public SupplyDao(
            DynamoDBMapper dynamoDBMapper,
            AllocationDao allocationDao,
            SupplyHeaderKeyFactory supplyHeaderKeyFactory,
            SupplyHeaderMapper supplyHeaderMapper) {
        super(dynamoDBMapper.newTableMapper(Supply.class));

        this.allocationDao = allocationDao;
        this.supplyHeaderKeyFactory = supplyHeaderKeyFactory;
        this.supplyHeaderMapper = supplyHeaderMapper;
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
        optionalSupply.ifPresent(s -> s.setAllocations(allocationDao.findAllocationsBySupplyId(supplyId)));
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
        List<Allocation> allocations = allocationDao.findAllocations(globalParticipantId, from, to);
        return enrichSupplyWithAllocations(supplies, allocations);
    }

    private List<Supply> enrichSupplyWithAllocations(final List<Supply> supplies,
                                                     final List<Allocation> allocations) {
        final Map<String, List<Allocation>> groupedAllocations = groupBySupplyId(allocations);
        return supplies.stream()
                .peek(supply -> {
                    if (groupedAllocations.containsKey(supply.getUniqueId())) {
                        supply.setAllocations(groupedAllocations.get(supply.getUniqueId()));
                    }
                }).collect(Collectors.toList());
    }

    private Map<String, List<Allocation>> groupBySupplyId(final List<Allocation> allocations) {
        return allocations.stream()
                .collect(Collectors.groupingBy(Allocation::getSupplyId, Collectors.toList()));
    }

}
