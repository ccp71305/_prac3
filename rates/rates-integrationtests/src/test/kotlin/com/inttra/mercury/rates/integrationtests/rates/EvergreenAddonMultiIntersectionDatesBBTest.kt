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
 * Given rate BEANR (Antwerp) -> USNYC (New York); EffectiveFrom = 2019-01-05; EffectiveUntil = 2019-01-20
 *
 * Given addons:
 *             BEZEE (Zeebrugge, addon) - BEANR (Antwerp); EffectiveFrom = 2019-01-01; EffectiveUntil = 2019-01-10
 *             BEZEE (Zeebrugge, addon) - BEANR (Antwerp); EffectiveFrom = 2019-01-11; EffectiveUntil = 2019-01-25
 *             USPIT (Pittsburgh, addon) - USNYC (New York); EffectiveFrom = 2019-01-01; EffectiveUntil = 2019-01-14
 *             USPIT (Pittsburgh, addon) - USNYC (New York); EffectiveFrom = 2019-01-15; EffectiveUntil = 2019-01-25
 *
 * For the full search with addons from BEZEE to USPIT should split rate in to three parts:
 *      2019-01-05 -> 2019-01-10
 *      2019-01-10 -> 2019-01-14
 *      2019-01-15 -> 2019-01-20
 *
 */
class EvergreenAddonMultiIntersectionDatesBBTest {
    @get:Rule
    val bbRule = RatesBBRule()
    val sqsClient = bbRule.embeddedSqsRule.createSQSClient()
    val s3Client = bbRule.embeddedS3Rule.createS3Client()

    @Test
    fun `should combine addon-rate-addon with dates multi intersection`() {
        //given
        val ratesFileName = "INTTRA_EGLV_201909221322.xml"
        val addonsBezeeFirstFileName = "SEKO_EGLV_20190101655.xml"
        val addonsBezeeSecondFileName = "SEKO_EGLV_20190105935.xml"
        val addonsUspitFirstFileName = "SEKO_EGLV_20190110659.xml"
        val addonsUspitSecondFileName = "SEKO_EGLV_20190012065.xml"

        val ratesXml = RatesXmlTemplates.createRates(from = "BEANR", to = "USNYC", effectiveFrom = "2019-01-05",
                effectiveUntil = "2019-01-20", scacCode = "EGLV", tradeLane = "618")
        val addonsA1Xml = RatesXmlTemplates.createAddon(addonLocation = "BEZEE", portLocation = "BEANR",
                effectiveFrom = "2019-01-01", effectiveUntil = "2019-01-10", cost = 300, isIncluded = false, isApplicable = true)
        val addonsA2Xml = RatesXmlTemplates.createAddon(addonLocation = "BEZEE", portLocation = "BEANR",
                effectiveFrom = "2019-01-11", effectiveUntil = "2019-01-25")
        val addonsB1Xml = RatesXmlTemplates.createAddon(addonLocation = "USPIT", portLocation = "USNYC",
                effectiveFrom = "2019-01-01", effectiveUntil = "2019-01-14")
        val addonsB2Xml = RatesXmlTemplates.createAddon(addonLocation = "USPIT", portLocation = "USNYC",
                effectiveFrom = "2019-01-15", effectiveUntil = "2019-01-25")

        s3Client.putObject(bbRule.fileStorageBucket, ratesFileName, ratesXml)
        val ratesNotification = createNotification(bbRule.fileStorageBucket, ratesFileName)
        sqsClient.sendMessage("queue/${bbRule.inboundQueue}", ratesNotification)


        s3Client.putObject(bbRule.fileStorageBucket, addonsBezeeFirstFileName, addonsA1Xml)
        val addonsA1Notification = createNotification(bbRule.fileStorageBucket, addonsBezeeFirstFileName)
        sqsClient.sendMessage("queue/${bbRule.inboundQueue}", addonsA1Notification)


        s3Client.putObject(bbRule.fileStorageBucket, addonsBezeeSecondFileName, addonsA2Xml)
        val addonsA2Notification = createNotification(bbRule.fileStorageBucket, addonsBezeeSecondFileName)
        sqsClient.sendMessage("queue/${bbRule.inboundQueue}", addonsA2Notification)

        s3Client.putObject(bbRule.fileStorageBucket, addonsUspitFirstFileName, addonsB1Xml)
        val addonsB1Notification = createNotification(bbRule.fileStorageBucket, addonsUspitFirstFileName)
        sqsClient.sendMessage("queue/${bbRule.inboundQueue}", addonsB1Notification)

        s3Client.putObject(bbRule.fileStorageBucket, addonsUspitSecondFileName, addonsB2Xml)
        val addonsB2Notification = createNotification(bbRule.fileStorageBucket, addonsUspitSecondFileName)
        sqsClient.sendMessage("queue/${bbRule.inboundQueue}", addonsB2Notification)

        //when/then
        awaitUntilAsserted {
            val rates = RatesFunctions.searchRates("BEZEE", "USPIT", "2019-01-01", "2019-01-25")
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
                                "locationId":211076,
                                "unloCode":"BEZEE",
                                "countryId":1863,
                                "locationName":"Zeebrugge",
                                "subdivisionName":"Zeebrugge",
                                "countryName":"Belgium",
                                "countryCode":"BE"
                            },
                            "destination":{
                                "locationId":305595,
                                "unloCode":"USPIT",
                                "countryId":2075,
                                "locationName":"Pittsburgh",
                                "subdivisionName":"Pennsylvania",
                                "countryName":"UNITED STATES",
                                "countryCode":"US"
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
                            "contractNumber":"12345",
                            "effectiveFrom":"2019-01-05",
                            "effectiveUntil":"2019-01-10",
                            "containerType":"22G0",
                            "containerTypeDescription":"20 Standard Dry (22G0)",
                            "containerDisplayCategory":"General Purpose",
                            "serviceName":"TA1",
                            "tradeLane":"618",
                            "tradeLaneDescription":"ASIA, E & S, AFRICA / USA, PUERTO RICO",
                            "moveType":"RAMP_TO_RAMP",
                            "moveTypeDescription":"Ramp To Ramp",
                            "transitTimeInDays":21,
                            "originTransportMode":"RAIL",
                            "originTransportModeCode":"Rail",
                            "destinationTransportMode":"RAIL",
                            "destinationTransportModeCode":"Rail",
                            "routing":[
                                {
                                    "locationId":211076,
                                    "unloCode":"BEANR",
                                    "countryId":1863,
                                    "locationName":"Antwerpen",
                                    "subdivisionName":"Antwerpen",
                                    "countryName":"BELGIUM",
                                    "countryCode":"BE"
                                },
                                {
                                    "locationId":304030,
                                    "unloCode":"USNYC",
                                    "countryId":2075,
                                    "locationName":"New York",
                                    "subdivisionName":"New York",
                                    "countryName":"UNITED STATES",
                                    "countryCode":"US"
                                }
                            ],
                            "transshipments":[
                
                            ],
                            "totalRate":{
                                "amount":3994.381377009391,
                                "currency":"USD"
                            },
                            "charges":[
                                {
                                    "name":"Base Ocean Freight",
                                    "code":"BAS",
                                    "cost":{
                                        "amount":3300.0,
                                        "currency":"USD"
                                    },
                                    "rateBasis":"PER_CONTAINER",
                                    "fxRate":1.0,
                                    "baseCurrencyCost":{
                                        "amount":3300.0,
                                        "currency":"USD"
                                    },
                                    "applicable":true,
                                    "included":false
                                },
                                {
                                    "name":"Bunker Charge",
                                    "code":"BUC",
                                    "cost":{
                                        "amount":320.0,
                                        "currency":"EUR"
                                    },
                                    "rateBasis":"PER_CONTAINER",
                                    "fxRate":1.1699418031543471,
                                    "baseCurrencyCost":{
                                        "amount":374.3813770093911,
                                        "currency":"USD"
                                    },
                                    "applicable":true,
                                    "included":false
                                },
                                {
                                    "name":"Congestion Fee Origin",
                                    "code":"CFO",
                                    "cost":{
                                        "amount":320.0,
                                        "currency":"USD"
                                    },
                                    "rateBasis":"PER_CONTAINER",
                                    "fxRate":1.0,
                                    "baseCurrencyCost":{
                                        "amount":320.0,
                                        "currency":"USD"
                                    },
                                    "applicable":true,
                                    "included":false
                                },
                                {
                                    "name":"Congestion Fee Origin",
                                    "code":"CFO",
                                    "cost":{
                                        "amount":320.0,
                                        "currency":"USD"
                                    },
                                    "rateBasis":"PER_CONTAINER",
                                    "fxRate":1.0,
                                    "baseCurrencyCost":{
                                        "amount":320.0,
                                        "currency":"USD"
                                    },
                                    "applicable":false,
                                    "included":true
                                }
                            ],
                            "dangerousGoodsIndicator":false,
                            "reeferDryUseIndicator":false,
                            "calculationType":"FIXED",
                            "commodityCategory":"FAK",
                            "nacCustomer":{
                                "name":"Siemex Solutions HQ"
                            },
                            "includedCommodities":[
                                "Boats",
                                "Clay",
                                "Cotton"
                            ],
                            "excludedCommodities":[
                                "Hazardous Fertilizers"
                            ],
                            "comments":"string",
                            "audit":{
                                "changeLog":[
                                    {
                                        "dateTimeUtc":"2018-08-06T10:15:30",
                                        "updateTrigger":"FILE",
                                        "byFilename":"INTTRA_EGLV_201909221322.xml"
                                    }
                                ],
                                "metaData":{
                                    "leftAddon":{
                                        "addOnLocation":{
                                            "locationId":211076,
                                            "unloCode":"BEZEE",
                                            "countryId":1863,
                                            "locationName":"Zeebrugge",
                                            "subdivisionName":"Zeebrugge",
                                            "countryName":"Belgium",
                                            "countryCode":"BE"
                                        },
                                        "portLocation":{
                                            "locationId":211076,
                                            "unloCode":"BEANR",
                                            "countryId":1863,
                                            "locationName":"Antwerpen",
                                            "subdivisionName":"Antwerpen",
                                            "countryName":"BELGIUM",
                                            "countryCode":"BE"
                                        },
                                        "containerType":"22G0",
                                        "charges":[
                                            {
                                                "name":"Congestion Fee Origin",
                                                "code":"CFO",
                                                "cost":{
                                                    "amount":320.0,
                                                    "currency":"USD"
                                                },
                                                "rateBasis":"PER_CONTAINER",
                                                "fxRate":1.0,
                                                "baseCurrencyCost":{
                                                    "amount":320.0,
                                                    "currency":"USD"
                                                },
                                                "applicable":true,
                                                "included":false
                                            },
                                            {
                                                "code":"BAS",
                                                "cost":{
                                                    "amount":300.0,
                                                    "currency":"USD"
                                                },
                                                "rateBasis":"PER_CONTAINER",
                                                "fxRate":0.0,
                                                "applicable":true,
                                                "included":false
                                            }
                                        ],
                                        "serviceMode":"RAMP",
                                        "serviceName":"PRX",
                                        "transMode":"RAIL",
                                        "tradeLane":"618",
                                        "tradeLaneDescription":"ASIA, E & S, AFRICA / USA, PUERTO RICO",
                                        "effectiveFrom":"2019-01-01",
                                        "effectiveUntil":"2019-01-10",
                                        "audit":{
                                            "changeLog":[
                                                {
                                                    "dateTimeUtc":"2018-08-06T10:15:30",
                                                    "updateTrigger":"FILE",
                                                    "byFilename":"SEKO_EGLV_20190101655.xml"
                                                }
                                            ],
                                            "lastUpdatedUtc":"2018-08-06T10:15:30",
                                            "createdUtc":"2018-08-06T10:15:30"
                                        },
                                        "hashKey":"8",
                                        "searchHashKey":"BEZEE|BEANR",
                                        "searchRangeKey":"2019-01-10",
                                        "hashAddonLocationKey":"BEZEE",
                                        "searchAddonLocationKey":"2019-01-10",
                                        "hashPortLocationKey":"BEANR",
                                        "searchPortLocationKey":"2019-01-10",
                                        "version":1
                                    },
                                    "rightAddon":{
                                        "addOnLocation":{
                                            "locationId":305595,
                                            "unloCode":"USPIT",
                                            "countryId":2075,
                                            "locationName":"Pittsburgh",
                                            "subdivisionName":"Pennsylvania",
                                            "countryName":"UNITED STATES",
                                            "countryCode":"US"
                                        },
                                        "portLocation":{
                                            "locationId":304030,
                                            "unloCode":"USNYC",
                                            "countryId":2075,
                                            "locationName":"New York",
                                            "subdivisionName":"New York",
                                            "countryName":"UNITED STATES",
                                            "countryCode":"US"
                                        },
                                        "containerType":"22G0",
                                        "charges":[
                                            {
                                                "name":"Congestion Fee Origin",
                                                "code":"CFO",
                                                "cost":{
                                                    "amount":320.0,
                                                    "currency":"USD"
                                                },
                                                "rateBasis":"PER_CONTAINER",
                                                "fxRate":1.0,
                                                "baseCurrencyCost":{
                                                    "amount":320.0,
                                                    "currency":"USD"
                                                },
                                                "applicable":false,
                                                "included":true
                                            },
                                            {
                                                "code":"BAS",
                                                "cost":{
                                                    "amount":1000.0,
                                                    "currency":"USD"
                                                },
                                                "rateBasis":"PER_CONTAINER",
                                                "fxRate":0.0,
                                                "applicable":true,
                                                "included":false
                                            }
                                        ],
                                        "serviceMode":"RAMP",
                                        "serviceName":"PRX",
                                        "transMode":"RAIL",
                                        "tradeLane":"618",
                                        "tradeLaneDescription":"ASIA, E & S, AFRICA / USA, PUERTO RICO",
                                        "effectiveFrom":"2019-01-01",
                                        "effectiveUntil":"2019-01-14",
                                        "audit":{
                                            "changeLog":[
                                                {
                                                    "dateTimeUtc":"2018-08-06T10:15:30",
                                                    "updateTrigger":"FILE",
                                                    "byFilename":"SEKO_EGLV_20190110659.xml"
                                                }
                                            ],
                                            "lastUpdatedUtc":"2018-08-06T10:15:30",
                                            "createdUtc":"2018-08-06T10:15:30"
                                        },
                                        "hashKey":"20",
                                        "searchHashKey":"USPIT|USNYC",
                                        "searchRangeKey":"2019-01-14",
                                        "hashAddonLocationKey":"USPIT",
                                        "searchAddonLocationKey":"2019-01-14",
                                        "hashPortLocationKey":"USNYC",
                                        "searchPortLocationKey":"2019-01-14",
                                        "version":1
                                    }
                                },
                                "lastUpdatedUtc":"2018-08-06T10:15:30",
                                "createdUtc":"2018-08-06T10:15:30"
                            },
                            "hashKey":"2",
                            "searchHashKey":"119|BEANR|USNYC",
                            "searchRangeKey":"2019-01-20",
                            "evergreenSearchHashKey":"119|BEANR|USNYC",
                            "evergreenSearchRangeKey":"2019-01-20",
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
                                "locationId":211076,
                                "unloCode":"BEZEE",
                                "countryId":1863,
                                "locationName":"Zeebrugge",
                                "subdivisionName":"Zeebrugge",
                                "countryName":"Belgium",
                                "countryCode":"BE"
                            },
                            "destination":{
                                "locationId":305595,
                                "unloCode":"USPIT",
                                "countryId":2075,
                                "locationName":"Pittsburgh",
                                "subdivisionName":"Pennsylvania",
                                "countryName":"UNITED STATES",
                                "countryCode":"US"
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
                            "contractNumber":"12345",
                            "effectiveFrom":"2019-01-11",
                            "effectiveUntil":"2019-01-14",
                            "containerType":"22G0",
                            "containerTypeDescription":"20 Standard Dry (22G0)",
                            "containerDisplayCategory":"General Purpose",
                            "serviceName":"TA1",
                            "tradeLane":"618",
                            "tradeLaneDescription":"ASIA, E & S, AFRICA / USA, PUERTO RICO",
                            "moveType":"RAMP_TO_RAMP",
                            "moveTypeDescription":"Ramp To Ramp",
                            "transitTimeInDays":21,
                            "originTransportMode":"RAIL",
                            "originTransportModeCode":"Rail",
                            "destinationTransportMode":"RAIL",
                            "destinationTransportModeCode":"Rail",
                            "routing":[
                                {
                                    "locationId":211076,
                                    "unloCode":"BEANR",
                                    "countryId":1863,
                                    "locationName":"Antwerpen",
                                    "subdivisionName":"Antwerpen",
                                    "countryName":"BELGIUM",
                                    "countryCode":"BE"
                                },
                                {
                                    "locationId":304030,
                                    "unloCode":"USNYC",
                                    "countryId":2075,
                                    "locationName":"New York",
                                    "subdivisionName":"New York",
                                    "countryName":"UNITED STATES",
                                    "countryCode":"US"
                                }
                            ],
                            "transshipments":[
                
                            ],
                            "totalRate":{
                                "amount":4374.381377009391,
                                "currency":"USD"
                            },
                            "charges":[
                                {
                                    "name":"Base Ocean Freight",
                                    "code":"BAS",
                                    "cost":{
                                        "amount":4000.0,
                                        "currency":"USD"
                                    },
                                    "rateBasis":"PER_CONTAINER",
                                    "fxRate":1.0,
                                    "baseCurrencyCost":{
                                        "amount":4000.0,
                                        "currency":"USD"
                                    },
                                    "applicable":true,
                                    "included":false
                                },
                                {
                                    "name":"Bunker Charge",
                                    "code":"BUC",
                                    "cost":{
                                        "amount":320.0,
                                        "currency":"EUR"
                                    },
                                    "rateBasis":"PER_CONTAINER",
                                    "fxRate":1.1699418031543471,
                                    "baseCurrencyCost":{
                                        "amount":374.3813770093911,
                                        "currency":"USD"
                                    },
                                    "applicable":true,
                                    "included":false
                                },
                                {
                                    "name":"Congestion Fee Origin",
                                    "code":"CFO",
                                    "cost":{
                                        "amount":320.0,
                                        "currency":"USD"
                                    },
                                    "rateBasis":"PER_CONTAINER",
                                    "fxRate":1.0,
                                    "baseCurrencyCost":{
                                        "amount":320.0,
                                        "currency":"USD"
                                    },
                                    "applicable":false,
                                    "included":true
                                },
                                {
                                    "name":"Congestion Fee Origin",
                                    "code":"CFO",
                                    "cost":{
                                        "amount":320.0,
                                        "currency":"USD"
                                    },
                                    "rateBasis":"PER_CONTAINER",
                                    "fxRate":1.0,
                                    "baseCurrencyCost":{
                                        "amount":320.0,
                                        "currency":"USD"
                                    },
                                    "applicable":false,
                                    "included":true
                                }
                            ],
                            "dangerousGoodsIndicator":false,
                            "reeferDryUseIndicator":false,
                            "calculationType":"FIXED",
                            "commodityCategory":"FAK",
                            "nacCustomer":{
                                "name":"Siemex Solutions HQ"
                            },
                            "includedCommodities":[
                                "Boats",
                                "Clay",
                                "Cotton"
                            ],
                            "excludedCommodities":[
                                "Hazardous Fertilizers"
                            ],
                            "comments":"string",
                            "audit":{
                                "changeLog":[
                                    {
                                        "dateTimeUtc":"2018-08-06T10:15:30",
                                        "updateTrigger":"FILE",
                                        "byFilename":"INTTRA_EGLV_201909221322.xml"
                                    }
                                ],
                                "metaData":{
                                    "leftAddon":{
                                        "addOnLocation":{
                                            "locationId":211076,
                                            "unloCode":"BEZEE",
                                            "countryId":1863,
                                            "locationName":"Zeebrugge",
                                            "subdivisionName":"Zeebrugge",
                                            "countryName":"Belgium",
                                            "countryCode":"BE"
                                        },
                                        "portLocation":{
                                            "locationId":211076,
                                            "unloCode":"BEANR",
                                            "countryId":1863,
                                            "locationName":"Antwerpen",
                                            "subdivisionName":"Antwerpen",
                                            "countryName":"BELGIUM",
                                            "countryCode":"BE"
                                        },
                                        "containerType":"22G0",
                                        "charges":[
                                            {
                                                "name":"Congestion Fee Origin",
                                                "code":"CFO",
                                                "cost":{
                                                    "amount":320.0,
                                                    "currency":"USD"
                                                },
                                                "rateBasis":"PER_CONTAINER",
                                                "fxRate":1.0,
                                                "baseCurrencyCost":{
                                                    "amount":320.0,
                                                    "currency":"USD"
                                                },
                                                "applicable":false,
                                                "included":true
                                            },
                                            {
                                                "code":"BAS",
                                                "cost":{
                                                    "amount":1000.0,
                                                    "currency":"USD"
                                                },
                                                "rateBasis":"PER_CONTAINER",
                                                "fxRate":0.0,
                                                "applicable":true,
                                                "included":false
                                            }
                                        ],
                                        "serviceMode":"RAMP",
                                        "serviceName":"PRX",
                                        "transMode":"RAIL",
                                        "tradeLane":"618",
                                        "tradeLaneDescription":"ASIA, E & S, AFRICA / USA, PUERTO RICO",
                                        "effectiveFrom":"2019-01-11",
                                        "effectiveUntil":"2019-01-25",
                                        "audit":{
                                            "changeLog":[
                                                {
                                                    "dateTimeUtc":"2018-08-06T10:15:30",
                                                    "updateTrigger":"FILE",
                                                    "byFilename":"SEKO_EGLV_20190105935.xml"
                                                }
                                            ],
                                            "lastUpdatedUtc":"2018-08-06T10:15:30",
                                            "createdUtc":"2018-08-06T10:15:30"
                                        },
                                        "hashKey":"14",
                                        "searchHashKey":"BEZEE|BEANR",
                                        "searchRangeKey":"2019-01-25",
                                        "hashAddonLocationKey":"BEZEE",
                                        "searchAddonLocationKey":"2019-01-25",
                                        "hashPortLocationKey":"BEANR",
                                        "searchPortLocationKey":"2019-01-25",
                                        "version":1
                                    },
                                    "rightAddon":{
                                        "addOnLocation":{
                                            "locationId":305595,
                                            "unloCode":"USPIT",
                                            "countryId":2075,
                                            "locationName":"Pittsburgh",
                                            "subdivisionName":"Pennsylvania",
                                            "countryName":"UNITED STATES",
                                            "countryCode":"US"
                                        },
                                        "portLocation":{
                                            "locationId":304030,
                                            "unloCode":"USNYC",
                                            "countryId":2075,
                                            "locationName":"New York",
                                            "subdivisionName":"New York",
                                            "countryName":"UNITED STATES",
                                            "countryCode":"US"
                                        },
                                        "containerType":"22G0",
                                        "charges":[
                                            {
                                                "name":"Congestion Fee Origin",
                                                "code":"CFO",
                                                "cost":{
                                                    "amount":320.0,
                                                    "currency":"USD"
                                                },
                                                "rateBasis":"PER_CONTAINER",
                                                "fxRate":1.0,
                                                "baseCurrencyCost":{
                                                    "amount":320.0,
                                                    "currency":"USD"
                                                },
                                                "applicable":false,
                                                "included":true
                                            },
                                            {
                                                "code":"BAS",
                                                "cost":{
                                                    "amount":1000.0,
                                                    "currency":"USD"
                                                },
                                                "rateBasis":"PER_CONTAINER",
                                                "fxRate":0.0,
                                                "applicable":true,
                                                "included":false
                                            }
                                        ],
                                        "serviceMode":"RAMP",
                                        "serviceName":"PRX",
                                        "transMode":"RAIL",
                                        "tradeLane":"618",
                                        "tradeLaneDescription":"ASIA, E & S, AFRICA / USA, PUERTO RICO",
                                        "effectiveFrom":"2019-01-01",
                                        "effectiveUntil":"2019-01-14",
                                        "audit":{
                                            "changeLog":[
                                                {
                                                    "dateTimeUtc":"2018-08-06T10:15:30",
                                                    "updateTrigger":"FILE",
                                                    "byFilename":"SEKO_EGLV_20190110659.xml"
                                                }
                                            ],
                                            "lastUpdatedUtc":"2018-08-06T10:15:30",
                                            "createdUtc":"2018-08-06T10:15:30"
                                        },
                                        "hashKey":"20",
                                        "searchHashKey":"USPIT|USNYC",
                                        "searchRangeKey":"2019-01-14",
                                        "hashAddonLocationKey":"USPIT",
                                        "searchAddonLocationKey":"2019-01-14",
                                        "hashPortLocationKey":"USNYC",
                                        "searchPortLocationKey":"2019-01-14",
                                        "version":1
                                    }
                                },
                                "lastUpdatedUtc":"2018-08-06T10:15:30",
                                "createdUtc":"2018-08-06T10:15:30"
                            },
                            "hashKey":"2",
                            "searchHashKey":"119|BEANR|USNYC",
                            "searchRangeKey":"2019-01-20",
                            "evergreenSearchHashKey":"119|BEANR|USNYC",
                            "evergreenSearchRangeKey":"2019-01-20",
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
                                "locationId":211076,
                                "unloCode":"BEZEE",
                                "countryId":1863,
                                "locationName":"Zeebrugge",
                                "subdivisionName":"Zeebrugge",
                                "countryName":"Belgium",
                                "countryCode":"BE"
                            },
                            "destination":{
                                "locationId":305595,
                                "unloCode":"USPIT",
                                "countryId":2075,
                                "locationName":"Pittsburgh",
                                "subdivisionName":"Pennsylvania",
                                "countryName":"UNITED STATES",
                                "countryCode":"US"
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
                            "contractNumber":"12345",
                            "effectiveFrom":"2019-01-15",
                            "effectiveUntil":"2019-01-20",
                            "containerType":"22G0",
                            "containerTypeDescription":"20 Standard Dry (22G0)",
                            "containerDisplayCategory":"General Purpose",
                            "serviceName":"TA1",
                            "tradeLane":"618",
                            "tradeLaneDescription":"ASIA, E & S, AFRICA / USA, PUERTO RICO",
                            "moveType":"RAMP_TO_RAMP",
                            "moveTypeDescription":"Ramp To Ramp",
                            "transitTimeInDays":21,
                            "originTransportMode":"RAIL",
                            "originTransportModeCode":"Rail",
                            "destinationTransportMode":"RAIL",
                            "destinationTransportModeCode":"Rail",
                            "routing":[
                                {
                                    "locationId":211076,
                                    "unloCode":"BEANR",
                                    "countryId":1863,
                                    "locationName":"Antwerpen",
                                    "subdivisionName":"Antwerpen",
                                    "countryName":"BELGIUM",
                                    "countryCode":"BE"
                                },
                                {
                                    "locationId":304030,
                                    "unloCode":"USNYC",
                                    "countryId":2075,
                                    "locationName":"New York",
                                    "subdivisionName":"New York",
                                    "countryName":"UNITED STATES",
                                    "countryCode":"US"
                                }
                            ],
                            "transshipments":[
                
                            ],
                            "totalRate":{
                                "amount":4374.381377009391,
                                "currency":"USD"
                            },
                            "charges":[
                                {
                                    "name":"Base Ocean Freight",
                                    "code":"BAS",
                                    "cost":{
                                        "amount":4000.0,
                                        "currency":"USD"
                                    },
                                    "rateBasis":"PER_CONTAINER",
                                    "fxRate":1.0,
                                    "baseCurrencyCost":{
                                        "amount":4000.0,
                                        "currency":"USD"
                                    },
                                    "applicable":true,
                                    "included":false
                                },
                                {
                                    "name":"Bunker Charge",
                                    "code":"BUC",
                                    "cost":{
                                        "amount":320.0,
                                        "currency":"EUR"
                                    },
                                    "rateBasis":"PER_CONTAINER",
                                    "fxRate":1.1699418031543471,
                                    "baseCurrencyCost":{
                                        "amount":374.3813770093911,
                                        "currency":"USD"
                                    },
                                    "applicable":true,
                                    "included":false
                                },
                                {
                                    "name":"Congestion Fee Origin",
                                    "code":"CFO",
                                    "cost":{
                                        "amount":320.0,
                                        "currency":"USD"
                                    },
                                    "rateBasis":"PER_CONTAINER",
                                    "fxRate":1.0,
                                    "baseCurrencyCost":{
                                        "amount":320.0,
                                        "currency":"USD"
                                    },
                                    "applicable":false,
                                    "included":true
                                },
                                {
                                    "name":"Congestion Fee Origin",
                                    "code":"CFO",
                                    "cost":{
                                        "amount":320.0,
                                        "currency":"USD"
                                    },
                                    "rateBasis":"PER_CONTAINER",
                                    "fxRate":1.0,
                                    "baseCurrencyCost":{
                                        "amount":320.0,
                                        "currency":"USD"
                                    },
                                    "applicable":false,
                                    "included":true
                                }
                            ],
                            "dangerousGoodsIndicator":false,
                            "reeferDryUseIndicator":false,
                            "calculationType":"FIXED",
                            "commodityCategory":"FAK",
                            "nacCustomer":{
                                "name":"Siemex Solutions HQ"
                            },
                            "includedCommodities":[
                                "Boats",
                                "Clay",
                                "Cotton"
                            ],
                            "excludedCommodities":[
                                "Hazardous Fertilizers"
                            ],
                            "comments":"string",
                            "audit":{
                                "changeLog":[
                                    {
                                        "dateTimeUtc":"2018-08-06T10:15:30",
                                        "updateTrigger":"FILE",
                                        "byFilename":"INTTRA_EGLV_201909221322.xml"
                                    }
                                ],
                                "metaData":{
                                    "leftAddon":{
                                        "addOnLocation":{
                                            "locationId":211076,
                                            "unloCode":"BEZEE",
                                            "countryId":1863,
                                            "locationName":"Zeebrugge",
                                            "subdivisionName":"Zeebrugge",
                                            "countryName":"Belgium",
                                            "countryCode":"BE"
                                        },
                                        "portLocation":{
                                            "locationId":211076,
                                            "unloCode":"BEANR",
                                            "countryId":1863,
                                            "locationName":"Antwerpen",
                                            "subdivisionName":"Antwerpen",
                                            "countryName":"BELGIUM",
                                            "countryCode":"BE"
                                        },
                                        "containerType":"22G0",
                                        "charges":[
                                            {
                                                "name":"Congestion Fee Origin",
                                                "code":"CFO",
                                                "cost":{
                                                    "amount":320.0,
                                                    "currency":"USD"
                                                },
                                                "rateBasis":"PER_CONTAINER",
                                                "fxRate":1.0,
                                                "baseCurrencyCost":{
                                                    "amount":320.0,
                                                    "currency":"USD"
                                                },
                                                "applicable":false,
                                                "included":true
                                            },
                                            {
                                                "code":"BAS",
                                                "cost":{
                                                    "amount":1000.0,
                                                    "currency":"USD"
                                                },
                                                "rateBasis":"PER_CONTAINER",
                                                "fxRate":0.0,
                                                "applicable":true,
                                                "included":false
                                            }
                                        ],
                                        "serviceMode":"RAMP",
                                        "serviceName":"PRX",
                                        "transMode":"RAIL",
                                        "tradeLane":"618",
                                        "tradeLaneDescription":"ASIA, E & S, AFRICA / USA, PUERTO RICO",
                                        "effectiveFrom":"2019-01-11",
                                        "effectiveUntil":"2019-01-25",
                                        "audit":{
                                            "changeLog":[
                                                {
                                                    "dateTimeUtc":"2018-08-06T10:15:30",
                                                    "updateTrigger":"FILE",
                                                    "byFilename":"SEKO_EGLV_20190105935.xml"
                                                }
                                            ],
                                            "lastUpdatedUtc":"2018-08-06T10:15:30",
                                            "createdUtc":"2018-08-06T10:15:30"
                                        },
                                        "hashKey":"14",
                                        "searchHashKey":"BEZEE|BEANR",
                                        "searchRangeKey":"2019-01-25",
                                        "hashAddonLocationKey":"BEZEE",
                                        "searchAddonLocationKey":"2019-01-25",
                                        "hashPortLocationKey":"BEANR",
                                        "searchPortLocationKey":"2019-01-25",
                                        "version":1
                                    },
                                    "rightAddon":{
                                        "addOnLocation":{
                                            "locationId":305595,
                                            "unloCode":"USPIT",
                                            "countryId":2075,
                                            "locationName":"Pittsburgh",
                                            "subdivisionName":"Pennsylvania",
                                            "countryName":"UNITED STATES",
                                            "countryCode":"US"
                                        },
                                        "portLocation":{
                                            "locationId":304030,
                                            "unloCode":"USNYC",
                                            "countryId":2075,
                                            "locationName":"New York",
                                            "subdivisionName":"New York",
                                            "countryName":"UNITED STATES",
                                            "countryCode":"US"
                                        },
                                        "containerType":"22G0",
                                        "charges":[
                                            {
                                                "name":"Congestion Fee Origin",
                                                "code":"CFO",
                                                "cost":{
                                                    "amount":320.0,
                                                    "currency":"USD"
                                                },
                                                "rateBasis":"PER_CONTAINER",
                                                "fxRate":1.0,
                                                "baseCurrencyCost":{
                                                    "amount":320.0,
                                                    "currency":"USD"
                                                },
                                                "applicable":false,
                                                "included":true
                                            },
                                            {
                                                "code":"BAS",
                                                "cost":{
                                                    "amount":1000.0,
                                                    "currency":"USD"
                                                },
                                                "rateBasis":"PER_CONTAINER",
                                                "fxRate":0.0,
                                                "applicable":true,
                                                "included":false
                                            }
                                        ],
                                        "serviceMode":"RAMP",
                                        "serviceName":"PRX",
                                        "transMode":"RAIL",
                                        "tradeLane":"618",
                                        "tradeLaneDescription":"ASIA, E & S, AFRICA / USA, PUERTO RICO",
                                        "effectiveFrom":"2019-01-15",
                                        "effectiveUntil":"2019-01-25",
                                        "audit":{
                                            "changeLog":[
                                                {
                                                    "dateTimeUtc":"2018-08-06T10:15:30",
                                                    "updateTrigger":"FILE",
                                                    "byFilename":"SEKO_EGLV_20190012065.xml"
                                                }
                                            ],
                                            "lastUpdatedUtc":"2018-08-06T10:15:30",
                                            "createdUtc":"2018-08-06T10:15:30"
                                        },
                                        "hashKey":"26",
                                        "searchHashKey":"USPIT|USNYC",
                                        "searchRangeKey":"2019-01-25",
                                        "hashAddonLocationKey":"USPIT",
                                        "searchAddonLocationKey":"2019-01-25",
                                        "hashPortLocationKey":"USNYC",
                                        "searchPortLocationKey":"2019-01-25",
                                        "version":1
                                    }
                                },
                                "lastUpdatedUtc":"2018-08-06T10:15:30",
                                "createdUtc":"2018-08-06T10:15:30"
                            },
                            "hashKey":"2",
                            "searchHashKey":"119|BEANR|USNYC",
                            "searchRangeKey":"2019-01-20",
                            "evergreenSearchHashKey":"119|BEANR|USNYC",
                            "evergreenSearchRangeKey":"2019-01-20",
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