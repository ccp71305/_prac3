package com.inttra.mercury.cfast.dashboards.util;

import org.junit.Test;

import static org.assertj.core.api.Assertions.assertThat;

public class NumberUtilsTest {
    @Test
    public void shouldReturnZero_whenDenominatorZero() {
        //when
        final float quotient = NumberUtils.divideToPercentage(5, 0, 1);

        //then
        assertThat(quotient).isEqualTo(0f);
    }

    @Test
    public void shouldReturnZero_whenNominatorZero() {
        //when
        final float quotient = NumberUtils.divideToPercentage(0, 5, 1);

        //then
        assertThat(quotient).isEqualTo(0f);
    }

    @Test
    public void shouldReturnWholeNumber_whenPrecisionZero() {
        //when
        final float quotient = NumberUtils.divideToPercentage(12, 5, 0);

        //then
        assertThat(quotient).isEqualTo(240f); // means 240%
    }

    @Test
    public void shouldLimitPrecision_whenPrecisionTwo() {
        //when
        final float quotient = NumberUtils.divideToPercentage(2, 3, 2);

        //then
        assertThat(quotient).isEqualTo(66.67f); // 0.666666...
    }

    @Test
    public void shouldK_whenPrecisionTwo() {
        //when
        final float quotient = NumberUtils.divideToPercentage(2560, 6, 2);

        //then
        assertThat(quotient).isEqualTo(42666.67f); // 426.666666667
    }
}
