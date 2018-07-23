package com.inttra.mercury.cfast.dashboards.supply.domain.filters;

import com.inttra.mercury.cfast.dashboards.core.supply.LightSupply;
import com.inttra.mercury.cfast.ddbmodel.RateType;
import org.junit.Test;

import static org.assertj.core.api.Assertions.assertThat;

public class SupplyDetailFilterTest {
    private final SupplyDetailFilter filter =
            new SupplyDetailFilter(123, 201801, "NA-AF", RateType.FAK);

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
    public void shouldFilterCarrier() {
        //given
        LightSupply supply = supply().carrierParticipantId(852).build();

        //when
        boolean test = filter.test(supply);

        //then
        assertThat(test).isFalse();
    }

    private LightSupply.LightSupplyBuilder supply() {
        return LightSupply.builder()
                .yearAndWeek(filter.getYearWeek())
                .tradeLane(filter.getTradeLane())
                .rateType(filter.getRateType())
                .carrierParticipantId(filter.getCarrierId());
    }
}
