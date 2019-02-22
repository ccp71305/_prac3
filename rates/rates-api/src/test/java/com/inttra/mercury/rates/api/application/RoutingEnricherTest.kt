package com.inttra.mercury.rates.api.application

import com.inttra.mercury.rates.batch.utils.shouldBe
import com.inttra.mercury.rates.batch.utils.toJson
import com.inttra.mercury.rates.commons.domain.model.CanonicalLocation
import com.inttra.mercury.rates.commons.domain.model.CanonicalRate
import org.junit.Test

class RoutingEnricherTest {
    private val routingEnricher = RoutingEnricher()

    @Test
    fun `should fill in routing when portOfLoad and locationFrom are different`() {
        //given
        val rate = CanonicalRate.builder()
                .origin(CanonicalLocation.builder().unloCode("BEZEE").build())
                .portOfLoad(CanonicalLocation.builder().unloCode("BEANR").build())
                .portOfDischarge(CanonicalLocation.builder().unloCode("USNYC").build())
                .destination(CanonicalLocation.builder().unloCode("USNYC").build())
                .build()

        //when
        routingEnricher.enrich(rate)

        //then
        rate.toJson() shouldBe """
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
            "dangerousGoodsIndicator": false,
            "reeferDryUseIndicator": false,
            "routing": [
                {
                    "locationId": 0,
                    "unloCode": "BEANR",
                    "countryId": 0
                }
            ],
            "amountOfTransshipments": 0
        }
        """.trimIndent()
    }

    @Test
    fun `should fill in routing when portOfDischarge and locationTo are different`() {
        //given
        val rate = CanonicalRate.builder()
                .origin(CanonicalLocation.builder().unloCode("BEANR").build())
                .portOfLoad(CanonicalLocation.builder().unloCode("BEANR").build())
                .portOfDischarge(CanonicalLocation.builder().unloCode("USNYC").build())
                .destination(CanonicalLocation.builder().unloCode("USPIT").build())
                .build()

        //when
        routingEnricher.enrich(rate)

        //then
        rate.toJson() shouldBe """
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
            "dangerousGoodsIndicator": false,
            "reeferDryUseIndicator": false,
            "routing": [
                {
                    "locationId": 0,
                    "unloCode": "USNYC",
                    "countryId": 0
                }
            ],
            "amountOfTransshipments": 0
        }
        """.trimIndent()
    }

    @Test
    fun `should fill in routing when both ports are different to the respective locations`() {
        //given
        val rate = CanonicalRate.builder()
                .origin(CanonicalLocation.builder().unloCode("BEZEE").build())
                .portOfLoad(CanonicalLocation.builder().unloCode("BEANR").build())
                .portOfDischarge(CanonicalLocation.builder().unloCode("USNYC").build())
                .destination(CanonicalLocation.builder().unloCode("USPIT").build())
                .build()

        //when
        routingEnricher.enrich(rate)

        //then
        rate.toJson() shouldBe """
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
            "dangerousGoodsIndicator": false,
            "reeferDryUseIndicator": false,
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
            "amountOfTransshipments": 0
        }
        """.trimIndent()
    }

    @Test
    fun `should not fill in routing if portOfLoad and portOfDischarge is not given`() {
        //given
        val rate = CanonicalRate.builder()
                .origin(CanonicalLocation.builder().unloCode("BEZEE").build())
                .destination(CanonicalLocation.builder().unloCode("USPIT").build())
                .build()

        //when
        routingEnricher.enrich(rate)

        //then
        rate.toJson() shouldBe """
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
            "dangerousGoodsIndicator": false,
            "reeferDryUseIndicator": false,
            "routing": [],
            "amountOfTransshipments": 0
        }
        """.trimIndent()
    }
}