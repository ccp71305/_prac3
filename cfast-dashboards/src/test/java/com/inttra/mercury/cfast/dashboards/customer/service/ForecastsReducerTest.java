package com.inttra.mercury.cfast.dashboards.customer.service;

import com.inttra.mercury.cfast.dashboards.core.forecast.ForecastAggregate;
import com.inttra.mercury.cfast.dashboards.core.forecast.ForecastAggregateKey;
import com.inttra.mercury.cfast.dashboards.customer.model.CustomerSummary;
import com.inttra.mercury.cfast.dashboards.customer.model.CustomerWeeklySummary;
import com.inttra.mercury.cfast.dashboards.customer.service.ForecastsReducer;
import com.inttra.mercury.cfast.dashboards.util.TradeLane;
import org.junit.Test;

import static java.util.Arrays.asList;
import static java.util.Collections.singletonList;
import static org.assertj.core.api.Assertions.assertThat;

public class ForecastsReducerTest {

    private static final String CUSTOMER_ID = "123";
    private static final TradeLane TRADE_LANE = TradeLane.of("AF-SA").orElse(null);
    private static final int POD_ID = 1;
    private static final int POL_ID = 2;

    private static final double FULLY_REACHED = 100;
    private static final double HALF_REACHED = 50;
    private static final int GLOBAL_PARTICIPANT_ID = 119;

    private ForecastsReducer reducer = new ForecastsReducer();

    @Test
    public void shouldReduceForecastsToHalfFulfilledAndHalfBookedSummary() {
        //given
        int week1 = 1_2018;
        int week2 = 2_2018;
        ForecastAggregate fulfilledForecast = ForecastAggregate.builder()
                .key(ForecastAggregateKey.builder()
                        .globalParticipantId(GLOBAL_PARTICIPANT_ID)
                        .portOfDischargeId(POD_ID)
                        .portOfLoadId(POL_ID)
                        .tradeLane(TRADE_LANE)
                        .yearAndWeek(week1)
                        .build())
                .totalTeuBooked(0)
                .totalTeuFulfilled(1)
                .totalTeuForecasted(1)
                .build();

        ForecastAggregate bookedForecast = ForecastAggregate.builder()
                .key(ForecastAggregateKey.builder()
                        .globalParticipantId(GLOBAL_PARTICIPANT_ID)
                        .portOfDischargeId(POD_ID)
                        .portOfLoadId(POL_ID)
                        .tradeLane(TRADE_LANE)
                        .yearAndWeek(week2)
                        .build())
                .totalTeuBooked(1)
                .totalTeuFulfilled(0)
                .totalTeuForecasted(1)
                .build();

        //when
        CustomerSummary customerSummary = reducer.toSummary(CUSTOMER_ID, asList(fulfilledForecast, bookedForecast));

        //then
        assertThat(customerSummary.getBookedTeu()).isEqualTo(1);
        assertThat(customerSummary.getFulfilledTeu()).isEqualTo(1);
        assertThat(customerSummary.getForecastedTeu()).isEqualTo(2);
        assertThat(customerSummary.getFulfilledPercentage()).isEqualTo(HALF_REACHED);
        assertThat(customerSummary.getBookedPercentage()).isEqualTo(HALF_REACHED);
    }

    @Test
    public void shouldReduceForecastsToHalfFulfilledAndHalfBookedWeeklySummary() {
        //given
        int week = 1_2018;
        ForecastAggregate fulfilledForecast = ForecastAggregate.builder()
                .key(ForecastAggregateKey.builder()
                        .globalParticipantId(GLOBAL_PARTICIPANT_ID)
                        .portOfDischargeId(POD_ID)
                        .portOfLoadId(POL_ID)
                        .tradeLane(TRADE_LANE)
                        .yearAndWeek(week)
                        .build())
                .totalTeuBooked(0)
                .totalTeuFulfilled(1)
                .totalTeuForecasted(1)
                .build();

        ForecastAggregate bookedForecast = ForecastAggregate.builder()
                .key(ForecastAggregateKey.builder()
                        .globalParticipantId(GLOBAL_PARTICIPANT_ID)
                        .portOfDischargeId(POD_ID)
                        .portOfLoadId(POL_ID)
                        .tradeLane(TRADE_LANE)
                        .yearAndWeek(week)
                        .build())
                .totalTeuBooked(1)
                .totalTeuFulfilled(0)
                .totalTeuForecasted(1)
                .build();

        //when
        CustomerWeeklySummary weeklySummary = reducer.toWeeklySummary(week, asList(fulfilledForecast, bookedForecast));

        //then
        assertThat(weeklySummary.getBookedTeu()).isEqualTo(1);
        assertThat(weeklySummary.getFulfilledTeu()).isEqualTo(1);
        assertThat(weeklySummary.getForecastedTeu()).isEqualTo(2);
        assertThat(weeklySummary.getFulfilledPercentage()).isEqualTo(HALF_REACHED);
        assertThat(weeklySummary.getBookedPercentage()).isEqualTo(HALF_REACHED);
    }

    @Test
    public void shouldReduceForecastsToNotFulfilledAndNotBookedWeek() {
        //given
        int yearAndWeek = 312018;
        ForecastAggregate fulfilledForecast = ForecastAggregate.builder()
                .key(ForecastAggregateKey.builder()
                        .globalParticipantId(GLOBAL_PARTICIPANT_ID)
                        .portOfDischargeId(POD_ID)
                        .portOfLoadId(POL_ID)
                        .tradeLane(TRADE_LANE)
                        .yearAndWeek(yearAndWeek)
                        .build())
                .totalTeuBooked(0)
                .totalTeuFulfilled(0)
                .totalTeuForecasted(1)
                .build();

        //when
        CustomerSummary customerSummary = reducer.toSummary(CUSTOMER_ID, singletonList(fulfilledForecast));

        //then
        assertThat(customerSummary.getBookedTeu()).isZero();
        assertThat(customerSummary.getFulfilledTeu()).isZero();
        assertThat(customerSummary.getForecastedTeu()).isEqualTo(1);
        assertThat(customerSummary.getFulfilledPercentage()).isZero();
        assertThat(customerSummary.getBookedPercentage()).isZero();
    }

    @Test
    public void shouldHandleForecastsWithZeroTeu() {
        //given
        int yearAndWeek = 312018;
        ForecastAggregate fulfilledForecast = ForecastAggregate.builder()
                .key(ForecastAggregateKey.builder()
                        .globalParticipantId(GLOBAL_PARTICIPANT_ID)
                        .portOfDischargeId(POD_ID)
                        .portOfLoadId(POL_ID)
                        .tradeLane(TRADE_LANE)
                        .yearAndWeek(yearAndWeek)
                        .build())
                .totalTeuBooked(0)
                .totalTeuFulfilled(0)
                .totalTeuForecasted(0)
                .build();

        //when
        CustomerSummary customerSummary = reducer.toSummary(CUSTOMER_ID, singletonList(fulfilledForecast));

        //then
        assertThat(customerSummary.getBookedTeu()).isZero();
        assertThat(customerSummary.getFulfilledTeu()).isZero();
        assertThat(customerSummary.getForecastedTeu()).isZero();
        assertThat(customerSummary.getFulfilledPercentage()).isZero();
        assertThat(customerSummary.getBookedPercentage()).isZero();
    }

}