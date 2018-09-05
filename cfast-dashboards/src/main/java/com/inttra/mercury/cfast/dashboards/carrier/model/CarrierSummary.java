package com.inttra.mercury.cfast.dashboards.carrier.model;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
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
