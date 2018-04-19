package com.inttra.mercury.cfast.dashboards.carrier.service;

import com.inttra.mercury.cfast.dashboards.core.forecast.ForecastAggregate;
import com.inttra.mercury.cfast.dashboards.core.forecast.ForecastAggregateKey;
import com.inttra.mercury.cfast.dashboards.customer.model.CustomerSummary;
import com.inttra.mercury.cfast.dashboards.customer.model.CustomerWeeklySummary;
import com.inttra.mercury.cfast.dashboards.customer.service.ForecastsReducer;
import org.junit.Test;

import static java.util.Arrays.asList;
import static java.util.Collections.singletonList;
import static org.assertj.core.api.Assertions.assertThat;

public class ForecastsReducerTest {

    private static final String CUSTOMER_ID = "123";
    private static final String TRADE_LANE = "AF-SA";
    private static final int POD_ID = 1;
    private static final int POL_ID = 2;

    private static final float FULLY_REACHED = 100f;
    private static final float HALF_REACHED = 50f;

    private ForecastsReducer reducer = new ForecastsReducer();

    @Test
    public void shouldReduceForecastsToHalfFulfilledAndHalfBookedSummary() {
        //given
        int week1 = 1_2018;
        int week2 = 2_2018;
        ForecastAggregate fulfilledForecast = ForecastAggregate.builder()
                .key(ForecastAggregateKey.builder()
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
        CustomerSummary customerSummary = reducer.toCustomerSummaries(CUSTOMER_ID, asList(fulfilledForecast, bookedForecast));

        //then
        assertThat(customerSummary.getBookedTeu()).isEqualTo(1);
        assertThat(customerSummary.getFulfilledTeu()).isEqualTo(1);
        assertThat(customerSummary.getForecastedTeu()).isEqualTo(2);
        assertThat(customerSummary.getFulfilledPercentage()).isEqualTo(HALF_REACHED);
        assertThat(customerSummary.getBookedPercentage()).isEqualTo(HALF_REACHED);

        assertThat(customerSummary.getWeeklySummaries()).hasSize(2);

        CustomerWeeklySummary weekSummary1 = customerSummary.getWeeklySummaries().get(0);
        CustomerWeeklySummary weekSummary2 = customerSummary.getWeeklySummaries().get(1);

        assertThat(weekSummary1.getBookedTeu()).isZero();
        assertThat(weekSummary1.getFulfilledTeu()).isEqualTo(1);
        assertThat(weekSummary1.getForecastedTeu()).isEqualTo(1);
        assertThat(weekSummary1.getFulfilledPercentage()).isEqualTo(FULLY_REACHED);
        assertThat(weekSummary1.getBookedPercentage()).isZero();

        assertThat(weekSummary2.getBookedTeu()).isEqualTo(1);
        assertThat(weekSummary2.getFulfilledTeu()).isZero();
        assertThat(weekSummary2.getForecastedTeu()).isEqualTo(1);
        assertThat(weekSummary2.getFulfilledPercentage()).isZero();
        assertThat(weekSummary2.getBookedPercentage()).isEqualTo(FULLY_REACHED);
    }

    @Test
    public void shouldReduceForecastsToNotFulfilledAndNotBookedWeek() {
        //given
        int yearAndWeek = 312018;
        ForecastAggregate fulfilledForecast = ForecastAggregate.builder()
                .key(ForecastAggregateKey.builder()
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
        CustomerSummary customerSummary = reducer.toCustomerSummaries(CUSTOMER_ID, singletonList(fulfilledForecast));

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
        CustomerSummary customerSummary = reducer.toCustomerSummaries(CUSTOMER_ID, singletonList(fulfilledForecast));

        //then
        assertThat(customerSummary.getBookedTeu()).isZero();
        assertThat(customerSummary.getFulfilledTeu()).isZero();
        assertThat(customerSummary.getForecastedTeu()).isZero();
        assertThat(customerSummary.getFulfilledPercentage()).isZero();
        assertThat(customerSummary.getBookedPercentage()).isZero();
    }

}