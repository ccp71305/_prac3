package com.inttra.mercury.cfast.dashboards.supply.domain.filters;

import com.inttra.mercury.cfast.dashboards.core.supply.LightSupply;
import com.inttra.mercury.cfast.ddbmodel.RateType;
import org.junit.Test;

import static org.assertj.core.api.Assertions.assertThat;

public class SupplyFilterTest {
    private static final int CARRIER = 951;
    private static final int SERVICE = 123;
    private static final int YEAR_WEEK = 201801;
    private static final String TRADE_LANE = "NA-AF";
    private static final RateType RATE_TYPE = RateType.FAK;

    private final SupplyFilter filter =
            new SupplyFilter(CARRIER, SERVICE, YEAR_WEEK, TRADE_LANE, RATE_TYPE);

    @Test
    public void shouldFilter() {
        //given
        LightSupply supply = supply().build();

        //when
        boolean test = filter.test(supply);

        //then
        assertThat(test).isTrue();
    }

    @Test
    public void shouldFilterService() {
        //given
        LightSupply supply = supply().serviceId(753).build();

        //when
        boolean test = filter.test(supply);

        //then
        assertThat(test).isFalse();
    }

    private LightSupply.LightSupplyBuilder supply() {
        return LightSupply.builder()
                .yearAndWeek(YEAR_WEEK)
                .tradeLane(TRADE_LANE)
                .rateType(RATE_TYPE)
                .carrierParticipantId(CARRIER)
                .serviceId(SERVICE);
    }
}
