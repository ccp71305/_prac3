package com.inttra.mercury.rates.integrationtests.rates

import com.inttra.atlantida.utils.fromJson
import com.inttra.atlantida.utils.shouldBe
import com.inttra.atlantida.utils.toJson
import com.inttra.mercury.rates.commons.api.v1.Rates
import com.inttra.mercury.rates.integrationtests.functions.RatesFunctions
import com.inttra.mercury.rates.integrationtests.rules.RatesAPIBBRule
import org.junit.Rule
import org.junit.Test

class SearchApiBBTest {
    @get:Rule
    val bbRule = RatesAPIBBRule()

    @Test
    fun `should save rates from json and find rates`() {
        //given
        val rates = createRate()
        RatesFunctions.importJsonRate(rates) {
            statusCode(200)
        }

        //when
        val searchResults = RatesFunctions.searchRates("BEANR", "USNYC", "2018-03-27", "2018-04-13")

        //then
        searchResults.toJson() shouldBe """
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
              "portOfLoad": {
                "locationId": 211076,
                "unloCode": "BEANR",
                "countryId": 1863,
                "locationName": "Antwerpen",
                "subdivisionName": "Antwerpen",
                "countryName": "BELGIUM",
                "countryCode":"BE"
              },
              "portOfDischarge": {
                "locationId": 304030,
                "unloCode": "USNYC",
                "countryId": 2075,
                "locationName": "New York",
                "subdivisionName": "New York",
                "countryName": "UNITED STATES",
                "countryCode":"US"
              },
              "contractNumber":"string",
              "effectiveFrom": "2018-03-26",
              "effectiveUntil": "2018-03-28",
              "containerType": "22G0",
              "containerTypeDescription":"20 Standard Dry (22G0)",
              "containerDisplayCategory":"General Purpose",
              "serviceName": "string",
              "tradeLane":"string",
              "tradeLaneDescription":"string",
              "moveType": "PORT_TO_PORT",
              "moveTypeDescription":"Port To Port",
              "routing": [],
              "totalRate": {
                "amount": 1169.941803154347,
                "currency": "USD"
              },
              "charges": [
                {
                  "name": "Base Ocean Freight",
                  "code": "BAS",
                  "cost": {
                    "amount": 1000.0,
                    "currency": "EUR"
                  },
                  "rateBasis": "PER_CONTAINER",
                  "fxRate": 1.1699418031543471,
                  "baseCurrencyCost": {
                    "amount": 1169.941803154347,
                    "currency": "USD"
                  },
                  "included": true,
                  "applicable": true
                }
              ],
              "dangerousGoodsIndicator": true,
              "reeferDryUseIndicator": true,
              "calculationType": "UNITARY",
              "commodityCategory": "FAK",
              "nacCustomer": {
                "name": "string",
                "alias":"string",
                "inttraCompanyId": 0
              },
              "includedCommodities": [
                "Wool"
              ],
              "excludedCommodities": [
                "Nuclear Parts"
              ],
              "comments": "string",
              "hashKey": "0",
              "searchHashKey": "119|BEANR|USNYC",
              "searchRangeKey": "2018-03-28",
              "version": 1,
              "amountOfTransshipments":0,
              "transshipments":[],
              "audit": {
                "changeLog": [
                    {
                        "dateTimeUtc": "2018-08-06T10:15:30",
                        "updateTrigger": "API_REQUEST",
                        "byRateOwner": 119
                    }
                ],
                "metaData":{},
                "createdUtc": "2018-08-06T10:15:30",
                "lastUpdatedUtc": "2018-08-06T10:15:30"
              }
            }
          ]
        }
        """
    }

    private fun createRate(from: String = "BEANR", to: String = "USNYC"): Rates {
        return """{
          "rateItem": [
            {
              "contractNumber": "string",
              "amendmentVersion": "string",
              "effectiveFrom": "2018-03-26",
              "effectiveUntil": "2018-03-28",
              "carrier": {
                "scac": "MSCU"
              },
              "rateOwner": {
                "name": "INTTRA"
              },
              "serviceName": "string",
              "tradeLaneName": "string",
              "serviceMode": "PORT_TO_PORT",
              "locationFrom": {
                "unlocode": "$from"
              },
              "locationTo": {
                "unlocode": "$to"
              },
              "charges": {
                "item": [
                  {
                    "name": "Base Ocean Freight",
                    "code": "BAS",
                    "cost": 1000,
                    "currencyCode": "EUR",
                    "rateBasis": "PER_CONTAINER",
                    "isIncluded": true,
                    "isApplicable": true
                  }
                ]
              },
              "containerType": "22G0",
              "commodityCategory": {
                "commodityCategoryKind": "FAK",
                "includedCommodities": {
                  "commodity": [
                    "Wool"
                  ]
                },
                "excludedCommodities": {
                  "commodity": [
                    "Nuclear Parts"
                  ]
                }
              },
              "dangerousGoodsIndicator": true,
              "reeferDryUseIndicator": true,
              "calculationType": "UNITARY",
              "comments": "string",
              "naccustomer": {
                "name": "string",
                "inttraCompanyId": 0,
                "alias": "string",
                "scac": "string"
              }
            }
          ]
        }""".fromJson(Rates::class.java)
    }
}