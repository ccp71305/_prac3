package com.inttra.mercury.cfast.dashboards.carrier.arguments;

import com.inttra.mercury.cfast.dashboards.core.contract.ContractStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CarrierSummaryArguments {
    private int globalParticipantId;
    private LocalDate date;
    private ContractStatus contractStatus;
    private String tradeLane;
    private Integer carrierId;
    private Integer serviceId;
}
