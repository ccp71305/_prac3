package com.inttra.mercury.cfast.dashboards.customer.service;

import com.inttra.mercury.cfast.dashboards.core.forecast.ForecastAggregate;
import com.inttra.mercury.cfast.dashboards.customer.model.CustomerSummary;
import com.inttra.mercury.cfast.dashboards.customer.model.CustomerWeeklySummary;

import java.util.List;

import static com.inttra.mercury.cfast.dashboards.util.NumberUtils.divideToPercentage;

public class ForecastsReducer {

    private static final int PRECISION = 0;

    public CustomerSummary toSummary(String customerKey, List<ForecastAggregate> forecastAggregates) {
        double totalFulfilled = forecastAggregates.stream()
                .mapToDouble(ForecastAggregate::getTotalTeuFulfilled).sum();

        double totalBooked = forecastAggregates.stream()
                .mapToDouble(ForecastAggregate::getTotalTeuBooked).sum();

        double totalForecasted = forecastAggregates.stream()
                .mapToDouble(ForecastAggregate::getTotalTeuForecasted).sum();

        return CustomerSummary.builder()
                .customerId(customerKey)
                .forecastedTeu(totalForecasted)
                .fulfilledTeu(totalFulfilled)
                .bookedTeu(totalBooked)
                .bookedPercentage(divideToPercentage(totalBooked, totalForecasted, PRECISION))
                .fulfilledPercentage(divideToPercentage(totalFulfilled, totalForecasted, PRECISION))
                .build();
    }

    public CustomerWeeklySummary toWeeklySummary(Integer yearAndWeek, List<ForecastAggregate> weeklyForecasts) {
        double totalFulfilledWeekly = weeklyForecasts.stream()
                .mapToDouble(ForecastAggregate::getTotalTeuFulfilled).sum();

        double totalBookedWeekly = weeklyForecasts.stream()
                .mapToDouble(ForecastAggregate::getTotalTeuBooked).sum();

        double totalForecastedWeekly = weeklyForecasts.stream()
                .mapToDouble(ForecastAggregate::getTotalTeuForecasted).sum();

        return CustomerWeeklySummary.builder()
                .yearAndWeek(yearAndWeek)
                .fulfilledTeu(totalFulfilledWeekly)
                .bookedTeu(totalBookedWeekly)
                .forecastedTeu(totalForecastedWeekly)
                .bookedPercentage(divideToPercentage(totalBookedWeekly, totalForecastedWeekly, PRECISION))
                .fulfilledPercentage(divideToPercentage(totalFulfilledWeekly, totalForecastedWeekly, PRECISION))
                .build();
    }
}
