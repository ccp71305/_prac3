package com.inttra.mercury.cfast.dashboards.carrier.resource;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDate;

@Data
@Builder
public class ContractSummary {
    private int carrierId;
    private String contractNumber;
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate effectiveFrom;
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate effectiveUntil;
    private long totalMqc;
    private long suppliedQty;
    private long allocatedQty;
    private double bookedQty;
    private float suppliedPercentage;
    private float allocatedPercentage;
    private float bookedPercentage;
}
