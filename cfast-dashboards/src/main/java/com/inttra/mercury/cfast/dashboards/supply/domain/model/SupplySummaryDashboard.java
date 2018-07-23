package com.inttra.mercury.cfast.dashboards.supply.domain.model;

import lombok.Builder;
import lombok.Value;

import java.util.List;

@Value
@Builder
public class SupplySummaryDashboard {
    private final List<SupplySummary> supplySummaries;
}
