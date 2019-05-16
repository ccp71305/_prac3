package com.inttra.mercury.cfast.dashboards.core.supply;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SupplyAggrKey {

    private int globalParticipantId;
    private String contractId;
    private String tradeLane;
    private int carrierId;
    private int serviceId;

}
