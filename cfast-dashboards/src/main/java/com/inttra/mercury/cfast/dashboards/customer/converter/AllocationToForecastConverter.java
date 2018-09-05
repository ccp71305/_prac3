package com.inttra.mercury.cfast.dashboards.customer.converter;

import com.inttra.mercury.cfast.dashboards.core.allocation.LightAllocation;
import com.inttra.mercury.cfast.dashboards.core.forecast.LightForecast;

import java.util.function.Function;

public class AllocationToForecastConverter implements Function<LightAllocation, LightForecast> {
    @Override
    public LightForecast apply(LightAllocation lightAllocation) {
        return LightForecast.builder()
                .globalParticipantId(lightAllocation.getGlobalParticipantId())
                .uniqueId(lightAllocation.getForecastId())
                .allocatedQty(lightAllocation.getQuantity())
                .allocationBookedQty(lightAllocation.getBookedTeu())
                .yearAndWeek(lightAllocation.getYearAndWeek())
                .build();
    }
}
