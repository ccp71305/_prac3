package com.inttra.mercury.cfast.dashboards.core.contract;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public final class ContractAggrKey {
    private int globalParticipantId;
    private int carrierId;
    private String contractId;
    private String tradeLane;
}