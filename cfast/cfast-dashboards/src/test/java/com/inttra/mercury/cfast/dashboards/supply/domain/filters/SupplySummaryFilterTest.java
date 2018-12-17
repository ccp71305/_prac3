package com.inttra.mercury.cfast.dashboards.supply.domain.filters;

import com.inttra.mercury.cfast.dashboards.core.supply.LightSupply;
import com.inttra.mercury.cfast.ddbmodel.RateType;
import org.junit.Test;

import static org.assertj.core.api.Assertions.assertThat;

public class SupplySummaryFilterTest {
    private final SupplySummaryFilter filter =
            new SupplySummaryFilter(201801, "NA-AF", RateType.FAK);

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
    public void shouldFilterYearWeek() {
        //given
        LightSupply supply = supply().yearAndWeek(201802).build();

        //when
        boolean test = filter.test(supply);

        //then
        assertThat(test).isFalse();
    }

    @Test
    public void shouldFilterTradeLane() {
        //given
        LightSupply supply = supply().tradeLane("EU-NA").build();

        //when
        boolean test = filter.test(supply);

        //then
        assertThat(test).isFalse();
    }

    @Test
    public void shouldFilterRateType() {
        //given
        LightSupply supply = supply().rateType(RateType.NAC).build();

        //when
        boolean test = filter.test(supply);

        //then
        assertThat(test).isFalse();
    }

    private LightSupply.LightSupplyBuilder supply() {
        return LightSupply.builder()
                .yearAndWeek(filter.getYearWeek())
                .tradeLane(filter.getTradeLane())
                .rateType(filter.getRateType());
    }
}
