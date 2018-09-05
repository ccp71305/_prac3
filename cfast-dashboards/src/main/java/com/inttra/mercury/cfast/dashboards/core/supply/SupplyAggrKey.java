package com.inttra.mercury.cfast.dashboards.core.supply;

import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class SupplyAggrKey {

    private final int globalParticipantId;
    private final String contractId;
    private final String tradeLane;
    private final int carrierId;
    private final int serviceId;

}
