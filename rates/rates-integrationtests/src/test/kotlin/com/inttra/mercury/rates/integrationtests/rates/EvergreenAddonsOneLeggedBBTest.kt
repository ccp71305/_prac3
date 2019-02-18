package com.inttra.mercury.rates.integrationtests.rates

import com.inttra.atlantida.utils.awaitUntilAsserted
import com.inttra.atlantida.utils.shouldBe
import com.inttra.atlantida.utils.toJson
import com.inttra.mercury.rates.integrationtests.functions.RatesFunctions
import com.inttra.mercury.rates.integrationtests.functions.RatesXmlTemplates
import com.inttra.mercury.rates.integrationtests.rules.RatesBBRule
import org.junit.Rule
import org.junit.Test

/**
 * Given rates USNYC (New York) -> BEANR (Antwerp) with trade lane 618 and container 4EG0
 *             BEANR (Antwerp) -> USNYC (New York) with trade lane WA and container 22G0
 *
 * Given addons:
 *             USPIT (Pittsburgh, addon) - USNYC (New York) with trade lane 618 and container 4EG0
 *             USPIT (Pittsburgh, addon) - USNYC (New York) with trade lane WA and container 22G0
 *             BEZEE (Zeebrugge, addon) - BEANR (Antwerp) with trade lane 618 and container 4EG0
 *             BEZEE (Zeebrugge, addon) - BEANR (Antwerp) with trade lane WA and container 22G0
 *
 *    Full Combo:   USPIT -> USNYC -> BEANR -> BEZEE
 *    Left Addon:   USPIT -> USNYC -> BEANR
 *    Right Addon:  USNYC -> BEANR -> BEZEE
 *    Only rate: USNYC -> BEANR
 *
 *    Middle ports go to routing
 *    Effective date range from rate (?)
 *    Move type for Left/Right Addon
 *    TransMode - left/right trans. modes.
 */
class EvergreenAddonsOneLeggedBBTest {
    @get:Rule
    val bbRule = RatesBBRule()
    val sqsClient = bbRule.embeddedSqsRule.createSQSClient()
    val s3Client = bbRule.embeddedS3Rule.createS3Client()

    @Test
    fun `should combine left addon`() {
        //given
        val ratesFileName = "INTTRA_EGLV_201909221322.xml"
        val addonsFileName = "SEKO_EGLV_201909221789.xml"
        val ratesXml = RatesXmlTemplates.createConnectedRates()
        val addonsXml = RatesXmlTemplates.createConnectedAddons()
        ingestData(ratesFileName, ratesXml, addonsFileName, addonsXml)

        //then
        awaitUntilAsserted {
            val rates = RatesFunctions.searchRates("USPIT", "BEANR", "2018-09-01", "2018-10-01")
            rates.toJson() shouldBe """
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
                        "id": 170,
                        "name": "EVERGREEN LINE",
                        "inttraCompanyId": 842655,
                        "scac": "EGLV"
                     },
                     "origin": {
                        "locationId": 305595,
                        "unloCode": "USPIT",
                        "countryId": 2075,
                        "locationName": "Pittsburgh",
                        "subdivisionName": "Pennsylvania",
                        "countryName": "UNITED STATES",
                        "countryCode": "US"
                     },
                     "destination": {
                        "locationId": 211076,
                        "unloCode": "BEANR",
                        "countryId": 1863,
                        "locationName": "Antwerpen",
                        "subdivisionName": "Antwerpen",
                        "countryName": "BELGIUM",
                        "countryCode": "BE"
                     },
                     "portOfDischarge": {
                        "locationId": 211076,
                        "unloCode": "BEANR",
                        "countryId": 1863,
                        "locationName": "Antwerpen",
                        "subdivisionName": "Antwerpen",
                        "countryName": "BELGIUM",
                        "countryCode": "BE"
                    },
                    "portOfLoad": {
                        "locationId": 304030,
                        "unloCode": "USNYC",
                        "countryId": 2075,
                        "locationName": "New York",
                        "subdivisionName": "New York",
                        "countryName": "UNITED STATES",
                        "countryCode": "US"
                    },
                     "contractNumber": "7720006",
                     "effectiveFrom": "2018-09-01",
                     "effectiveUntil": "2018-10-01",
                     "containerType": "4EG0",
                     "containerTypeDescription": "40 High Cube Dry (4EG0)",
                     "containerDisplayCategory": "General Purpose",
                     "tradeLane": "618",
                     "tradeLaneDescription": "ASIA, E & S, AFRICA / USA, PUERTO RICO",
                     "moveType": "RAMP_TO_PORT",
                     "moveTypeDescription": "Ramp To Port",
                     "originTransportMode": "RAIL",
                     "originTransportModeCode": "Rail",
                     "routing": [
                        {
                           "locationId": 304030,
                           "unloCode": "USNYC",
                           "countryId": 2075,
                           "locationName": "New York",
                           "subdivisionName": "New York",
                           "countryName": "UNITED STATES",
                           "countryCode": "US"
                        }
                     ],
                     "transshipments": [],
                     "totalRate": {
                        "amount": 1100.0,
                        "currency": "USD"
                     },
                     "charges": [
                        {
                           "name": "Ocean Freight",
                           "code": "O.F.",
                           "cost": {
                              "amount": 1100.0,
                              "currency": "USD"
                           },
                           "rateBasis": "PER_CONTAINER",
                           "fxRate": 1.0,
                           "baseCurrencyCost": {
                              "amount": 1100.0,
                              "currency": "USD"
                           },
                           "included": false,
                           "applicable": true
                        },
                        {
                           "name": "Congestion Fee Origin",
                           "code": "CFO",
                           "cost": {
                              "amount": 31.0,
                              "currency": "USD"
                           },
                           "rateBasis": "PER_CONTAINER",
                           "fxRate": 1.0,
                           "baseCurrencyCost": {
                              "amount": 31.0,
                              "currency": "USD"
                           },
                           "included": true,
                           "applicable": true
                        }
                     ],
                     "dangerousGoodsIndicator": false,
                     "reeferDryUseIndicator": false,
                     "calculationType": "TEU",
                     "commodityCategory": "FAK",
                     "audit": {
                        "changeLog": [
                           {
                              "dateTimeUtc": "2018-08-06T10:15:30",
                              "updateTrigger": "FILE",
                              "byFilename": "INTTRA_EGLV_201909221322.xml"
                           }
                        ],
                        "metaData": {
                           "leftAddon": {
                              "addOnLocation": {
                                 "locationId": 305595,
                                 "unloCode": "USPIT",
                                 "countryId": 2075,
                                 "locationName": "Pittsburgh",
                                 "subdivisionName": "Pennsylvania",
                                 "countryName": "UNITED STATES",
                                 "countryCode": "US"
                              },
                              "portLocation": {
                                 "locationId": 304030,
                                 "unloCode": "USNYC",
                                 "countryId": 2075,
                                 "locationName": "New York",
                                 "subdivisionName": "New York",
                                 "countryName": "UNITED STATES",
                                 "countryCode": "US"
                              },
                              "containerType": "4EG0",
                              "charges": [
                                 {
                                    "name": "Congestion Fee Origin",
                                    "code": "CFO",
                                    "cost": {
                                       "amount": 31.0,
                                       "currency": "USD"
                                    },
                                    "rateBasis": "PER_CONTAINER",
                                    "fxRate": 1.0,
                                    "baseCurrencyCost": {
                                       "amount": 31.0,
                                       "currency": "USD"
                                    },
                                    "included": true,
                                    "applicable": true
                                 },
                                 {
                                    "code": "BAS",
                                    "cost": {
                                       "amount": 1000.0,
                                       "currency": "USD"
                                    },
                                    "rateBasis": "PER_CONTAINER",
                                    "fxRate": 0.0,
                                    "included": false,
                                    "applicable": true
                                 }
                              ],
                              "serviceMode": "RAMP",
                              "serviceName": "PRX",
                              "transMode": "RAIL",
                              "tradeLane": "618",
                              "tradeLaneDescription": "ASIA, E & S, AFRICA / USA, PUERTO RICO",
                              "effectiveFrom": "2018-09-01",
                              "effectiveUntil": "2019-11-01",
                              "audit": {
                                 "changeLog": [
                                    {
                                       "dateTimeUtc": "2018-08-06T10:15:30",
                                       "updateTrigger": "FILE",
                                       "byFilename": "SEKO_EGLV_201909221789.xml"
                                    }
                                 ],
                                 "createdUtc": "2018-08-06T10:15:30",
                                 "lastUpdatedUtc": "2018-08-06T10:15:30"
                              },
                              "hashKey": "9",
                              "searchHashKey": "USPIT|USNYC",
                              "searchRangeKey": "2019-11-01",
                              "hashAddonLocationKey": "USPIT",
                              "searchAddonLocationKey": "2019-11-01",
                              "version": 1
                           }
                        },
                        "createdUtc": "2018-08-06T10:15:30",
                        "lastUpdatedUtc": "2018-08-06T10:15:30"
                     },
                     "hashKey": "2",
                     "searchHashKey": "119|USNYC|BEANR",
                     "searchRangeKey": "2018-10-01",
                     "evergreenSearchHashKey": "119|USNYC|BEANR",
                     "evergreenSearchRangeKey": "2018-10-01",
                     "version": 1,
                     "amountOfTransshipments": 0
                  }
               ]
            }
            """.trimIndent()
        }
    }

    @Test
    fun `should combine right addon`() {
        //given
        val ratesFileName = "INTTRA_EGLV_201909221322.xml"
        val addonsFileName = "SEKO_EGLV_201909221789.xml"
        val ratesXml = RatesXmlTemplates.createConnectedRates()
        val addonsXml = RatesXmlTemplates.createConnectedAddons()
        ingestData(ratesFileName, ratesXml, addonsFileName, addonsXml)

        //then
        awaitUntilAsserted {
            val rates = RatesFunctions.searchRates("BEANR", "USPIT", "2018-09-01", "2018-10-01")
            rates.toJson() shouldBe """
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
                        "id": 170,
                        "name": "EVERGREEN LINE",
                        "inttraCompanyId": 842655,
                        "scac": "EGLV"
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
                        "locationId": 305595,
                        "unloCode": "USPIT",
                        "countryId": 2075,
                        "locationName": "Pittsburgh",
                        "subdivisionName": "Pennsylvania",
                        "countryName": "UNITED STATES",
                        "countryCode": "US"
                     },
                     "portOfLoad": {
                        "locationId": 211076,
                        "unloCode": "BEANR",
                        "countryId": 1863,
                        "locationName": "Antwerpen",
                        "subdivisionName": "Antwerpen",
                        "countryName": "BELGIUM",
                        "countryCode": "BE"
                    },
                    "portOfDischarge": {
                        "locationId": 304030,
                        "unloCode": "USNYC",
                        "countryId": 2075,
                        "locationName": "New York",
                        "subdivisionName": "New York",
                        "countryName": "UNITED STATES",
                        "countryCode": "US"
                    },
                     "contractNumber": "7720007",
                     "effectiveFrom": "2018-09-01",
                     "effectiveUntil": "2018-10-01",
                     "containerType": "22G0",
                     "containerTypeDescription": "20 Standard Dry (22G0)",
                     "containerDisplayCategory": "General Purpose",
                     "tradeLane": "WA",
                     "tradeLaneDescription": "WEST COAST OF SOUTH AMERICA, EAST CARIBBEAN AND CENTRAL AMERICA TO CANADA",
                     "moveType": "PORT_TO_PORT",
                     "moveTypeDescription": "Port To Port",
                     "destinationTransportMode": "RAIL",
                     "destinationTransportModeCode": "Rail",
                     "routing": [
                        {
                           "locationId": 304030,
                           "unloCode": "USNYC",
                           "countryId": 2075,
                           "locationName": "New York",
                           "subdivisionName": "New York",
                           "countryName": "UNITED STATES",
                           "countryCode": "US"
                        }
                     ],
                     "transshipments": [],
                     "totalRate": {
                        "amount": 1900.0,
                        "currency": "USD"
                     },
                     "charges": [
                        {
                           "name": "Basic Ocean Freight",
                           "code": "BAS",
                           "cost": {
                              "amount": 1900.0,
                              "currency": "USD"
                           },
                           "rateBasis": "PER_CONTAINER",
                           "fxRate": 1.0,
                           "baseCurrencyCost": {
                              "amount": 1900.0,
                              "currency": "USD"
                           },
                           "included": false,
                           "applicable": false
                        },
                        {
                           "name": "Congestion Fee Origin",
                           "code": "CFO",
                           "cost": {
                              "amount": 31.0,
                              "currency": "USD"
                           },
                           "rateBasis": "PER_CONTAINER",
                           "fxRate": 1.0,
                           "baseCurrencyCost": {
                              "amount": 31.0,
                              "currency": "USD"
                           },
                           "included": true,
                           "applicable": true
                        }
                     ],
                     "reeferDryUseIndicator": false,
                     "calculationType": "TEU",
                     "commodityCategory": "FAK",
                     "audit": {
                        "changeLog": [
                           {
                              "dateTimeUtc": "2018-08-06T10:15:30",
                              "updateTrigger": "FILE",
                              "byFilename": "INTTRA_EGLV_201909221322.xml"
                           }
                        ],
                        "metaData": {
                           "rightAddon": {
                              "addOnLocation": {
                                 "locationId": 305595,
                                 "unloCode": "USPIT",
                                 "countryId": 2075,
                                 "locationName": "Pittsburgh",
                                 "subdivisionName": "Pennsylvania",
                                 "countryName": "UNITED STATES",
                                 "countryCode": "US"
                              },
                              "portLocation": {
                                 "locationId": 304030,
                                 "unloCode": "USNYC",
                                 "countryId": 2075,
                                 "locationName": "New York",
                                 "subdivisionName": "New York",
                                 "countryName": "UNITED STATES",
                                 "countryCode": "US"
                              },
                              "containerType": "22G0",
                              "charges": [
                                 {
                                    "name": "Congestion Fee Origin",
                                    "code": "CFO",
                                    "cost": {
                                       "amount": 31.0,
                                       "currency": "USD"
                                    },
                                    "rateBasis": "PER_CONTAINER",
                                    "fxRate": 1.0,
                                    "baseCurrencyCost": {
                                       "amount": 31.0,
                                       "currency": "USD"
                                    },
                                    "included": true,
                                    "applicable": true
                                 },
                                 {
                                    "code": "BAS",
                                    "cost": {
                                       "amount": 1000.0,
                                       "currency": "USD"
                                    },
                                    "rateBasis": "PER_CONTAINER",
                                    "fxRate": 0.0,
                                    "included": false,
                                    "applicable": true
                                 }
                              ],
                              "serviceMode": "PORT",
                              "serviceName": "PRX",
                              "transMode": "RAIL",
                              "tradeLane": "wA",
                              "tradeLaneDescription": "WEST COAST OF SOUTH AMERICA, EAST CARIBBEAN AND CENTRAL AMERICA TO CANADA",
                              "effectiveFrom": "2018-09-01",
                              "effectiveUntil": "2019-11-01",
                              "audit": {
                                 "changeLog": [
                                    {
                                       "dateTimeUtc": "2018-08-06T10:15:30",
                                       "updateTrigger": "FILE",
                                       "byFilename": "SEKO_EGLV_201909221789.xml"
                                    }
                                 ],
                                 "createdUtc": "2018-08-06T10:15:30",
                                 "lastUpdatedUtc": "2018-08-06T10:15:30"
                              },
                              "hashKey": "11",
                              "searchHashKey": "USPIT|USNYC",
                              "searchRangeKey": "2019-11-01",
                              "hashAddonLocationKey": "USPIT",
                              "searchAddonLocationKey": "2019-11-01",
                              "version": 1
                           }
                        },
                        "createdUtc": "2018-08-06T10:15:30",
                        "lastUpdatedUtc": "2018-08-06T10:15:30"
                     },
                     "hashKey": "3",
                     "searchHashKey": "119|BEANR|USNYC",
                     "searchRangeKey": "2018-10-01",
                     "evergreenSearchHashKey": "119|BEANR|USNYC",
                     "evergreenSearchRangeKey": "2018-10-01",
                     "version": 1,
                     "amountOfTransshipments": 0
                  }
               ]
            }
            """.trimIndent()
        }
    }

    private fun ingestData(ratesFileName: String, ratesXml: String, addonsFileName: String, addonsXml: String) {
        val ratesNotification = createNotification(bbRule.fileStorageBucket, ratesFileName)
        val addonsNotification = createNotification(bbRule.fileStorageBucket, addonsFileName)

        //when
        s3Client.putObject(bbRule.fileStorageBucket, ratesFileName, ratesXml)
        s3Client.putObject(bbRule.fileStorageBucket, addonsFileName, addonsXml)
        sqsClient.sendMessage("queue/${bbRule.inboundQueue}", ratesNotification)
        sqsClient.sendMessage("queue/${bbRule.inboundQueue}", addonsNotification)
    }

    private fun createNotification(bucket: String, fileName: String): String {
        return """
            {
                "messageId": "f25cc753-20e1-465f-b316-6dce05b0d60b",
                "workflowId": "f0a51e53-63cf-4760-b221-6daa0713e961",
                "rootWorkflowId": "ab2c61d0-6db5-494c-8971-6f9927d9412b",
                "parentWorkflowId": "ab2c61d0-6db5-494c-8971-6f9927d9412b",
                "bucket": "$bucket",
                "fileName": "$fileName",
                "component": "router",
                "exitStatus": "success",
                "timestamp": "2018-09-10 09:59:10.33",
                "projections": {
                    "pickupFileName": "$fileName",
                    "formatId": "128",
                    "mftId": "CA2000",
                    "s3EventCreationTime": "2018-09-10 09:59:08.94",
                    "dispatcherStartRunTime": "2018-09-10 09:59:09.07",
                    "contextCode": "publishRate",
                    "integrationProfileId": "2",
                    "fileType": "Rates_v1",
                    "integrationProfileFormatId": "365"
                }
            }
        """.trimIndent()
    }
}