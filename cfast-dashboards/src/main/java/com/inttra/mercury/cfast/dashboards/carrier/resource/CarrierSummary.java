package com.inttra.mercury.cfast.dashboards.carrier.resource;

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
    private float suppliedPercentage;
    private float allocatedPercentage;
    private float bookedPercentage;
}
