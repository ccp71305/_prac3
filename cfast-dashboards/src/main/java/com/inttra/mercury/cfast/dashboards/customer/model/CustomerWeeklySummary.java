package com.inttra.mercury.cfast.dashboards.customer.model;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class CustomerWeeklySummary {

    private Integer yearAndWeek;

    private Integer forecastedTeu;
    private Integer bookedTeu;
    private Integer fulfilledTeu;

    private Float fulfilledPercentage;
    private Float bookedPercentage;

}
