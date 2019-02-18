package com.inttra.mercury.rates.commons.application

import com.inttra.mercury.rates.commons.api.v1.Rate
import com.inttra.mercury.rates.commons.infrastructure.CompanyToIdLookup
import com.inttra.mercury.rates.commons.infrastructure.EvergreenTradeLaneDescriptionService
import com.inttra.mercury.rates.commons.utils.fromJson
import com.inttra.mercury.rates.commons.utils.shouldBe
import com.inttra.mercury.rates.commons.utils.toJson
import org.junit.Before
import org.junit.Test
import org.mockito.ArgumentMatchers.anyString
import org.mockito.BDDMockito.given
import org.mockito.Mockito
import java.util.Optional

class RateToCanonicalMapperRoutingTest {
    private val companyToIdLookup = Mockito.mock(CompanyToIdLookup::class.java)
    private val aliasService = Mockito.mock(EvergreenTradeLaneDescriptionService::class.java)
    private val rateToCanonicalMapper = RateToCanonicalMapper(companyToIdLookup, aliasService)

    @Before
    fun setUp() {
        given(companyToIdLookup.lookupCompanyId(anyString())).willReturn(Optional.empty())
        given(aliasService.getTradeLaneDescription(anyString())).willReturn(Optional.empty())
    }

    @Test
    fun `should fill in routing when portOfLoad and locationFrom are different`() {
        //given
        val rate = """
            {
                "locationFrom": { "unlocode": "BEZEE" },
                "portOfLoad": { "unlocode": "BEANR" },
                "portOfDischarge": { "unlocode": "USNYC" },
                "locationTo": { "unlocode": "USNYC" }
            }
            """.fromJson(Rate::class.java)

        //when
        val canonicalRate = rateToCanonicalMapper.apply(rate)

        //then
        canonicalRate.toJson() shouldBe """
            {
                "origin": {
                    "locationId": 0,
                    "unloCode": "BEZEE",
                    "countryId": 0
                },
                "destination": {
                    "locationId": 0,
                    "unloCode": "USNYC",
                    "countryId": 0
                },
                "portOfLoad": {
                    "locationId": 0,
                    "unloCode": "BEANR",
                    "countryId": 0
                },
                "portOfDischarge": {
                    "locationId": 0,
                    "unloCode": "USNYC",
                    "countryId": 0
                },
                "routing": [
                    {
                        "locationId": 0,
                        "unloCode": "BEANR",
                        "countryId": 0
                    }
                ],
                "transshipments": [],
                "charges": [],
                "amountOfTransshipments": 0
            }
        """.trimIndent()
    }

    @Test
    fun `should fill in routing when portOfDischarge and locationTo are different`() {
        //given
        val rate = """
            {
                "locationFrom": { "unlocode": "BEANR" },
                "portOfLoad": { "unlocode": "BEANR" },
                "portOfDischarge": { "unlocode": "USNYC" },
                "locationTo": { "unlocode": "USPIT" }
            }
            """.fromJson(Rate::class.java)

        //when
        val canonicalRate = rateToCanonicalMapper.apply(rate)

        //then
        canonicalRate.toJson() shouldBe """
            {
                "origin": {
                    "locationId": 0,
                    "unloCode": "BEANR",
                    "countryId": 0
                },
                "destination": {
                    "locationId": 0,
                    "unloCode": "USPIT",
                    "countryId": 0
                },
                "portOfLoad": {
                    "locationId": 0,
                    "unloCode": "BEANR",
                    "countryId": 0
                },
                "portOfDischarge": {
                    "locationId": 0,
                    "unloCode": "USNYC",
                    "countryId": 0
                },
                "routing": [
                    {
                        "locationId": 0,
                        "unloCode": "USNYC",
                        "countryId": 0
                    }
                ],
                "transshipments": [],
                "charges": [],
                "amountOfTransshipments": 0
            }
        """.trimIndent()
    }

    @Test
    fun `should fill in routing when both ports are different to the respective locations`() {
        //given
        val rate = """
            {
                "locationFrom": { "unlocode": "BEZEE" },
                "portOfLoad": { "unlocode": "BEANR" },
                "portOfDischarge": { "unlocode": "USNYC" },
                "locationTo": { "unlocode": "USPIT" }
            }
            """.fromJson(Rate::class.java)

        //when
        val canonicalRate = rateToCanonicalMapper.apply(rate)

        //then
        canonicalRate.toJson() shouldBe """
            {
                "origin": {
                    "locationId": 0,
                    "unloCode": "BEZEE",
                    "countryId": 0
                },
                "destination": {
                    "locationId": 0,
                    "unloCode": "USPIT",
                    "countryId": 0
                },
                "portOfLoad": {
                    "locationId": 0,
                    "unloCode": "BEANR",
                    "countryId": 0
                },
                "portOfDischarge": {
                    "locationId": 0,
                    "unloCode": "USNYC",
                    "countryId": 0
                },
                "routing": [
                    {
                        "locationId": 0,
                        "unloCode": "BEANR",
                        "countryId": 0
                    },
                    {
                        "locationId": 0,
                        "unloCode": "USNYC",
                        "countryId": 0
                    }
                ],
                "transshipments": [],
                "charges": [],
                "amountOfTransshipments": 0
            }
        """.trimIndent()
    }

    @Test
    fun `should not fill in routing if portOfLoad and portOfDischarge is not given`() {
        //given
        val rate = """
            {
                "locationFrom": { "unlocode": "BEZEE" },
                "locationTo": { "unlocode": "USPIT" }
            }
            """.fromJson(Rate::class.java)

        //when
        val canonicalRate = rateToCanonicalMapper.apply(rate)

        //then
        canonicalRate.toJson() shouldBe """
            {
                "origin": {
                    "locationId": 0,
                    "unloCode": "BEZEE",
                    "countryId": 0
                },
                "destination": {
                    "locationId": 0,
                    "unloCode": "USPIT",
                    "countryId": 0
                },
                "portOfLoad": {
                    "locationId": 0,
                    "unloCode": "BEZEE",
                    "countryId": 0
                },
                "portOfDischarge": {
                    "locationId": 0,
                    "unloCode": "USPIT",
                    "countryId": 0
                },
                "routing": [],
                "transshipments": [],
                "charges": [],
                "amountOfTransshipments": 0
            }
        """.trimIndent()
    }
}