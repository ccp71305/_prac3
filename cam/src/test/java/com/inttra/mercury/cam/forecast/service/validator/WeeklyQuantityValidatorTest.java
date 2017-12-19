package com.inttra.mercury.cam.forecast.service.validator;

import com.inttra.mercury.cam.forecast.model.WeeklyQuantity;
import com.inttra.mercury.cam.forecast.validator.WeeklyQuantityValidator;
import org.junit.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;

import static org.assertj.core.api.Assertions.assertThat;

public class WeeklyQuantityValidatorTest {

    private static final Clock CURRENT_TIME_DATE = Clock.fixed(Instant.parse("2017-12-14T10:15:30.00Z"), ZoneOffset.UTC);

    private WeeklyQuantityValidator validator = new WeeklyQuantityValidator(CURRENT_TIME_DATE);


    @Test
    public void shouldReturnFalseIfQuantityIsAboveTheRange() {
        //given
        int quantity = 10000;

        //when
        boolean actual = validator.isQuantityValid(new WeeklyQuantity(0, quantity));

        //then
        assertThat(actual).isFalse();
    }

    @Test
    public void shouldReturnFalseIfQuantityIsBelowTheRange() {
        //given
        int quantity = 0;

        //when
        boolean actual = validator.isQuantityValid(new WeeklyQuantity(0, quantity));

        //then
        assertThat(actual).isFalse();
    }

    @Test
    public void shouldReturnTrueIfQuantityIsInRange() {
        //given
        int quantity = 568;

        //when
        boolean actual = validator.isQuantityValid(new WeeklyQuantity(0, quantity));

        //then
        assertThat(actual).isTrue();
    }

    @Test
    public void shouldReturnFalseForPastPeriod() {
        //given
        int yearAndWeek = 201749;

        //when
        boolean actual = validator.isValidPeriod(new WeeklyQuantity(yearAndWeek, 0));

        //then
        assertThat(actual).isFalse();
    }

    @Test
    public void shouldReturnTrueForCurrentPeriod() {
        //given
        int yearAndWeek = 201750;

        //when
        boolean actual = validator.isValidPeriod(new WeeklyQuantity(yearAndWeek, 0));

        //then
        assertThat(actual).isTrue();
    }

    @Test
    public void shouldReturnTrueForFuturePeriod() {
        //given
        int yearAndWeek = 201751;

        //when
        boolean actual = validator.isValidPeriod(new WeeklyQuantity(yearAndWeek, 0));

        //then
        assertThat(actual).isTrue();
    }

}