package com.inttra.mercury.rates.integrationtests.rates

import com.inttra.atlantida.utils.awaitUntilAsserted
import com.inttra.atlantida.utils.shouldBe
import com.inttra.atlantida.utils.toJson
import com.inttra.mercury.rates.integrationtests.functions.RatesFunctions
import com.inttra.mercury.rates.integrationtests.rules.RatesAPIBBRule
import org.junit.Rule
import org.junit.Test
import java.time.LocalDate

class SearchHistoryBBTest {
    @get:Rule
    val bbRule = RatesAPIBBRule()

    @Test
    fun `should have search history after queries`() {
        //given
        val from = LocalDate.of(2019, 1, 1)
        for (counter in 1..15) {
            RatesFunctions.searchRates("BEANR", "USPIT",
                    from.toString(), from.plusWeeks(counter.toLong()).toString()) {
                statusCode(200)
            }
        }

        //when/then
        awaitUntilAsserted {
            val searchHistory = RatesFunctions.searchHistory {
                statusCode(200)
            }
            searchHistory.toJson() shouldBe """
             {
                "globalParticipantId": 119,
                "userId": 100000,
                "queries": [
                    {
                        "origin": {
                            "locationId": 211076,
                            "unloCode": "BEANR",
                            "countryId": 1863,
                            "locationName": "Antwerpen",
                            "subdivisionName": "Antwerpen",
                            "countryName": "BELGIUM",
                            "countryCode": "BE"
                        },
                        "destination": {
                            "locationId": 305595,
                            "unloCode": "USPIT",
                            "countryId": 2075,
                            "locationName": "Pittsburgh",
                            "subdivisionName": "Pennsylvania",
                            "countryName": "UNITED STATES",
                            "countryCode": "US"
                        },
                        "effectiveFrom": "2019-01-01",
                        "effectiveUntil": "2019-04-16",
                        "timeOfSearch": "2018-08-06T10:15:30",
                        "amountOfWeeksOut": 15
                    },
                    {
                        "origin": {
                            "locationId": 211076,
                            "unloCode": "BEANR",
                            "countryId": 1863,
                            "locationName": "Antwerpen",
                            "subdivisionName": "Antwerpen",
                            "countryName": "BELGIUM",
                            "countryCode": "BE"
                        },
                        "destination": {
                            "locationId": 305595,
                            "unloCode": "USPIT",
                            "countryId": 2075,
                            "locationName": "Pittsburgh",
                            "subdivisionName": "Pennsylvania",
                            "countryName": "UNITED STATES",
                            "countryCode": "US"
                        },
                        "effectiveFrom": "2019-01-01",
                        "effectiveUntil": "2019-04-09",
                        "timeOfSearch": "2018-08-06T10:15:30",
                        "amountOfWeeksOut": 14
                    },
                    {
                        "origin": {
                            "locationId": 211076,
                            "unloCode": "BEANR",
                            "countryId": 1863,
                            "locationName": "Antwerpen",
                            "subdivisionName": "Antwerpen",
                            "countryName": "BELGIUM",
                            "countryCode": "BE"
                        },
                        "destination": {
                            "locationId": 305595,
                            "unloCode": "USPIT",
                            "countryId": 2075,
                            "locationName": "Pittsburgh",
                            "subdivisionName": "Pennsylvania",
                            "countryName": "UNITED STATES",
                            "countryCode": "US"
                        },
                        "effectiveFrom": "2019-01-01",
                        "effectiveUntil": "2019-04-02",
                        "timeOfSearch": "2018-08-06T10:15:30",
                        "amountOfWeeksOut": 13
                    },
                    {
                        "origin": {
                            "locationId": 211076,
                            "unloCode": "BEANR",
                            "countryId": 1863,
                            "locationName": "Antwerpen",
                            "subdivisionName": "Antwerpen",
                            "countryName": "BELGIUM",
                            "countryCode": "BE"
                        },
                        "destination": {
                            "locationId": 305595,
                            "unloCode": "USPIT",
                            "countryId": 2075,
                            "locationName": "Pittsburgh",
                            "subdivisionName": "Pennsylvania",
                            "countryName": "UNITED STATES",
                            "countryCode": "US"
                        },
                        "effectiveFrom": "2019-01-01",
                        "effectiveUntil": "2019-03-26",
                        "timeOfSearch": "2018-08-06T10:15:30",
                        "amountOfWeeksOut": 12
                    },
                    {
                        "origin": {
                            "locationId": 211076,
                            "unloCode": "BEANR",
                            "countryId": 1863,
                            "locationName": "Antwerpen",
                            "subdivisionName": "Antwerpen",
                            "countryName": "BELGIUM",
                            "countryCode": "BE"
                        },
                        "destination": {
                            "locationId": 305595,
                            "unloCode": "USPIT",
                            "countryId": 2075,
                            "locationName": "Pittsburgh",
                            "subdivisionName": "Pennsylvania",
                            "countryName": "UNITED STATES",
                            "countryCode": "US"
                        },
                        "effectiveFrom": "2019-01-01",
                        "effectiveUntil": "2019-03-19",
                        "timeOfSearch": "2018-08-06T10:15:30",
                        "amountOfWeeksOut": 11
                    },
                    {
                        "origin": {
                            "locationId": 211076,
                            "unloCode": "BEANR",
                            "countryId": 1863,
                            "locationName": "Antwerpen",
                            "subdivisionName": "Antwerpen",
                            "countryName": "BELGIUM",
                            "countryCode": "BE"
                        },
                        "destination": {
                            "locationId": 305595,
                            "unloCode": "USPIT",
                            "countryId": 2075,
                            "locationName": "Pittsburgh",
                            "subdivisionName": "Pennsylvania",
                            "countryName": "UNITED STATES",
                            "countryCode": "US"
                        },
                        "effectiveFrom": "2019-01-01",
                        "effectiveUntil": "2019-03-12",
                        "timeOfSearch": "2018-08-06T10:15:30",
                        "amountOfWeeksOut": 10
                    },
                    {
                        "origin": {
                            "locationId": 211076,
                            "unloCode": "BEANR",
                            "countryId": 1863,
                            "locationName": "Antwerpen",
                            "subdivisionName": "Antwerpen",
                            "countryName": "BELGIUM",
                            "countryCode": "BE"
                        },
                        "destination": {
                            "locationId": 305595,
                            "unloCode": "USPIT",
                            "countryId": 2075,
                            "locationName": "Pittsburgh",
                            "subdivisionName": "Pennsylvania",
                            "countryName": "UNITED STATES",
                            "countryCode": "US"
                        },
                        "effectiveFrom": "2019-01-01",
                        "effectiveUntil": "2019-03-05",
                        "timeOfSearch": "2018-08-06T10:15:30",
                        "amountOfWeeksOut": 9
                    },
                    {
                        "origin": {
                            "locationId": 211076,
                            "unloCode": "BEANR",
                            "countryId": 1863,
                            "locationName": "Antwerpen",
                            "subdivisionName": "Antwerpen",
                            "countryName": "BELGIUM",
                            "countryCode": "BE"
                        },
                        "destination": {
                            "locationId": 305595,
                            "unloCode": "USPIT",
                            "countryId": 2075,
                            "locationName": "Pittsburgh",
                            "subdivisionName": "Pennsylvania",
                            "countryName": "UNITED STATES",
                            "countryCode": "US"
                        },
                        "effectiveFrom": "2019-01-01",
                        "effectiveUntil": "2019-02-26",
                        "timeOfSearch": "2018-08-06T10:15:30",
                        "amountOfWeeksOut": 8
                    },
                    {
                        "origin": {
                            "locationId": 211076,
                            "unloCode": "BEANR",
                            "countryId": 1863,
                            "locationName": "Antwerpen",
                            "subdivisionName": "Antwerpen",
                            "countryName": "BELGIUM",
                            "countryCode": "BE"
                        },
                        "destination": {
                            "locationId": 305595,
                            "unloCode": "USPIT",
                            "countryId": 2075,
                            "locationName": "Pittsburgh",
                            "subdivisionName": "Pennsylvania",
                            "countryName": "UNITED STATES",
                            "countryCode": "US"
                        },
                        "effectiveFrom": "2019-01-01",
                        "effectiveUntil": "2019-02-19",
                        "timeOfSearch": "2018-08-06T10:15:30",
                        "amountOfWeeksOut": 7
                    },
                    {
                        "origin": {
                            "locationId": 211076,
                            "unloCode": "BEANR",
                            "countryId": 1863,
                            "locationName": "Antwerpen",
                            "subdivisionName": "Antwerpen",
                            "countryName": "BELGIUM",
                            "countryCode": "BE"
                        },
                        "destination": {
                            "locationId": 305595,
                            "unloCode": "USPIT",
                            "countryId": 2075,
                            "locationName": "Pittsburgh",
                            "subdivisionName": "Pennsylvania",
                            "countryName": "UNITED STATES",
                            "countryCode": "US"
                        },
                        "effectiveFrom": "2019-01-01",
                        "effectiveUntil": "2019-02-12",
                        "timeOfSearch": "2018-08-06T10:15:30",
                        "amountOfWeeksOut": 6
                    },
                    {
                        "origin": {
                            "locationId": 211076,
                            "unloCode": "BEANR",
                            "countryId": 1863,
                            "locationName": "Antwerpen",
                            "subdivisionName": "Antwerpen",
                            "countryName": "BELGIUM",
                            "countryCode": "BE"
                        },
                        "destination": {
                            "locationId": 305595,
                            "unloCode": "USPIT",
                            "countryId": 2075,
                            "locationName": "Pittsburgh",
                            "subdivisionName": "Pennsylvania",
                            "countryName": "UNITED STATES",
                            "countryCode": "US"
                        },
                        "effectiveFrom": "2019-01-01",
                        "effectiveUntil": "2019-02-05",
                        "timeOfSearch": "2018-08-06T10:15:30",
                        "amountOfWeeksOut": 5
                    },
                    {
                        "origin": {
                            "locationId": 211076,
                            "unloCode": "BEANR",
                            "countryId": 1863,
                            "locationName": "Antwerpen",
                            "subdivisionName": "Antwerpen",
                            "countryName": "BELGIUM",
                            "countryCode": "BE"
                        },
                        "destination": {
                            "locationId": 305595,
                            "unloCode": "USPIT",
                            "countryId": 2075,
                            "locationName": "Pittsburgh",
                            "subdivisionName": "Pennsylvania",
                            "countryName": "UNITED STATES",
                            "countryCode": "US"
                        },
                        "effectiveFrom": "2019-01-01",
                        "effectiveUntil": "2019-01-29",
                        "timeOfSearch": "2018-08-06T10:15:30",
                        "amountOfWeeksOut": 4
                    }
                ]
            }
            """.trimIndent()
        }
    }

    @Test
    fun `should not have duplicate search queries`() {
        //given
        RatesFunctions.searchRates("BEANR", "USPIT",
                "2019-01-11", "2019-01-30") {
            statusCode(200)
        }
        bbRule.clockRule.tickHour()
        RatesFunctions.searchRates("BEANR", "USPIT",
                "2019-03-11", "2019-03-30") {
            statusCode(200)
        }

        //when/then
        awaitUntilAsserted {
            val searchHistory = RatesFunctions.searchHistory {
                statusCode(200)
            }
            searchHistory.toJson() shouldBe """
            {
                "globalParticipantId": 119,
                "userId": 100000,
                "queries": [
                    {
                        "origin": {
                            "locationId": 211076,
                            "unloCode": "BEANR",
                            "countryId": 1863,
                            "locationName": "Antwerpen",
                            "subdivisionName": "Antwerpen",
                            "countryName": "BELGIUM",
                            "countryCode": "BE"
                        },
                        "destination": {
                            "locationId": 305595,
                            "unloCode": "USPIT",
                            "countryId": 2075,
                            "locationName": "Pittsburgh",
                            "subdivisionName": "Pennsylvania",
                            "countryName": "UNITED STATES",
                            "countryCode": "US"
                        },
                        "effectiveFrom": "2019-03-11",
                        "effectiveUntil": "2019-03-30",
                        "timeOfSearch": "2018-08-06T11:15:30",
                        "amountOfWeeksOut": 2
                    }
                ]
            }
            """.trimIndent()
        }
    }
}