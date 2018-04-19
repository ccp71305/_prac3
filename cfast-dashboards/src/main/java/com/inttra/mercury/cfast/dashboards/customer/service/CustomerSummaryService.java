package com.inttra.mercury.cfast.dashboards.customer.service;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.cfast.dashboards.core.forecast.ForecastAggregate;
import com.inttra.mercury.cfast.dashboards.core.forecast.ForecastAggregateKey;
import com.inttra.mercury.cfast.dashboards.customer.model.CustomerSummary;
import com.inttra.mercury.cfast.dashboards.customer.predicate.ForecastPredicate;
import com.inttra.mercury.cfast.dashboards.framework.Store;
import lombok.extern.slf4j.Slf4j;

import java.util.List;
import java.util.Map;
import java.util.Set;

import static java.util.Collections.emptySet;
import static java.util.Comparator.comparingInt;
import static java.util.stream.Collectors.groupingBy;
import static java.util.stream.Collectors.toList;

@Slf4j
@Singleton
public class CustomerSummaryService {

    private Store<ForecastAggregateKey, ForecastAggregate> forecastStore;

    private ForecastsReducer reducer = new ForecastsReducer();

    @Inject
    public CustomerSummaryService(Store<ForecastAggregateKey, ForecastAggregate> forecastStore) {
        this.forecastStore = forecastStore;
    }

    public List<CustomerSummary> getTopLoadedCustomerSummaries(Integer yearWeekFrom, Integer yearWeekUntil,
                                                               String tradeLane, Integer portOfLoad, Integer portOfDischarge,
                                                               Integer limit) {
        List<ForecastAggregate> forecasts = forecastStore
                 .query(new ForecastPredicate(yearWeekFrom, yearWeekUntil, tradeLane, portOfLoad, portOfDischarge, emptySet()));

        Map<String, List<ForecastAggregate>> customerForecasts = groupByCustomerId(forecasts);

        return customerForecasts.entrySet().stream()
                .map(e -> reducer.toCustomerSummaries(e.getKey(), e.getValue()))
                .sorted(comparingInt(CustomerSummary::getForecastedTeu).reversed())
                .limit(limit)
                .collect(toList());
    }

    public List<CustomerSummary> getSpecificCustomerSummaries(Integer yearWeekFrom, Integer yearWeekUntil,
                                                              String tradeLane, Integer portOfLoad, Integer portOfDischarge,
                                                              Set<String> customerKeys) {
        List<ForecastAggregate> forecasts = forecastStore
                .query(new ForecastPredicate(yearWeekFrom, yearWeekUntil, tradeLane, portOfLoad, portOfDischarge, customerKeys));

        Map<String, List<ForecastAggregate>> customerForecasts = groupByCustomerId(forecasts);

        return customerForecasts.entrySet().stream()
                .map(e -> reducer.toCustomerSummaries(e.getKey(), e.getValue()))
                .sorted(comparingInt(CustomerSummary::getForecastedTeu).reversed())
                .collect(toList());
    }

    private Map<String, List<ForecastAggregate>> groupByCustomerId(List<ForecastAggregate> forecasts) {
        return forecasts.stream()
                .collect(groupingBy(forecastAggregate -> forecastAggregate.getKey().getCustomerId()));
    }

}
