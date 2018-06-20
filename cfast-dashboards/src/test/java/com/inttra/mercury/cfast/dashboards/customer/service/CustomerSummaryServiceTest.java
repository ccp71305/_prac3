package com.inttra.mercury.cfast.dashboards.customer.service;

import com.inttra.mercury.cfast.dashboards.core.forecast.ForecastAggregate;
import com.inttra.mercury.cfast.dashboards.core.forecast.ForecastAggregateKey;
import com.inttra.mercury.cfast.dashboards.customer.model.CustomerSummary;
import com.inttra.mercury.cfast.dashboards.customer.model.CustomerWeeklySummary;
import com.inttra.mercury.cfast.dashboards.framework.Store;
import com.inttra.mercury.cfast.dashboards.store.HashMapStore;
import com.inttra.mercury.cfast.dashboards.util.Continent;
import com.inttra.mercury.cfast.dashboards.util.TradeLane;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.List;

import static java.util.Arrays.asList;
import static java.util.Collections.singleton;
import static java.util.Comparator.comparingDouble;
import static org.assertj.core.api.Assertions.assertThat;

@RunWith(MockitoJUnitRunner.class)
public class CustomerSummaryServiceTest {

    private static final TradeLane TRADE_LANE = new TradeLane(Continent.AF, Continent.AF);
    private static final int POD_ID = 1;
    private static final int POL_ID = 1;
    private static final int LIMIT = 30;
    private static final int YEAR_AND_WEEK = 201810;
    private static final String CUSTOMER_1 = "1";
    private static final String CUSTOMER_2 = "2";
    private static final String CUSTOMER_3 = "3";
    private static final String CUSTOMER_4 = "4";
    private static final int GLOBAL_PARTICIPANT_ID = 119;

    private Store<ForecastAggregateKey, ForecastAggregate> forecastStoreMock = new HashMapStore<>();

    private CustomerSummaryService customerSummaryService;

    @Before
    public void setUp() {
        customerSummaryService = new CustomerSummaryService(forecastStoreMock);
    }

    @Test
    public void shouldReturnTopLoadedCustomerSummariesSorted() {
        //given
        forecastAggregatesCollection().forEach(forecastAggregate -> forecastStoreMock.putItem(forecastAggregate));

        //when
        List<CustomerSummary> topLoadedCustomerSummaries = customerSummaryService
                .getTopLoadedCustomerSummaries(GLOBAL_PARTICIPANT_ID, 201810, 201810, TRADE_LANE, singleton(POL_ID), singleton(POD_ID), LIMIT);

        assertThat(topLoadedCustomerSummaries).hasSize(4);
        assertThat(topLoadedCustomerSummaries.get(0).getCustomerId()).isEqualTo(CUSTOMER_2);
        assertThat(topLoadedCustomerSummaries.get(1).getCustomerId()).isEqualTo(CUSTOMER_4);
        assertThat(topLoadedCustomerSummaries.get(2).getCustomerId()).isEqualTo(CUSTOMER_3);
        assertThat(topLoadedCustomerSummaries.get(3).getCustomerId()).isEqualTo(CUSTOMER_1);
    }

    @Test
    public void shouldRespectTheLimitWhenReturningTopLoadedCustomerSummaries() {
        //given
        int limit = 1;
        forecastAggregatesCollection().forEach(forecastAggregate -> forecastStoreMock.putItem(forecastAggregate));

        //when
        List<CustomerSummary> topLoadedCustomerSummaries = customerSummaryService
                .getTopLoadedCustomerSummaries(GLOBAL_PARTICIPANT_ID, 201810, 201810, TRADE_LANE, singleton(POL_ID), singleton(POD_ID), limit);

        assertThat(topLoadedCustomerSummaries).hasSize(1);
        assertThat(topLoadedCustomerSummaries.get(0).getCustomerId()).isEqualTo(CUSTOMER_2);
    }

    @Test
    public void shouldReturnCustomerSummariesForSpecifiedCustomers() {
        //given
        forecastAggregatesCollection().forEach(forecastAggregate -> forecastStoreMock.putItem(forecastAggregate));

        //when
        List<CustomerSummary> customerSummaries = customerSummaryService
                .getSpecificCustomerSummaries(GLOBAL_PARTICIPANT_ID, 201810, 201810, TRADE_LANE, singleton(POL_ID), singleton(POD_ID),
                        singleton(CUSTOMER_1));

        assertThat(customerSummaries).hasSize(1);
        assertThat(customerSummaries.get(0).getCustomerId()).isEqualTo(CUSTOMER_1);
    }

    @Test
    public void shouldReturnWeeklySummariesForCustomerSorted() {
        //given
        int yearAndWeek_1 = 2018_11;
        int yearAndWeek_2 = 2018_12;
        int yearAndWeek_3 = 2018_13;
        asList(ForecastAggregate.builder()
                        .key(ForecastAggregateKey.builder()
                                .globalParticipantId(GLOBAL_PARTICIPANT_ID)
                                .customerId(CUSTOMER_1)
                                .portOfDischargeId(POD_ID)
                                .portOfLoadId(POL_ID)
                                .tradeLane(TRADE_LANE)
                                .yearAndWeek(yearAndWeek_2)
                                .build())
                        .build(),
                ForecastAggregate.builder()
                        .key(ForecastAggregateKey.builder()
                                .globalParticipantId(GLOBAL_PARTICIPANT_ID)
                                .customerId(CUSTOMER_1)
                                .portOfDischargeId(POD_ID)
                                .portOfLoadId(POL_ID)
                                .tradeLane(TRADE_LANE)
                                .yearAndWeek(yearAndWeek_3)
                                .build())
                        .build(),
                ForecastAggregate.builder()
                        .key(ForecastAggregateKey.builder()
                                .globalParticipantId(GLOBAL_PARTICIPANT_ID)
                                .customerId(CUSTOMER_1)
                                .portOfDischargeId(POD_ID)
                                .portOfLoadId(POL_ID)
                                .tradeLane(TRADE_LANE)
                                .yearAndWeek(yearAndWeek_1)
                                .build())
                        .build()).forEach(forecastAggregate -> forecastStoreMock.putItem(forecastAggregate));

        //when
        List<CustomerWeeklySummary> weeklySummaries = customerSummaryService
                .getCustomerWeeklySummaries(GLOBAL_PARTICIPANT_ID, CUSTOMER_1, 201810, 201830, TRADE_LANE, singleton(POL_ID), singleton(POD_ID));

        assertThat(weeklySummaries).hasSize(3);
        assertThat(weeklySummaries).isSortedAccordingTo(comparingDouble(CustomerWeeklySummary::getYearAndWeek));
    }

    private List<ForecastAggregate> forecastAggregatesCollection() {
        return asList(ForecastAggregate.builder()
                        .key(ForecastAggregateKey.builder()
                                .globalParticipantId(GLOBAL_PARTICIPANT_ID)
                                .customerId(CUSTOMER_1)
                                .portOfDischargeId(POD_ID)
                                .portOfLoadId(POL_ID)
                                .tradeLane(TRADE_LANE)
                                .yearAndWeek(YEAR_AND_WEEK)
                                .build())
                        .totalTeuBooked(0)
                        .totalTeuFulfilled(0)
                        .totalTeuForecasted(100)
                        .build(),

                ForecastAggregate.builder()
                        .key(ForecastAggregateKey.builder()
                                .globalParticipantId(GLOBAL_PARTICIPANT_ID)
                                .customerId(CUSTOMER_2)
                                .portOfDischargeId(POD_ID)
                                .portOfLoadId(POL_ID)
                                .tradeLane(TRADE_LANE)
                                .yearAndWeek(YEAR_AND_WEEK)
                                .build())
                        .totalTeuBooked(50)
                        .totalTeuFulfilled(150)
                        .totalTeuForecasted(200)
                        .build(),

                ForecastAggregate.builder()
                        .key(ForecastAggregateKey.builder()
                                .globalParticipantId(GLOBAL_PARTICIPANT_ID)
                                .customerId(CUSTOMER_3)
                                .portOfDischargeId(POD_ID)
                                .portOfLoadId(POL_ID)
                                .tradeLane(TRADE_LANE)
                                .yearAndWeek(YEAR_AND_WEEK)
                                .build())
                        .totalTeuBooked(150)
                        .totalTeuFulfilled(50)
                        .totalTeuForecasted(200)
                        .build(),

                ForecastAggregate.builder()
                        .key(ForecastAggregateKey.builder()
                                .globalParticipantId(GLOBAL_PARTICIPANT_ID)
                                .customerId(CUSTOMER_4)
                                .portOfDischargeId(POD_ID)
                                .portOfLoadId(POL_ID)
                                .tradeLane(TRADE_LANE)
                                .yearAndWeek(YEAR_AND_WEEK)
                                .build())
                        .totalTeuBooked(160)
                        .totalTeuFulfilled(50)
                        .totalTeuForecasted(200)
                        .build());
    }
}