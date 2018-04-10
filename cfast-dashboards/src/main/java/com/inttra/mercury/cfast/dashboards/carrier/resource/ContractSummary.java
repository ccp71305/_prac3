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
    private String contractId;
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate effectiveFrom;
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate effectiveUntil;
    private int totalMqc;
    private int suppliedQty;
    private int allocatedQty;
    private int bookedQty;
    private float suppliedPercentage;
    private float allocatedPercentage;
    private float bookedPercentage;
}
