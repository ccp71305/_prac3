package com.inttra.mercury.rates.integrationtests.rates

import com.google.inject.Guice
import com.inttra.atlantida.rules.EmbeddedDynamoDBRule
import com.inttra.mercury.rates.commons.domain.model.CanonicalLocation
import com.inttra.mercury.rates.commons.domain.model.CanonicalRate
import com.inttra.mercury.rates.commons.domain.model.Carrier
import com.inttra.mercury.rates.commons.domain.model.RateOwner
import com.inttra.mercury.rates.commons.infrastructure.RateOwnerContext
import com.inttra.mercury.rates.commons.infrastructure.RateRepository
import com.inttra.mercury.rates.commons.infrastructure.dropwizard.PodConfiguration
import com.inttra.mercury.rates.commons.infrastructure.repository.DynamoResourceCreator
import com.inttra.mercury.rates.commons.infrastructure.repository.StaleDataException
import com.inttra.mercury.rates.integrationtests.utils.StandAloneDynamoDBModule
import org.assertj.core.api.Assertions.assertThat
import org.assertj.core.api.Assertions.assertThatThrownBy
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.mockito.BDDMockito.given
import org.mockito.Matchers.any
import org.mockito.Mockito.mock
import java.time.LocalDate

class RateRepositoryTest {

    @get:Rule
    val rule = EmbeddedDynamoDBRule {
        DynamoResourceCreator().createResources(this, "test_")
    }

    lateinit var rateRepository: RateRepository

    @Before
    fun setUp() {
        val injector = Guice.createInjector(
                rule.createStandAloneModule("test_"),
                StandAloneDynamoDBModule(PodConfiguration.builder()
                        .numberOfApplicationInstances(1)
                        .build(), true))
        rateRepository = injector.getInstance(RateRepository::class.java)
    }

    @Test
    fun shouldSaveCompleteRate() {
        //given
        val canonicalRate = createCanonicalRate(LocalDate.MIN, LocalDate.MAX)

        //when
        rateRepository.save(canonicalRate)

        //then
        assertThat(canonicalRate.hashKey).isNotBlank()
        assertThat(canonicalRate.version).isOne()
    }

    @Test
    fun shouldFindSavedRateByIds() {
        //given
        val context = mock(RateOwnerContext::class.java)
        given(context.globalRateOwnerId).willReturn(119)
        given(context.test(any())).willReturn(true)
        val canonicalRate = createCanonicalRate(LocalDate.MIN, LocalDate.MAX)

        rateRepository.save(canonicalRate)

        //when
        val one = rateRepository.loadOne(context, canonicalRate.hashKey)

        //then
        assertThat(one).isPresent
                .hasValue(canonicalRate)
    }

    @Test
    fun shouldFindSavedRateByUpperRange() {
        //given
        val context = mock(RateOwnerContext::class.java)
        given(context.globalRateOwnerId).willReturn(119)
        given(context.test(any())).willReturn(true)
        val rateMin = createCanonicalRate(LocalDate.MIN, LocalDate.MIN)

        val date = LocalDate.of(2018, 8, 2)
        val rateLate = createCanonicalRate(LocalDate.MIN, date)

        rateRepository.saveBatch(arrayListOf(rateMin, rateLate))

        //when
        val ratesRangeFromMinDate = rateRepository.findUnexpired(context, "CNHGH", "USLAX", LocalDate.MIN)

        val ratesRangeFromLateDate = rateRepository.findUnexpired(context, "CNHGH", "USLAX", date)

        //then
        assertThat(ratesRangeFromMinDate).isNotEmpty
                .contains(rateMin, rateLate)

        assertThat(ratesRangeFromLateDate).isNotEmpty
                .contains(rateLate)
    }

    @Test
    fun shouldFindSavedEvergreenRateByUpperRange() {
        //given
        val context = mock(RateOwnerContext::class.java)
        given(context.globalRateOwnerId).willReturn(119)
        given(context.test(any())).willReturn(true)
        val rateMin = createCanonicalRate(LocalDate.MIN, LocalDate.MIN, "EGLV")

        val date = LocalDate.of(2018, 8, 2)
        val rateLate = createCanonicalRate(LocalDate.MIN, date, "EGLV")

        rateRepository.saveBatch(arrayListOf(rateMin, rateLate))

        //when
        val ratesRangeFromMinDate = rateRepository.findEvergreenUnexpired(context, "CNHGH", "USLAX", LocalDate.MIN)

        val ratesRangeFromLateDate = rateRepository.findEvergreenUnexpired(context, "CNHGH", "USLAX", date)

        //then
        assertThat(ratesRangeFromMinDate).isNotEmpty
                .contains(rateMin, rateLate)

        assertThat(ratesRangeFromLateDate).isNotEmpty
                .contains(rateLate)
    }

    @Test
    fun shouldCareAboutVersion() {
        //given
        val canonicalRate = createCanonicalRate(LocalDate.of(2018, 8, 2), LocalDate.of(2018, 8, 2))

        //when
        rateRepository.save(canonicalRate)
        canonicalRate.version = null

        //then
        assertThatThrownBy {
            rateRepository.save(canonicalRate)
        }.isInstanceOf(StaleDataException::class.java)
    }

    private fun createCanonicalRate(effectiveFrom: LocalDate,
                                    effectiveUntil: LocalDate,
                                    scac: String = "MAEU"): CanonicalRate {
        return CanonicalRate.builder()
                .rateOwner(RateOwner.builder()
                        .globalParentId(119)
                        .build())
                .carrier(Carrier.builder().scac(scac).build())
                .origin(CanonicalLocation.builder()
                        .unloCode("CNHGH")
                        .build())
                .destination(CanonicalLocation.builder()
                        .unloCode("USLAX")
                        .build())
                .portOfLoad(CanonicalLocation.builder()
                        .unloCode("CNHGH")
                        .build())
                .portOfDischarge(CanonicalLocation.builder()
                        .unloCode("USLAX")
                        .build())
                .effectiveFrom(effectiveFrom)
                .effectiveUntil(effectiveUntil)
                .build()
    }
}
