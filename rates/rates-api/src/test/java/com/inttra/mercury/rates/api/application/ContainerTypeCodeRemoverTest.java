package com.inttra.mercury.rates.api.application;

import com.inttra.mercury.rates.commons.domain.model.CanonicalRate;
import org.junit.Before;
import org.junit.Test;

import static org.assertj.core.api.Assertions.assertThat;

public class ContainerTypeCodeRemoverTest {
    private ContainerTypeCodeRemover remover;


    @Before
    public void setUp() {
        remover = new ContainerTypeCodeRemover();
    }

    @Test
    public void shouldCutContainerTypeCodeInBracketsFromDescription() {
        //given
        CanonicalRate rate = CanonicalRate.builder()
                .containerType("4EG0")
                .containerTypeDescription("40 High Cube Dry (4EG0)")
                .build();

        //when
        remover.remove(rate);

        //then
        assertThat(rate.getContainerTypeDescription()).isEqualTo("40 High Cube Dry");
    }

    @Test
    public void shouldNotRemovePartOfDescriptionInParentheses() {
        //given
        CanonicalRate rate = CanonicalRate.builder()
                .containerType("22KD")
                .containerTypeDescription("20 Tank (dangerous - 6 bar) (22KD)")
                .build();

        //when
        remover.remove(rate);

        //then
        assertThat(rate.getContainerTypeDescription()).isEqualTo("20 Tank (dangerous - 6 bar)");
    }

    @Test
    public void shouldNotChangeDescriptionIfThereNoCode() {
        //given
        CanonicalRate rate = CanonicalRate.builder()
                .containerType("22KD")
                .containerTypeDescription("20 Tank (dangerous - 6 bar)")
                .build();

        //when
        remover.remove(rate);

        //then
        assertThat(rate.getContainerTypeDescription()).isEqualTo("20 Tank (dangerous - 6 bar)");
    }
}
