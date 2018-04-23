package com.inttra.mercury.cfast.dashboards.customer.model;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class CustomerWeeklySummary {

    private Integer yearAndWeek;

    private Double forecastedTeu;
    private Double bookedTeu;
    private Double fulfilledTeu;

    private Double fulfilledPercentage;
    private Double bookedPercentage;

}
