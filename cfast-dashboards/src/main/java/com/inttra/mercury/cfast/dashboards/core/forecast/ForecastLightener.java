package com.inttra.mercury.cfast.dashboards.core.forecast;

import com.google.inject.Singleton;
import com.inttra.mercury.cfast.dashboards.util.Continent;
import com.inttra.mercury.cfast.dashboards.util.TradeLane;
import com.inttra.mercury.cfast.ddbmodel.Forecast;

import java.util.function.Function;

@Singleton
public class ForecastLightener implements Function<Forecast, LightForecast> {
    @Override
    public LightForecast apply(Forecast forecast) {
        final TradeLane tradeLane = TradeLane.createFrom(
                Continent.valueOf(forecast.getDetails().getPortOfLoad().getContinent()),
                Continent.valueOf(forecast.getDetails().getPortOfDischarge().getContinent()));

        return LightForecast.builder()
                .customerKey(forecast.getDetails().getCustomerKey())
                .globalParticipantId(forecast.getGlobalParticipantId())
                .portOfLoad(forecast.getDetails().getPortOfLoad().getLocationId())
                .portOfDischarge(forecast.getDetails().getPortOfDischarge().getLocationId())
                .tradeLane(tradeLane.getKey())
                .teuQuantity(forecast.getTeuQuantity())
                .uniqueId(forecast.getUniqueId())
                .yearAndWeek(forecast.getYearAndWeek())
                .version(forecast.getVersion())
                .build();
    }
}
