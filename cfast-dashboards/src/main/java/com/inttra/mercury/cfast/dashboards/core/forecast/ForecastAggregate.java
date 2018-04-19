package com.inttra.mercury.cfast.dashboards.core.forecast;

import com.inttra.mercury.cfast.dashboards.framework.HasKey;
import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class ForecastAggregate implements HasKey<ForecastAggregateKey> {

    private ForecastAggregateKey key;

    private int totalTeuForecasted;
    private int totalTeuFulfilled;
    private int totalTeuBooked;

    @Override
    public ForecastAggregateKey getKey() {
        return key;
    }
}
