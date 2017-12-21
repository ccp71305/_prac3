package com.inttra.mercury.cam.forecast.service.validator;

import com.inttra.mercury.cam.forecast.validator.ForecastValidator;
import org.junit.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;

import static org.assertj.core.api.Assertions.assertThat;

public class ForecastValidatorTest {

    private static final Clock CURRENT_TIME_DATE = Clock.fixed(Instant.parse("2017-12-14T10:15:30.00Z"), ZoneOffset.UTC);

    private ForecastValidator validator = new ForecastValidator(CURRENT_TIME_DATE);


    @Test
    public void shouldReturnFalseIfQuantityIsNull() {
        //given
        Integer quantity = null;

        //when
        boolean actual = validator.isQuantityValid(quantity);

        //then
        assertThat(actual).isFalse();
    }

    @Test
    public void shouldReturnFalseIfQuantityIsAboveTheRange() {
        //given
        int quantity = 10000;

        //when
        boolean actual = validator.isQuantityValid(quantity);

        //then
        assertThat(actual).isFalse();
    }

    @Test
    public void shouldReturnFalseIfQuantityIsBelowTheRange() {
        //given
        int quantity = 0;

        //when
        boolean actual = validator.isQuantityValid(quantity);

        //then
        assertThat(actual).isFalse();
    }

    @Test
    public void shouldReturnTrueIfQuantityIsInRange() {
        //given
        int quantity = 568;

        //when
        boolean actual = validator.isQuantityValid(quantity);

        //then
        assertThat(actual).isTrue();
    }

    @Test
    public void shouldReturnFalseForNullPeriod() {
        //given
        Integer yearAndWeek = null;

        //when
        boolean actual = validator.isValidPeriod(yearAndWeek);

        //then
        assertThat(actual).isFalse();
    }

    @Test
    public void shouldReturnFalseForPastPeriod() {
        //given
        int yearAndWeek = 201749;

        //when
        boolean actual = validator.isValidPeriod(yearAndWeek);

        //then
        assertThat(actual).isFalse();
    }

    @Test
    public void shouldReturnTrueForCurrentPeriod() {
        //given
        int yearAndWeek = 201750;

        //when
        boolean actual = validator.isValidPeriod(yearAndWeek);

        //then
        assertThat(actual).isTrue();
    }

    @Test
    public void shouldReturnTrueForFuturePeriod() {
        //given
        int yearAndWeek = 201751;

        //when
        boolean actual = validator.isValidPeriod(yearAndWeek);

        //then
        assertThat(actual).isTrue();
    }

    @Test
    public void shouldReturnFalseForNonRealPeriod() {
        //given
        int yearAndWeek = 201754;

        //when
        boolean actual = validator.isValidPeriod(yearAndWeek);

        //then
        assertThat(actual).isFalse();
    }

}