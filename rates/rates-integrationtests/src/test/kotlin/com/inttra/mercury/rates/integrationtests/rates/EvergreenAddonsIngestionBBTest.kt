package com.inttra.mercury.rates.integrationtests.rates

import com.inttra.atlantida.utils.awaitUntilAsserted
import com.inttra.atlantida.utils.shouldBe
import com.inttra.atlantida.utils.toJson
import com.inttra.mercury.rates.integrationtests.functions.AddonsFunctions
import com.inttra.mercury.rates.integrationtests.functions.AddonsXmlTemplates
import com.inttra.mercury.rates.integrationtests.rules.RatesBBRule
import com.inttra.mercury.rates.integrationtests.utils.*
import org.junit.Rule
import org.junit.Test

class EvergreenAddonsIngestionBBTest {
    @get:Rule
    val bbRule = RatesBBRule()
    val sqsClient = bbRule.embeddedSqsRule.createSQSClient()
    val s3Client = bbRule.embeddedS3Rule.createS3Client()

    @Test
    fun `should ingest evergreen addon xml correctly`() {
        //given
        val fileName = "FORWARDING_EGLV_201809221325.xml"
        val addonsXml = AddonsXmlTemplates.createAddon(effectiveFrom = "2018-09-01", effectiveUntil = "2018-10-31")
        ingestFileAsync(fileName, addonsXml)

        //then
        awaitUntilAsserted {
            val rates = AddonsFunctions.searchAddons("BEZEE", "BEANR", "2018-07-01", "2018-09-30")
            rates.toJson() shouldBe """
            {
               "addons": [
                  {
                     "addOnLocation": {
                        "locationId": 211076,
                        "unloCode": "BEZEE",
                        "countryId": 1863,
                        "locationName": "Zeebrugge",
                        "subdivisionName": "Zeebrugge",
                        "countryName": "Belgium",
                        "countryCode": "BE"
                     },
                     "portLocation": {
                        "locationId": 211076,
                        "unloCode": "BEANR",
                        "countryId": 1863,
                        "locationName": "Antwerpen",
                        "subdivisionName": "Antwerpen",
                        "countryName": "BELGIUM",
                        "countryCode": "BE"
                     },
                     "containerType": "22G0",
                     "charges": [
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
                        },
                        {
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
                        }
                     ],
                     "serviceMode": "RAMP",
                     "transMode": "RAIL",
                     "tradeLane": "618",
                     "tradeLaneDescription": "ASIA, E & S, AFRICA / USA, PUERTO RICO",
                     "effectiveFrom": "2018-09-01",
                     "effectiveUntil": "2018-10-31",
                     "audit": {
                        "changeLog": [
                           {
                              "dateTimeUtc": "2018-08-06T10:15:30",
                              "updateTrigger": "FILE",
                              "byFilename": "FORWARDING_EGLV_201809221325.xml"
                           }
                        ],
                        "createdUtc": "2018-08-06T10:15:30",
                        "lastUpdatedUtc": "2018-08-06T10:15:30"
                     },
                     "totalRate": {
                        "amount": 2374.381377009391,
                        "currency": "USD"
                     },
                     "hashKey": "2",
                     "searchHashKey": "BEZEE|BEANR",
                     "searchRangeKey": "2018-10-31",
                     "hashAddonLocationKey": "BEZEE",
                     "searchAddonLocationKey": "2018-10-31",
                     "hashPortLocationKey": "BEANR",
                     "searchPortLocationKey": "2018-10-31",
                     "version": 1
                  }
               ]
            }
            """.trimIndent()
        }

        val fileNameLater = "FORWARDING_EGLV_201810111325.xml"
        val addonsXmlLater = AddonsXmlTemplates.createAddon(effectiveFrom = "2018-09-15", effectiveUntil = "2018-10-20")
        ingestFileAsync(fileNameLater, addonsXmlLater)

        // ensure overlap of the dates is resolved correctly
        awaitUntilAsserted {
            val rates = AddonsFunctions.searchAddons("BEZEE", "BEANR", "2018-07-01", "2018-09-30")
            rates.toJson() shouldBe """
            {
               "addons": [
                  {
                     "addOnLocation": {
                        "locationId": 211076,
                        "unloCode": "BEZEE",
                        "countryId": 1863,
                        "locationName": "Zeebrugge",
                        "subdivisionName": "Zeebrugge",
                        "countryName": "Belgium",
                        "countryCode": "BE"
                     },
                     "portLocation": {
                        "locationId": 211076,
                        "unloCode": "BEANR",
                        "countryId": 1863,
                        "locationName": "Antwerpen",
                        "subdivisionName": "Antwerpen",
                        "countryName": "BELGIUM",
                        "countryCode": "BE"
                     },
                     "containerType": "22G0",
                     "charges": [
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
                           "applicable": true,
                           "included": false
                        },
                        {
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
                        }
                     ],
                     "serviceMode": "RAMP",
                     "transMode": "RAIL",
                     "tradeLane": "618",
                     "tradeLaneDescription": "ASIA, E & S, AFRICA / USA, PUERTO RICO",
                     "effectiveFrom": "2018-09-01",
                     "effectiveUntil": "2018-09-14",
                     "audit": {
                        "changeLog": [
                           {
                              "dateTimeUtc": "2018-08-06T10:15:30",
                              "updateTrigger": "FILE",
                              "byFilename": "FORWARDING_EGLV_201809221325.xml"
                           },
                           {
                              "dateTimeUtc": "2018-08-06T10:15:30",
                              "updateTrigger": "FILE",
                              "byFilename": "FORWARDING_EGLV_201810111325.xml"
                           }
                        ],
                        "lastUpdatedUtc": "2018-08-06T10:15:30",
                        "createdUtc": "2018-08-06T10:15:30"
                     },
                     "totalRate": {
                        "amount": 2374.381377009391,
                        "currency": "USD"
                     },
                     "hashKey": "2",
                     "searchHashKey": "BEZEE|BEANR",
                     "searchRangeKey": "2018-09-14",
                     "hashAddonLocationKey": "BEZEE",
                     "searchAddonLocationKey": "2018-09-14",
                     "hashPortLocationKey": "BEANR",
                     "searchPortLocationKey": "2018-09-14",
                     "version": 2
                  },
                  {
                     "addOnLocation": {
                        "locationId": 211076,
                        "unloCode": "BEZEE",
                        "countryId": 1863,
                        "locationName": "Zeebrugge",
                        "subdivisionName": "Zeebrugge",
                        "countryName": "Belgium",
                        "countryCode": "BE"
                     },
                     "portLocation": {
                        "locationId": 211076,
                        "unloCode": "BEANR",
                        "countryId": 1863,
                        "locationName": "Antwerpen",
                        "subdivisionName": "Antwerpen",
                        "countryName": "BELGIUM",
                        "countryCode": "BE"
                     },
                     "containerType": "22G0",
                     "charges": [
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
                           "applicable": true,
                           "included": false
                        },
                        {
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
                        }
                     ],
                     "serviceMode": "RAMP",
                     "transMode": "RAIL",
                     "tradeLane": "618",
                     "tradeLaneDescription": "ASIA, E & S, AFRICA / USA, PUERTO RICO",
                     "effectiveFrom": "2018-09-15",
                     "effectiveUntil": "2018-10-20",
                     "audit": {
                        "changeLog": [
                           {
                              "dateTimeUtc": "2018-08-06T10:15:30",
                              "updateTrigger": "FILE",
                              "byFilename": "FORWARDING_EGLV_201810111325.xml"
                           }
                        ],
                        "lastUpdatedUtc": "2018-08-06T10:15:30",
                        "createdUtc": "2018-08-06T10:15:30"
                     },
                     "totalRate": {
                        "amount": 2374.381377009391,
                        "currency": "USD"
                     },
                     "hashKey": "8",
                     "searchHashKey": "BEZEE|BEANR",
                     "searchRangeKey": "2018-10-20",
                     "hashAddonLocationKey": "BEZEE",
                     "searchAddonLocationKey": "2018-10-20",
                     "hashPortLocationKey": "BEANR",
                     "searchPortLocationKey": "2018-10-20",
                     "version": 1
                  }
               ]
            }
            """.trimIndent()
        }
    }

    private fun ingestFileAsync(fileName: String, addonsXml: String) {
        val notification = createNotification(bbRule.fileStorageBucket, fileName)

        //when
        s3Client.putObject(bbRule.fileStorageBucket, fileName, addonsXml)
        sqsClient.sendMessage("queue/${bbRule.inboundQueue}", notification)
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