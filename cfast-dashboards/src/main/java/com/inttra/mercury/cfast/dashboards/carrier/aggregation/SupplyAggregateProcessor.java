package com.inttra.mercury.cfast.dashboards.carrier.aggregation;

import com.google.inject.Singleton;
import com.inttra.mercury.cfast.dashboards.core.supply.SupplyAggregate;
import com.inttra.mercury.cfast.dashboards.framework.Accumulator;
import com.inttra.mercury.cfast.dashboards.framework.Reducer;

import java.util.Optional;

@Singleton
public class SupplyAggregateProcessor implements Accumulator<SupplyAggregate>, Reducer<SupplyAggregate> {
    @Override
    public SupplyAggregate accumulate(SupplyAggregate s1, SupplyAggregate s2) {
        return SupplyAggregate.builder()
                .key(s1.getKey())
                .totalQty(s1.getTotalQty() + s2.getTotalQty())
                .totalAllocated(s1.getTotalAllocated() + s2.getTotalAllocated())
                .totalBooked(s1.getTotalBooked() + s2.getTotalBooked())
                .build();
    }

    @Override
    public Optional<SupplyAggregate> reduce(SupplyAggregate s1, SupplyAggregate s2) {
        SupplyAggregate aggregate = SupplyAggregate.builder()
                .key(s1.getKey())
                .totalQty(s1.getTotalQty() - s2.getTotalQty())
                .totalAllocated(s1.getTotalAllocated() - s2.getTotalAllocated())
                .totalBooked(s1.getTotalBooked() - s2.getTotalBooked())
                .build();

        if (aggregate.getTotalQty() == 0
                && aggregate.getTotalAllocated() == 0
                && aggregate.getTotalBooked() == 0) {
            return Optional.empty();
        }
        return Optional.of(aggregate);
    }
}
