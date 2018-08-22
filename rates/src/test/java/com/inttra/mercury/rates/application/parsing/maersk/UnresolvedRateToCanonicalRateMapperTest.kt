package com.inttra.mercury.rates.application.parsing.maersk

import com.google.inject.Guice
import com.inttra.mercury.rates.bb.functions.shouldBe
import com.inttra.mercury.rates.bb.functions.toJson
import com.inttra.mercury.rates.infrastructure.AliasService
import com.inttra.mercury.rates.infrastructure.aliases.AliasModule
import org.junit.Test
import java.util.Arrays

class UnresolvedRateToCanonicalRateMapperTest {
    private val aliasService = Guice.createInjector(AliasModule()).getInstance(AliasService::class.java)
    private val mapper = UnresolvedRateToCanonicalRateMapper(aliasService)

    @Test
    fun `should map unresolved rate to canonical rate`() {
        //given
        val unresolvedRate = UnresolvedRate.builder()
                .key(unresolvedRateKeyBuilder().build())
                .containerType("20DRY")
                .charges(listOf(
                        CsvCharge.builder()
                                .chargeCode("BAS")
                                .rateBasis("PER_CONTAINER")
                                .cost(CsvCost.builder()
                                        .amount("704")
                                        .currency("NOK")
                                        .build())
                                .build(),
                        CsvCharge.builder()
                                .chargeCode("ODF")
                                .rateBasis("PER_DOC")
                                .cost(CsvCost.builder()
                                        .amount("754")
                                        .currency("EUR")
                                        .build())
                                .build()
                ))
                .build()

        //when
        val rate = mapper.map(unresolvedRate)

        //then
        rate.toJson() shouldBe """
        {
            "rateOwner": {
                "name": "AGILITY LOGISTICS",
                "inttraCompanyId": 1000
            },
            "carrier": {
                "id": 0,
                "scac": "MAEU"
            },
            "origin": {
                "locationId": 0,
                "unloCode": "CNAQG",
                "countryId": 0
            },
            "destination": {
                "locationId": 0,
                "unloCode": "NOAES",
                "countryId": 0
            },
            "contractNumber": "7720083",
            "effectiveFrom": "2018-07-20",
            "effectiveUntil": "2018-07-31",
            "containerType": "22G3",
            "serviceId": 0,
            "serviceName": "CY / CY",
            "transitTimeInDays": 0,
            "amountOfTransshipments": 0,
            "charges": [{
                "name": "Basic Ocean Freight",
                "code": "BAS",
                "cost": {
                    "amount": 704.0,
                    "currency": "NOK"
                },
                "rateBasis": "PER_CONTAINER",
                "fxRate": 0.0,
                "included": true,
                "applicable": true
            },
            {
                "name": "Documentation Fee Origin",
                "code": "ODF",
                "cost": {
                    "amount": 754.0,
                    "currency": "EUR"
                },
                "rateBasis": "PER_DOC",
                "fxRate": 0.0,
                "included": true,
                "applicable": true
            }],
            "dangerousGoodsIndicator": false,
            "reeferDryUseIndicator": false,
            "commodityCategory": "FAK",
            "includedCommodities": ["DPA",
            "ERS",
            "OPA",
            "SBF"],
            "transshipmentAllowed": false
        }"""
    }

    private fun unresolvedRateKeyBuilder(): UnresolvedRateKey.UnresolvedRateKeyBuilder {
        return UnresolvedRateKey.builder()
                .receipt("CNAQG")
                .portOfLoad("")
                .portOfDischarge("")
                .delivery("NOAES")
                .effectiveDate("20-Jul-2018")
                .expiryDate("31-Jul-2018")
                .serviceMode("CY / CY")
                .commodityName("FAK")
                .inclusiveSurcharges(Arrays.asList("DPA", "ERS", "OPA", "SBF"))
                .quoteNumber("QT-MAEU-30521236-2")
                .customerName("AGILITY LOGISTICS")
                .lastAcceptance("07-20-2018 00:00:00")
                .contractNumber("7720083")
                .carrier("MAEU")
    }
}