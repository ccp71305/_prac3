package com.inttra.mercury.cfast.dashboards.carrier.arguments;

import com.inttra.mercury.cfast.dashboards.core.contract.ContractStatus;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDate;

@Data
@Builder
public class CarrierSummaryArguments {
    private final int globalParticipantId;
    private final LocalDate date;
    private final ContractStatus contractStatus;
    private final String tradeLane;
    private final Integer carrierId;
    private final Integer serviceId;
}
