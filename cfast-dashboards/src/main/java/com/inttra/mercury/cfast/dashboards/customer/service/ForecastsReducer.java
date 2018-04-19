package com.inttra.mercury.cfast.dashboards.customer.service;

import com.inttra.mercury.cfast.dashboards.core.forecast.ForecastAggregate;
import com.inttra.mercury.cfast.dashboards.customer.model.CustomerSummary;
import com.inttra.mercury.cfast.dashboards.customer.model.CustomerWeeklySummary;

import java.util.List;
import java.util.Map;

import static com.inttra.mercury.cfast.dashboards.util.NumberUtils.divideToPercentage;
import static java.util.Comparator.comparingInt;
import static java.util.stream.Collectors.groupingBy;
import static java.util.stream.Collectors.toList;

public class ForecastsReducer {

    private static final int PRECISION = 0;

    public CustomerSummary toCustomerSummaries(String customerKey, List<ForecastAggregate> forecasts) {

        Map<Integer, List<ForecastAggregate>> weeklyForecasts = forecasts.stream()
                .collect(groupingBy(forecast -> forecast.getKey().getYearAndWeek()));

        List<CustomerWeeklySummary> weeklySummary = weeklyForecasts.entrySet().stream()
                .map(e -> reduce(e.getKey(), e.getValue()))
                .sorted(comparingInt(CustomerWeeklySummary::getYearAndWeek))
                .collect(toList());

        return reduce(customerKey, weeklySummary);
    }

    private CustomerSummary reduce(String customerKey, List<CustomerWeeklySummary> weeklySummary) {
        int totalFulfilled = weeklySummary.stream()
                .mapToInt(CustomerWeeklySummary::getFulfilledTeu).sum();

        int totalBooked = weeklySummary.stream()
                .mapToInt(CustomerWeeklySummary::getBookedTeu).sum();

        int totalForecasted = weeklySummary.stream()
                .mapToInt(CustomerWeeklySummary::getForecastedTeu).sum();

        return CustomerSummary.builder()
                .customerId(customerKey)
                .forecastedTeu(totalForecasted)
                .fulfilledTeu(totalFulfilled)
                .bookedTeu(totalBooked)
                .weeklySummaries(weeklySummary)
                .bookedPercentage(divideToPercentage(totalBooked, totalForecasted, PRECISION))
                .fulfilledPercentage(divideToPercentage(totalFulfilled, totalForecasted, PRECISION))
                .build();
    }

    private CustomerWeeklySummary reduce(Integer yearAndWeek, List<ForecastAggregate> weeklyForecasts) {
        int totalFulfilledWeekly = weeklyForecasts.stream()
                .mapToInt(ForecastAggregate::getTotalTeuFulfilled).sum();

        int totalBookedWeekly = weeklyForecasts.stream()
                .mapToInt(ForecastAggregate::getTotalTeuBooked).sum();

        int totalForecastedWeekly = weeklyForecasts.stream()
                .mapToInt(ForecastAggregate::getTotalTeuForecasted).sum();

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
