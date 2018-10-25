package com.inttra.mercury.rates.batch.infrastructure.utils;

import org.junit.Test;

import java.util.Random;

import static org.assertj.core.api.Assertions.assertThat;

public class ExecutionDelayCalculatorTest {
    private static final int PERIOD = 60;
    
    @Test
    public void shouldCalculateDelayWithNoJitter() {
        //given
        Random random = staticRandom(0.25);
        ExecutionDelayCalculator executionDelayCalculator =
                new ExecutionDelayCalculator(() -> random, PERIOD, 0);

        //when
        long delay = executionDelayCalculator.calculateDelayInSeconds();

        //then
        assertThat(delay).isEqualTo(60);
    }

    @Test
    public void shouldCalculateDelayWithPositiveJitter() {
        //given
        Random random = staticRandom(0.8);
        ExecutionDelayCalculator executionDelayCalculator =
                new ExecutionDelayCalculator(() -> random, PERIOD, 10);

        //when
        long delay = executionDelayCalculator.calculateDelayInSeconds();

        //then
        assertThat(delay).isEqualTo(66);
    }

    @Test
    public void shouldCalculateDelayWithNegativeJitter() {
        //given
        Random random = staticRandom(0.3);
        ExecutionDelayCalculator executionDelayCalculator =
                new ExecutionDelayCalculator(() -> random, PERIOD, 10);

        //when
        long delay = executionDelayCalculator.calculateDelayInSeconds();

        //then
        assertThat(delay).isEqualTo(56);
    }

    private Random staticRandom(double value) {
        return new Random() {
            @Override
            public double nextDouble() {
                return value;
            }
        };
    }
}
