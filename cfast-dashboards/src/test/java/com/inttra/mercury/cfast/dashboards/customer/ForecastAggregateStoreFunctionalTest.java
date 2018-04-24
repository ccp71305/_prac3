package com.inttra.mercury.cfast.dashboards.customer;

import com.google.inject.Guice;
import com.google.inject.Inject;
import com.google.inject.Injector;
import com.inttra.mercury.cfast.dashboards.config.CarrierDashboardStoreModule;
import com.inttra.mercury.cfast.dashboards.config.CustomerDashboardStoreModule;
import com.inttra.mercury.cfast.dashboards.core.allocation.AllocationAddedEvent;
import com.inttra.mercury.cfast.dashboards.core.allocation.AllocationEventHandler;
import com.inttra.mercury.cfast.dashboards.core.allocation.AllocationRemovedEvent;
import com.inttra.mercury.cfast.dashboards.core.allocation.AllocationUpdatedEvent;
import com.inttra.mercury.cfast.dashboards.core.allocation.LightAllocation;
import com.inttra.mercury.cfast.dashboards.core.forecast.ForecastAddedEvent;
import com.inttra.mercury.cfast.dashboards.core.forecast.ForecastAggregate;
import com.inttra.mercury.cfast.dashboards.core.forecast.ForecastAggregateKey;
import com.inttra.mercury.cfast.dashboards.core.forecast.ForecastEventHandler;
import com.inttra.mercury.cfast.dashboards.core.forecast.LightForecast;
import com.inttra.mercury.cfast.dashboards.framework.Store;
import com.inttra.mercury.cfast.dashboards.util.TradeLane;
import org.junit.Before;
import org.junit.Ignore;
import org.junit.Test;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.Assert.fail;

public class ForecastAggregateStoreFunctionalTest {

    private static final String ALLOCATION_ID_1 = "123";
    private static final String ALLOCATION_ID_2 = "523";
    private static final String FORECAST_ID_1 = "456";
    private static final int PORT_OF_LOAD_1 = 11;
    private static final int PORT_OF_DISCHARGE_1 = 11;
    private static final String CUSTOMER_ID_1 = "716";
    private static final TradeLane TRADELANE_1 = TradeLane.of("AS-EU").orElse(null);
    private static final int GLOBAL_PARTICIPANT_ID = 654;
    private static final int YEAR_AND_WEEK = 201850;
    private static final LocalDateTime NOW = LocalDateTime.of(2018, 4, 4, 12, 45, 30);

    @Inject
    private Store<ForecastAggregateKey, ForecastAggregate> forecastAggregateStore;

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
    public void shouldNotHaveEntryCauseOfAllocationOnly() {
        //given
        allocationEventHandler.handleEvent(new AllocationAddedEvent(
                createAllocation(ALLOCATION_ID_1, FORECAST_ID_1, 5, 5, YEAR_AND_WEEK, NOW)));

        //when
        final List<ForecastAggregate> aggregates = forecastAggregateStore.query(forecastAggregate -> true);

        //then
        assertThat(aggregates).isEmpty();
    }

    @Test
    @Ignore
    public void shouldAggregateAllocations() {
        //given
        allocationEventHandler.handleEvent(new AllocationAddedEvent(
                createAllocation(ALLOCATION_ID_1, FORECAST_ID_1, 5, 2, YEAR_AND_WEEK, NOW)));

        final LightAllocation allocation = createAllocation(ALLOCATION_ID_2, FORECAST_ID_1, 7, 5, YEAR_AND_WEEK, NOW);
        allocationEventHandler.handleEvent(new AllocationAddedEvent(allocation));

        allocationEventHandler.handleEvent(new AllocationRemovedEvent(
                createAllocation(ALLOCATION_ID_1, FORECAST_ID_1, 5, 2, YEAR_AND_WEEK, NOW.plusDays(1))));

        allocationEventHandler.handleEvent(new AllocationUpdatedEvent(allocation,
                createAllocation(ALLOCATION_ID_2, FORECAST_ID_1, 9, 4, YEAR_AND_WEEK, NOW.plusDays(1))));

        forecastEventHandler.handleEvent(new ForecastAddedEvent(
                createForecast(FORECAST_ID_1, PORT_OF_LOAD_1, PORT_OF_DISCHARGE_1, YEAR_AND_WEEK, CUSTOMER_ID_1,
                        TRADELANE_1, 545)));

        //when
        final ForecastAggregateKey forecastAggregateKey =
                createForecastAggregateKey(CUSTOMER_ID_1, PORT_OF_LOAD_1, PORT_OF_DISCHARGE_1, TRADELANE_1, YEAR_AND_WEEK);
        final Optional<ForecastAggregate> aggregate = forecastAggregateStore.getItem(forecastAggregateKey);

        //then
        assertThat(aggregate)
                .hasValue(ForecastAggregate.builder()
                        .key(forecastAggregateKey)
                        .totalTeuBooked(4)
                        .totalTeuFulfilled(9)
                        .totalTeuForecasted(545)
                        .build());
    }

    private ForecastAggregateKey createForecastAggregateKey(String customerId, int portOfLoad, int portOfDischarge,
                                                            TradeLane tradeLane, int yearAndWeek) {
        return ForecastAggregateKey.builder()
                .globalParticipantId(GLOBAL_PARTICIPANT_ID)
                .customerId(customerId)
                .portOfDischargeId(portOfDischarge)
                .portOfLoadId(portOfLoad)
                .tradeLane(tradeLane)
                .yearAndWeek(yearAndWeek)
                .build();
    }

    private LightForecast createForecast(String forecastId, int portOfLoad, int portOfDischarge, int yearAndWeek,
                                         String customerId, TradeLane tradeLane, double teuQuantity) {
        return LightForecast.builder()
                .globalParticipantId(GLOBAL_PARTICIPANT_ID)
                .teuQuantity(teuQuantity)
                .uniqueId(forecastId)
                .portOfLoad(portOfLoad)
                .portOfDischarge(portOfDischarge)
                .yearAndWeek(yearAndWeek)
                .customerKey(customerId)
                .tradeLane(tradeLane)
                .build();
    }

    private LightAllocation createAllocation(String allocationId, String forecastId, int allocatedQty, int bookedQty,
                                             int yearAndWeek, LocalDateTime lastModified) {
        return LightAllocation.builder()
                .globalParticipantId(GLOBAL_PARTICIPANT_ID)
                .allocationId(allocationId)
                .supplyId("777")
                .forecastId(forecastId)
                .bookedTeu(bookedQty)
                .quantity(allocatedQty)
                .yearAndWeek(yearAndWeek)
                .lastModified(lastModified)
                .build();
    }
}
