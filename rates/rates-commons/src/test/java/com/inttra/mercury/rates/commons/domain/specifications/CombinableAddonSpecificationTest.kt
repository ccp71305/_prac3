package com.inttra.mercury.rates.commons.domain.specifications

import com.inttra.mercury.rates.commons.domain.model.CanonicalAddon
import org.assertj.core.api.Assertions.assertThat
import org.junit.Test
import java.time.LocalDate

class CombinableAddonSpecificationTest {
    @Test
    fun `should test positive on combinable addon`() {
        //given
        val addon = CanonicalAddon.builder()
                .effectiveFrom(LocalDate.of(2019, 1, 1))
                .effectiveUntil(LocalDate.of(2019, 2, 1))
                .build()

        //when
        val combinable = CombinableAddonSpecification().test(addon)

        //then
        assertThat(combinable).isTrue()
    }

    @Test
    fun `should test negative on terminated addon`() {
        //given
        val addon = CanonicalAddon.builder()
                .effectiveUntil(LocalDate.of(2019, 1, 1))
                .effectiveFrom(LocalDate.of(2019, 2, 1))
                .build()

        //when
        val combinable = CombinableAddonSpecification().test(addon)

        //then
        assertThat(combinable).isFalse()
    }
}