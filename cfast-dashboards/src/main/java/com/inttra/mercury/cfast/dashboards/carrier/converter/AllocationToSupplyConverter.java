package com.inttra.mercury.cfast.dashboards.carrier.converter;

import com.inttra.mercury.cfast.dashboards.core.allocation.LightAllocation;
import com.inttra.mercury.cfast.dashboards.core.supply.LightSupply;

import java.util.function.Function;

public class AllocationToSupplyConverter implements Function<LightAllocation, LightSupply> {
    @Override
    public LightSupply apply(LightAllocation allocation) {
        return LightSupply.builder()
                .uniqueId(allocation.getSupplyId())
                .allocatedQty(allocation.getQuantity())
                .allocationBookedQty(allocation.getBookedTeu())
                .build();
    }
}
