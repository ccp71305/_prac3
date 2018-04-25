package com.inttra.mercury.cfast.dashboards.customer.service;

import com.inttra.mercury.cfast.dashboards.core.forecast.ForecastAggregate;
import com.inttra.mercury.cfast.dashboards.customer.model.CustomerSummary;
import com.inttra.mercury.cfast.dashboards.customer.model.CustomerWeeklySummary;
import com.inttra.mercury.cfast.dashboards.util.NumberUtils;

import java.util.List;

import static com.inttra.mercury.cfast.dashboards.util.NumberUtils.divideToPercentage;

public class ForecastsReducer {

    private static final int PRECISION = 0;

    public CustomerSummary toSummary(String customerKey, List<ForecastAggregate> forecastAggregates) {
        double totalForecastedSum = forecastAggregates.stream()
                .mapToDouble(ForecastAggregate::getTotalTeuForecasted).sum();
        double totalForecasted = NumberUtils.formatForecastTeu(totalForecastedSum);

        int totalFulfilled = forecastAggregates.stream()
                .mapToInt(ForecastAggregate::getTotalTeuFulfilled).sum();

        int totalBooked = forecastAggregates.stream()
                .mapToInt(ForecastAggregate::getTotalTeuBooked).sum();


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
        double totalForecastedWeeklySum = weeklyForecasts.stream()
                .mapToDouble(ForecastAggregate::getTotalTeuForecasted).sum();
        double totalForecastedWeekly = NumberUtils.formatForecastTeu(totalForecastedWeeklySum);

        int totalFulfilledWeekly = weeklyForecasts.stream()
                .mapToInt(ForecastAggregate::getTotalTeuFulfilled).sum();

        int totalBookedWeekly = weeklyForecasts.stream()
                .mapToInt(ForecastAggregate::getTotalTeuBooked).sum();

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
