package com.inttra.mercury.cfast.dashboards.util;

import org.junit.Test;

import static org.assertj.core.api.Assertions.assertThat;

public class NumberUtilsTest {
    @Test
    public void divide_shouldReturnZero_whenDenominatorZero() {
        //when
        final float quotient = NumberUtils.divide(5, 0, 1);

        //then
        assertThat(quotient).isEqualTo(0f);
    }

    @Test
    public void divide_shouldReturnZero_whenNominatorZero() {
        //when
        final float quotient = NumberUtils.divide(0, 5, 1);

        //then
        assertThat(quotient).isEqualTo(0f);
    }

    @Test
    public void divide_shouldReturnWholeNumber_whenPrecisionZero() {
        //when
        final float quotient = NumberUtils.divide(12, 5, 0);

        //then
        assertThat(quotient).isEqualTo(2f);
    }

    @Test
    public void divide_shouldLimitPrecision_whenPrecisionTwo() {
        //when
        final float quotient = NumberUtils.divide(2, 3, 2);

        //then
        assertThat(quotient).isEqualTo(0.67f);
    }

    @Test
    public void divideToPercentage_shouldReturnValidPercentage() {
        //when
        final float percentage = NumberUtils.divideToPercentage(2, 3, 2);

        //then
        assertThat(percentage).isEqualTo(66.67f);
    }
}
