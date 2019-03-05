package com.inttra.mercury.rates.batch.application.parsing.maersk

import com.google.inject.Guice
import com.google.inject.Key
import com.inttra.mercury.rates.batch.utils.shouldBe
import com.inttra.mercury.rates.batch.utils.toJson
import com.inttra.mercury.rates.commons.application.aliasing.AliasModule
import com.inttra.mercury.rates.commons.application.aliasing.ChargeCodeToDescriptionLookup
import com.inttra.mercury.rates.commons.application.aliasing.CompanyToIdLookup
import com.inttra.mercury.rates.commons.application.aliasing.ContainerCodeToInttraLookup
import com.inttra.mercury.rates.commons.application.aliasing.MoveTypeToInttraLookup
import com.inttra.mercury.rates.commons.application.aliasing.RateBasisToInttraLookup
import com.inttra.mercury.rates.commons.application.aliasing.TradeLaneToDescriptionLookup
import com.inttra.mercury.rates.commons.application.aliasing.UnlocCodeToAliasLookup
import com.inttra.mercury.rates.commons.infrastructure.CarrierBindings
import org.assertj.core.api.Assertions.assertThat
import org.junit.Test
import java.util.Arrays

class UnresolvedRateToCanonicalRateMapperTest {
    private val injector = Guice.createInjector(Arrays.asList(CompanyNameToIdConfigModule(), AliasModule()))
    private val companyToIdLookup = injector.getInstance(Key.get(CompanyToIdLookup::class.java,
            CarrierBindings.MaerskSpecific::class.java))
    private val chargeCodeDescriptionService = injector.getInstance(Key.get(ChargeCodeToDescriptionLookup::class.java,
            CarrierBindings.MaerskSpecific::class.java))
    private val containerCodeService = injector.getInstance(Key.get(ContainerCodeToInttraLookup::class.java,
            CarrierBindings.MaerskSpecific::class.java))
    private val moveTypeService = injector.getInstance(Key.get(MoveTypeToInttraLookup::class.java,
            CarrierBindings.MaerskSpecific::class.java))
    private val rateBasisService = injector.getInstance(Key.get(RateBasisToInttraLookup::class.java,
            CarrierBindings.MaerskSpecific::class.java))
    private val descriptionLookup = injector.getInstance(Key.get(TradeLaneToDescriptionLookup::class.java,
            CarrierBindings.MaerskSpecific::class.java))
    private val unlocCodeAliasService = injector.getInstance(Key.get(UnlocCodeToAliasLookup::class.java,
            CarrierBindings.MaerskSpecific::class.java))
    private val mapper = UnresolvedRateToCanonicalRateMapper(companyToIdLookup, chargeCodeDescriptionService, containerCodeService, moveTypeService,
            rateBasisService, descriptionLookup, unlocCodeAliasService)

    @Test
    fun `should map unresolved rate to canonical rate`() {
        //given
        val unresolvedRate = UnresolvedRate.builder()
                .key(unresolvedRateKeyBuilder().build())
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
        assertThat(rate.isSuccess).isTrue()
        rate.get().toJson() shouldBe """
        {
            "rateOwner": {
                "name": "INTTRA",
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
            "containerType": "22G0",
            "tradeLane":"E2E",
            "tradeLaneDescription":"EUROPE (MEDITERRANEAN) - FAR EAST",
            "moveType": "PORT_TO_PORT",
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
                "rateBasis": "PER_DOCUMENT",
                "fxRate": 0.0,
                "applicable": true,
                "included": true
            }],
            "dangerousGoodsIndicator":false,
            "reeferDryUseIndicator": false,
            "commodityCategory": "FAK",
            "amountOfTransshipments": 0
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
                .inclusiveSurcharges(Arrays.asList("DPA", "ERS", "OPA", "ODF"))
                .quoteNumber("QT-MAEU-30521236-2")
                .customerName("INTTRA")
                .lastAcceptance("07-20-2018 00:00:00")
                .contractNumber("7720083")
                .carrier("MAEU")
                .containerType("20DRY")
                .tradeCode("E2E")
    }
}