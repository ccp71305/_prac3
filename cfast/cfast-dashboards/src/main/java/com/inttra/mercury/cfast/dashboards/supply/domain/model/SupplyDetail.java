package com.inttra.mercury.cfast.dashboards.supply.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.Value;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
public class SupplyDetail {
    private int serviceId;
    private int totalSupply;
    private int allocatedQty;
    private int bookedQty;
    private double allocatedPercentage;
    private double bookedPercentage;
}
