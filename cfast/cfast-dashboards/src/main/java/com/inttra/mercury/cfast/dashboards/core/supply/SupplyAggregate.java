package com.inttra.mercury.cfast.dashboards.core.supply;

import com.inttra.mercury.cfast.dashboards.framework.HasKey;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SupplyAggregate implements HasKey<SupplyAggrKey> {

    private SupplyAggrKey key;
    private int totalQty;
    private int totalAllocated;
    private int totalBooked;

    @Override
    public SupplyAggrKey getKey() {
        return key;
    }
}

