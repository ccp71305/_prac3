package com.inttra.mercury.cfast.dashboards.carrier.resource;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class CarrierSummary {
    private int carrierId;
    private long totalMqc;
    private long suppliedQty;
    private long allocatedQty;
    private double bookedQty;
    private float suppliedPercentage;
    private float allocatedPercentage;
    private float bookedPercentage;
}
