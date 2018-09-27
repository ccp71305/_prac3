package com.inttra.mercury.rates.commons.infrastructure.repository;

import com.inttra.mercury.rates.commons.infrastructure.dropwizard.PodConfiguration;
import org.junit.Test;

import static org.assertj.core.api.Assertions.assertThat;

public class PermitsCalculatorTest {
    @Test
    public void shouldBeEqualToWriteCapacity() {
        //given
        PermitsCalculator permitsCalculator = new PermitsCalculator(
                PodConfiguration.builder()
                        .numberOfApplicationInstances(1)
                        .build()
        );

        //when
        double permits = permitsCalculator.fromProvisionedWriteCapacity(5);

        //then
        assertThat(permits).isEqualTo(5.0);
    }

    @Test
    public void shouldBeHalfOfWriteCapacity() {
        //given
        PermitsCalculator permitsCalculator = new PermitsCalculator(
                PodConfiguration.builder()
                        .numberOfApplicationInstances(2)
                        .build()
        );

        //when
        double permits = permitsCalculator.fromProvisionedWriteCapacity(5);

        //then
        assertThat(permits).isEqualTo(2.5);
    }
}
