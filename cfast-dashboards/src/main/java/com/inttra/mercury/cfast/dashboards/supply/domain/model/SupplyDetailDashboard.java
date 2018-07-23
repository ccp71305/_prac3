package com.inttra.mercury.cfast.dashboards.supply.domain.model;

import com.inttra.mercury.cfast.ddbmodel.RateType;
import lombok.Builder;
import lombok.Value;

import java.util.List;

@Value
@Builder
public class SupplyDetailDashboard {
    private final int carrierId;
    private final int yearWeek;
    private final int totalSupply;
    private final String tradeLane;
    private final RateType rateType;
    private List<SupplyDetail> supplyDetails;
}
