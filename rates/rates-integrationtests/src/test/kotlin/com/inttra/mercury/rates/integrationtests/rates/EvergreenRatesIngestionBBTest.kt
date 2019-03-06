package com.inttra.mercury.rates.integrationtests.rates

import com.inttra.atlantida.utils.awaitUntilAsserted
import com.inttra.atlantida.utils.shouldBe
import com.inttra.atlantida.utils.toJson
import com.inttra.mercury.rates.integrationtests.functions.RatesFunctions
import com.inttra.mercury.rates.integrationtests.functions.RatesXmlTemplates
import com.inttra.mercury.rates.integrationtests.rules.RatesBBRule
import org.junit.Rule
import org.junit.Test

class EvergreenRatesIngestionBBTest {
    @get:Rule
    val bbRule = RatesBBRule()
    val sqsClient = bbRule.embeddedSqsRule.createSQSClient()
    val s3Client = bbRule.embeddedS3Rule.createS3Client()

    @Test
    fun `should ingest evergreen rate with replaced tradelane name`() {
        //given
        val fileName = "INTTRA_EGLV_201909221322.xml"
        val ratesXml = RatesXmlTemplates.createRates(scacCode = "EGLV", tradeLane = "603")
        val notification = createNotification(bbRule.fileStorageBucket, fileName)

        //when
        s3Client.putObject(bbRule.fileStorageBucket, fileName, ratesXml)
        sqsClient.sendMessage("queue/${bbRule.inboundQueue}", notification)

        //then
        awaitUntilAsserted {
            val rates = RatesFunctions.searchRates("BEANR", "USNYC", "2018-07-01", "2018-09-30")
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
                            "locationId": 304030,
                            "unloCode": "USNYC",
                            "countryId": 2075,
                            "locationName": "New York",
                            "subdivisionName": "New York",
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
                        "contractNumber": "12345",
                        "effectiveFrom": "2018-01-01",
                        "effectiveUntil": "2018-12-31",
                        "containerType": "22G0",
                        "containerTypeDescription": "20 Standard Dry",
                        "containerDisplayCategory":"General Purpose",
                        "serviceName": "TA1",
                        "tradeLane": "603",
                        "tradeLaneDescription": "USA, PUERTO RICO TO FAR EAST & I.S.C.",
                        "moveType": "PORT_TO_PORT",
                        "moveTypeDescription": "Port To Port",
                        "transitTimeInDays": 21,
                        "routing": [],
                        "transshipments": [],
                        "totalRate": {
                            "amount": 2374.381377009391,
                            "currency": "USD"
                        },
                        "charges": [
                            {
                                "name": "Base Ocean Freight",
                                "code": "BAS",
                                "cost": {
                                    "amount": 2000.0,
                                    "currency": "USD"
                                },
                                "rateBasis": "PER_CONTAINER",
                                "fxRate": 1.0,
                                "baseCurrencyCost": {
                                    "amount": 2000.0,
                                    "currency": "USD"
                                },
                                "included": false,
                                "applicable": true
                            },
                            {
                                "name": "Bunker Charge",
                                "code": "BUC",
                                "cost": {
                                    "amount": 320.0,
                                    "currency": "EUR"
                                },
                                "rateBasis": "PER_CONTAINER",
                                "fxRate": 1.1699418031543471,
                                "baseCurrencyCost": {
                                    "amount": 374.3813770093911,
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
                        "comments": "string",
                        "audit": {
                            "changeLog": [
                                {
                                    "dateTimeUtc": "2018-08-06T10:15:30",
                                    "updateTrigger": "FILE",
                                    "byFilename": "INTTRA_EGLV_201909221322.xml"
                                }
                            ],
                            "metaData":{},
                            "createdUtc": "2018-08-06T10:15:30",
                            "lastUpdatedUtc": "2018-08-06T10:15:30"
                        },
                        "hashKey": "2",
                        "searchHashKey": "119|BEANR|USNYC",
                        "searchRangeKey": "2018-12-31",
                        "evergreenSearchHashKey":"119|BEANR|USNYC",
                        "evergreenSearchRangeKey":"2018-12-31",
                        "version":1,"routing":[],
                        "amountOfTransshipments":0
                    }
                ]
            }
            """.trimIndent()
        }
    }

    @Test
    fun `should ingest evergreen xml correctly`() {
        //given
        val fileName = "INTTRA_EGLV_201909221322.xml"
        val ratesXml = RatesXmlTemplates.createRates()
        val notification = createNotification(bbRule.fileStorageBucket, fileName)

        //when
        s3Client.putObject(bbRule.fileStorageBucket, fileName, ratesXml)
        sqsClient.sendMessage("queue/${bbRule.inboundQueue}", notification)

        //then
        awaitUntilAsserted {
            val rates = RatesFunctions.searchRates("BEANR", "USNYC", "2018-07-01", "2018-09-30")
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
                        "contractNumber": "12345",
                        "effectiveFrom": "2018-01-01",
                        "effectiveUntil": "2018-12-31",
                        "containerType": "22G0",
                        "containerTypeDescription": "20 Standard Dry",
                        "containerDisplayCategory":"General Purpose",
                        "serviceName": "TA1",
                        "tradeLane":"EU-NA",
                        "tradeLaneDescription":"EU-NA",
                        "moveType": "PORT_TO_PORT",
                        "moveTypeDescription": "Port To Port",
                        "transitTimeInDays": 21,
                        "routing": [],
                        "transshipments": [],
                        "totalRate": {
                            "amount": 2374.381377009391,
                            "currency": "USD"
                        },
                        "charges": [
                            {
                                "name": "Base Ocean Freight",
                                "code": "BAS",
                                "cost": {
                                    "amount": 2000.0,
                                    "currency": "USD"
                                },
                                "rateBasis": "PER_CONTAINER",
                                "fxRate": 1.0,
                                "baseCurrencyCost": {
                                    "amount": 2000.0,
                                    "currency": "USD"
                                },
                                "included": false,
                                "applicable": true
                            },
                            {
                                "name": "Bunker Charge",
                                "code": "BUC",
                                "cost": {
                                    "amount": 320.0,
                                    "currency": "EUR"
                                },
                                "rateBasis": "PER_CONTAINER",
                                "fxRate": 1.1699418031543471,
                                "baseCurrencyCost": {
                                    "amount": 374.3813770093911,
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
                        "comments": "string",
                        "audit": {
                            "changeLog": [
                                {
                                    "dateTimeUtc": "2018-08-06T10:15:30",
                                    "updateTrigger": "FILE",
                                    "byFilename": "INTTRA_EGLV_201909221322.xml"
                                }
                            ],
                            "metaData":{},
                            "createdUtc": "2018-08-06T10:15:30",
                            "lastUpdatedUtc": "2018-08-06T10:15:30"
                        },
                        "hashKey": "2",
                        "searchHashKey": "119|BEANR|USNYC",
                        "searchRangeKey": "2018-12-31",
                        "version": 1,
                        "amountOfTransshipments": 0
                    }
                ]
            }
            """.trimIndent()
        }
    }

    @Test
    fun `should ingest evergreen rate with routing details`() {
        //given
        val fileName = "INTTRA_EGLV_201909221322.xml"
        val ratesXml = RatesXmlTemplates.createRates(from = "BEZEE", portOfLoad = "BEANR", portOfDischarge = "USNYC", to = "USPIT")
        val notification = createNotification(bbRule.fileStorageBucket, fileName)

        //when
        s3Client.putObject(bbRule.fileStorageBucket, fileName, ratesXml)
        sqsClient.sendMessage("queue/${bbRule.inboundQueue}", notification)

        //then
        awaitUntilAsserted {
            val rates = RatesFunctions.searchRates("BEZEE", "USPIT", "2018-07-01", "2018-09-30")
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
                            "id": 125,
                            "name": "MSC",
                            "inttraCompanyId": 800541,
                            "scac": "MSCU"
                        },
                        "origin": {
                            "locationId": 211076,
                            "unloCode": "BEZEE",
                            "countryId": 1863,
                            "locationName": "Zeebrugge",
                            "subdivisionName": "Zeebrugge",
                            "countryName": "Belgium",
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
                        "contractNumber": "12345",
                        "effectiveFrom": "2018-01-01",
                        "effectiveUntil": "2018-12-31",
                        "containerType": "22G0",
                        "containerTypeDescription": "20 Standard Dry",
                        "containerDisplayCategory": "General Purpose",
                        "serviceName": "TA1",
                        "tradeLane": "EU-NA",
                        "tradeLaneDescription": "EU-NA",
                        "moveType": "PORT_TO_PORT",
                        "moveTypeDescription": "Port To Port",
                        "transitTimeInDays": 21,
                        "routing": [
                            {
                                "locationId": 211076,
                                "unloCode": "BEANR",
                                "countryId": 1863,
                                "locationName": "Antwerpen",
                                "subdivisionName": "Antwerpen",
                                "countryName": "BELGIUM",
                                "countryCode": "BE"
                            },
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
                            "amount": 2374.381377009391,
                            "currency": "USD"
                        },
                        "charges": [
                            {
                                "name": "Base Ocean Freight",
                                "code": "BAS",
                                "cost": {
                                    "amount": 2000.0,
                                    "currency": "USD"
                                },
                                "rateBasis": "PER_CONTAINER",
                                "fxRate": 1.0,
                                "baseCurrencyCost": {
                                    "amount": 2000.0,
                                    "currency": "USD"
                                },
                                "applicable": true,
                                "included": false
                            },
                            {
                                "name": "Bunker Charge",
                                "code": "BUC",
                                "cost": {
                                    "amount": 320.0,
                                    "currency": "EUR"
                                },
                                "rateBasis": "PER_CONTAINER",
                                "fxRate": 1.1699418031543472,
                                "baseCurrencyCost": {
                                    "amount": 374.3813770093911,
                                    "currency": "USD"
                                },
                                "applicable": true,
                                "included": false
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
                        "comments": "string",
                        "audit": {
                            "changeLog": [
                                {
                                    "dateTimeUtc": "2018-08-06T10:15:30",
                                    "updateTrigger": "FILE",
                                    "byFilename": "INTTRA_EGLV_201909221322.xml"
                                }
                            ],
                            "metaData": {},
                            "lastUpdatedUtc": "2018-08-06T10:15:30",
                            "createdUtc": "2018-08-06T10:15:30"
                        },
                        "hashKey": "2",
                        "searchHashKey": "119|BEZEE|USPIT",
                        "searchRangeKey": "2018-12-31",
                        "version": 1,
                        "amountOfTransshipments": 0
                    }
                ]
            }
            """.trimIndent()
        }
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