package com.inttra.mercury.rates.integrationtests.rates

import com.google.inject.Guice
import com.google.inject.Key
import com.inttra.mercury.rates.commons.domain.model.CanonicalRate
import com.inttra.mercury.rates.commons.infrastructure.dropwizard.PodConfiguration
import com.inttra.mercury.rates.commons.infrastructure.repository.DynamoDbOptions
import com.inttra.mercury.rates.commons.infrastructure.repository.ThrottledWriter
import com.inttra.mercury.rates.integrationtests.rules.external.resources.StandAloneDynamoDBModule
import com.inttra.mercury.rates.integrationtests.utils.fromJson
import org.junit.Ignore
import org.junit.Test
import java.util.UUID

@Ignore
class ThrottledRateWriterPerformanceTest {
    private var numberOfApplicationInstances = 1
    private val injector = Guice.createInjector(
            StandAloneDynamoDBModule(
                    DynamoDbOptions.builder()
                            .tablesPrefix("mbo001_inttra_dev_rates_")
                            .build(),
                    PodConfiguration.builder()
                            .numberOfApplicationInstances(numberOfApplicationInstances)
                            .build(),
                    false)
    )

    @Test
    fun `should not exceed write capacity threshold with one writer`() {
        //given
        numberOfApplicationInstances = 1
        val throttledSaver = injector.getInstance(object: Key<ThrottledWriter<CanonicalRate>>(){})
        val rates = (0..50000).map { canonicalRate() }

        //when
        rates.forEach {
            throttledSaver.write(it)
        }

        //then
    }

    @Test
    fun `should not exceed write capacity threshold with two writers`() {
        //given
        numberOfApplicationInstances = 2
        val throttledSaver1 = injector.getInstance(object: Key<ThrottledWriter<CanonicalRate>>(){})
        val throttledSaver2 = injector.getInstance(object: Key<ThrottledWriter<CanonicalRate>>(){})
        val rates = (0..50000).map { canonicalRate() }

        //when
        (0 until rates.size).forEach {
            (if (it % 2 == 0) throttledSaver1 else throttledSaver2)
                    .write(rates.get(it))
        }

        //then
    }

    private fun canonicalRate(): CanonicalRate {
        return """
           {
                "rateOwner": {
                    "id": 119,
                    "globalParentId": 119,
                    "name": "INTTRA",
                    "inttraCompanyId": 1000
                },
                "carrier": {
                    "id": 122,
                    "name": "SAFMARINE",
                    "inttraCompanyId": 800100,
                    "scac": "SAFM"
                },
                "origin": {
                    "locationId": 275638,
                    "unloCode": "MAAGA",
                    "countryId": 1979,
                    "locationName": "Agadir",
                    "countryName": "MOROCCO",
                    "countryCode": "MA"
                },
                "destination": {
                    "locationId": 272283,
                    "unloCode": "JPAXT",
                    "countryId": 1956,
                    "locationName": "Akita",
                    "subdivisionName": "Akita",
                    "countryName": "JAPAN",
                    "countryCode": "JP"
                },
                "contractNumber": "8206755",
                "effectiveFrom": "2018-08-01",
                "effectiveUntil": "2018-08-31",
                "containerType": "4EG0",
                "containerTypeDescription": "40 High Cube Dry (4EG0)",
                "serviceId": 0,
                "moveType": "PORT_TO_PORT",
                "moveTypeDescription": "Port To Port",
                "totalRate": {
                    "amount": 3034.3908999447995,
                    "currency": "USD"
                },
                "charges": [{
                    "name": "Basic Ocean Freight",
                    "code": "BAS",
                    "cost": {
                        "amount": 2200.0,
                        "currency": "USD"
                    },
                    "rateBasis": "PER_CONTAINER",
                    "fxRate": 1.0,
                    "baseCurrencyCost": {
                        "amount": 2200.0,
                        "currency": "USD"
                    },
                    "included": false,
                    "applicable": true
                },
                {
                    "name": "Congestion Fee Destination",
                    "code": "CFD",
                    "cost": {
                        "amount": 0.0,
                        "currency": "USD"
                    },
                    "rateBasis": "PER_CONTAINER",
                    "fxRate": 1.0,
                    "baseCurrencyCost": {
                        "amount": 0.0,
                        "currency": "USD"
                    },
                    "included": false,
                    "applicable": true
                },
                {
                    "name": "Congestion Fee Origin",
                    "code": "CFO",
                    "cost": {
                        "amount": 0.0,
                        "currency": "USD"
                    },
                    "rateBasis": "PER_CONTAINER",
                    "fxRate": 1.0,
                    "baseCurrencyCost": {
                        "amount": 0.0,
                        "currency": "USD"
                    },
                    "included": false,
                    "applicable": true
                },
                {
                    "name": "Documentation fee - Destination",
                    "code": "DDF",
                    "cost": {
                        "amount": 3000.0,
                        "currency": "JPY"
                    },
                    "rateBasis": "PER_DOCUMENT",
                    "fxRate": 0.0090071897,
                    "baseCurrencyCost": {
                        "amount": 27.021569099999997,
                        "currency": "USD"
                    },
                    "included": false,
                    "applicable": true
                },
                {
                    "name": "Terminal Handling Service - Destination",
                    "code": "DHC",
                    "cost": {
                        "amount": 48000.0,
                        "currency": "JPY"
                    },
                    "rateBasis": "PER_CONTAINER",
                    "fxRate": 0.0090071897,
                    "baseCurrencyCost": {
                        "amount": 432.34510559999995,
                        "currency": "USD"
                    },
                    "included": false,
                    "applicable": true
                },
                {
                    "name": "Documentation Fee Origin",
                    "code": "ODF",
                    "cost": {
                        "amount": 310.0,
                        "currency": "MAD"
                    },
                    "rateBasis": "PER_DOCUMENT",
                    "fxRate": 0.1058631072,
                    "baseCurrencyCost": {
                        "amount": 32.817563232,
                        "currency": "USD"
                    },
                    "included": false,
                    "applicable": true
                },
                {
                    "name": "Peak Season Surcharge",
                    "code": "PSS",
                    "cost": {
                        "amount": 0.0,
                        "currency": "USD"
                    },
                    "rateBasis": "PER_CONTAINER",
                    "fxRate": 1.0,
                    "baseCurrencyCost": {
                        "amount": 0.0,
                        "currency": "USD"
                    },
                    "included": false,
                    "applicable": true
                },
                {
                    "name": "Terminal Handling Service - Origin",
                    "code": "OHC",
                    "cost": {
                        "amount": 1205.0,
                        "currency": "MAD"
                    },
                    "rateBasis": "PER_CONTAINER",
                    "fxRate": 0.1058631072,
                    "baseCurrencyCost": {
                        "amount": 127.565044176,
                        "currency": "USD"
                    },
                    "included": false,
                    "applicable": true
                },
                {
                    "name": "Emergency Bunker Fee",
                    "code": "EBS",
                    "cost": {
                        "amount": 120.0,
                        "currency": "USD"
                    },
                    "rateBasis": "PER_CONTAINER",
                    "fxRate": 1.0,
                    "baseCurrencyCost": {
                        "amount": 120.0,
                        "currency": "USD"
                    },
                    "included": false,
                    "applicable": true
                },
                {
                    "name": "Free In Service",
                    "code": "FRI",
                    "cost": {
                        "amount": 860.0,
                        "currency": "MAD"
                    },
                    "rateBasis": "PER_CONTAINER",
                    "fxRate": 0.1058631072,
                    "baseCurrencyCost": {
                        "amount": 91.042272192,
                        "currency": "USD"
                    },
                    "included": false,
                    "applicable": true
                },
                {
                    "name": "Government and port tax Export",
                    "code": "GTE",
                    "cost": {
                        "amount": 34.0,
                        "currency": "MAD"
                    },
                    "rateBasis": "PER_CONTAINER",
                    "fxRate": 0.1058631072,
                    "baseCurrencyCost": {
                        "amount": 3.5993456448,
                        "currency": "USD"
                    },
                    "included": false,
                    "applicable": true
                }],
                "reeferDryUseIndicator": false,
                "commodityCategory": "FAK",
                "audit": {
                    "changeLog": [{
                        "dateTimeUtc": "2018-08-06T10:15:30",
                        "updateTrigger": "FILE",
                        "byFilename": "INTTRA_SAFM_E2E_FAK_293908213_1.csv"
                    }],
                    "lastUpdatedUtc": "2018-08-06T10:15:30",
                    "createdUtc": "2018-08-06T10:15:30"
                },
                "hashKey": "${UUID.randomUUID()}",
                "searchHashKey": "119|MAAGA|JPAXT",
                "searchRangeKey": "2018-08-31",
                "amountOfTransshipments": 0
            }
        """.fromJson(CanonicalRate::class.java)
    }
}
