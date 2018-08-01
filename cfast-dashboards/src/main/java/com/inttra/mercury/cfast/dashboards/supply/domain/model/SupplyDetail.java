package com.inttra.mercury.cfast.dashboards.supply.domain.model;

import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class SupplyDetail {
    private final int serviceId;
    private final int totalSupply;
    private final int allocatedQty;
    private final int bookedQty;
    private final double allocatedPercentage;
    private final double bookedPercentage;
}
