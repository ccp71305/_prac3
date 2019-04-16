package com.inttra.mercury.cfast.dashboards.carrier.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ContractSummary {
    private int globalParticipantId;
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
    private double suppliedPercentage;
    private double allocatedPercentage;
    private double bookedPercentage;
    private Integer version;
}
