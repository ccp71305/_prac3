package com.inttra.mercury.rates.commons.application.aliasing.configlookup;

import com.google.common.collect.ImmutableMap;
import com.inttra.mercury.rates.commons.application.aliasing.MoveTypeToInttraLookup;
import com.inttra.mercury.rates.commons.application.aliasing.config.MoveTypeToInttraConfig;
import org.junit.Before;
import org.junit.Test;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

public class ConfigMoveTypeToInttraLookupTest {
    private MoveTypeToInttraLookup moveTypeLookup;

    @Before
    public void setUp() {
        MoveTypeToInttraConfig config = new MoveTypeToInttraConfig();
        config.setMoveTypeToInttra(ImmutableMap.of("CY/CY", "PORT_TO_PORT"));

        moveTypeLookup = new ConfigMoveTypeToInttraLookup(config);
    }

    @Test
    public void shouldReturnInttraMoveTypeForExistingMoveType() {
        //given
        //when
        Optional<String> moveType = moveTypeLookup.lookupInttraMoveType("CY/CY");

        //then
        assertThat(moveType).hasValue("PORT_TO_PORT");
    }

    @Test
    public void shouldReturnInttraMoveTypeForExistingMoveTypeWithSpaces() {
        //given
        //when
        Optional<String> moveType = moveTypeLookup.lookupInttraMoveType("CY / CY");

        //then
        assertThat(moveType).hasValue("PORT_TO_PORT");
    }

    @Test
    public void shouldReturnEmptyInttraMoveTypeForNonExistingMoveType() {
        //given
        //when
        Optional<String> moveType = moveTypeLookup.lookupInttraMoveType("ABC");

        //then
        assertThat(moveType).isEmpty();
    }

    @Test
    public void shouldReturnEmptyInttraMoveTypeForNull() {
        //given
        //when
        Optional<String> moveType = moveTypeLookup.lookupInttraMoveType(null);

        //then
        assertThat(moveType).isEmpty();
    }
}
