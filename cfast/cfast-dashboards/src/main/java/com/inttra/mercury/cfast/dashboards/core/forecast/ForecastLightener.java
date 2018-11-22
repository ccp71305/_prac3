package com.inttra.mercury.cfast.dashboards.core.forecast;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.cfast.ddbmodel.Forecast;
import com.inttra.mercury.cfast.ddbmodel.Seaport;
import com.inttra.mercury.cfast.dashboards.util.Continent;
import com.inttra.mercury.cfast.networkclients.continent.CountryToContinentMapper;
import com.inttra.mercury.cfast.dashboards.util.TradeLane;

import java.util.Optional;
import java.util.function.Function;

@Singleton
public class ForecastLightener implements Function<Forecast, Optional<LightForecast>> {
    private final CountryToContinentMapper mapper;

    @Inject
    public ForecastLightener(CountryToContinentMapper mapper) {
        this.mapper = mapper;
    }

    @Override
    public Optional<LightForecast> apply(Forecast forecast) {
        if (forecast.getDetails() == null) {
            return Optional.empty();
        }

        final Seaport portOfLoad = forecast.getDetails().getPortOfLoad();
        final Seaport portOfDischarge = forecast.getDetails().getPortOfDischarge();

        if (portOfLoad == null || portOfDischarge == null) {
            return Optional.empty();
        }

        Optional<Continent> originContinent = mapper.getContinentByCountry(portOfLoad.getCountryId());
        Optional<Continent> destinationContinent = mapper.getContinentByCountry(portOfDischarge.getCountryId());

        if (!originContinent.isPresent() || !destinationContinent.isPresent()) {
            return Optional.empty();
        }

        final TradeLane tradeLane = new TradeLane(originContinent.get(), destinationContinent.get());

        final LightForecast lightForecast = LightForecast.builder()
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
        return Optional.of(lightForecast);
    }
}
