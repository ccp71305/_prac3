package com.inttra.mercury.cfast.dashboards.customer;

import com.google.inject.Guice;
import com.google.inject.Inject;
import com.google.inject.Injector;
import com.inttra.mercury.cfast.dashboards.config.Bindings;
import com.inttra.mercury.cfast.dashboards.config.CarrierDashboardStoreModule;
import com.inttra.mercury.cfast.dashboards.config.CustomerDashboardStoreModule;
import com.inttra.mercury.cfast.dashboards.core.allocation.AllocationAddedEvent;
import com.inttra.mercury.cfast.dashboards.core.allocation.AllocationEventHandler;
import com.inttra.mercury.cfast.dashboards.core.allocation.LightAllocation;
import com.inttra.mercury.cfast.dashboards.core.forecast.ForecastAddedEvent;
import com.inttra.mercury.cfast.dashboards.core.forecast.ForecastEventHandler;
import com.inttra.mercury.cfast.dashboards.core.forecast.LightForecast;
import com.inttra.mercury.cfast.dashboards.framework.Store;
import org.junit.Before;
import org.junit.Test;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

public class SemiAggrForecastStoreFunctionalTest {

    private static final String ALLOCATION_ID_1 = "123";
    private static final String ALLOCATION_ID_2 = "723";
    private static final String ALLOCATION_ID_3 = "153";
    private static final String FORECAST_ID = "456";
    private static final int PORT_OF_LOAD = 11;

    @Bindings.SemiAggrForecastStore
    @Inject
    private Store<String, LightForecast> forecastStore;

    @Inject
    private AllocationEventHandler allocationEventHandler;

    @Inject
    private ForecastEventHandler forecastEventHandler;

    @Before
    public void beforeEach() {
        Injector injector = Guice.createInjector(new CustomerDashboardStoreModule(), new CarrierDashboardStoreModule());
        injector.injectMembers(this);
    }

    @Test
    public void shouldStoreForecastWhenAllocationAddedEvent() {
        //given
        final int allocatedQty = 3;
        final int bookedQty = 5;
        allocationEventHandler.handleEvent(new AllocationAddedEvent(createAllocation(ALLOCATION_ID_1, FORECAST_ID, allocatedQty, bookedQty)));

        //when
        final Optional<LightForecast> actualForecast = forecastStore.getItem(FORECAST_ID);

        //then
        assertThat(actualForecast).hasValue(createForecast(FORECAST_ID, 0, allocatedQty, bookedQty));
    }

    @Test
    public void shouldStoreForecastWhenForecastAddedEvent() {
        //given
        final LightForecast newForecast = createForecast(FORECAST_ID, PORT_OF_LOAD, 0, 0);
        forecastEventHandler.handleEvent(new ForecastAddedEvent(newForecast));

        //when
        final Optional<LightForecast> actualForecast = forecastStore.getItem(FORECAST_ID);

        //then
        assertThat(actualForecast).hasValue(newForecast);
    }

    @Test
    public void shouldStoreForecastWithAggregatedValues() {
        //given
        forecastEventHandler.handleEvent(new ForecastAddedEvent(createForecast(FORECAST_ID, PORT_OF_LOAD,0, 0)));
        allocationEventHandler.handleEvent(
                new AllocationAddedEvent(createAllocation(ALLOCATION_ID_1, FORECAST_ID, 3, 5)));
        allocationEventHandler.handleEvent(
                new AllocationAddedEvent(createAllocation(ALLOCATION_ID_2, FORECAST_ID, 11, 23)));
        allocationEventHandler.handleEvent(
                new AllocationAddedEvent(createAllocation(ALLOCATION_ID_3, FORECAST_ID, 0, 2)));

        //when
        final Optional<LightForecast> actualForecast = forecastStore.getItem(FORECAST_ID);

        //then
        assertThat(actualForecast).hasValue(createForecast(FORECAST_ID, PORT_OF_LOAD, 14, 30));
    }

    private LightForecast createForecast(String forecastId, int portOfLoad, int allocationQty, int allocationBookedQty) {
        return LightForecast.builder()
                .uniqueId(forecastId)
                .portOfLoad(portOfLoad)
                .allocatedQty(allocationQty)
                .allocationBookedQty(allocationBookedQty)
                .build();
    }

    private LightAllocation createAllocation(String allocationId, String forecastId, int allocatedQty, int bookedQty) {
        return LightAllocation.builder()
                .allocationId(allocationId)
                .supplyId("732")
                .forecastId(forecastId)
                .bookedTeu(bookedQty)
                .quantity(allocatedQty)
                .build();
    }
}
