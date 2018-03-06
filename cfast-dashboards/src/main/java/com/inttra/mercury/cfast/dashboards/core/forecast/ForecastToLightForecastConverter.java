package com.inttra.mercury.cfast.dashboards.core.forecast;

import com.google.inject.Singleton;
import com.inttra.mercury.cfast.ddbmodel.Forecast;

import java.util.function.Function;

@Singleton
public class ForecastToLightForecastConverter implements Function<Forecast, LightForecast> {
    @Override
    public LightForecast apply(Forecast forecast) {
        return LightForecast.builder()
                .customerKey(forecast.getDetails().getCustomerKey())
                .globalParticipantId(forecast.getGlobalParticipantId())
                .portOfLoad(forecast.getDetails().getPortOfLoad().getLocationId())
                .teuQuantity(forecast.getTeuQuantity())
                .uniqueId(forecast.getUniqueId())
                .yearAndWeek(forecast.getYearAndWeek())
                .version(forecast.getVersion())
                .build();
    }
}
