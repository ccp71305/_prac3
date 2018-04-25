package com.inttra.mercury.cfast.dashboards.carrier.service;

import com.google.common.collect.ImmutableSet;
import com.google.inject.Guice;
import com.google.inject.Inject;
import com.google.inject.Injector;
import com.inttra.mercury.cfast.dashboards.config.Bindings;
import com.inttra.mercury.cfast.dashboards.config.CarrierDashboardStoreModule;
import com.inttra.mercury.cfast.dashboards.config.CustomerDashboardStoreModule;
import com.inttra.mercury.cfast.dashboards.core.forecast.LightForecast;
import com.inttra.mercury.cfast.dashboards.core.forecast.LightForecastService;
import com.inttra.mercury.cfast.dashboards.framework.Store;
import com.inttra.mercury.cfast.dashboards.util.TradeLane;
import org.junit.Before;
import org.junit.Test;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;

public class LightForecastServiceTest {
    private static final int GLOBAL_PARTICIPANT_ID_1 = 123;
    private static final int GLOBAL_PARTICIPANT_ID_2 = 124;
    public static final int YEAR_AND_WEEK = 201801;
    public static final String FORECAST_ID_1 = "1";

    @Inject
    @Bindings.SemiAggrForecastStore
    private Store<String, LightForecast> forecastStore;

    @Inject
    private LightForecastService lightForecastService;

    private final LightForecast forecast1 = createForecast(FORECAST_ID_1, GLOBAL_PARTICIPANT_ID_1, "customer1", "AF-AS", 1, 2);
    private final LightForecast forecast2 = createForecast("2", GLOBAL_PARTICIPANT_ID_2, "customer2", "AS-AF", 3, 4);
    private final LightForecast forecast3 = createForecast("3", GLOBAL_PARTICIPANT_ID_1, "customer3", "NA-SA", 5, 6);

    @Before
    public void setUp() {
        Injector injector = Guice.createInjector(new CustomerDashboardStoreModule(), new CarrierDashboardStoreModule());
        injector.injectMembers(this);

        Stream.of(forecast1, forecast2, forecast3).map(LightForecast::getKey).forEach(forecastStore::removeItem);
        Stream.of(forecast1, forecast2, forecast3).forEach(forecastStore::putItem);
    }

    @Test
    public void shouldReturnForecastsByGlobalParticipantId() {
        //when
        final List<LightForecast> returnedForecasts =
                lightForecastService.getForecastsBy(GLOBAL_PARTICIPANT_ID_2, null, YEAR_AND_WEEK, null, null, null);

        //then
        assertThat(returnedForecasts).containsExactly(forecast2);
    }

    @Test
    public void shouldReturnForecastsByCustomerKey() {
        //when
        final List<LightForecast> returnedForecasts =
                lightForecastService.getForecastsBy(GLOBAL_PARTICIPANT_ID_1, "customer3", YEAR_AND_WEEK, null, null, null);

        //then
        assertThat(returnedForecasts).containsExactly(forecast3);
    }

    @Test
    public void shouldReturnForecastsByWeek() {
        //when
        final List<LightForecast> returnedForecasts =
                lightForecastService.getForecastsBy(GLOBAL_PARTICIPANT_ID_1, null, YEAR_AND_WEEK, null, null, null);

        //then
        assertThat(returnedForecasts).containsExactly(forecast1, forecast3);
    }

    @Test
    public void shouldReturnForecastsByTradeLane() {
        //when
        TradeLane tradeLane = TradeLane.of("NA-SA").orElseThrow(RuntimeException::new);
        final List<LightForecast> returnedForecasts =
                lightForecastService.getForecastsBy(GLOBAL_PARTICIPANT_ID_1, null, YEAR_AND_WEEK, tradeLane, null, null);

        //then
        assertThat(returnedForecasts).containsExactly(forecast3);
    }

    @Test
    public void shouldReturnForecastsByPortOfLoad() {
        //when
        Set<Integer> portsOfLoad = ImmutableSet.of(1, 3, 5);
        final List<LightForecast> returnedForecasts =
                lightForecastService.getForecastsBy(GLOBAL_PARTICIPANT_ID_1, null, YEAR_AND_WEEK, null, portsOfLoad, null);

        //then
        assertThat(returnedForecasts).containsExactly(forecast1, forecast3);
    }

    @Test
    public void shouldReturnForecastsByPortOfDischarge() {
        //when
        Set<Integer> portsOfDischarge = ImmutableSet.of(2);
        final List<LightForecast> returnedForecasts =
                lightForecastService.getForecastsBy(GLOBAL_PARTICIPANT_ID_1, null, YEAR_AND_WEEK, null, null, portsOfDischarge);

        //then
        assertThat(returnedForecasts).containsExactly(forecast1);
    }

    @Test
    public void shouldReturnForecastsById() {
        //when
        Optional<LightForecast> forecastById = lightForecastService.getForecastById(GLOBAL_PARTICIPANT_ID_1, FORECAST_ID_1);

        //then
        assertThat(forecastById).hasValue(forecast1);
    }

    @Test
    public void shouldReturnForecastsByIdForOwnerOnly() {
        //when
        Optional<LightForecast> forecastById = lightForecastService.getForecastById(GLOBAL_PARTICIPANT_ID_2, FORECAST_ID_1);

        //then
        assertThat(forecastById).isEmpty();
    }


    @Test
    public void shouldReturnNoForecastsByNonExistingId() {
        //when
        Optional<LightForecast> forecastById = lightForecastService.getForecastById(GLOBAL_PARTICIPANT_ID_1, "non existing id");

        //then
        assertThat(forecastById).isEmpty();
    }

    private LightForecast createForecast(String forecastId, int globalParticipantId, String customerKey, String tradeLane, int portOfLoad, int portOfDischarge) {
        return LightForecast.builder()
                .uniqueId(forecastId)
                .globalParticipantId(globalParticipantId)
                .customerKey(customerKey)
                .yearAndWeek(YEAR_AND_WEEK)
                .portOfLoad(portOfLoad)
                .portOfDischarge(portOfDischarge)
                .tradeLane(TradeLane.of(tradeLane).orElseThrow(RuntimeException::new))
                .build();
    }
}
