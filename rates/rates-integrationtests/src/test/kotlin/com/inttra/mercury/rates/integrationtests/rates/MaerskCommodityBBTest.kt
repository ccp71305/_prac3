package com.inttra.mercury.rates.integrationtests.rates

import com.inttra.atlantida.utils.awaitUntilAsserted
import com.inttra.atlantida.utils.shouldBe
import com.inttra.atlantida.utils.toJson
import com.inttra.mercury.rates.integrationtests.functions.RatesFunctions
import com.inttra.mercury.rates.integrationtests.rules.RatesBBRule
import org.assertj.core.api.Assertions
import org.junit.Rule
import org.junit.Test

class MaerskCommodityBBTest {
    @get:Rule
    val bbRule = RatesBBRule()
    val sqsClient = bbRule.embeddedSqsRule.createSQSClient()
    val s3Client = bbRule.embeddedS3Rule.createS3Client()

    @Test
    fun `should ingest rate with commodity name and add to included commodities`() {
        //given
        val fileName = "rates_v1/INTTRA_SAFM_E2E_FAK_293908213_1.csv"
        val csv = createOneRate(commodity = ",MACHINERY , AUTOMOBILE AND OTHER VEHICLES, ")
        val notification = createNotification(bbRule.fileStorageBucket, fileName)

        //when
        s3Client.putObject(bbRule.fileStorageBucket, fileName, csv)
        sqsClient.sendMessage("queue/${bbRule.inboundQueue}", notification)

        //then
        awaitUntilAsserted(20) {
            val rates = RatesFunctions.searchRates("MAAGA", "JPAXT", "2018-07-01", "2018-09-30")
            rates.toJson() shouldBe """
            {
                "rates": [{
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
                    "contractNumber": "8206755",
                    "effectiveFrom": "2018-08-01",
                    "effectiveUntil": "2018-08-31",
                    "containerType": "4EG0",
                    "containerTypeDescription": "40 High Cube Dry",
                    "containerDisplayCategory":"General Purpose",
                    "tradeLane":"E2E",
                    "tradeLaneDescription":"EUROPE (MEDITERRANEAN) - FAR EAST",
                    "moveType": "PORT_TO_PORT",
                    "moveTypeDescription": "Port To Port",
                    "routing": [],
                    "totalRate": {
                        "amount": 2200.0,
                        "currency": "USD"
                    },
                    "charges": [{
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
                    }],
                    "dangerousGoodsIndicator":false,
                    "reeferDryUseIndicator": false,
                    "commodityCategory": "FAK",
                    "includedCommodities": ["MACHINERY", "AUTOMOBILE AND OTHER VEHICLES"],
                    "audit": {
                        "changeLog": [{
                            "dateTimeUtc": "2018-08-06T10:15:30",
                            "updateTrigger": "FILE",
                            "byFilename": "rates_v1/INTTRA_SAFM_E2E_FAK_293908213_1.csv"
                        }],
                        "metaData":{},
                        "lastUpdatedUtc": "2018-08-06T10:15:30",
                        "createdUtc": "2018-08-06T10:15:30"
                    },
                    "hashKey": "2",
                    "searchHashKey": "119|MAAGA|JPAXT",
                    "searchRangeKey": "2018-08-31",
                    "version": 1,
                    "amountOfTransshipments": 0
                }]
            }
            """.trimIndent()
        }
    }

    @Test
    fun `should reject rate with empty commodity name`() {
        //given
        val fileName = "rates_v1/INTTRA_SAFM_E2E_FAK_293908213_1.csv"
        val csv = createOneRate(commodity = "")
        val notification = createNotification(bbRule.fileStorageBucket, fileName)

        //when
        s3Client.putObject(bbRule.fileStorageBucket, fileName, csv)
        sqsClient.sendMessage("queue/${bbRule.inboundQueue}", notification)

        //then
        awaitUntilAsserted(20) {
            val rates = RatesFunctions.searchRates("MAAGA", "JPAXT", "2018-07-01", "2018-09-30")
            rates.toJson() shouldBe """
            {
                "rates": []
            }
            """.trimIndent()
        }


        awaitUntilAsserted {
            try {
                val logFileName = s3Client.listObjects(bbRule.fileStorageBucket)
                        .objectSummaries.first().key
                val log = s3Client.getObjectAsString(bbRule.fileStorageBucket, logFileName)
                Assertions.assertThat(log).isEqualTo("""
                INFO [2018-08-06 10:15:30 000] - Message for processing: {
                    "messageId": "f25cc753-20e1-465f-b316-6dce05b0d60b",
                    "workflowId": "f0a51e53-63cf-4760-b221-6daa0713e961",
                    "rootWorkflowId": "ab2c61d0-6db5-494c-8971-6f9927d9412b",
                    "parentWorkflowId": "ab2c61d0-6db5-494c-8971-6f9927d9412b",
                    "bucket": "test-rates-workspace",
                    "fileName": "rates_v1/INTTRA_SAFM_E2E_FAK_293908213_1.csv",
                    "component": "router",
                    "exitStatus": "success",
                    "timestamp": "2018-09-10 09:59:10.33",
                    "projections": {
                        "pickupFileName": "rates_v1/INTTRA_SAFM_E2E_FAK_293908213_1.csv",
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
                INFO [2018-08-06 10:15:30 000] - File processing started: rates_v1/INTTRA_SAFM_E2E_FAK_293908213_1.csv
                INFO [2018-08-06 10:15:30 000] - Format detected: MAERSK_CSV
                DEBUG [2018-08-06 10:15:30 000] - File download: FileStorageItem(bucket=test-rates-workspace, path=rates_v1/INTTRA_SAFM_E2E_FAK_293908213_1.csv, originalFileName=rates_v1/INTTRA_SAFM_E2E_FAK_293908213_1.csv)
                ERROR [2018-08-06 10:15:30 000] - Error during mapping to canonical rate. Commodity name cannot be blank
                INFO [2018-08-06 10:15:30 000] - File processing finished.
            """.trimIndent())
            } catch (ex: Exception) {
                Assertions.fail("S3 bucket log has not been created", ex)
            }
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

    private fun createOneRate(commodity: String = "FAK"): String {
            return """Receipt;Load Port;Discharge Port;Delivery;Effective Date;Expiry Date;Service Mode;Commodity Name;Inclusive Surcharges;Charge;Rate Basis;Currency;CNTR_20DRY;CNTR_40DRY;CNTR_40HDRY;CNTR_20REEF   NOR;Quote Number;Customer Name;Last Acceptance Date;Contract Number;Carrier
                "MAAGA;;;JPAXT;01-Aug-2018;31-Aug-2018;CY / CY;$commodity;DPA,ERS,OPA,SBF,;BAS;PER_CONTAINER;USD;;;2200;;QT-SAFM-30513238-2;INTTRA;08-01-2018 00:00:00;8206755;SAFM"""".trimIndent()

    }
}