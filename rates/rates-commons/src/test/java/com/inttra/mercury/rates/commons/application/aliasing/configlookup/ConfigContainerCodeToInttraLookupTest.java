package com.inttra.mercury.rates.commons.application.aliasing.configlookup;

import com.google.common.collect.ImmutableMap;
import com.inttra.mercury.rates.commons.application.aliasing.ContainerCodeToInttraLookup;
import com.inttra.mercury.rates.commons.application.aliasing.config.ContainerCodeToInttraConfig;
import org.junit.Before;
import org.junit.Test;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

public class ConfigContainerCodeToInttraLookupTest {
    private ContainerCodeToInttraLookup containerCodeLookup;

    @Before
    public void setUp() {
        ContainerCodeToInttraConfig config = new ContainerCodeToInttraConfig();
        config.setContainerCodeToInttra(ImmutableMap.of("20REEF", "22R1"));

        containerCodeLookup = new ConfigContainerCodeToInttraLookup(config);
    }

    @Test
    public void shouldReturnInttraCodeForExistingContainerCode() {
        //given
        //when
        Optional<String> containerCode = containerCodeLookup.lookupInttraChargeCode("20REEF");

        //then
        assertThat(containerCode).hasValue("22R1");
    }

    @Test
    public void shouldReturnEmptyInttraCodeForNonExistingContainerCode() {
        //given
        //when
        Optional<String> containerCode = containerCodeLookup.lookupInttraChargeCode("ABC");

        //then
        assertThat(containerCode).isEmpty();
    }

    @Test
    public void shouldReturnEmptyInttraCodeForNull() {
        //given
        //when
        Optional<String> containerCode = containerCodeLookup.lookupInttraChargeCode(null);

        //then
        assertThat(containerCode).isEmpty();
    }
}
