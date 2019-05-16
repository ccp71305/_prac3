package com.inttra.mercury.cfast.dashboards.customer.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CustomerSummary {
    private String customerId;

    private double forecastedTeu;
    private int bookedTeu;
    private int fulfilledTeu;

    private double fulfilledPercentage;
    private double bookedPercentage;

}
