package com.inttra.mercury.cfast.dashboards.core.forecast;

import com.inttra.mercury.cfast.dashboards.framework.HasKey;
import lombok.Builder;
import lombok.Value;

@Value
@Builder
public final class ForecastAggregate implements HasKey<ForecastAggregateKey> {
    private final ForecastAggregateKey key;

    private final double totalTeuForecasted;
    private final int totalTeuFulfilled;
    private final int totalTeuBooked;

    @Override
    public ForecastAggregateKey getKey() {
        return key;
    }
}
