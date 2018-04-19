package com.inttra.mercury.cfast.dashboards.core.supply;

import com.inttra.mercury.cfast.dashboards.framework.HasKey;
import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class SupplyAggregate implements HasKey<SupplyAggrKey> {

    private final SupplyAggrKey key;
    private final int totalQty;
    private final int totalAllocated;
    private final int totalBooked;

    @Override
    public SupplyAggrKey getKey() {
        return key;
    }
}

