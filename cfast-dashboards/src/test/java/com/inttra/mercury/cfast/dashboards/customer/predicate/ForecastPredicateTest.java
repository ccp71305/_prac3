package com.inttra.mercury.cfast.dashboards.customer.predicate;

import com.inttra.mercury.cfast.dashboards.core.forecast.ForecastAggregate;
import com.inttra.mercury.cfast.dashboards.core.forecast.ForecastAggregateKey;
import com.inttra.mercury.cfast.dashboards.util.TradeLane;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.junit.MockitoJUnitRunner;

import static java.util.Collections.emptySet;
import static java.util.Collections.singleton;
import static org.assertj.core.api.Assertions.assertThat;

@RunWith(MockitoJUnitRunner.class)
public class ForecastPredicateTest {

    private static final int YEAR_WEEK = 201801;
    private static final TradeLane TRADE_LANE = TradeLane.of("AS-EU").orElse(null);
    private static final int PORT_OF_LOAD = 1;
    private static final int PORT_OF_DISCHARGE = 2;
    private static final String CUSTOMER_KEY = "customer1";
    private static final int GLOBAL_PARTICIPANT_ID = 119;

    private ForecastPredicate predicate = new ForecastPredicate(
            GLOBAL_PARTICIPANT_ID,
            YEAR_WEEK, YEAR_WEEK,
            TRADE_LANE,
            singleton(PORT_OF_LOAD),
            singleton(PORT_OF_DISCHARGE),
            singleton(CUSTOMER_KEY));

    @Test
    public void shouldSatisfyPredicate() {
        //given
        ForecastAggregate forecastAggregate = ForecastAggregate.builder()
                .key(ForecastAggregateKey.builder()
                        .globalParticipantId(GLOBAL_PARTICIPANT_ID)
                        .customerId(CUSTOMER_KEY)
                        .yearAndWeek(YEAR_WEEK)
                        .tradeLane(TRADE_LANE)
                        .portOfLoadId(PORT_OF_LOAD)
                        .portOfDischargeId(PORT_OF_DISCHARGE)
                        .build())
                .build();

        //when
        boolean actual = predicate.test(forecastAggregate);

        //then
        assertThat(actual).isTrue();
    }

    @Test
    public void shouldFilterByWeekRange() {
        //given
        ForecastAggregate forecastAggregate = ForecastAggregate.builder()
                .key(ForecastAggregateKey.builder()
                        .globalParticipantId(GLOBAL_PARTICIPANT_ID)
                        .customerId(CUSTOMER_KEY)
                        .yearAndWeek(201802)
                        .tradeLane(TRADE_LANE)
                        .portOfLoadId(PORT_OF_LOAD)
                        .portOfDischargeId(PORT_OF_DISCHARGE)
                        .build())
                .build();

        //when
        boolean actual = predicate.test(forecastAggregate);

        //then
        assertThat(actual).isFalse();
    }

    @Test
    public void shouldFilterByTradeLane() {
        //given
        ForecastAggregate forecastAggregate = ForecastAggregate.builder()
                .key(ForecastAggregateKey.builder()
                        .globalParticipantId(GLOBAL_PARTICIPANT_ID)
                        .customerId(CUSTOMER_KEY)
                        .yearAndWeek(YEAR_WEEK)
                        .tradeLane(TradeLane.of("AS-AF").orElse(null))
                        .portOfLoadId(PORT_OF_LOAD)
                        .portOfDischargeId(PORT_OF_DISCHARGE)
                        .build())
                .build();

        //when
        boolean actual = predicate.test(forecastAggregate);

        //then
        assertThat(actual).isFalse();
    }

    @Test
    public void shouldFilterByPortOfLoad() {
        //given
        ForecastAggregate forecastAggregate = ForecastAggregate.builder()
                .key(ForecastAggregateKey.builder()
                        .globalParticipantId(GLOBAL_PARTICIPANT_ID)
                        .customerId(CUSTOMER_KEY)
                        .yearAndWeek(YEAR_WEEK)
                        .tradeLane(TRADE_LANE)
                        .portOfLoadId(5)
                        .portOfDischargeId(PORT_OF_DISCHARGE)
                        .build())
                .build();

        //when
        boolean actual = predicate.test(forecastAggregate);

        //then
        assertThat(actual).isFalse();
    }

    @Test
    public void shouldFilterByPortOfDischarge() {
        //given
        ForecastAggregate forecastAggregate = ForecastAggregate.builder()
                .key(ForecastAggregateKey.builder()
                        .globalParticipantId(GLOBAL_PARTICIPANT_ID)
                        .customerId(CUSTOMER_KEY)
                        .yearAndWeek(YEAR_WEEK)
                        .tradeLane(TRADE_LANE)
                        .portOfLoadId(PORT_OF_LOAD)
                        .portOfDischargeId(5)
                        .build())
                .build();

        //when
        boolean actual = predicate.test(forecastAggregate);

        //then
        assertThat(actual).isFalse();
    }

    @Test
    public void shouldFilterByCustomerKeys() {
        //given
        ForecastAggregate forecastAggregate = ForecastAggregate.builder()
                .key(ForecastAggregateKey.builder()
                        .globalParticipantId(GLOBAL_PARTICIPANT_ID)
                        .customerId("unknownCustomer")
                        .yearAndWeek(YEAR_WEEK)
                        .tradeLane(TRADE_LANE)
                        .portOfLoadId(PORT_OF_LOAD)
                        .portOfDischargeId(PORT_OF_DISCHARGE)
                        .build())
                .build();

        //when
        boolean actual = predicate.test(forecastAggregate);

        //then
        assertThat(actual).isFalse();
    }

    @Test
    public void shouldNotFilterByNullConditions() {
        //given
        ForecastPredicate emptyPredicate = new ForecastPredicate(
                GLOBAL_PARTICIPANT_ID,
                null, null,
                null,
                emptySet(),
                emptySet(),
                emptySet());

        ForecastAggregate forecastAggregate = ForecastAggregate.builder()
                .key(ForecastAggregateKey.builder()
                        .globalParticipantId(GLOBAL_PARTICIPANT_ID)
                        .customerId(CUSTOMER_KEY)
                        .yearAndWeek(YEAR_WEEK)
                        .tradeLane(TRADE_LANE)
                        .portOfLoadId(PORT_OF_LOAD)
                        .portOfDischargeId(5)
                        .build())
                .build();

        //when
        boolean actual = emptyPredicate.test(forecastAggregate);

        //then
        assertThat(actual).isTrue();
    }
}