package com.inttra.mercury.cfast.dashboards.util;

import org.junit.Test;

import static org.assertj.core.api.Assertions.assertThat;

public class NumberUtilsTest {
    @Test
    public void shouldReturnZero_whenDenominatorZero() {
        //when
        final double quotient = NumberUtils.divideToPercentage(5, 0, 1);

        //then
        assertThat(quotient).isEqualTo(0);
    }

    @Test
    public void shouldReturnZero_whenNominatorZero() {
        //when
        final double quotient = NumberUtils.divideToPercentage(0, 5, 1);

        //then
        assertThat(quotient).isEqualTo(0);
    }

    @Test
    public void shouldReturnWholeNumber_whenPrecisionZero() {
        //when
        final double quotient = NumberUtils.divideToPercentage(12, 5, 0);

        //then
        assertThat(quotient).isEqualTo(240); // means 240%
    }

    @Test
    public void shouldLimitPrecision_whenPrecisionTwo() {
        //when
        final double quotient = NumberUtils.divideToPercentage(2, 3, 2);

        //then
        assertThat(quotient).isEqualTo(66.67); // 0.666666...
    }

    @Test
    public void shouldK_whenPrecisionTwo() {
        //when
        final double quotient = NumberUtils.divideToPercentage(2560, 6, 2);

        //then
        assertThat(quotient).isEqualTo(42666.67); // 426.666666667
    }

    @Test
    public void shouldRoundUpToNearestTenth() {
        //when
        final double rounded = NumberUtils.formatForecastTeu(23317.199996948242);

        //then
        assertThat(rounded).isEqualTo(23317.2);
    }

    @Test
    public void shouldRoundSmallNumberToZero() {
        //when
        final double rounded = NumberUtils.formatForecastTeu(0.00000001);

        //then
        assertThat(rounded).isEqualTo(0);
    }
}
