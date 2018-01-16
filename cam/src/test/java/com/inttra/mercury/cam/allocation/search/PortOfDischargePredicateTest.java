package com.inttra.mercury.cam.allocation.search;

import com.inttra.mercury.cam.core.model.Seaport;
import com.inttra.mercury.cam.forecast.model.Forecast;
import com.inttra.mercury.cam.forecast.model.ForecastDetails;
import org.junit.Before;
import org.junit.Test;

import java.util.Collections;

import static org.assertj.core.api.Assertions.assertThat;

public class PortOfDischargePredicateTest {
    private static final int FORECAST_LOCATION = 200;
    private Forecast forecast;

    @Before
    public void setUp() {
        Seaport seaport2 = new Seaport(FORECAST_LOCATION);
        seaport2.setUnlocCode("SGSIN");
        forecast = Forecast.builder()
                .details(ForecastDetails.builder()
                        .portOfDischarge(seaport2)
                        .build())
                .build();
    }

    @Test
    public void shouldMatchByPortOfDischarge() {
        //when
        boolean test = new PortOfDischargePredicate(Collections.singletonList("SGSIN"), false)
                .test(forecast);

        //then
        assertThat(test).isTrue();
    }

    @Test
    public void shouldNotMatchByPortOfDischarge() {
        //when
        boolean test = new PortOfDischargePredicate(Collections.singletonList("USNYC"), false)
                .test(forecast);

        //then
        assertThat(test).isFalse();
    }
}
