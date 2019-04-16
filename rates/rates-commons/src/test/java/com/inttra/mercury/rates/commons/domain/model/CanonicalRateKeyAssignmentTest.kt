package com.inttra.mercury.rates.commons.domain.model

import com.inttra.atlantida.id.CompactIntegerIdFactory
import com.inttra.mercury.rates.commons.infrastructure.repository.RateKeyFactory
import org.assertj.core.api.Assertions
import org.junit.Test
import java.time.LocalDate

class CanonicalRateKeyAssignmentTest {
    private val idFactory = CompactIntegerIdFactory()

    @Test
    fun `should assign evergreen-search-index keys to rate`() {
        //given
        val rate = CanonicalRate.builder()
                .carrier(Carrier.builder().scac("EGLV").build())
                .effectiveFrom(LocalDate.of(2019, 1, 9))
                .effectiveUntil(LocalDate.of(2019, 1, 10))
                .origin(CanonicalLocation.builder().unloCode("USPIT").build())
                .destination(CanonicalLocation.builder().unloCode("BEZEE").build())
                .portOfLoad(CanonicalLocation.builder().unloCode("USPIT").build())
                .portOfDischarge(CanonicalLocation.builder().unloCode("BEZEE").build())
                .rateOwner(RateOwner.builder().globalParentId(123).build())
                .build()

        //when
        rate.assignKeys(RateKeyFactory(idFactory))

        //then
        Assertions.assertThat(rate.evergreenSearchHashKey).isNotBlank()
        Assertions.assertThat(rate.evergreenSearchRangeKey).isNotBlank()
    }

    @Test
    fun `should not assign evergreen-search-index keys to rate if terminated`() {
        //given
        val rate = CanonicalRate.builder()
                .effectiveFrom(LocalDate.of(2019, 1, 10))
                .effectiveUntil(LocalDate.of(2019, 1, 9))
                .origin(CanonicalLocation.builder().unloCode("USPIT").build())
                .destination(CanonicalLocation.builder().unloCode("BEZEE").build())
                .portOfLoad(CanonicalLocation.builder().unloCode("USPIT").build())
                .portOfDischarge(CanonicalLocation.builder().unloCode("BEZEE").build())
                .rateOwner(RateOwner.builder().globalParentId(123).build())
                .build()

        //when
        rate.assignKeys(RateKeyFactory(idFactory))

        //then
        Assertions.assertThat(rate.evergreenSearchHashKey).isNull()
        Assertions.assertThat(rate.evergreenSearchRangeKey).isNull()
    }

    @Test
    fun `should not assign evergreen-search-index keys to rate if has routing`() {
        //given
        val rate = CanonicalRate.builder()
                .effectiveFrom(LocalDate.of(2019, 1, 9))
                .effectiveUntil(LocalDate.of(2019, 1, 10))
                .origin(CanonicalLocation.builder().unloCode("USPIT").build())
                .destination(CanonicalLocation.builder().unloCode("BEANR").build())
                .portOfLoad(CanonicalLocation.builder().unloCode("USNYC").build())
                .portOfDischarge(CanonicalLocation.builder().unloCode("BEZEE").build())
                .rateOwner(RateOwner.builder().globalParentId(123).build())
                .build()

        //when
        rate.assignKeys(RateKeyFactory(idFactory))

        //then
        Assertions.assertThat(rate.evergreenSearchHashKey).isNull()
        Assertions.assertThat(rate.evergreenSearchRangeKey).isNull()
    }
}