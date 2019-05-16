package com.inttra.mercury.cfast.dashboards.core.forecast;

import com.inttra.mercury.cfast.dashboards.framework.HasKey;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public final class ForecastAggregate implements HasKey<ForecastAggregateKey> {
    private ForecastAggregateKey key;

    private double totalTeuForecasted;
    private int totalTeuFulfilled;
    private int totalTeuBooked;

    @Override
    public ForecastAggregateKey getKey() {
        return key;
    }
}
