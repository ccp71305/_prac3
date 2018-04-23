package com.inttra.mercury.cfast.dashboards.core.forecast;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.cfast.ddbmodel.Forecast;
import com.inttra.mercury.cfast.ddbmodel.Seaport;
import com.inttra.mercury.cfast.dashboards.util.Continent;
import com.inttra.mercury.cfast.networkclients.continent.CountryToContinentMapper;
import com.inttra.mercury.cfast.dashboards.util.TradeLane;

import java.util.function.Function;

@Singleton
public class ForecastLightener implements Function<Forecast, LightForecast> {
    private final CountryToContinentMapper mapper;

    @Inject
    public ForecastLightener(CountryToContinentMapper mapper) {
        this.mapper = mapper;
    }

    @Override
    public LightForecast apply(Forecast forecast) {
        final Seaport portOfLoad = forecast.getDetails().getPortOfLoad();
        Continent originContinent = mapper.getContinentByCountry(portOfLoad.getCountryId()).orElse(null);

        final Seaport portOfDischarge = forecast.getDetails().getPortOfDischarge();
        Continent destinationContinent = mapper.getContinentByCountry(portOfDischarge.getCountryId()).orElse(null);

        final TradeLane tradeLane = new TradeLane(originContinent, destinationContinent);

        return LightForecast.builder()
                .customerKey(forecast.getDetails().getCustomerKey())
                .globalParticipantId(forecast.getGlobalParticipantId())
                .portOfLoad(portOfLoad.getLocationId())
                .portOfDischarge(portOfDischarge.getLocationId())
                .tradeLane(tradeLane)
                .teuQuantity(forecast.getTeuQuantity())
                .uniqueId(forecast.getUniqueId())
                .yearAndWeek(forecast.getYearAndWeek())
                .version(forecast.getVersion())
                .build();
    }
}
