package com.inttra.mercury.cfast.dashboards.customer.converter;

import com.inttra.mercury.cfast.dashboards.core.forecast.ForecastAggregate;
import com.inttra.mercury.cfast.dashboards.core.forecast.ForecastAggregateKey;
import com.inttra.mercury.cfast.dashboards.core.forecast.LightForecast;

import java.util.function.Function;

public class ForecastToForecastAggregateConverter implements Function<LightForecast, ForecastAggregate> {
    @Override
    public ForecastAggregate apply(LightForecast lightForecast) {
        return ForecastAggregate.builder()
                .key(ForecastAggregateKey.builder()
                        .globalParticipantId(lightForecast.getGlobalParticipantId())
                        .customerId(lightForecast.getCustomerKey())
                        .yearAndWeek(lightForecast.getYearAndWeek())
                        .tradeLane(lightForecast.getTradeLane())
                        .portOfLoadId(lightForecast.getPortOfLoad())
                        .portOfDischargeId(lightForecast.getPortOfDischarge())
                        .build())
                .totalTeuForecasted(lightForecast.getTeuQuantity())
                .totalTeuFulfilled(lightForecast.getAllocatedQty())
                .totalTeuBooked(lightForecast.getAllocationBookedQty())
                .build();
    }
}
