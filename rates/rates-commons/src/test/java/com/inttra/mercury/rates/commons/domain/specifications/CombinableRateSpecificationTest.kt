package com.inttra.mercury.rates.commons.domain.specifications

import com.inttra.mercury.rates.commons.domain.model.CanonicalLocation
import com.inttra.mercury.rates.commons.domain.model.CanonicalRate
import com.inttra.mercury.rates.commons.domain.model.Carrier
import org.assertj.core.api.Assertions.assertThat
import org.junit.Test
import java.time.LocalDate

class CombinableRateSpecificationTest {
    @Test
    fun `should test positive on combinable rate`() {
        //given
        val rate = CanonicalRate.builder()
                .carrier(Carrier.builder().scac(CanonicalRate.EVERGREEN_SCAC).build())
                .effectiveFrom(LocalDate.of(2019, 1, 1))
                .effectiveUntil(LocalDate.of(2019, 2, 1))
                .origin(CanonicalLocation.builder().unloCode("USNYC").build())
                .portOfLoad(CanonicalLocation.builder().unloCode("USNYC").build())
                .destination(CanonicalLocation.builder().unloCode("BEANR").build())
                .portOfDischarge(CanonicalLocation.builder().unloCode("BEANR").build())
                .build()

        //when
        val combinable = CombinableRateSpecification().test(rate)

        //then
        assertThat(combinable).isTrue()
    }

    @Test
    fun `should test negative on different origin and portOfLoad`() {
        //given
        val rate = CanonicalRate.builder()
                .carrier(Carrier.builder().scac(CanonicalRate.EVERGREEN_SCAC).build())
                .effectiveFrom(LocalDate.of(2019, 1, 1))
                .effectiveUntil(LocalDate.of(2019, 2, 1))
                .origin(CanonicalLocation.builder().unloCode("USNYC").build())
                .portOfLoad(CanonicalLocation.builder().unloCode("USPIT").build())
                .destination(CanonicalLocation.builder().unloCode("BEANR").build())
                .portOfDischarge(CanonicalLocation.builder().unloCode("BEANR").build())
                .build()

        //when
        val combinable = CombinableRateSpecification().test(rate)

        //then
        assertThat(combinable).isFalse()
    }

    @Test
    fun `should test positive if portOfLoad and portOfDischarge are not given`() {
        //given
        val rate = CanonicalRate.builder()
                .carrier(Carrier.builder().scac(CanonicalRate.EVERGREEN_SCAC).build())
                .effectiveFrom(LocalDate.of(2019, 1, 1))
                .effectiveUntil(LocalDate.of(2019, 2, 1))
                .origin(CanonicalLocation.builder().unloCode("USNYC").build())
                .destination(CanonicalLocation.builder().unloCode("BEANR").build())
                .build()

        //when
        val combinable = CombinableRateSpecification().test(rate)

        //then
        assertThat(combinable).isTrue()
    }

}