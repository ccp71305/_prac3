package com.inttra.mercury.cfast.dashboards.customer.model;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class CustomerWeeklySummary {
    private int yearAndWeek;

    private double forecastedTeu;
    private int fulfilledTeu;
    private int bookedTeu;

    private double fulfilledPercentage;
    private double bookedPercentage;
}
