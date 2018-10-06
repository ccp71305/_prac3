package com.inttra.mercury.addons.integrationtests.addons

import com.inttra.mercury.rates.commons.domain.model.CanonicalAddon
import com.inttra.mercury.rates.commons.domain.model.CanonicalLocation
import com.inttra.mercury.rates.commons.infrastructure.AddonRepository
import com.inttra.mercury.rates.commons.infrastructure.repository.StaleDataException
import com.inttra.mercury.rates.integrationtests.rules.external.resources.EmbeddedDynamoDBRule
import com.inttra.mercury.rates.integrationtests.utils.SocketUtils
import org.assertj.core.api.Assertions.assertThat
import org.assertj.core.api.Assertions.assertThatThrownBy
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import java.time.LocalDate

class AddonRepositoryTest {

    @get:Rule
    val rule = EmbeddedDynamoDBRule(SocketUtils.findFreePort())
    lateinit var addonRepository: AddonRepository

    @Before
    fun setUp() {
        addonRepository = rule.injector.getInstance(AddonRepository::class.java)
    }

    @Test
    fun shouldSaveCompleteAddon() {
        //given
        val canonicalAddon = createCanonicalAddon(LocalDate.MIN, LocalDate.MAX)

        //when
        addonRepository.save(canonicalAddon)

        //then
        assertThat(canonicalAddon.hashKey).isNotBlank()
        assertThat(canonicalAddon.version).isOne()
    }

    @Test
    fun shouldFindSavedAddonByIds() {
        //given
        val canonicalAddon = createCanonicalAddon(LocalDate.MIN, LocalDate.MAX)

        addonRepository.save(canonicalAddon)

        //when
        val one = addonRepository.loadOne(canonicalAddon.hashKey)

        //then
        assertThat(one).isPresent
                .hasValue(canonicalAddon)
    }

    @Test
    fun shouldFindSavedAddonByUpperRange() {
        //given
        val addonMin = createCanonicalAddon(LocalDate.MIN, LocalDate.MIN)

        val date = LocalDate.of(2018, 8, 2)
        val addonLate = createCanonicalAddon(LocalDate.MIN, date)

        addonRepository.saveBatch(arrayListOf(addonMin, addonLate))

        //when
        val addonsRangeFromMinDate = addonRepository.findUnexpired("CNHGH", "USLAX", LocalDate.MIN)

        val addonsRangeFromLateDate = addonRepository.findUnexpired("CNHGH", "USLAX", date)

        //then
        assertThat(addonsRangeFromMinDate).isNotEmpty
                .contains(addonMin, addonLate)

        assertThat(addonsRangeFromLateDate).isNotEmpty
                .contains(addonLate)
    }

    @Test
    fun shouldCareAboutVersion() {
        //given
        val canonicalAddon = createCanonicalAddon(LocalDate.of(2018, 8, 2), LocalDate.of(2018, 8, 2))

        //when
        addonRepository.save(canonicalAddon)
        canonicalAddon.version = null

        //then
        assertThatThrownBy {
            addonRepository.save(canonicalAddon)
        }.isInstanceOf(StaleDataException::class.java)
    }

    private fun createCanonicalAddon(effectiveFrom: LocalDate,
                                    effectiveUntil: LocalDate): CanonicalAddon {
        return CanonicalAddon.builder()
                .addOnLocation(CanonicalLocation.builder()
                        .unloCode("CNHGH")
                        .build())
                .portLocation(CanonicalLocation.builder()
                        .unloCode("USLAX")
                        .build())
                .effectiveFrom(effectiveFrom)
                .effectiveUntil(effectiveUntil)
                .build()
    }
}
