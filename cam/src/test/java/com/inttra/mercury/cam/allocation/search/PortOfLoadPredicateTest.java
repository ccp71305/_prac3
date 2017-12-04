package com.inttra.mercury.cam.allocation.search;

import com.inttra.mercury.cam.allocation.model.RichAllocation;
import com.inttra.mercury.cam.core.model.Seaport;
import com.inttra.mercury.cam.forecast.model.Forecast;
import com.inttra.mercury.cam.forecast.model.ForecastDetails;
import com.inttra.mercury.cam.supply.model.Supply;
import com.inttra.mercury.cam.supply.model.SupplyBy;
import com.inttra.mercury.cam.supply.model.SupplyDetails;
import org.junit.Test;

import static org.assertj.core.api.Assertions.assertThat;

public class PortOfLoadPredicateTest {
    public static final int SUPPLY_LOCATION = 100;
    public static final int FORECAST_LOCATION = 200;
    private Supply supply = Supply.builder()
            .details(SupplyDetails.builder()
                    .build())
            .port(new Seaport(SUPPLY_LOCATION))
            .build();
    private Forecast forecast = Forecast.builder()
            .details(ForecastDetails.builder()
                    .portOfLoad(new Seaport(FORECAST_LOCATION))
                    .build())
            .build();

    @Test
    public void shouldMatchByPortOfLoadOfSupply(){
        //given
        supply.getDetails().setSupplyBy(SupplyBy.PORT);
        RichAllocation richAllocation = new RichAllocation(null, forecast, supply);

        //when
        boolean test = new PortOfLoadPredicate(SUPPLY_LOCATION, false)
                .test(richAllocation);

        //then
        assertThat(test).isTrue();
    }

    @Test
    public void shouldNotMatchByPortOfLoadOfSupplyByService(){
        //given
        supply.getDetails().setSupplyBy(SupplyBy.SERVICE);
        RichAllocation richAllocation = new RichAllocation(null, forecast, supply);

        //when
        boolean test = new PortOfLoadPredicate(SUPPLY_LOCATION, false)
                .test(richAllocation);

        //then
        assertThat(test).isFalse();
    }

    @Test
    public void shouldMatchByPortOfLoadOfForecast(){
        //given
        supply.getDetails().setSupplyBy(SupplyBy.SERVICE);
        RichAllocation richAllocation = new RichAllocation(null, forecast, supply);

        //when
        boolean test = new PortOfLoadPredicate(FORECAST_LOCATION, false)
                .test(richAllocation);

        //then
        assertThat(test).isTrue();
    }
}
