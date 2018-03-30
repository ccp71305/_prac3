package com.inttra.mercury.cam.core;

import com.inttra.mercury.cam.core.model.ContainerType;
import org.junit.Test;

import static org.assertj.core.api.Assertions.assertThat;

public class TeuCalculationTest {
    @Test
    public void shouldCalculateSingleTeu() {
        //given
        ContainerType containerType = new ContainerType();
        containerType.setLength(20);

        //when
        float teu = TeuUtil.calculateTeu(containerType, 1);

        //then
        assertThat(teu).isEqualTo(1);
    }

    @Test
    public void shouldCalculateTeuByLengthAndQty() {
        //given
        ContainerType containerType = new ContainerType();
        containerType.setLength(40);

        //when
        float teu = TeuUtil.calculateTeu(containerType, 10);

        //then
        assertThat(teu).isEqualTo(2 * 10);
    }

    @Test
    public void shouldCalculateTeuRoundedUpToTenth() {
        //given
        ContainerType containerType = new ContainerType();
        containerType.setLength(53);

        //when
        float teu = TeuUtil.calculateTeu(containerType, 1);

        //then
        assertThat(teu).isEqualTo(2.7f); // 53/20 = 2.65, rounded is 2.7
    }

    @Test
    public void shouldCalculateRoundedUpTeu() {
        //given
        final ContainerType containerType = new ContainerType();
        containerType.setLength(25);

        //when
        final int teu = TeuUtil.calculateRoundedUpTeu(containerType, 1);

        //then
        assertThat(teu).isEqualTo(2); // 25/20 = 1.25
    }

    @Test
    public void shouldCalculateRoundedUpTeuForInteger() {
        //given
        final ContainerType containerType = new ContainerType();
        containerType.setLength(20);

        //when
        final int teu = TeuUtil.calculateRoundedUpTeu(containerType, 1);

        //then
        assertThat(teu).isEqualTo(1); // 20/20 = 1
    }
}
