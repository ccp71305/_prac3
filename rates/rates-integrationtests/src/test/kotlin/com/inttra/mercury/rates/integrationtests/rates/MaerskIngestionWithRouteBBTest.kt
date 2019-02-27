package com.inttra.mercury.rates.integrationtests.rates

import com.inttra.atlantida.utils.awaitUntilAsserted
import com.inttra.atlantida.utils.shouldBe
import com.inttra.atlantida.utils.toJson
import com.inttra.mercury.rates.integrationtests.functions.RatesFunctions
import com.inttra.mercury.rates.integrationtests.rules.RatesBBRule
import org.junit.Rule
import org.junit.Test

class MaerskIngestionWithRouteBBTest {
    @get:Rule
    val bbRule = RatesBBRule()
    val sqsClient = bbRule.embeddedSqsRule.createSQSClient()
    val s3Client = bbRule.embeddedS3Rule.createS3Client()

    @Test
    fun `should ingest maersk csv with routing properly`() {
        //given
        val fileName = "INTTRA_SAFM_E2E_FAK_293908213_1.csv"
        val csv = maerskCsv()
        val notification = createNotification(bbRule.fileStorageBucket, fileName)

        //when
        s3Client.putObject(bbRule.fileStorageBucket, fileName, csv)
        sqsClient.sendMessage("queue/${bbRule.inboundQueue}", notification)

        //then
        awaitUntilAsserted(20) {
            val rates = RatesFunctions.searchRates("MAAGA", "JPAXT", "2018-07-01", "2018-09-30")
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
                        "portOfLoad": {
                            "locationId": 305595,
                            "unloCode": "USPIT",
                            "countryId": 2075,
                            "locationName": "Pittsburgh",
                            "subdivisionName": "Pennsylvania",
                            "countryName": "UNITED STATES",
                            "countryCode": "US"
                        },
                        "portOfDischarge": {
                            "locationId": 211076,
                            "unloCode": "BEZEE",
                            "countryId": 1863,
                            "locationName": "Zeebrugge",
                            "subdivisionName": "Zeebrugge",
                            "countryName": "Belgium",
                            "countryCode": "BE"
                        },
                        "contractNumber": "8206755",
                        "effectiveFrom": "2018-08-01",
                        "effectiveUntil": "2018-08-31",
                        "containerType": "4EG0",
                        "containerTypeDescription": "40 High Cube Dry",
                        "containerDisplayCategory": "General Purpose",
                        "tradeLane": "E2E",
                        "tradeLaneDescription": "EUROPE (MEDITERRANEAN) - FAR EAST",
                        "moveType": "PORT_TO_PORT",
                        "moveTypeDescription": "Port To Port",
                        "totalRate": {
                            "amount": 2960.1654600261128,
                            "currency": "USD"
                        },
                        "charges": [
                            {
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
                                "fxRate": 0.008774123278415014,
                                "baseCurrencyCost": {
                                    "amount": 26.32236983524504,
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
                                "fxRate": 0.008774123278415014,
                                "baseCurrencyCost": {
                                    "amount": 421.15791736392068,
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
                                "fxRate": 0.10605692138604943,
                                "baseCurrencyCost": {
                                    "amount": 32.87764562967532,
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
                                "fxRate": 0.10605692138604943,
                                "baseCurrencyCost": {
                                    "amount": 127.79859027018957,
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
                                "fxRate": 0.10605692138604943,
                                "baseCurrencyCost": {
                                    "amount": 91.2089523920025,
                                    "currency": "USD"
                                },
                                "included": false,
                                "applicable": true
                            },
                            {
                                "name": "Government and Port Tax Export",
                                "code": "GTE",
                                "cost": {
                                    "amount": 34.0,
                                    "currency": "MAD"
                                },
                                "rateBasis": "PER_TON",
                                "fxRate": 0.10605692138604943,
                                "baseCurrencyCost": {
                                    "amount": 3.6059353271256806,
                                    "currency": "USD"
                                },
                                "included": false,
                                "applicable": true
                            }
                        ],
                        "dangerousGoodsIndicator": false,
                        "reeferDryUseIndicator": false,
                        "commodityCategory": "FAK",
                        "audit": {
                            "changeLog": [
                                {
                                    "dateTimeUtc": "2018-08-06T10:15:30",
                                    "updateTrigger": "FILE",
                                    "byFilename": "INTTRA_SAFM_E2E_FAK_293908213_1.csv"
                                }
                            ],
                            "metaData": {},
                            "lastUpdatedUtc": "2018-08-06T10:15:30",
                            "createdUtc": "2018-08-06T10:15:30"
                        },
                        "hashKey": "2",
                        "searchHashKey": "119|MAAGA|JPAXT",
                        "searchRangeKey": "2018-08-31",
                        "version": 1,
                        "routing": [
                            {
                                "locationId": 305595,
                                "unloCode": "USPIT",
                                "countryId": 2075,
                                "locationName": "Pittsburgh",
                                "subdivisionName": "Pennsylvania",
                                "countryName": "UNITED STATES",
                                "countryCode": "US"
                            },
                            {
                                "locationId": 211076,
                                "unloCode": "BEZEE",
                                "countryId": 1863,
                                "locationName": "Zeebrugge",
                                "subdivisionName": "Zeebrugge",
                                "countryName": "Belgium",
                                "countryCode": "BE"
                            }
                        ],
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

    private fun maerskCsv(): String {
        return """Receipt;Load Port;Discharge Port;Delivery;Effective Date;Expiry Date;Service Mode;Commodity Name;Inclusive Surcharges;Charge;Rate Basis;Currency;CNTR_20DRY;CNTR_40DRY;CNTR_40HDRY;CNTR_20REEF   NOR;Quote Number;Customer Name;Last Acceptance Date;Contract Number;Carrier
                "MAAGA;USPIT;BEZEE;JPAXT;01-Aug-2018;31-Aug-2018;CY / CY;FAK;DPA,ERS,OPA,SBF,;BAS;PER_CONTAINER;USD;;;2200;;QT-SAFM-30513238-2;INTTRA;08-01-2018 00:00:00;8206755;SAFM"
                "MAAGA;USPIT;BEZEE;JPAXT;01-Aug-2018;31-Aug-2018;CY / CY;FAK;DPA,ERS,OPA,SBF,;CFD;PER_CONTAINER;USD;;;0;;QT-SAFM-30513238-2;INTTRA;08-01-2018 00:00:00;8206755;SAFM"
                "MAAGA;USPIT;BEZEE;JPAXT;01-Aug-2018;31-Aug-2018;CY / CY;FAK;DPA,ERS,OPA,SBF,;CFO;PER_CONTAINER;USD;;;0;;QT-SAFM-30513238-2;INTTRA;08-01-2018 00:00:00;8206755;SAFM"
                "MAAGA;USPIT;BEZEE;JPAXT;01-Aug-2018;31-Aug-2018;CY / CY;FAK;DPA,ERS,OPA,SBF,;DDF;PER_DOC;JPY;;;3000;;QT-SAFM-30513238-2;INTTRA;08-01-2018 00:00:00;8206755;SAFM"
                "MAAGA;USPIT;BEZEE;JPAXT;01-Aug-2018;31-Aug-2018;CY / CY;FAK;DPA,ERS,OPA,SBF,;DHC;PER_CONTAINER;JPY;;;48000;;QT-SAFM-30513238-2;INTTRA;08-01-2018 00:00:00;8206755;SAFM"
                "MAAGA;USPIT;BEZEE;JPAXT;01-Aug-2018;31-Aug-2018;CY / CY;FAK;DPA,ERS,OPA,SBF,;ODF;PER_DOC;MAD;;;310;;QT-SAFM-30513238-2;INTTRA;08-01-2018 00:00:00;8206755;SAFM"
                "MAAGA;USPIT;BEZEE;JPAXT;01-Aug-2018;31-Aug-2018;CY / CY;FAK;DPA,ERS,OPA,SBF,;PSS;PER_CONTAINER;USD;;;0;;QT-SAFM-30513238-2;INTTRA;08-01-2018 00:00:00;8206755;SAFM"
                "MAAGA;USPIT;BEZEE;JPAXT;01-Aug-2018;31-Aug-2018;CY / CY;FAK;DPA,ERS,OPA,SBF,;OHC;PER_CONTAINER;MAD;;;1205;;QT-SAFM-30513238-2;INTTRA;08-01-2018 00:00:00;8206755;SAFM"
                "MAAGA;USPIT;BEZEE;JPAXT;01-Aug-2018;31-Aug-2018;CY / CY;FAK;DPA,ERS,OPA,SBF,;EBS;PER_CONTAINER;USD;;;120;;QT-SAFM-30513238-2;INTTRA;08-01-2018 00:00:00;8206755;SAFM"
                "MAAGA;USPIT;BEZEE;JPAXT;01-Aug-2018;31-Aug-2018;CY / CY;FAK;DPA,ERS,OPA,SBF,;FRI;PER_CONTAINER;MAD;;;860;;QT-SAFM-30513238-2;INTTRA;08-01-2018 00:00:00;8206755;SAFM"
                "MAAGA;USPIT;BEZEE;JPAXT;01-Aug-2018;31-Aug-2018;CY / CY;FAK;DPA,ERS,OPA,SBF,;GTE;TON;MAD;;;34;;QT-SAFM-30513238-2;INTTRA;08-01-2018 00:00:00;8206755;SAFM"""".trimIndent()
    }
}