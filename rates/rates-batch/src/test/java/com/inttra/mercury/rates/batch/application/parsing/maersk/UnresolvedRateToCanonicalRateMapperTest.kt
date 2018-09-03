package com.inttra.mercury.rates.batch.application.parsing.maersk

import com.google.inject.Guice
import com.inttra.mercury.rates.batch.utils.shouldBe
import com.inttra.mercury.rates.batch.utils.toJson
import com.inttra.mercury.rates.commons.infrastructure.AliasService
import com.inttra.mercury.rates.commons.infrastructure.aliases.AliasModule
import org.junit.Test
import java.util.Arrays

class UnresolvedRateToCanonicalRateMapperTest {
    private val aliasService = Guice.createInjector(AliasModule()).getInstance(AliasService::class.java)
    private val mapper = com.inttra.mercury.rates.batch.application.parsing.maersk.UnresolvedRateToCanonicalRateMapper(aliasService)

    @Test
    fun `should map unresolved rate to canonical rate`() {
        //given
        val unresolvedRate = com.inttra.mercury.rates.batch.application.parsing.maersk.UnresolvedRate.builder()
                .key(unresolvedRateKeyBuilder().build())
                .containerType("20DRY")
                .charges(listOf(
                        com.inttra.mercury.rates.batch.application.parsing.maersk.CsvCharge.builder()
                                .chargeCode("BAS")
                                .rateBasis("PER_CONTAINER")
                                .cost(com.inttra.mercury.rates.batch.application.parsing.maersk.CsvCost.builder()
                                        .amount("704")
                                        .currency("NOK")
                                        .build())
                                .build(),
                        com.inttra.mercury.rates.batch.application.parsing.maersk.CsvCharge.builder()
                                .chargeCode("ODF")
                                .rateBasis("PER_DOC")
                                .cost(com.inttra.mercury.rates.batch.application.parsing.maersk.CsvCost.builder()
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
                "name": "Jas Forwarding",
                "inttraCompanyId": 834286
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
            "charges": [{
                "name": "Basic Ocean Freight",
                "code": "BAS",
                "cost": {
                    "amount": 704.0,
                    "currency": "NOK"
                },
                "rateBasis": "PER_CONTAINER",
                "fxRate": 0.0,
                "applicable": true,
                "included": false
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
                "applicable": true,
                "included": true
            }],
            "reeferDryUseIndicator": false,
            "commodityCategory": "FAK",
            "amountOfTransshipments": 0
        }"""
    }

    private fun unresolvedRateKeyBuilder(): com.inttra.mercury.rates.batch.application.parsing.maersk.UnresolvedRateKey.UnresolvedRateKeyBuilder {
        return com.inttra.mercury.rates.batch.application.parsing.maersk.UnresolvedRateKey.builder()
                .receipt("CNAQG")
                .portOfLoad("")
                .portOfDischarge("")
                .delivery("NOAES")
                .effectiveDate("20-Jul-2018")
                .expiryDate("31-Jul-2018")
                .serviceMode("CY / CY")
                .commodityName("FAK")
                .inclusiveSurcharges(Arrays.asList("DPA", "ERS", "OPA", "ODF"))
                .quoteNumber("QT-MAEU-30521236-2")
                .customerName("Jas Forwarding")
                .lastAcceptance("07-20-2018 00:00:00")
                .contractNumber("7720083")
                .carrier("MAEU")
    }
}