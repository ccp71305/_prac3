package com.inttra.mercury.cfast.dashboards.carrier.arguments;

import com.inttra.mercury.cfast.dashboards.core.contract.ContractStatus;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDate;

@Data
@Builder
public class CarrierDetailsArguments {
    private final int globalParticipantId;
    private final int carrierId;
    private final Integer serviceId;
    private final LocalDate date;
    private final ContractStatus contractStatus;
    private final String tradeLane;
}
