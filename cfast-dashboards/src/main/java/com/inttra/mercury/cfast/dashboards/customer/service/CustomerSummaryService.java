package com.inttra.mercury.cfast.dashboards.customer.service;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.cfast.dashboards.core.forecast.ForecastAggregate;
import com.inttra.mercury.cfast.dashboards.core.forecast.ForecastAggregateKey;
import com.inttra.mercury.cfast.dashboards.customer.model.CustomerSummary;
import com.inttra.mercury.cfast.dashboards.customer.model.CustomerWeeklySummary;
import com.inttra.mercury.cfast.dashboards.customer.predicate.ForecastPredicate;
import com.inttra.mercury.cfast.dashboards.framework.Store;
import com.inttra.mercury.cfast.dashboards.util.TradeLane;
import lombok.extern.slf4j.Slf4j;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static java.util.Collections.emptySet;
import static java.util.Collections.singleton;
import static java.util.Comparator.comparingDouble;
import static java.util.Comparator.comparingInt;
import static java.util.stream.Collectors.groupingBy;
import static java.util.stream.Collectors.toList;

@Slf4j
@Singleton
public class CustomerSummaryService {
    private final Store<ForecastAggregateKey, ForecastAggregate> forecastStore;
    private final ForecastsReducer reducer = new ForecastsReducer();
    private final Comparator<CustomerSummary> customerSummaryComparator = createCustomerSummaryComparator();

    @Inject
    public CustomerSummaryService(Store<ForecastAggregateKey, ForecastAggregate> forecastStore) {
        this.forecastStore = forecastStore;
    }

    public List<CustomerSummary> getTopLoadedCustomerSummaries(int globalParticipantId, Integer yearWeekFrom, Integer yearWeekUntil,
                                                               TradeLane tradeLane, Set<Integer> portsOfLoad, Set<Integer> portsOfDischarge,
                                                               Integer limit) {
        List<ForecastAggregate> forecasts = forecastStore
                .query(new ForecastPredicate(globalParticipantId, yearWeekFrom, yearWeekUntil, tradeLane, portsOfLoad, portsOfDischarge, emptySet()));

        Map<String, List<ForecastAggregate>> customerForecasts = groupByCustomerId(forecasts);

        return customerForecasts.entrySet().stream()
                .map(e -> reducer.toSummary(e.getKey(), e.getValue()))
                .sorted(customerSummaryComparator)
                .limit(limit)
                .collect(toList());
    }

    public List<CustomerSummary> getSpecificCustomerSummaries(int globalParticipantId, Integer yearWeekFrom, Integer yearWeekUntil,
                                                              TradeLane tradeLane, Set<Integer> portsOfLoad, Set<Integer> portsOfDischarge,
                                                              Set<String> customerKeys) {
        List<ForecastAggregate> forecasts = forecastStore
                .query(ForecastPredicate.builder()
                        .globalParticipantId(globalParticipantId)
                        .yearWeekFrom(yearWeekFrom)
                        .yearWeekUntil(yearWeekUntil)
                        .tradeLane(tradeLane)
                        .portsOfLoad(portsOfLoad)
                        .portsOfDischarge(portsOfDischarge)
                        .customerKeys(customerKeys)
                        .build());

        Map<String, List<ForecastAggregate>> customerForecasts = groupByCustomerId(forecasts);

        return customerForecasts.entrySet().stream()
                .map(e -> reducer.toSummary(e.getKey(), e.getValue()))
                .sorted(customerSummaryComparator)
                .collect(toList());
    }

    public List<CustomerWeeklySummary> getCustomerWeeklySummaries(int globalParticipantId, String customerKey, Integer yearWeekFrom, Integer yearWeekUntil,
                                                                  TradeLane tradeLane, Set<Integer> portsOfLoad, Set<Integer> portsOfDischarge) {

        List<ForecastAggregate> forecasts = forecastStore
                .query(ForecastPredicate.builder()
                        .globalParticipantId(globalParticipantId)
                        .yearWeekFrom(yearWeekFrom)
                        .yearWeekUntil(yearWeekUntil)
                        .tradeLane(tradeLane)
                        .portsOfLoad(portsOfLoad)
                        .portsOfDischarge(portsOfDischarge)
                        .customerKeys(singleton(customerKey))
                        .build());

        Map<Integer, List<ForecastAggregate>> weeklyForecasts = groupByWeek(forecasts);

        return weeklyForecasts.entrySet().stream()
                .map(e -> reducer.toWeeklySummary(e.getKey(), e.getValue()))
                .sorted(comparingInt(CustomerWeeklySummary::getYearAndWeek))
                .collect(toList());
    }

    private Comparator<CustomerSummary> createCustomerSummaryComparator() {
        final Comparator<CustomerSummary> byForecastedTeu =
                comparingDouble(CustomerSummary::getForecastedTeu).reversed();

        final Comparator<CustomerSummary> byFulfilledPercentage =
                comparingDouble(CustomerSummary::getFulfilledPercentage).reversed();

        final Comparator<CustomerSummary> byBookedPercentage =
                comparingDouble(CustomerSummary::getBookedPercentage).reversed();

        return byForecastedTeu
                .thenComparing(byFulfilledPercentage)
                .thenComparing(byBookedPercentage);
    }

    private Map<String, List<ForecastAggregate>> groupByCustomerId(List<ForecastAggregate> forecasts) {
        return forecasts.stream()
                .collect(groupingBy(forecastAggregate -> forecastAggregate.getKey().getCustomerId()));
    }

    private Map<Integer, List<ForecastAggregate>> groupByWeek(List<ForecastAggregate> forecasts) {
        return forecasts.stream()
                .collect(groupingBy(forecastAggregate -> forecastAggregate.getKey().getYearAndWeek()));
    }

}
