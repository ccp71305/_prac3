package com.inttra.mercury.cfast.dashboards.supply.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.Value;

import java.util.List;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
public class SupplySummaryDashboard {
    private List<SupplySummary> supplySummaries;
}
