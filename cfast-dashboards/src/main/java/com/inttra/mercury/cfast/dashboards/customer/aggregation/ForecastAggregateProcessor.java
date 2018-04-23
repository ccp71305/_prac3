package com.inttra.mercury.cfast.dashboards.customer.aggregation;

import com.google.inject.Singleton;
import com.inttra.mercury.cfast.dashboards.core.forecast.ForecastAggregate;
import com.inttra.mercury.cfast.dashboards.framework.Accumulator;
import com.inttra.mercury.cfast.dashboards.framework.Reducer;

import java.util.Optional;

@Singleton
public class ForecastAggregateProcessor implements Accumulator<ForecastAggregate>, Reducer<ForecastAggregate> {
    @Override
    public ForecastAggregate accumulate(ForecastAggregate f1, ForecastAggregate f2) {
        return ForecastAggregate.builder()
                .key(f1.getKey())
                .totalTeuBooked(f1.getTotalTeuBooked() + f2.getTotalTeuBooked())
                .totalTeuForecasted(f1.getTotalTeuForecasted() + f2.getTotalTeuForecasted())
                .totalTeuFulfilled(f1.getTotalTeuFulfilled() + f2.getTotalTeuFulfilled())
                .build();
    }

    @Override
    public Optional<ForecastAggregate> reduce(ForecastAggregate f1, ForecastAggregate f2) {
        ForecastAggregate forecastAggregate = ForecastAggregate.builder()
                .key(f1.getKey())
                .totalTeuBooked(f1.getTotalTeuBooked() - f2.getTotalTeuBooked())
                .totalTeuForecasted(f1.getTotalTeuForecasted() - f2.getTotalTeuForecasted())
                .totalTeuFulfilled(f1.getTotalTeuFulfilled() - f2.getTotalTeuFulfilled())
                .build();
        return Optional.of(forecastAggregate);
    }
}
