package com.inttra.mercury.rates.commons.domain.model

import com.inttra.atlantida.id.CompactIntegerIdFactory
import com.inttra.mercury.rates.commons.infrastructure.repository.AddonKeyFactory
import org.assertj.core.api.Assertions.assertThat
import org.junit.Test
import java.time.LocalDate

class CanonicalAddonKeyAssignmentTest {
    private val idFactory = CompactIntegerIdFactory()

    @Test
    fun `should assign search-addon-index keys to addon`() {
        //given
        val addon = CanonicalAddon.builder()
                .effectiveUntil(LocalDate.of(2019, 1, 10))
                .effectiveFrom(LocalDate.of(2019, 1, 9))
                .addOnLocation(CanonicalLocation.builder().unloCode("USPIT").build())
                .portLocation(CanonicalLocation.builder().unloCode("USNYC").build())
                .build()

        //when
        addon.assignKeys(AddonKeyFactory(idFactory))

        //then
        assertThat(addon.searchAddonLocationKey).isNotBlank()
        assertThat(addon.hashAddonLocationKey).isNotBlank()
    }

    @Test
    fun `should not assign search-addon-index keys to addon if terminated`() {
        //given
        val addon = CanonicalAddon.builder()
                .effectiveFrom(LocalDate.of(2019, 1, 10))
                .effectiveUntil(LocalDate.of(2019, 1, 9))
                .addOnLocation(CanonicalLocation.builder().unloCode("USPIT").build())
                .portLocation(CanonicalLocation.builder().unloCode("USNYC").build())
                .build()

        //when
        addon.assignKeys(AddonKeyFactory(idFactory))

        //then
        assertThat(addon.searchAddonLocationKey).isNull()
        assertThat(addon.hashAddonLocationKey).isNull()
    }
}