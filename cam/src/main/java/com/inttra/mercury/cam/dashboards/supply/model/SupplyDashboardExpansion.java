package com.inttra.mercury.cam.dashboards.supply.model;

import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
public class SupplyDashboardExpansion {
    private List<ExpansionRow> expansionRows;
}
