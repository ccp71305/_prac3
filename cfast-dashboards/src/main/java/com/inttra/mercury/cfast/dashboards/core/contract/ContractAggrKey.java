package com.inttra.mercury.cfast.dashboards.core.contract;

import lombok.Value;

@Value
public final class ContractAggrKey {
    private final int globalParticipantId;
    private final int carrierId;
    private final String contractId;
    private final String tradeLane;
}