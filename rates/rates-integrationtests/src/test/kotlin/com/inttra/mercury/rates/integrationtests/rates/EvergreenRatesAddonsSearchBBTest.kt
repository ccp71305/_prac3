package com.inttra.mercury.rates.integrationtests.rates

import com.inttra.mercury.rates.integrationtests.functions.RatesFunctions
import com.inttra.mercury.rates.integrationtests.functions.RatesXmlTemplates
import com.inttra.mercury.rates.integrationtests.rules.RatesBBRule
import com.inttra.mercury.rates.integrationtests.utils.S3ClientFactory
import com.inttra.mercury.rates.integrationtests.utils.SQSClientFactory
import com.inttra.mercury.rates.integrationtests.utils.awaitUntilAsserted
import com.inttra.mercury.rates.integrationtests.utils.shouldBe
import com.inttra.mercury.rates.integrationtests.utils.toJson
import org.junit.Rule
import org.junit.Test

class EvergreenRatesAddonsSearchBBTest {
    @get:Rule
    val bbRule = RatesBBRule()
    val sqsClient = SQSClientFactory().create(bbRule.configuration.sqs.port)
    val s3Client = S3ClientFactory().create(bbRule.configuration.s3.port)

    @Test
    fun `should return correctly combined rate with addons`() {
        //given
        val ratesFileName = "INTTRA_EGLV_201909221322.xml"
        val addonsFileName = "SEKO_EGLV_201909221789.xml"
        val ratesXml = RatesXmlTemplates.createConnectedRates()
        val addonsXml = RatesXmlTemplates.createConnectedAddons()
        val ratesNtification = createNotification(bbRule.configuration.s3.bucket, ratesFileName)
        val addonsNotification = createNotification(bbRule.configuration.s3.bucket, addonsFileName)

        //when
        s3Client.putObject(bbRule.configuration.s3.bucket, ratesFileName, ratesXml)
        s3Client.putObject(bbRule.configuration.s3.bucket, addonsFileName, addonsXml)
        sqsClient.sendMessage("queue/${bbRule.configuration.sqs.inboundQueueName}", ratesNtification)
        sqsClient.sendMessage("queue/${bbRule.configuration.sqs.inboundQueueName}", addonsNotification)

        //then
        awaitUntilAsserted {
            val rates = RatesFunctions.searchRates("AEFJR", "DZSKI", "2018-09-01", "2018-10-01")
            rates.toJson() shouldBe """
            {
               "rates":[
                  {
                     "rateOwner":{
                        "id":119,
                        "globalParentId":119,
                        "name":"INTTRA",
                        "inttraCompanyId":1000
                     },
                     "carrier":{
                        "id":170,
                        "name":"EVERGREEN LINE",
                        "inttraCompanyId":842655,
                        "scac":"EGLV"
                     },
                     "origin":{
                        "locationId":0,
                        "unloCode":"AEFJR",
                        "countryId":0
                     },
                     "destination":{
                        "locationId":0,
                        "unloCode":"DZSKI",
                        "countryId":0
                     },
                     "contractNumber":"7720008",
                     "effectiveFrom":"2018-09-01",
                     "effectiveUntil":"2018-10-01",
                     "containerType":"4EG0",
                     "containerTypeDescription":"40 High Cube Dry (4EG0)",
                     "containerDisplayCategory":"General Purpose",
                     "serviceId":0,
                     "tradeLane":"NA-EU",
                     "tradeLaneDescription":"NA-EU",
                     "moveType":"PORT_TO_RAMP",
                     "moveTypeDescription":"Port To Ramp",
                     "transshipments":[

                     ],
                     "charges":[
                        {
                           "name":"Basic Ocean Freight",
                           "code":"BAS",
                           "cost":{
                              "amount":850.0,
                              "currency":"USD"
                           },
                           "rateBasis":"PER_CONTAINER",
                           "fxRate":0.0,
                           "included":false,
                           "applicable":false
                        },
                        {
                           "name":"Congestion Fee Origin",
                           "code":"CFO",
                           "cost":{
                              "amount":310.0,
                              "currency":"USD"
                           },
                           "rateBasis":"PER_CONTAINER",
                           "fxRate":0.0,
                           "included":false,
                           "applicable":true
                        },
                        {
                           "name":"Peak Season Surcharge",
                           "code":"PSS",
                           "cost":{
                              "amount":250.0,
                              "currency":"USD"
                           },
                           "rateBasis":"PER_CONTAINER",
                           "fxRate":0.0,
                           "included":false,
                           "applicable":true
                        },
                        {
                           "name":"Congestion Fee Origin",
                           "code":"CFO",
                           "cost":{
                              "amount":310.0,
                              "currency":"USD"
                           },
                           "rateBasis":"PER_CONTAINER",
                           "fxRate":0.0,
                           "included":true,
                           "applicable":true
                        },
                        {
                           "name":"Congestion Fee Origin",
                           "code":"CFO",
                           "cost":{
                              "amount":310.0,
                              "currency":"USD"
                           },
                           "rateBasis":"PER_CONTAINER",
                           "fxRate":0.0,
                           "included":true,
                           "applicable":true
                        },
                        {
                           "name":"Peak Season Surcharge",
                           "code":"PSS",
                           "cost":{
                              "amount":250.0,
                              "currency":"USD"
                           },
                           "rateBasis":"PER_CONTAINER",
                           "fxRate":0.0,
                           "included":true,
                           "applicable":true
                        }
                     ],
                     "calculationType":"TEU",
                     "commodityCategory":"FAK",
                     "audit":{
                        "changeLog":[
                           {
                              "dateTimeUtc":"2018-08-06T10:15:30",
                              "updateTrigger":"FILE",
                              "byFilename":"INTTRA_EGLV_201909221322.xml"
                           }
                        ],
                        "lastUpdatedUtc":"2018-08-06T10:15:30",
                        "createdUtc":"2018-08-06T10:15:30"
                     },
                     "hashKey":"004",
                     "searchHashKey":"119|BDCGP|CATOR",
                     "searchRangeKey":"2018-10-01",
                     "evergreenSearchHashKey":"119|BDCGP|CATOR",
                     "evergreenSearchRangeKey":"2018-10-01",
                     "version":1,
                     "amountOfTransshipments":0
                  }
               ]
            }
            """.trimIndent()
        }
    }

    @Test
    fun `should return correctly two combined rates`() {
        //given
        val ratesFileName = "INTTRA_EGLV_201909221322.xml"
        val addonsFileName = "SEKO_EGLV_201909221789.xml"
        val ratesXml = RatesXmlTemplates.createConnectedRates()
        val addonsXml = RatesXmlTemplates.createConnectedAddons()
        val ratesNtification = createNotification(bbRule.configuration.s3.bucket, ratesFileName)
        val addonsNotification = createNotification(bbRule.configuration.s3.bucket, addonsFileName)

        //when
        s3Client.putObject(bbRule.configuration.s3.bucket, ratesFileName, ratesXml)
        s3Client.putObject(bbRule.configuration.s3.bucket, addonsFileName, addonsXml)
        sqsClient.sendMessage("queue/${bbRule.configuration.sqs.inboundQueueName}", ratesNtification)
        sqsClient.sendMessage("queue/${bbRule.configuration.sqs.inboundQueueName}", addonsNotification)

        //then
        awaitUntilAsserted {
            val rates = RatesFunctions.searchRates("AEFJR", "DZBOU", "2018-09-01", "2018-10-01")
            rates.toJson() shouldBe """
            {
               "rates":[
                  {
                     "rateOwner":{
                        "id":119,
                        "globalParentId":119,
                        "name":"INTTRA",
                        "inttraCompanyId":1000
                     },
                     "carrier":{
                        "id":170,
                        "name":"EVERGREEN LINE",
                        "inttraCompanyId":842655,
                        "scac":"EGLV"
                     },
                     "origin":{
                        "locationId":0,
                        "unloCode":"AEFJR",
                        "countryId":0
                     },
                     "destination":{
                        "locationId":0,
                        "unloCode":"DZBOU",
                        "countryId":0
                     },
                     "contractNumber":"7720007",
                     "effectiveFrom":"2018-09-01",
                     "effectiveUntil":"2018-10-01",
                     "containerType":"4EG0",
                     "containerTypeDescription":"40 High Cube Dry (4EG0)",
                     "containerDisplayCategory":"General Purpose",
                     "serviceId":0,
                     "tradeLane":"NA-EU",
                     "tradeLaneDescription":"NA-EU",
                     "moveType":"PORT_TO_RAMP",
                     "moveTypeDescription":"Port To Ramp",
                     "transshipments":[

                     ],
                     "charges":[
                        {
                           "name":"Basic Ocean Freight",
                           "code":"BAS",
                           "cost":{
                              "amount":900.0,
                              "currency":"USD"
                           },
                           "rateBasis":"PER_CONTAINER",
                           "fxRate":0.0,
                           "included":false,
                           "applicable":false
                        },
                        {
                           "name":"Documentation Fee Origin",
                           "code":"ODF",
                           "cost":{
                              "amount":0.0,
                              "currency":"USD"
                           },
                           "rateBasis":"PER_CONTAINER",
                           "fxRate":0.0,
                           "included":true,
                           "applicable":false
                        },
                        {
                           "name":"Peak Season Surcharge",
                           "code":"PSS",
                           "cost":{
                              "amount":250.0,
                              "currency":"USD"
                           },
                           "rateBasis":"PER_CONTAINER",
                           "fxRate":0.0,
                           "included":false,
                           "applicable":true
                        },
                        {
                           "name":"Congestion Fee Origin",
                           "code":"CFO",
                           "cost":{
                              "amount":310.0,
                              "currency":"USD"
                           },
                           "rateBasis":"PER_CONTAINER",
                           "fxRate":0.0,
                           "included":true,
                           "applicable":true
                        },
                        {
                           "name":"Peak Season Surcharge",
                           "code":"PSS",
                           "cost":{
                              "amount":250.0,
                              "currency":"USD"
                           },
                           "rateBasis":"PER_CONTAINER",
                           "fxRate":0.0,
                           "included":true,
                           "applicable":true
                        }
                     ],
                     "reeferDryUseIndicator":false,
                     "calculationType":"TEU",
                     "commodityCategory":"FAK",
                     "audit":{
                        "changeLog":[
                           {
                              "dateTimeUtc":"2018-08-06T10:15:30",
                              "updateTrigger":"FILE",
                              "byFilename":"INTTRA_EGLV_201909221322.xml"
                           }
                        ],
                        "lastUpdatedUtc":"2018-08-06T10:15:30",
                        "createdUtc":"2018-08-06T10:15:30"
                     },
                     "hashKey":"003",
                     "searchHashKey":"119|BDCGP|CAPRG",
                     "searchRangeKey":"2018-10-01",
                     "evergreenSearchHashKey":"119|BDCGP|CAPRG",
                     "evergreenSearchRangeKey":"2018-10-01",
                     "version":1,
                     "amountOfTransshipments":0
                  },
                  {
                     "rateOwner":{
                        "id":119,
                        "globalParentId":119,
                        "name":"INTTRA",
                        "inttraCompanyId":1000
                     },
                     "carrier":{
                        "id":170,
                        "name":"EVERGREEN LINE",
                        "inttraCompanyId":842655,
                        "scac":"EGLV"
                     },
                     "origin":{
                        "locationId":0,
                        "unloCode":"AEFJR",
                        "countryId":0
                     },
                     "destination":{
                        "locationId":0,
                        "unloCode":"DZBOU",
                        "countryId":0
                     },
                     "contractNumber":"7720006",
                     "effectiveFrom":"2018-09-01",
                     "effectiveUntil":"2018-10-01",
                     "containerType":"4EG0",
                     "containerTypeDescription":"40 High Cube Dry (4EG0)",
                     "containerDisplayCategory":"General Purpose",
                     "serviceId":0,
                     "tradeLane":"NA-EU",
                     "tradeLaneDescription":"NA-EU",
                     "moveType":"PORT_TO_PORT",
                     "moveTypeDescription":"Port To Port",
                     "transshipments":[

                     ],
                     "charges":[
                        {
                           "name":"Congestion Fee Origin",
                           "code":"CFO",
                           "cost":{
                              "amount":0.0,
                              "currency": "USD"
                           },
                           "rateBasis":"PER_CONTAINER",
                           "fxRate":0.0,
                           "included":true,
                           "applicable":true
                        },
                        {
                           "name":"Congestion Fee Origin",
                           "code":"CFO",
                           "cost":{
                              "amount":310.0,
                              "currency":"USD"
                           },
                           "rateBasis":"PER_CONTAINER",
                           "fxRate":0.0,
                           "included":true,
                           "applicable":true
                        },
                        {
                           "name":"Documentation Fee Origin",
                           "code":"ODF",
                           "cost":{
                              "amount":420.0,
                              "currency":"USD"
                           },
                           "rateBasis":"PER_CONTAINER",
                           "fxRate":0.0,
                           "included":true,
                           "applicable":true
                        },
                        {
                           "name":"Peak Season Surcharge",
                           "code":"PSS",
                           "cost":{
                              "amount":250.0,
                              "currency":"USD"
                           },
                           "rateBasis":"PER_CONTAINER",
                           "fxRate":0.0,
                           "included":true,
                           "applicable":true
                        }
                     ],
                     "dangerousGoodsIndicator":false,
                     "reeferDryUseIndicator":false,
                     "calculationType":"TEU",
                     "commodityCategory":"FAK",
                     "audit":{
                        "changeLog":[
                           {
                              "dateTimeUtc":"2018-08-06T10:15:30",
                              "updateTrigger":"FILE",
                              "byFilename":"INTTRA_EGLV_201909221322.xml"
                           }
                        ],
                        "lastUpdatedUtc":"2018-08-06T10:15:30",
                        "createdUtc":"2018-08-06T10:15:30"
                     },
                     "hashKey":"002",
                     "searchHashKey":"119|BDCGP|CAHAL",
                     "searchRangeKey":"2018-10-01",
                     "evergreenSearchHashKey":"119|BDCGP|CAHAL",
                     "evergreenSearchRangeKey":"2018-10-01",
                     "version":1,
                     "amountOfTransshipments":0
                  }
               ]
            }
            """.trimIndent()
        }
    }

    @Test
    fun `should return rate without addons`() {
        //given
        val ratesFileName = "INTTRA_EGLV_201909221322.xml"
        val ratesXml = RatesXmlTemplates.createConnectedRates()
        val ratesNotification = createNotification(bbRule.configuration.s3.bucket, ratesFileName)

        //when
        s3Client.putObject(bbRule.configuration.s3.bucket, ratesFileName, ratesXml)
        sqsClient.sendMessage("queue/${bbRule.configuration.sqs.inboundQueueName}", ratesNotification)

        //then
        awaitUntilAsserted {
            val rates = RatesFunctions.searchRates("BDCGP", "CAHAL", "2018-09-01", "2018-10-01")
            rates.toJson() shouldBe """
            {
               "rates":[
                  {
                     "rateOwner":{
                        "id":119,
                        "globalParentId":119,
                        "name":"INTTRA",
                        "inttraCompanyId":1000
                     },
                     "carrier":{
                        "id":170,
                        "name":"EVERGREEN LINE",
                        "inttraCompanyId":842655,
                        "scac":"EGLV"
                     },
                     "origin":{
                        "locationId":210996,
                        "unloCode":"BDCGP",
                        "countryId":1862,
                        "locationName":"Chittagong",
                        "countryName":"BANGLADESH",
                        "countryCode":"BD"
                     },
                     "destination":{
                        "locationId":216901,
                        "unloCode":"CAHAL",
                        "countryId":1880,
                        "locationName":"Halifax",
                        "subdivisionName":"Nova Scotia",
                        "countryName":"CANADA",
                        "countryCode":"CA"
                     },
                     "contractNumber":"7720006",
                     "effectiveFrom":"2018-09-01",
                     "effectiveUntil":"2018-10-01",
                     "containerType":"4EG0",
                     "containerTypeDescription":"40 High Cube Dry (4EG0)",
                     "containerDisplayCategory":"General Purpose",
                     "serviceId":0,
                     "tradeLane":"NA-EU",
                     "tradeLaneDescription":"NA-EU",
                     "moveType":"PORT_TO_PORT",
                     "moveTypeDescription":"Port To Port",
                     "transshipments":[

                     ],
                     "totalRate":{
                        "amount":0.0,
                        "currency":"USD"
                     },
                     "charges":[
                        {
                           "name":"Congestion Fee Origin",
                           "code":"CFO",
                           "cost":{
                              "amount":0.0,
                              "currency": "USD"
                           },
                           "baseCurrencyCost":{
                              "amount":0.0,
                              "currency":"USD"
                           },
                           "rateBasis":"PER_CONTAINER",
                           "fxRate":1.0,
                           "included":true,
                           "applicable":true
                        }
                     ],
                     "dangerousGoodsIndicator":false,
                     "reeferDryUseIndicator":false,
                     "calculationType":"TEU",
                     "commodityCategory":"FAK",
                     "audit":{
                        "changeLog":[
                           {
                              "dateTimeUtc":"2018-08-06T10:15:30",
                              "updateTrigger":"FILE",
                              "byFilename":"INTTRA_EGLV_201909221322.xml"
                           }
                        ],
                        "lastUpdatedUtc":"2018-08-06T10:15:30",
                        "createdUtc":"2018-08-06T10:15:30"
                     },
                     "hashKey":"002",
                     "searchHashKey":"119|BDCGP|CAHAL",
                     "searchRangeKey":"2018-10-01",
                     "evergreenSearchHashKey":"119|BDCGP|CAHAL",
                     "evergreenSearchRangeKey":"2018-10-01",
                     "version":1,
                     "amountOfTransshipments":0
                  }
               ]
            }
            """.trimIndent()
        }
    }

    @Test
    fun `should return correctly combined rate with corrected effective dates`() {
        //given
        val ratesFileName = "INTTRA_EGLV_201909221322.xml"
        val addonsFileName = "SEKO_EGLV_201909221789.xml"
        val ratesXml = RatesXmlTemplates.createConnectedRates()
        val addonsXml = RatesXmlTemplates.createConnectedAddons()
        val ratesNtification = createNotification(bbRule.configuration.s3.bucket, ratesFileName)
        val addonsNotification = createNotification(bbRule.configuration.s3.bucket, addonsFileName)

        //when
        s3Client.putObject(bbRule.configuration.s3.bucket, ratesFileName, ratesXml)
        s3Client.putObject(bbRule.configuration.s3.bucket, addonsFileName, addonsXml)
        sqsClient.sendMessage("queue/${bbRule.configuration.sqs.inboundQueueName}", ratesNtification)
        sqsClient.sendMessage("queue/${bbRule.configuration.sqs.inboundQueueName}", addonsNotification)

        //then
        awaitUntilAsserted {
            val rates = RatesFunctions.searchRates("AUFRE", "DZMOS", "2018-09-01", "2018-10-01")
            rates.toJson() shouldBe """
            {
               "rates":[
                  {
                     "rateOwner":{
                        "id":119,
                        "globalParentId":119,
                        "name":"INTTRA",
                        "inttraCompanyId":1000
                     },
                     "carrier":{
                        "id":170,
                        "name":"EVERGREEN LINE",
                        "inttraCompanyId":842655,
                        "scac":"EGLV"
                     },
                     "origin":{
                        "locationId":0,
                        "unloCode":"AUFRE",
                        "countryId":0
                     },
                     "destination":{
                        "locationId":0,
                        "unloCode":"DZMOS",
                        "countryId":0
                     },
                     "contractNumber":"7720009",
                     "effectiveFrom":"2018-09-01",
                     "effectiveUntil":"2018-09-18",
                     "containerType":"4EG0",
                     "containerTypeDescription":"40 High Cube Dry (4EG0)",
                     "containerDisplayCategory":"General Purpose",
                     "serviceId":0,
                     "tradeLane":"NA-EU",
                     "tradeLaneDescription":"NA-EU",
                     "moveType":"RAMP_TO_DOOR",
                     "moveTypeDescription":"Ramp To Door",
                     "transshipments":[

                     ],
                     "charges":[
                        {
                           "name":"Basic Ocean Freight",
                           "code":"BAS",
                           "cost":{
                              "amount":950.0,
                              "currency":"USD"
                           },
                           "rateBasis":"PER_CONTAINER",
                           "fxRate":0.0,
                           "included":false,
                           "applicable":false
                        },
                        {
                           "name":"Peak Season Surcharge",
                           "code":"PSS",
                           "cost":{
                              "amount":0.0,
                              "currency":"USD"
                           },
                           "rateBasis":"PER_CONTAINER",
                           "fxRate":0.0,
                           "included":true,
                           "applicable":false
                        },
                        {
                           "name":"Documentation Fee Origin",
                           "code":"ODF",
                           "cost":{
                              "amount":420.0,
                              "currency":"USD"
                           },
                           "rateBasis":"PER_CONTAINER",
                           "fxRate":0.0,
                           "included":true,
                           "applicable":true
                        },
                        {
                           "name":"Documentation Fee Origin",
                           "code":"ODF",
                           "cost":{
                              "amount":420.0,
                              "currency":"USD"
                           },
                           "rateBasis":"PER_CONTAINER",
                           "fxRate":0.0,
                           "included":true,
                           "applicable":true
                        }
                     ],
                     "reeferDryUseIndicator":false,
                     "calculationType":"UNITARY",
                     "commodityCategory":"FAK",
                     "audit":{
                        "changeLog":[
                           {
                              "dateTimeUtc":"2018-08-06T10:15:30",
                              "updateTrigger":"FILE",
                              "byFilename":"INTTRA_EGLV_201909221322.xml"
                           }
                        ],
                        "lastUpdatedUtc":"2018-08-06T10:15:30",
                        "createdUtc":"2018-08-06T10:15:30"
                     },
                     "hashKey":"005",
                     "searchHashKey":"119|BEZEE|CAPRG",
                     "searchRangeKey":"2018-10-01",
                     "evergreenSearchHashKey":"119|BEZEE|CAPRG",
                     "evergreenSearchRangeKey":"2018-10-01",
                     "version":1,
                     "amountOfTransshipments":0
                  }
               ]
            }
            """.trimIndent()
        }
    }

    @Test
    fun `should ignore maersk rates and return empty list`() {
        //given
        val ratesFileName = "INTTRA_EGLV_201909221322.xml"
        val addonsFileName = "SEKO_EGLV_201909221789.xml"
        val addonsXml = RatesXmlTemplates.createConnectedAddons()
        val maerskRatesXml = RatesXmlTemplates.createRates(from = "BDCGP", to = "CAHAL", effectiveFrom = "2018-09-01",
                effectiveUntil = "2018-10-01", tradeLane = "NA-EU", containerType = "4EG0")
        val ratesNtification = createNotification(bbRule.configuration.s3.bucket, ratesFileName)
        val addonsNotification = createNotification(bbRule.configuration.s3.bucket, addonsFileName)

        //when
        s3Client.putObject(bbRule.configuration.s3.bucket, ratesFileName, maerskRatesXml)
        s3Client.putObject(bbRule.configuration.s3.bucket, addonsFileName, addonsXml)
        sqsClient.sendMessage("queue/${bbRule.configuration.sqs.inboundQueueName}", ratesNtification)
        sqsClient.sendMessage("queue/${bbRule.configuration.sqs.inboundQueueName}", addonsNotification)

        //then
        awaitUntilAsserted {
            val rates = RatesFunctions.searchRates("AEFJR", "DZMOS", "2018-09-01", "2018-10-01")
            rates.toJson() shouldBe """
            {
            "rates":[]
            }
            """.trimIndent()
        }
    }

    @Test
    fun `should calculate price per ocean freight cahrge correctly`() {
        //given
        val fileName = "INTTRA_EGLV_201909221322.xml"
        val ratesXml = RatesXmlTemplates.createOceanFreightRate()
        val notification = createNotification(bbRule.configuration.s3.bucket, fileName)

        //when
        s3Client.putObject(bbRule.configuration.s3.bucket, fileName, ratesXml)
        sqsClient.sendMessage("queue/${bbRule.configuration.sqs.inboundQueueName}", notification)

        //then
        awaitUntilAsserted {
            val rates = RatesFunctions.searchRates("BDCGP", "CAHAL", "2018-09-01", "2018-10-01")
            rates.toJson() shouldBe """
            {
                "rates":[
                    {
                       "rateOwner":{
                          "id":119,
                          "globalParentId":119,
                          "name":"INTTRA",
                          "inttraCompanyId":1000
                       },
                       "carrier":{
                          "id":170,
                          "name":"EVERGREEN LINE",
                          "inttraCompanyId":842655,
                          "scac":"EGLV"
                       },
                       "origin":{
                          "locationId":210996,
                          "unloCode":"BDCGP",
                          "countryId":1862,
                          "locationName":"Chittagong",
                          "countryName":"BANGLADESH",
                          "countryCode":"BD"
                       },
                       "destination":{
                          "locationId":216901,
                          "unloCode":"CAHAL",
                          "countryId":1880,
                          "locationName":"Halifax",
                          "subdivisionName":"Nova Scotia",
                          "countryName":"CANADA",
                          "countryCode":"CA"
                       },
                       "contractNumber":"7720006",
                       "effectiveFrom":"2018-09-01",
                       "effectiveUntil":"2018-10-01",
                       "containerType":"4EG0",
                       "containerTypeDescription":"40 High Cube Dry (4EG0)",
                       "containerDisplayCategory":"General Purpose",
                       "serviceId":0,
                       "tradeLane":"NA-EU",
                       "tradeLaneDescription":"NA-EU",
                       "moveType":"PORT_TO_PORT",
                       "moveTypeDescription":"Port To Port",
                       "transshipments":[

                       ],
                       "totalRate":{
                          "amount":1470.0,
                          "currency":"USD"
                       },
                        "charges": [
                            {
                                "name": "OCEAN FREIGHT",
                                "code": "O.F.",
                                "cost": {
                                    "amount": 1470.0,
                                    "currency": "USD"
                                },
                                "rateBasis": "PER_CONTAINER",
                                "fxRate": 1.0,
                                "baseCurrencyCost": {
                                    "amount": 1470.0,
                                    "currency": "USD"
                                },
                                "included": false,
                                "applicable": false
                            },
                            {
                                "name": "CURRENCY ADJUSTMENT FACTOR AT PORT OF LOADING",
                                "code": "CAF/L",
                                "cost": {
                                    "amount": 147.0,
                                    "currency": "USD"
                                },
                                "percentage": {
                                    "percentage": 10.0
                                },
                                "rateBasis": "PER_OCEAN_FREIGHT",
                                "fxRate": 1.0,
                                "baseCurrencyCost": {
                                    "amount": 147.0,
                                    "currency": "USD"
                                },
                                "included": true,
                                "applicable": false
                            }
                        ],
                     "dangerousGoodsIndicator":false,
                     "reeferDryUseIndicator":false,
                     "calculationType":"TEU",
                     "commodityCategory":"FAK",
                     "audit":{
                        "changeLog":[
                           {
                              "dateTimeUtc":"2018-08-06T10:15:30",
                              "updateTrigger":"FILE",
                              "byFilename":"INTTRA_EGLV_201909221322.xml"
                           }
                        ],
                        "lastUpdatedUtc":"2018-08-06T10:15:30",
                        "createdUtc":"2018-08-06T10:15:30"
                     },
                     "hashKey":"002",
                     "searchHashKey":"119|BDCGP|CAHAL",
                     "searchRangeKey":"2018-10-01",
                     "evergreenSearchHashKey":"119|BDCGP|CAHAL",
                     "evergreenSearchRangeKey":"2018-10-01",
                     "version":1,
                     "amountOfTransshipments":0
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