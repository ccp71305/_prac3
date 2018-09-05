package com.inttra.mercury.cam.core;

import com.inttra.mercury.cam.core.model.ContainerType;
import org.junit.Test;

import static org.assertj.core.api.Assertions.assertThat;

public class TeuUtilTest {
    private static final ContainerType CONTAINER_TYPE_22G0 =
            ContainerType.builder()
                    .typeCode("22G0")
                    .teu(20)
                    .build();

    @Test
    public void shouldCalculateAmountOfContainersForExact() {
        //when
        final int amountOfContainers = TeuUtil.calculateAmountOfContainers(CONTAINER_TYPE_22G0, 40);

        //then
        assertThat(amountOfContainers).isEqualTo(2);
    }

    @Test
    public void shouldCalculateAmountOfContainersForUnder() {
        //when
        final int amountOfContainers = TeuUtil.calculateAmountOfContainers(CONTAINER_TYPE_22G0, 38);

        //then
        assertThat(amountOfContainers).isEqualTo(2);
    }

    @Test
    public void shouldCalculateAmountOfContainersForAbove() {
        //when
        final int amountOfContainers = TeuUtil.calculateAmountOfContainers(CONTAINER_TYPE_22G0, 42);

        //then
        assertThat(amountOfContainers).isEqualTo(3);
    }
}
