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
public class SupplySummary {
    private int carrierId;
    private int totalSupply;
    private int allocatedQty;
    private int bookedQty;
    private double allocatedPercentage;
    private double bookedPercentage;
}
