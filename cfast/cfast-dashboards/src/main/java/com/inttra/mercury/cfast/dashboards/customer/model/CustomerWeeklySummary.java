package com.inttra.mercury.cfast.dashboards.customer.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CustomerWeeklySummary {
    private int yearAndWeek;

    private double forecastedTeu;
    private int fulfilledTeu;
    private int bookedTeu;

    private double fulfilledPercentage;
    private double bookedPercentage;
}
