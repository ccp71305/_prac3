package com.inttra.mercury.cfast.dashboards.carrier.service;

import com.google.inject.Guice;
import com.google.inject.Inject;
import com.google.inject.Injector;
import com.inttra.mercury.cfast.dashboards.config.CarrierDashboardStoreModule;
import com.inttra.mercury.cfast.dashboards.config.CustomerDashboardStoreModule;
import com.inttra.mercury.cfast.dashboards.core.allocation.LightAllocation;
import com.inttra.mercury.cfast.dashboards.core.allocation.LightAllocationService;
import com.inttra.mercury.cfast.dashboards.framework.Store;
import org.junit.Before;
import org.junit.Test;

import java.util.List;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;

public class LightAllocationServiceTest {
    private static final int GLOBAL_PARTICIPANT_ID_1 = 123;
    private static final int GLOBAL_PARTICIPANT_ID_2 = 124;
    private static final String SUPPLY_ID_1 = "456";
    private static final String SUPPLY_ID_2 = "789";
    public static final String FORECAST_ID_1 = "forecast1";
    public static final String FORECAST_ID_2 = "forecast2";

    @Inject
    private Store<String, LightAllocation> allocationStore;

    @Inject
    private LightAllocationService lightAllocationService;

    @Before
    public void setUp() {
        Injector injector = Guice.createInjector(new CustomerDashboardStoreModule(), new CarrierDashboardStoreModule());
        injector.injectMembers(this);
    }

    @Test
    public void shouldOnlyReturnAllocationsBySupplyForGivenGlobalParticipantId() {
        //given
        final LightAllocation lightAllocation1 = createLightAllocation("1", GLOBAL_PARTICIPANT_ID_1, SUPPLY_ID_1, FORECAST_ID_1);
        final LightAllocation lightAllocation2 = createLightAllocation("2", GLOBAL_PARTICIPANT_ID_2, SUPPLY_ID_1, FORECAST_ID_2);
        Stream.of(lightAllocation1, lightAllocation2).forEach(allocationStore::putItem);

        //when
        final List<LightAllocation> returnedAllocations = lightAllocationService.getAllocationsBySupply(GLOBAL_PARTICIPANT_ID_2, SUPPLY_ID_1);

        //then
        assertThat(returnedAllocations).containsExactly(lightAllocation2);
    }

    @Test
    public void shouldOnlyReturnAllocationsForGivenSupplyId() {
        //given
        final LightAllocation lightAllocation1 = createLightAllocation("1", GLOBAL_PARTICIPANT_ID_1, SUPPLY_ID_1, FORECAST_ID_1);
        final LightAllocation lightAllocation2 = createLightAllocation("2", GLOBAL_PARTICIPANT_ID_1, SUPPLY_ID_2, FORECAST_ID_2);
        Stream.of(lightAllocation1, lightAllocation2).forEach(allocationStore::putItem);

        //when
        final List<LightAllocation> returnedAllocations = lightAllocationService.getAllocationsBySupply(GLOBAL_PARTICIPANT_ID_1, SUPPLY_ID_2);

        //then
        assertThat(returnedAllocations).containsExactly(lightAllocation2);
    }

    @Test
    public void shouldOnlyReturnAllocationsByForecastForGivenGlobalParticipantId() {
        //given
        final LightAllocation lightAllocation1 = createLightAllocation("1", GLOBAL_PARTICIPANT_ID_1, SUPPLY_ID_1, FORECAST_ID_1);
        final LightAllocation lightAllocation2 = createLightAllocation("2", GLOBAL_PARTICIPANT_ID_2, SUPPLY_ID_1, FORECAST_ID_2);
        Stream.of(lightAllocation1, lightAllocation2).forEach(allocationStore::putItem);

        //when
        final List<LightAllocation> returnedAllocations = lightAllocationService.getAllocationsByForecast(GLOBAL_PARTICIPANT_ID_2, FORECAST_ID_2);

        //then
        assertThat(returnedAllocations).containsExactly(lightAllocation2);
    }

    @Test
    public void shouldOnlyReturnAllocationsForGivenForecastId() {
        //given
        final LightAllocation lightAllocation1 = createLightAllocation("1", GLOBAL_PARTICIPANT_ID_1, SUPPLY_ID_1, FORECAST_ID_1);
        final LightAllocation lightAllocation2 = createLightAllocation("2", GLOBAL_PARTICIPANT_ID_1, SUPPLY_ID_2, FORECAST_ID_2);
        Stream.of(lightAllocation1, lightAllocation2).forEach(allocationStore::putItem);

        //when
        final List<LightAllocation> returnedAllocations = lightAllocationService.getAllocationsByForecast(GLOBAL_PARTICIPANT_ID_1, FORECAST_ID_2);

        //then
        assertThat(returnedAllocations).containsExactly(lightAllocation2);
    }

    @Test
    public void shouldOnlyReturnAllocationsForAllGivenIds() {
        //given
        final LightAllocation lightAllocation1 = createLightAllocation("1", GLOBAL_PARTICIPANT_ID_1, SUPPLY_ID_1, FORECAST_ID_1);
        final LightAllocation lightAllocation2 = createLightAllocation("2", GLOBAL_PARTICIPANT_ID_1, SUPPLY_ID_2, FORECAST_ID_2);
        final LightAllocation lightAllocation3 = createLightAllocation("3", GLOBAL_PARTICIPANT_ID_2, SUPPLY_ID_1, FORECAST_ID_1);
        final LightAllocation lightAllocation4 = createLightAllocation("4", GLOBAL_PARTICIPANT_ID_2, SUPPLY_ID_2, FORECAST_ID_2);
        Stream.of(lightAllocation1, lightAllocation2, lightAllocation3, lightAllocation4)
                .forEach(allocationStore::putItem);

        //when
        final List<LightAllocation> returnedAllocations = lightAllocationService.getAllocationsBySupply(GLOBAL_PARTICIPANT_ID_2, SUPPLY_ID_1);

        //then
        assertThat(returnedAllocations).containsExactly(lightAllocation3);
    }

    private LightAllocation createLightAllocation(String allocationId, int globalParticipantId, String supplyId, String forecastId) {
        return LightAllocation.builder()
                .allocationId(allocationId)
                .globalParticipantId(globalParticipantId)
                .supplyId(supplyId)
                .forecastId(forecastId)
                .build();
    }
}