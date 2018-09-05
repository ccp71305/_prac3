package com.inttra.mercury.cam.allocation.search;

import com.inttra.mercury.cam.allocation.model.RichAllocation;
import com.inttra.mercury.cam.core.model.Seaport;
import com.inttra.mercury.cam.forecast.model.Forecast;
import com.inttra.mercury.cam.forecast.model.ForecastDetails;
import com.inttra.mercury.cam.supply.model.Supply;
import com.inttra.mercury.cam.supply.model.SupplyBy;
import com.inttra.mercury.cam.supply.model.SupplyDetails;
import org.junit.Before;
import org.junit.Test;

import java.util.Collections;

import static org.assertj.core.api.Assertions.assertThat;

public class PortOfLoadPredicateTest {
    private static final int SUPPLY_LOCATION = 100;
    private static final int FORECAST_LOCATION = 200;
    private Supply supply;
    private Forecast forecast;

    @Before
    public void setUp() {
        Seaport seaport1 = new Seaport(SUPPLY_LOCATION);
        seaport1.setUnlocCode("USNYC");
        supply = Supply.builder()
                .details(SupplyDetails.builder()
                        .build())
                .port(seaport1)
                .build();

        Seaport seaport2 = new Seaport(FORECAST_LOCATION);
        seaport2.setUnlocCode("SGSIN");
        forecast = Forecast.builder()
                .details(ForecastDetails.builder()
                        .portOfLoad(seaport2)
                        .build())
                .build();
    }

    @Test
    public void shouldMatchByPortOfLoadOfSupply() {
        //given
        supply.getDetails().setSupplyBy(SupplyBy.PORT);
        RichAllocation richAllocation = new RichAllocation(null, forecast, supply);

        //when
        boolean test = new PortOfLoadPredicate(Collections.singletonList("USNYC"), false)
                .test(richAllocation);

        //then
        assertThat(test).isTrue();
    }

    @Test
    public void shouldNotMatchByPortOfLoadOfSupplyByService() {
        //given
        supply.getDetails().setSupplyBy(SupplyBy.SERVICE);
        RichAllocation richAllocation = new RichAllocation(null, forecast, supply);

        //when
        boolean test = new PortOfLoadPredicate(Collections.singletonList("USNYC"), false)
                .test(richAllocation);

        //then
        assertThat(test).isFalse();
    }

    @Test
    public void shouldMatchByPortOfLoadOfForecast() {
        //given
        supply.getDetails().setSupplyBy(SupplyBy.SERVICE);
        RichAllocation richAllocation = new RichAllocation(null, forecast, supply);

        //when
        boolean test = new PortOfLoadPredicate(Collections.singletonList("SGSIN"), false)
                .test(richAllocation);

        //then
        assertThat(test).isTrue();
    }
}
