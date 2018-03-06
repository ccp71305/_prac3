package com.inttra.mercury.cfast.dashboards.carrier.resource;

import lombok.Data;

@Data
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
