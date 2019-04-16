package com.inttra.mercury.cfast.dashboards.supply.domain.model;

import com.inttra.mercury.cfast.ddbmodel.RateType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.Value;

import java.util.List;

@NoArgsConstructor
@AllArgsConstructor
@Data
@Builder
public class SupplyDetailDashboard {
    private int carrierId;
    private int yearWeek;
    private int totalSupply;
    private String tradeLane;
    private RateType rateType;
    private List<SupplyDetail> supplyDetails;
}
