package com.inttra.mercury.rates.integrationtests.rates

import com.inttra.atlantida.utils.awaitUntilAsserted
import com.inttra.atlantida.utils.shouldBe
import com.inttra.atlantida.utils.toJson
import com.inttra.mercury.rates.integrationtests.functions.RatesFunctions
import com.inttra.mercury.rates.integrationtests.rules.RatesBBRule
import org.junit.Rule
import org.junit.Test

class SearchHistoryBBTest {
    @get:Rule
    val bbRule = RatesBBRule()

    @Test
    fun `should have search history after queries`() {
        //given
        for (counter in 1..15) {
            RatesFunctions.searchRates("BEANR", "USPIT",
                    "2019-01-${counter.toString().padStart(2, '0')}", "2019-01-30") {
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
                        "effectiveFrom": "2019-01-15",
                        "effectiveUntil": "2019-01-30",
                        "timeOfSearch": "2018-08-06T10:15:30"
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
                        "effectiveFrom": "2019-01-14",
                        "effectiveUntil": "2019-01-30",
                        "timeOfSearch": "2018-08-06T10:15:30"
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
                        "effectiveFrom": "2019-01-13",
                        "effectiveUntil": "2019-01-30",
                        "timeOfSearch": "2018-08-06T10:15:30"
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
                        "effectiveFrom": "2019-01-12",
                        "effectiveUntil": "2019-01-30",
                        "timeOfSearch": "2018-08-06T10:15:30"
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
                        "effectiveFrom": "2019-01-11",
                        "effectiveUntil": "2019-01-30",
                        "timeOfSearch": "2018-08-06T10:15:30"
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
                        "effectiveFrom": "2019-01-10",
                        "effectiveUntil": "2019-01-30",
                        "timeOfSearch": "2018-08-06T10:15:30"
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
                        "effectiveFrom": "2019-01-09",
                        "effectiveUntil": "2019-01-30",
                        "timeOfSearch": "2018-08-06T10:15:30"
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
                        "effectiveFrom": "2019-01-08",
                        "effectiveUntil": "2019-01-30",
                        "timeOfSearch": "2018-08-06T10:15:30"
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
                        "effectiveFrom": "2019-01-07",
                        "effectiveUntil": "2019-01-30",
                        "timeOfSearch": "2018-08-06T10:15:30"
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
                        "effectiveFrom": "2019-01-06",
                        "effectiveUntil": "2019-01-30",
                        "timeOfSearch": "2018-08-06T10:15:30"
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
                        "effectiveFrom": "2019-01-05",
                        "effectiveUntil": "2019-01-30",
                        "timeOfSearch": "2018-08-06T10:15:30"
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
                        "effectiveFrom": "2019-01-04",
                        "effectiveUntil": "2019-01-30",
                        "timeOfSearch": "2018-08-06T10:15:30"
                    }
                ]
            }
            """.trimIndent()
        }
    }
}