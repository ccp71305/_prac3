package com.inttra.mercury.rates.integrationtests.rates

import com.inttra.mercury.rates.integrationtests.BlackBoxRule
import com.inttra.mercury.rates.integrationtests.functions.RatesFunctions
import com.inttra.mercury.rates.integrationtests.functions.RatesXmlTemplates
import com.inttra.mercury.rates.integrationtests.functions.shouldBe
import com.inttra.mercury.rates.integrationtests.functions.toJson
import io.restassured.RestAssured
import io.restassured.http.ContentType
import io.restassured.parsing.Parser
import lombok.`val`
import org.assertj.core.api.Assertions.assertThat
import org.junit.Before
import org.junit.Rule
import org.junit.Test

class RateShorteningOverlapUpdateBBTest {
    @get:Rule
    val bbRule = BlackBoxRule()

    @Before
    fun setUp() {
        RestAssured.baseURI = bbRule.applicationUrl()
        RestAssured.defaultParser = Parser.JSON
    }

    @Test
    fun `should handle shortening overlapping`() {
        //given
        val xmlRate1 = RatesXmlTemplates.createRates(from = "BEANR", to = "USNYC",
                effectiveFrom = "2018-09-01", effectiveUntil = "2018-09-30",
                comments = "Comment #1",
                baseRate = 1000, chargeCost = 400)
        RatesFunctions.importXmlRate(xmlRate1) {
            contentType(ContentType.XML)
            statusCode(200)
        }

        val xmlRate2 = RatesXmlTemplates.createRates(from = "BEANR", to = "USNYC",
                effectiveFrom = "2018-09-15", effectiveUntil = "2018-10-15",
                comments = "Comment #2",
                baseRate = 1200, chargeCost = 500)
        RatesFunctions.importXmlRate(xmlRate2) {
            contentType(ContentType.XML)
            statusCode(200)
        }

        //when
        val searchRates = RatesFunctions.searchRates("BEANR", "USNYC", "2018-09-01", "2018-10-30")

        //then
        assertThat(searchRates.rates).hasSize(2)
        assertThat(searchRates.rates.first().effectiveFrom).isEqualTo("2018-09-01")
        assertThat(searchRates.rates.first().effectiveUntil).isEqualTo("2018-09-14")
        assertThat(searchRates.rates.last().effectiveFrom).isEqualTo("2018-09-15")
        assertThat(searchRates.rates.last().effectiveUntil).isEqualTo("2018-10-15")

        searchRates.toJson() shouldBe """
            {
              "rates": [
                {
                  "rateOwner": {
                    "id": 119,
                    "globalParentId": 119,
                    "name": "INTTRA",
                    "inttraCompanyId": 1000
                  },
                  "carrier": {
                    "id": 125,
                    "name": "MSC",
                    "inttraCompanyId": 800541,
                    "scac": "MSCU"
                  },
                  "origin": {
                    "locationId": 211076,
                    "unloCode": "BEANR",
                    "countryId": 1863,
                    "locationName": "Antwerpen",
                    "subdivisionName": "Antwerpen",
                    "countryName": "BELGIUM",
                    "countryCode":"BE"
                  },
                  "destination": {
                    "locationId": 304030,
                    "unloCode": "USNYC",
                    "countryId": 2075,
                    "locationName": "New York",
                    "subdivisionName": "New York",
                    "countryName": "UNITED STATES",
                    "countryCode":"US"
                  },
                  "effectiveFrom": "2018-09-01",
                  "effectiveUntil": "2018-09-14",
                  "containerType": "22G0",
                  "containerTypeDescription": "20 Standard Dry (22G0)",
                  "serviceId": 0,
                  "serviceName": "TA1",
                  "moveType": "PORT_TO_PORT",
                  "moveTypeDescription":"Port To Port",
                  "transitTimeInDays": 21,
                  "transshipments": [],
                  "totalRate": {
                    "amount": 1467.97672128,
                    "currency": "USD"
                  },
                  "charges": [
                    {
                      "name": "Base Ocean Freight",
                      "code": "BAS",
                      "cost": {
                        "amount": 1000.0,
                        "currency": "USD"
                      },
                      "rateBasis":"PER_CONTAINER",
                      "fxRate": 1.0,
                      "baseCurrencyCost": {
                        "amount": 1000.0,
                        "currency": "USD"
                      },
                      "included": false,
                      "applicable": true
                    },
                    {
                      "name": "Bunker Charge",
                      "code": "BUC",
                      "cost": {
                        "amount": 400.0,
                        "currency": "EUR"
                      },
                      "rateBasis":"PER_CONTAINER",
                      "fxRate": 1.1699418032,
                      "baseCurrencyCost": {
                        "amount": 467.97672128,
                        "currency": "USD"
                      },
                      "included": false,
                      "applicable": true
                    }
                  ],
                  "dangerousGoodsIndicator": false,
                  "reeferDryUseIndicator": false,
                  "calculationType": "FIXED",
                  "commodityCategory": "FAK",
                  "nacCustomer": {
                    "name": "Siemex Solutions HQ"
                  },
                  "includedCommodities": [
                    "Boats",
                    "Clay",
                    "Cotton"
                  ],
                  "excludedCommodities": [
                    "Hazardous Fertilizers"
                  ],
                  "comments": "Comment #1",
                  "hashKey": "000",
                  "searchHashKey": "119|BEANR|USNYC",
                  "searchRangeKey": "2018-09-14",
                  "version": 2,
                  "amountOfTransshipments": 0,
                  "audit": {
                    "changeLog": [
                        {
                            "dateTimeUtc": "2018-08-06T10:15:30",
                            "updateTrigger": "API_REQUEST",
                            "byRateOwner": 119
                        },
                        {
                            "dateTimeUtc": "2018-08-06T10:15:30",
                            "updateTrigger": "API_REQUEST",
                            "byRateOwner": 119
                        }
                    ],
                    "lastUpdatedUtc": "2018-08-06T10:15:30",
                    "createdUtc": "2018-08-06T10:15:30"
                  }
                },
                {
                  "rateOwner": {
                    "id": 119,
                    "globalParentId": 119,
                    "name": "INTTRA",
                    "inttraCompanyId": 1000
                  },
                  "carrier": {
                    "id": 125,
                    "name": "MSC",
                    "inttraCompanyId": 800541,
                    "scac": "MSCU"
                  },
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
                    "locationId": 304030,
                    "unloCode": "USNYC",
                    "countryId": 2075,
                    "locationName": "New York",
                    "subdivisionName": "New York",
                    "countryName": "UNITED STATES",
                    "countryCode": "US"
                  },
                  "effectiveFrom": "2018-09-15",
                  "effectiveUntil": "2018-10-15",
                  "containerType": "22G0",
                  "containerTypeDescription": "20 Standard Dry (22G0)",
                  "serviceId": 0,
                  "serviceName": "TA1",
                  "moveType": "PORT_TO_PORT",
                  "moveTypeDescription":"Port To Port",
                  "transitTimeInDays": 21,
                  "transshipments": [],
                  "totalRate": {
                    "amount": 1784.9709016,
                    "currency": "USD"
                  },
                  "charges": [
                    {
                      "name": "Base Ocean Freight",
                      "code": "BAS",
                      "cost": {
                        "amount": 1200.0,
                        "currency": "USD"
                      },
                      "rateBasis":"PER_CONTAINER",
                      "fxRate": 1.0,
                      "baseCurrencyCost": {
                        "amount": 1200.0,
                        "currency": "USD"
                      },
                      "included": false,
                      "applicable": true
                    },
                    {
                      "name": "Bunker Charge",
                      "code": "BUC",
                      "cost": {
                        "amount": 500.0,
                        "currency": "EUR"
                      },
                      "rateBasis":"PER_CONTAINER",
                      "fxRate": 1.1699418032,
                      "baseCurrencyCost": {
                        "amount": 584.9709015999999,
                        "currency": "USD"
                      },
                      "included": false,
                      "applicable": true
                    }
                  ],
                  "dangerousGoodsIndicator": false,
                  "reeferDryUseIndicator": false,
                  "calculationType": "FIXED",
                  "commodityCategory": "FAK",
                  "nacCustomer": {
                    "name": "Siemex Solutions HQ"
                  },
                  "includedCommodities": [
                    "Boats",
                    "Clay",
                    "Cotton"
                  ],
                  "excludedCommodities": [
                    "Hazardous Fertilizers"
                  ],
                  "comments": "Comment #2",
                  "hashKey": "001",
                  "searchHashKey": "119|BEANR|USNYC",
                  "searchRangeKey": "2018-10-15",
                  "version": 1,
                  "amountOfTransshipments": 0,
                  "audit": {
                    "changeLog": [
                        {
                            "dateTimeUtc": "2018-08-06T10:15:30",
                            "updateTrigger": "API_REQUEST",
                            "byRateOwner": 119
                        }
                    ],
                    "createdUtc": "2018-08-06T10:15:30",
                    "lastUpdatedUtc": "2018-08-06T10:15:30"
                  }
                }
              ]
            }
        """
    }
}
