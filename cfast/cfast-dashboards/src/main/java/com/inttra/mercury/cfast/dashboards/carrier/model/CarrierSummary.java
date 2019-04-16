package com.inttra.mercury.cfast.dashboards.carrier.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CarrierSummary {
    private int carrierId;
    private int totalMqc;
    private int suppliedQty;
    private int allocatedQty;
    private int bookedQty;
    private double suppliedPercentage;
    private double allocatedPercentage;
    private double bookedPercentage;
}
