package com.inttra.mercury.cfast.dashboards.core.forecast;

import com.inttra.mercury.cfast.dashboards.util.Continent;
import com.inttra.mercury.cfast.dashboards.util.TradeLane;
import com.inttra.mercury.cfast.ddbmodel.Forecast;
import com.inttra.mercury.cfast.ddbmodel.ForecastDetails;
import com.inttra.mercury.cfast.ddbmodel.Seaport;
import com.inttra.mercury.cfast.networkclients.continent.CountryToContinentMapper;
import org.junit.Test;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.mock;

public class ForecastLightenerTest {
    @Test
    public void shouldSkipMalformedRecords() {
        // given
        CountryToContinentMapper mapper = mock(CountryToContinentMapper.class);
        ForecastLightener lightener = new ForecastLightener(mapper);

        // when
        Optional<LightForecast> lightForecastNoDetails = lightener.apply(Forecast.builder().build());
        Optional<LightForecast> lightForecastNoPorts = lightener.apply(Forecast.builder()
                .details(ForecastDetails.builder().build())
                .build());

        // then
        assertThat(lightForecastNoDetails).isEmpty();
        assertThat(lightForecastNoPorts).isEmpty();
    }

    @Test
    public void shouldSkipNoCountryMappingRecords() {
        // given
        CountryToContinentMapper mapper = mock(CountryToContinentMapper.class);
        ForecastLightener lightener = new ForecastLightener(mapper);

        // when
        Optional<LightForecast> lightForecast = lightener.apply(Forecast.builder()
                .details(ForecastDetails.builder()
                        .portOfLoad(Seaport.builder()
                                .countryId(200)
                                .build())
                        .portOfDischarge(Seaport.builder()
                                .countryId(100)
                                .build())
                        .build())
                .build());

        // then
        assertThat(lightForecast).isEmpty();
    }

    @Test
    public void shouldLightenForecastRecord() {
        // given
        CountryToContinentMapper mapper = mock(CountryToContinentMapper.class);
        given(mapper.getContinentByCountry(100)).willReturn(Optional.of(Continent.NA));
        given(mapper.getContinentByCountry(200)).willReturn(Optional.of(Continent.AS));
        ForecastLightener lightener = new ForecastLightener(mapper);

        // when
        Optional<LightForecast> lightForecast = lightener.apply(Forecast.builder()
                .details(ForecastDetails.builder()
                        .portOfLoad(Seaport.builder()
                                .countryId(200)
                                .build())
                        .portOfDischarge(Seaport.builder()
                                .countryId(100)
                                .build())
                        .build())
                .build());

        // then
        assertThat(lightForecast).isPresent();
        assertThat(lightForecast.get().getTradeLane()).isEqualTo(new TradeLane(Continent.AS, Continent.NA));
    }
}
