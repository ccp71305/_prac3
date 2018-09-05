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
import com.inttra.mercury.cfast.dashboards.core.forecast.ForecastRemovedEvent;
import com.inttra.mercury.cfast.dashboards.core.forecast.LightForecast;
import com.inttra.mercury.cfast.dashboards.framework.Store;
import com.inttra.mercury.cfast.dashboards.util.TradeLane;
import org.junit.Before;
import org.junit.Test;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;

public class ForecastAggregateStoreFunctionalTest {

    private static final String ALLOCATION_ID_1 = "123";
    private static final String ALLOCATION_ID_2 = "523";
    private static final String FORECAST_ID_1 = "456";
    private static final String FORECAST_ID_2 = "426";
    private static final String FORECAST_ID_3 = "466";
    private static final int PORT_OF_LOAD_1 = 11;
    private static final int PORT_OF_LOAD_2 = 12;
    private static final int PORT_OF_DISCHARGE_1 = 11;
    private static final String CUSTOMER_ID_1 = "716";
    private static final String CUSTOMER_ID_2 = "916";
    private static final TradeLane TRADELANE_1 = TradeLane.of("AS-EU").orElse(null);
    private static final TradeLane TRADELANE_2 = TradeLane.of("AS-AF").orElse(null);
    private static final int GLOBAL_PARTICIPANT_ID_1 = 654;
    private static final int GLOBAL_PARTICIPANT_ID_2 = 652;
    private static final int YEAR_AND_WEEK_1 = 201850;
    private static final int YEAR_AND_WEEK_2 = 201830;
    private static final LocalDateTime NOW = LocalDateTime.of(2018, 4, 4, 12, 45, 30);
    private static final String SUPPLY_ID_1 = "777";
    private static final int FORCASTED_TEU = 100;
    private static final int BOOKED_TEU = 50;
    private static final int ALLOCATED_TEU = 50;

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
    public void shouldNotAggregateWithAllocationEventOnly() {
        //given
        allocationEventHandler.handleEvent(new AllocationAddedEvent(defaultAllocation().build()));

        //when
        final List<ForecastAggregate> aggregates = forecastAggregateStore.query(forecastAggregate -> true);

        //then
        assertThat(aggregates).isEmpty();
    }

    @Test
    public void shouldAggregateWithForecastEventFirst() {
        //given
        forecastEventHandler.handleEvent(new ForecastAddedEvent(defaultForecast().build()));
        allocationEventHandler.handleEvent(new AllocationAddedEvent(defaultAllocation().build()));

        //when
        final ForecastAggregateKey forecastAggregateKey = defaultForecastAggregateKey().build();
        final Optional<ForecastAggregate> aggregate = forecastAggregateStore.getItem(forecastAggregateKey);

        //then
        assertThat(aggregate)
                .hasValue(ForecastAggregate.builder()
                        .key(forecastAggregateKey)
                        .totalTeuBooked(BOOKED_TEU)
                        .totalTeuFulfilled(ALLOCATED_TEU)
                        .totalTeuForecasted(FORCASTED_TEU)
                        .build());
    }

    @Test
    public void shouldAggregateWithAllocationEventFirst() {
        //given
        allocationEventHandler.handleEvent(new AllocationAddedEvent(defaultAllocation().build()));
        forecastEventHandler.handleEvent(new ForecastAddedEvent(defaultForecast().build()));

        //when
        final ForecastAggregateKey forecastAggregateKey = defaultForecastAggregateKey().build();
        final Optional<ForecastAggregate> aggregate = forecastAggregateStore.getItem(forecastAggregateKey);

        //then
        assertThat(aggregate)
                .hasValue(ForecastAggregate.builder()
                        .key(forecastAggregateKey)
                        .totalTeuBooked(BOOKED_TEU)
                        .totalTeuFulfilled(ALLOCATED_TEU)
                        .totalTeuForecasted(FORCASTED_TEU)
                        .build());
    }

    @Test
    public void shouldAggregateWithAllocationRemoved() {
        //given
        allocationEventHandler.handleEvent(new AllocationAddedEvent(defaultAllocation().quantity(ALLOCATED_TEU + 10).build()));
        allocationEventHandler.handleEvent(new AllocationAddedEvent(defaultAllocation().allocationId(ALLOCATION_ID_2).build()));
        allocationEventHandler.handleEvent(new AllocationRemovedEvent(defaultAllocation().build()));
        forecastEventHandler.handleEvent(new ForecastAddedEvent(defaultForecast().build()));

        //when
        final ForecastAggregateKey forecastAggregateKey = defaultForecastAggregateKey().build();
        final Optional<ForecastAggregate> aggregate = forecastAggregateStore.getItem(forecastAggregateKey);

        //then
        assertThat(aggregate)
                .hasValue(ForecastAggregate.builder()
                        .key(forecastAggregateKey)
                        .totalTeuBooked(BOOKED_TEU)
                        .totalTeuFulfilled(ALLOCATED_TEU)
                        .totalTeuForecasted(FORCASTED_TEU)
                        .build());
    }

    @Test
    public void shouldRemoveEmptyAggregates() {
        //given
        LightAllocation lightAllocation = defaultAllocation().build();
        LightForecast lightForecast = defaultForecast().build();
        allocationEventHandler.handleEvent(new AllocationAddedEvent(lightAllocation));
        forecastEventHandler.handleEvent(new ForecastAddedEvent(lightForecast));
        forecastEventHandler.handleEvent(new ForecastRemovedEvent(lightForecast));
        allocationEventHandler.handleEvent(new AllocationRemovedEvent(lightAllocation));

        //when
        final ForecastAggregateKey forecastAggregateKey = defaultForecastAggregateKey().build();
        final Optional<ForecastAggregate> aggregate = forecastAggregateStore.getItem(forecastAggregateKey);

        //then
        assertThat(aggregate)
                .isNotPresent();
    }

    @Test
    public void shouldAggregateWithAllocationUpdated() {
        //given
        final LightAllocation allocation = defaultAllocation().build();
        allocationEventHandler.handleEvent(new AllocationAddedEvent(allocation));
        allocationEventHandler.handleEvent(new AllocationUpdatedEvent(allocation,
                defaultAllocation().lastModified(NOW.plusDays(1)).quantity(ALLOCATED_TEU + 10).bookedTeu(BOOKED_TEU + 10).build()));
        forecastEventHandler.handleEvent(new ForecastAddedEvent(defaultForecast().build()));

        //when
        final ForecastAggregateKey forecastAggregateKey = defaultForecastAggregateKey().build();
        final Optional<ForecastAggregate> aggregate = forecastAggregateStore.getItem(forecastAggregateKey);

        //then
        assertThat(aggregate)
                .hasValue(ForecastAggregate.builder()
                        .key(forecastAggregateKey)
                        .totalTeuBooked(BOOKED_TEU + 10)
                        .totalTeuFulfilled(ALLOCATED_TEU + 10)
                        .totalTeuForecasted(FORCASTED_TEU)
                        .build());
    }

    @Test
    public void shouldAggregateWithAllocationAdded() {
        //given
        allocationEventHandler.handleEvent(new AllocationAddedEvent(defaultAllocation().build()));
        allocationEventHandler.handleEvent(new AllocationAddedEvent(
                defaultAllocation().allocationId(ALLOCATION_ID_2).quantity(ALLOCATED_TEU + 10).bookedTeu(BOOKED_TEU + 10).build()));

        forecastEventHandler.handleEvent(new ForecastAddedEvent(defaultForecast().build()));

        //when
        final ForecastAggregateKey forecastAggregateKey = defaultForecastAggregateKey().build();
        final Optional<ForecastAggregate> aggregate = forecastAggregateStore.getItem(forecastAggregateKey);

        //then
        assertThat(aggregate)
                .hasValue(ForecastAggregate.builder()
                        .key(forecastAggregateKey)
                        .totalTeuBooked(BOOKED_TEU * 2 + 10)
                        .totalTeuFulfilled(ALLOCATED_TEU * 2 + 10)
                        .totalTeuForecasted(FORCASTED_TEU)
                        .build());
    }

    @Test
    public void shouldGroupByCustomer() {
        //given
        final LightForecast forecast1 = defaultForecast().build();
        final LightForecast forecast2 = defaultForecast().uniqueId(FORECAST_ID_2).customerKey(CUSTOMER_ID_2).build();
        final LightForecast forecast3 = defaultForecast().uniqueId(FORECAST_ID_3).build();
        Stream.of(forecast1, forecast2, forecast3)
                .map(ForecastAddedEvent::new)
                .forEach(forecastEventHandler::handleEvent);

        //when
        final List<ForecastAggregate> aggregates = forecastAggregateStore.query(forecastAggregate -> true);

        //then
        assertThat(aggregates).containsExactlyInAnyOrder(
                createForecastAggregate(defaultForecastAggregateKey().build(), FORCASTED_TEU * 2, 0, 0),
                createForecastAggregate(defaultForecastAggregateKey().customerId(CUSTOMER_ID_2).build(), FORCASTED_TEU, 0, 0)
        );
    }

    @Test
    public void shouldGroupByYearAndWeek() {
        //given
        final LightForecast forecast1 = defaultForecast().build();
        final LightForecast forecast2 = defaultForecast().uniqueId(FORECAST_ID_2).yearAndWeek(YEAR_AND_WEEK_2).build();
        final LightForecast forecast3 = defaultForecast().uniqueId(FORECAST_ID_3).build();
        Stream.of(forecast1, forecast2, forecast3)
                .map(ForecastAddedEvent::new)
                .forEach(forecastEventHandler::handleEvent);

        //when
        final List<ForecastAggregate> aggregates = forecastAggregateStore.query(forecastAggregate -> true);

        //then
        assertThat(aggregates).containsExactlyInAnyOrder(
                createForecastAggregate(defaultForecastAggregateKey().build(), FORCASTED_TEU * 2, 0, 0),
                createForecastAggregate(defaultForecastAggregateKey().yearAndWeek(YEAR_AND_WEEK_2).build(), FORCASTED_TEU, 0, 0)
        );
    }

    @Test
    public void shouldGroupByPorts() {
        //given
        final LightForecast forecast1 = defaultForecast().build();
        final LightForecast forecast2 = defaultForecast().uniqueId(FORECAST_ID_2).portOfLoad(PORT_OF_LOAD_2).build();
        final LightForecast forecast3 = defaultForecast().uniqueId(FORECAST_ID_3).build();
        Stream.of(forecast1, forecast2, forecast3)
                .map(ForecastAddedEvent::new)
                .forEach(forecastEventHandler::handleEvent);

        //when
        final List<ForecastAggregate> aggregates = forecastAggregateStore.query(forecastAggregate -> true);

        //then
        assertThat(aggregates).containsExactlyInAnyOrder(
                createForecastAggregate(defaultForecastAggregateKey().build(), FORCASTED_TEU * 2, 0, 0),
                createForecastAggregate(defaultForecastAggregateKey().portOfLoadId(PORT_OF_LOAD_2).build(), FORCASTED_TEU, 0, 0)
        );
    }

    @Test
    public void shouldGroupByTradelane() {
        //given
        final LightForecast forecast1 = defaultForecast().build();
        final LightForecast forecast2 = defaultForecast().uniqueId(FORECAST_ID_2).tradeLane(TRADELANE_2).build();
        final LightForecast forecast3 = defaultForecast().uniqueId(FORECAST_ID_3).build();
        Stream.of(forecast1, forecast2, forecast3)
                .map(ForecastAddedEvent::new)
                .forEach(forecastEventHandler::handleEvent);

        //when
        final List<ForecastAggregate> aggregates = forecastAggregateStore.query(forecastAggregate -> true);

        //then
        assertThat(aggregates).containsExactlyInAnyOrder(
                createForecastAggregate(defaultForecastAggregateKey().build(), FORCASTED_TEU * 2, 0, 0),
                createForecastAggregate(defaultForecastAggregateKey().tradeLane(TRADELANE_2).build(), FORCASTED_TEU, 0, 0)
        );
    }

    @Test
    public void shouldGroupByParticipantId() {
        //given
        final LightForecast forecast1 = defaultForecast().build();
        final LightForecast forecast2 = defaultForecast().uniqueId(FORECAST_ID_2).globalParticipantId(GLOBAL_PARTICIPANT_ID_2).build();
        final LightForecast forecast3 = defaultForecast().uniqueId(FORECAST_ID_3).build();
        Stream.of(forecast1, forecast2, forecast3)
                .map(ForecastAddedEvent::new)
                .forEach(forecastEventHandler::handleEvent);

        //when
        final List<ForecastAggregate> aggregates = forecastAggregateStore.query(forecastAggregate -> true);

        //then
        assertThat(aggregates).containsExactlyInAnyOrder(
                createForecastAggregate(defaultForecastAggregateKey().build(), FORCASTED_TEU * 2, 0, 0),
                createForecastAggregate(defaultForecastAggregateKey().globalParticipantId(GLOBAL_PARTICIPANT_ID_2).build(), FORCASTED_TEU, 0, 0)
        );
    }

    private ForecastAggregate createForecastAggregate(ForecastAggregateKey key, double teuForcasted,
                                                      int teuFulfilled, int teuBooked) {
        return ForecastAggregate.builder()
                .key(key)
                .totalTeuForecasted(teuForcasted)
                .totalTeuFulfilled(teuFulfilled)
                .totalTeuBooked(teuBooked)
                .build();
    }

    private ForecastAggregateKey.ForecastAggregateKeyBuilder defaultForecastAggregateKey() {
        return ForecastAggregateKey.builder()
                .globalParticipantId(GLOBAL_PARTICIPANT_ID_1)
                .customerId(CUSTOMER_ID_1)
                .portOfDischargeId(PORT_OF_DISCHARGE_1)
                .portOfLoadId(PORT_OF_LOAD_1)
                .tradeLane(TRADELANE_1)
                .yearAndWeek(YEAR_AND_WEEK_1);
    }

    private LightForecast.LightForecastBuilder defaultForecast() {
        return LightForecast.builder()
                .globalParticipantId(GLOBAL_PARTICIPANT_ID_1)
                .teuQuantity(FORCASTED_TEU)
                .uniqueId(FORECAST_ID_1)
                .portOfLoad(PORT_OF_LOAD_1)
                .portOfDischarge(PORT_OF_DISCHARGE_1)
                .yearAndWeek(YEAR_AND_WEEK_1)
                .customerKey(CUSTOMER_ID_1)
                .tradeLane(TRADELANE_1);
    }

    private LightAllocation.LightAllocationBuilder defaultAllocation() {
        return LightAllocation.builder()
                .globalParticipantId(GLOBAL_PARTICIPANT_ID_1)
                .allocationId(ALLOCATION_ID_1)
                .supplyId(SUPPLY_ID_1)
                .forecastId(FORECAST_ID_1)
                .bookedTeu(BOOKED_TEU)
                .quantity(ALLOCATED_TEU)
                .yearAndWeek(YEAR_AND_WEEK_1)
                .lastModified(NOW);
    }
}
