package com.inttra.mercury.rates.integrationtests.rates

import com.github.tomakehurst.wiremock.http.RequestMethod
import com.github.tomakehurst.wiremock.matching.RequestPatternBuilder
import com.github.tomakehurst.wiremock.matching.UrlPattern
import com.inttra.atlantida.utils.awaitUntilAsserted
import com.inttra.atlantida.utils.shouldBe
import com.inttra.atlantida.utils.toJson
import com.inttra.mercury.rates.integrationtests.functions.RatesFunctions
import com.inttra.mercury.rates.integrationtests.rules.RatesBBRule
import org.assertj.core.api.Assertions.assertThat
import org.assertj.core.api.Assertions.fail
import org.junit.Rule
import org.junit.Test

class MaerskIngestionBBTest {
    @get:Rule
    val bbRule = RatesBBRule()
    val sqsClient = bbRule.embeddedSqsRule.createSQSClient()
    val s3Client = bbRule.embeddedS3Rule.createS3Client()

    @Test
    fun `should ingest maersk csv correctly`() {
        //given
        val fileName = "INTTRA_SAFM_E2E_FAK_293908213_1.csv"
        val csv = createLegitCsv()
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
                    "portOfLoad": {
                        "locationId": 275638,
                        "unloCode": "MAAGA",
                        "countryId": 1979,
                        "locationName": "Agadir",
                        "countryName": "MOROCCO",
                        "countryCode": "MA"
                    },
                    "portOfDischarge": {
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
                    "containerTypeDescription": "40 High Cube Dry (4EG0)",
                    "containerDisplayCategory":"General Purpose",
                    "tradeLane":"E2E",
                    "tradeLaneDescription":"EUROPE (MEDITERRANEAN) - FAR EAST",
                    "moveType": "PORT_TO_PORT",
                    "moveTypeDescription": "Port To Port",
                    "routing": [],
                    "totalRate": {
                        "amount": 2960.1654600261127,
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
                        "fxRate": 0.008774123278415013,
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
                        "fxRate": 0.008774123278415013,
                        "baseCurrencyCost": {
                            "amount": 421.15791736392066,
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
                            "amount": 127.79859027018956,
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
                            "amount": 3.6059353271256804,
                            "currency": "USD"
                        },
                        "included": false,
                        "applicable": true
                    }],
                    "dangerousGoodsIndicator":false,
                    "reeferDryUseIndicator": false,
                    "commodityCategory": "FAK",
                    "audit": {
                        "changeLog": [{
                            "dateTimeUtc": "2018-08-06T10:15:30",
                            "updateTrigger": "FILE",
                            "byFilename": "INTTRA_SAFM_E2E_FAK_293908213_1.csv"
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

        awaitUntilAsserted {
            try {
                val log = s3Client.getObjectAsString(bbRule.fileStorageBucket, "rates/logs/ingestion/2018-08-06/3.log")
                assertThat(log).isEqualTo("""
                INFO [2018-08-06 10:15:30 000] - Message for processing: {
                    "messageId": "f25cc753-20e1-465f-b316-6dce05b0d60b",
                    "workflowId": "f0a51e53-63cf-4760-b221-6daa0713e961",
                    "rootWorkflowId": "ab2c61d0-6db5-494c-8971-6f9927d9412b",
                    "parentWorkflowId": "ab2c61d0-6db5-494c-8971-6f9927d9412b",
                    "bucket": "test-rates-workspace",
                    "fileName": "INTTRA_SAFM_E2E_FAK_293908213_1.csv",
                    "component": "router",
                    "exitStatus": "success",
                    "timestamp": "2018-09-10 09:59:10.33",
                    "projections": {
                        "pickupFileName": "INTTRA_SAFM_E2E_FAK_293908213_1.csv",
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
                INFO [2018-08-06 10:15:30 000] - File processing started: INTTRA_SAFM_E2E_FAK_293908213_1.csv
                INFO [2018-08-06 10:15:30 000] - Format detected: MAERSK_CSV
                DEBUG [2018-08-06 10:15:30 000] - File download: FileStorageItem(bucket=test-rates-workspace, path=INTTRA_SAFM_E2E_FAK_293908213_1.csv, originalFileName=INTTRA_SAFM_E2E_FAK_293908213_1.csv)
                INFO [2018-08-06 10:15:30 000] - OK: 119/SAFM, MAAGA > JPAXT, 2018-08-01 to 2018-08-31 4EG0=2200.0
                ERROR [2018-08-06 10:15:30 000] - ERR: INTTRA/SAFM, MAAGA > CNAQG, 2018-08-01 to 2018-08-31 22G0=1155.0, reasons: [Cannot resolve unloCode: CNAQG, Cannot resolve unloCode: CNAQG]
                ERROR [2018-08-06 10:15:30 000] - ERR: INTTRA/SAFM, MAAGA > CNAQG, 2018-08-01 to 2018-08-31 42G0=1700.0, reasons: [Cannot resolve unloCode: CNAQG, Cannot resolve unloCode: CNAQG]
                ERROR [2018-08-06 10:15:30 000] - ERR: INTTRA/SAFM, MAAGA > CNAQG, 2018-08-01 to 2018-08-31 4EG0=1700.0, reasons: [Cannot resolve unloCode: CNAQG, Cannot resolve unloCode: CNAQG]
                ERROR [2018-08-06 10:15:30 000] - ERR: INTTRA/SAFM, MAAGA > CNAQG, 2018-08-01 to 2018-08-31 22R1=2200.0, reasons: [Cannot resolve unloCode: CNAQG, Cannot resolve unloCode: CNAQG]
                ERROR [2018-08-06 10:15:30 000] - ERR: INTTRA/SAFM, MAAGA > THBKK, 2018-08-01 to 2018-08-31 22G0=1070.0, reasons: [Cannot resolve unloCode: THBKK, Cannot resolve unloCode: THBKK]
                ERROR [2018-08-06 10:15:30 000] - ERR: INTTRA/SAFM, MAAGA > THBKK, 2018-08-01 to 2018-08-31 42G0=1475.0, reasons: [Cannot resolve unloCode: THBKK, Cannot resolve unloCode: THBKK]
                ERROR [2018-08-06 10:15:30 000] - ERR: INTTRA/SAFM, MAAGA > THBKK, 2018-08-01 to 2018-08-31 4EG0=1475.0, reasons: [Cannot resolve unloCode: THBKK, Cannot resolve unloCode: THBKK]
                ERROR [2018-08-06 10:15:30 000] - ERR: INTTRA/SAFM, MAAGA > THBKK, 2018-08-01 to 2018-08-31 22R1=1975.0, reasons: [Cannot resolve unloCode: THBKK, Cannot resolve unloCode: THBKK]
                INFO [2018-08-06 10:15:30 000] - File processing finished.
            """.trimIndent())
            } catch (ex: Exception) {
                fail("S3 bucket log has not been created", ex)
            }
        }

        assertAuthRequestsCount()
    }

    @Test
    fun `should detect and handle duplicate rates`() {
        //given
        val fileName = "INTTRA_SAFM_E2E_FAK_293908213_1.csv"
        val csv = createCsvWithDuplicates()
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
                    "portOfLoad": {
                        "locationId": 275638,
                        "unloCode": "MAAGA",
                        "countryId": 1979,
                        "locationName": "Agadir",
                        "countryName": "MOROCCO",
                        "countryCode": "MA"
                    },
                    "portOfDischarge": {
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
                    "containerTypeDescription": "40 High Cube Dry (4EG0)",
                    "containerDisplayCategory": "General Purpose",
                    "tradeLane":"E2E",
                    "tradeLaneDescription":"EUROPE (MEDITERRANEAN) - FAR EAST",
                    "moveType": "PORT_TO_PORT",
                    "moveTypeDescription": "Port To Port",
                    "routing": [],
                    "totalRate": {
                        "amount": 2660.1654600261127,
                        "currency": "USD"
                    },
                    "charges": [{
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
                        "fxRate": 0.008774123278415013,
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
                        "fxRate": 0.008774123278415013,
                        "baseCurrencyCost": {
                            "amount": 421.15791736392066,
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
                            "amount": 127.79859027018956,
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
                            "amount": 3.6059353271256804,
                            "currency": "USD"
                        },
                        "included": false,
                        "applicable": true
                    }],
                    "dangerousGoodsIndicator": false,
                    "reeferDryUseIndicator": false,
                    "commodityCategory": "FAK",
                    "audit": {
                        "changeLog": [{
                            "dateTimeUtc": "2018-08-06T10:15:30",
                            "updateTrigger": "FILE",
                            "byFilename": "INTTRA_SAFM_E2E_FAK_293908213_1.csv"
                        },
                        {
                            "dateTimeUtc": "2018-08-06T10:15:30",
                            "updateTrigger": "FILE",
                            "byFilename": "INTTRA_SAFM_E2E_FAK_293908213_1.csv"
                        }],
                        "metaData":{},
                        "lastUpdatedUtc": "2018-08-06T10:15:30",
                        "createdUtc": "2018-08-06T10:15:30"
                    },
                    "hashKey": "2",
                    "searchHashKey": "119|MAAGA|JPAXT",
                    "searchRangeKey": "2018-08-31",
                    "version": 2,
                    "amountOfTransshipments": 0
                }]
            }
            """.trimIndent()
        }

        awaitUntilAsserted {
            try {
                val log = s3Client.getObjectAsString(bbRule.fileStorageBucket, "rates/logs/ingestion/2018-08-06/4.log")
                assertThat(log).isEqualTo("""
                INFO [2018-08-06 10:15:30 000] - Message for processing: {
                    "messageId": "f25cc753-20e1-465f-b316-6dce05b0d60b",
                    "workflowId": "f0a51e53-63cf-4760-b221-6daa0713e961",
                    "rootWorkflowId": "ab2c61d0-6db5-494c-8971-6f9927d9412b",
                    "parentWorkflowId": "ab2c61d0-6db5-494c-8971-6f9927d9412b",
                    "bucket": "test-rates-workspace",
                    "fileName": "INTTRA_SAFM_E2E_FAK_293908213_1.csv",
                    "component": "router",
                    "exitStatus": "success",
                    "timestamp": "2018-09-10 09:59:10.33",
                    "projections": {
                        "pickupFileName": "INTTRA_SAFM_E2E_FAK_293908213_1.csv",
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
                INFO [2018-08-06 10:15:30 000] - File processing started: INTTRA_SAFM_E2E_FAK_293908213_1.csv
                INFO [2018-08-06 10:15:30 000] - Format detected: MAERSK_CSV
                DEBUG [2018-08-06 10:15:30 000] - File download: FileStorageItem(bucket=test-rates-workspace, path=INTTRA_SAFM_E2E_FAK_293908213_1.csv, originalFileName=INTTRA_SAFM_E2E_FAK_293908213_1.csv)
                INFO [2018-08-06 10:15:30 000] - OK: 119/SAFM, MAAGA > JPAXT, 2018-08-01 to 2018-08-31 4EG0=2200.0
                ERROR [2018-08-06 10:15:30 000] - ERR: INTTRA/SAFM, MAAGA > CNAQG, 2018-08-01 to 2018-08-31 22G0=1155.0, reasons: [Cannot resolve unloCode: CNAQG, Cannot resolve unloCode: CNAQG]
                ERROR [2018-08-06 10:15:30 000] - ERR: INTTRA/SAFM, MAAGA > CNAQG, 2018-08-01 to 2018-08-31 42G0=1700.0, reasons: [Cannot resolve unloCode: CNAQG, Cannot resolve unloCode: CNAQG]
                ERROR [2018-08-06 10:15:30 000] - ERR: INTTRA/SAFM, MAAGA > CNAQG, 2018-08-01 to 2018-08-31 4EG0=1700.0, reasons: [Cannot resolve unloCode: CNAQG, Cannot resolve unloCode: CNAQG]
                ERROR [2018-08-06 10:15:30 000] - ERR: INTTRA/SAFM, MAAGA > CNAQG, 2018-08-01 to 2018-08-31 22R1=2200.0, reasons: [Cannot resolve unloCode: CNAQG, Cannot resolve unloCode: CNAQG]
                INFO [2018-08-06 10:15:30 000] - OK: 119/SAFM, MAAGA > JPAXT, 2018-08-01 to 2018-08-31 4EG0=1900.0
                WARNING [2018-08-06 10:15:30 000] - Duplicate rates detected.
                INFO [2018-08-06 10:15:30 000] - File processing finished.
            """.trimIndent())
            } catch (ex: Exception) {
                fail("S3 bucket log has not been created", ex)
            }
        }

        assertAuthRequestsCount()
    }

    @Test
    fun `should ingest and extract tradelane from file name correctly`() {
        //given
        val fileName = "rates_v1/INTTRA_SAFM_E2E_FAK_293908213_1.csv"
        val csv = createLegitCsv()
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
                    "portOfLoad": {
                        "locationId": 275638,
                        "unloCode": "MAAGA",
                        "countryId": 1979,
                        "locationName": "Agadir",
                        "countryName": "MOROCCO",
                        "countryCode": "MA"
                    },
                    "portOfDischarge": {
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
                    "containerTypeDescription": "40 High Cube Dry (4EG0)",
                    "containerDisplayCategory":"General Purpose",
                    "tradeLane":"E2E",
                    "tradeLaneDescription":"EUROPE (MEDITERRANEAN) - FAR EAST",
                    "moveType": "PORT_TO_PORT",
                    "moveTypeDescription": "Port To Port",
                    "routing": [],
                    "totalRate": {
                        "amount": 2960.1654600261127,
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
                        "applicable": true,
                        "included": false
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
                        "fxRate": 0.008774123278415013,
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
                        "fxRate": 0.008774123278415013,
                        "baseCurrencyCost": {
                            "amount": 421.15791736392066,
                            "currency": "USD"
                        },
                        "applicable": true,
                        "included": false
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
                            "amount": 127.79859027018956,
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
                            "amount": 3.6059353271256804,
                            "currency": "USD"
                        },
                        "included": false,
                        "applicable": true
                    }],
                    "dangerousGoodsIndicator":false,
                    "reeferDryUseIndicator": false,
                    "commodityCategory": "FAK",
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

        awaitUntilAsserted {
            try {
                val log = s3Client.getObjectAsString(bbRule.fileStorageBucket, "rates/logs/ingestion/2018-08-06/3.log")
                assertThat(log).isEqualTo("""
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
                INFO [2018-08-06 10:15:30 000] - OK: 119/SAFM, MAAGA > JPAXT, 2018-08-01 to 2018-08-31 4EG0=2200.0
                ERROR [2018-08-06 10:15:30 000] - ERR: INTTRA/SAFM, MAAGA > CNAQG, 2018-08-01 to 2018-08-31 22G0=1155.0, reasons: [Cannot resolve unloCode: CNAQG, Cannot resolve unloCode: CNAQG]
                ERROR [2018-08-06 10:15:30 000] - ERR: INTTRA/SAFM, MAAGA > CNAQG, 2018-08-01 to 2018-08-31 42G0=1700.0, reasons: [Cannot resolve unloCode: CNAQG, Cannot resolve unloCode: CNAQG]
                ERROR [2018-08-06 10:15:30 000] - ERR: INTTRA/SAFM, MAAGA > CNAQG, 2018-08-01 to 2018-08-31 4EG0=1700.0, reasons: [Cannot resolve unloCode: CNAQG, Cannot resolve unloCode: CNAQG]
                ERROR [2018-08-06 10:15:30 000] - ERR: INTTRA/SAFM, MAAGA > CNAQG, 2018-08-01 to 2018-08-31 22R1=2200.0, reasons: [Cannot resolve unloCode: CNAQG, Cannot resolve unloCode: CNAQG]
                ERROR [2018-08-06 10:15:30 000] - ERR: INTTRA/SAFM, MAAGA > THBKK, 2018-08-01 to 2018-08-31 22G0=1070.0, reasons: [Cannot resolve unloCode: THBKK, Cannot resolve unloCode: THBKK]
                ERROR [2018-08-06 10:15:30 000] - ERR: INTTRA/SAFM, MAAGA > THBKK, 2018-08-01 to 2018-08-31 42G0=1475.0, reasons: [Cannot resolve unloCode: THBKK, Cannot resolve unloCode: THBKK]
                ERROR [2018-08-06 10:15:30 000] - ERR: INTTRA/SAFM, MAAGA > THBKK, 2018-08-01 to 2018-08-31 4EG0=1475.0, reasons: [Cannot resolve unloCode: THBKK, Cannot resolve unloCode: THBKK]
                ERROR [2018-08-06 10:15:30 000] - ERR: INTTRA/SAFM, MAAGA > THBKK, 2018-08-01 to 2018-08-31 22R1=1975.0, reasons: [Cannot resolve unloCode: THBKK, Cannot resolve unloCode: THBKK]
                INFO [2018-08-06 10:15:30 000] - File processing finished.
            """.trimIndent())
            } catch (ex: Exception) {
                fail("S3 bucket log has not been created", ex)
            }
        }

        assertAuthRequestsCount()
    }

    private fun assertAuthRequestsCount() {
        val countRequestsMatching = bbRule.wireMockServerRule.rule.countRequestsMatching(
                RequestPatternBuilder.newRequestPattern(RequestMethod.GET,
                        UrlPattern.fromOneOf("/auth", null, "/auth", null)).build())
        val ratesBatchAuthCallsCount = 1
        val ratesApiAuthCallsCount = 1
        val carrierScacSafmUnauthorized = 1
        val totalAuthTokenRequests = ratesBatchAuthCallsCount + ratesApiAuthCallsCount + carrierScacSafmUnauthorized

        assertThat(countRequestsMatching.count).isEqualTo(totalAuthTokenRequests)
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

    private fun createLegitCsv(): String {
        return """Receipt;Port of Loading;Port Of Discharge;Delivery;Effective Date;Expiry Date;Service Mode;Commodity Name;Inclusive Surcharge;Charge;Rate Basis;CNTR_20DRY;CNTR_40DRY;CNTR_40HDRY;CNTR_20REEF   NOR;Quote Number;Customer Name;Last Acceptance Date;Contract Number;Carrier
                "MAAGA;;;JPAXT;01-Aug-2018;31-Aug-2018;CY / CY;FAK;DPA,ERS,OPA,SBF,;BAS;PER_CONTAINER;;;2200 USD;;QT-SAFM-30513238-2;INTTRA;08-01-2018 00:00:00;8206755;SAFM"
                "MAAGA;;;JPAXT;01-Aug-2018;31-Aug-2018;CY / CY;FAK;DPA,ERS,OPA,SBF,;CFD;PER_CONTAINER;;;0 USD;;QT-SAFM-30513238-2;INTTRA;08-01-2018 00:00:00;8206755;SAFM"
                "MAAGA;;;JPAXT;01-Aug-2018;31-Aug-2018;CY / CY;FAK;DPA,ERS,OPA,SBF,;CFO;PER_CONTAINER;;;0 USD;;QT-SAFM-30513238-2;INTTRA;08-01-2018 00:00:00;8206755;SAFM"
                "MAAGA;;;JPAXT;01-Aug-2018;31-Aug-2018;CY / CY;FAK;DPA,ERS,OPA,SBF,;DDF;PER_DOC;;;3000 JPY;;QT-SAFM-30513238-2;INTTRA;08-01-2018 00:00:00;8206755;SAFM"
                "MAAGA;;;JPAXT;01-Aug-2018;31-Aug-2018;CY / CY;FAK;DPA,ERS,OPA,SBF,;DHC;PER_CONTAINER;;;48000 JPY;;QT-SAFM-30513238-2;INTTRA;08-01-2018 00:00:00;8206755;SAFM"
                "MAAGA;;;JPAXT;01-Aug-2018;31-Aug-2018;CY / CY;FAK;DPA,ERS,OPA,SBF,;ODF;PER_DOC;;;310 MAD;;QT-SAFM-30513238-2;INTTRA;08-01-2018 00:00:00;8206755;SAFM"
                "MAAGA;;;JPAXT;01-Aug-2018;31-Aug-2018;CY / CY;FAK;DPA,ERS,OPA,SBF,;PSS;PER_CONTAINER;;;0 USD;;QT-SAFM-30513238-2;INTTRA;08-01-2018 00:00:00;8206755;SAFM"
                "MAAGA;;;JPAXT;01-Aug-2018;31-Aug-2018;CY / CY;FAK;DPA,ERS,OPA,SBF,;OHC;PER_CONTAINER;;;1205 MAD;;QT-SAFM-30513238-2;INTTRA;08-01-2018 00:00:00;8206755;SAFM"
                "MAAGA;;;JPAXT;01-Aug-2018;31-Aug-2018;CY / CY;FAK;DPA,ERS,OPA,SBF,;EBS;PER_CONTAINER;;;120 USD;;QT-SAFM-30513238-2;INTTRA;08-01-2018 00:00:00;8206755;SAFM"
                "MAAGA;;;JPAXT;01-Aug-2018;31-Aug-2018;CY / CY;FAK;DPA,ERS,OPA,SBF,;FRI;PER_CONTAINER;;;860 MAD;;QT-SAFM-30513238-2;INTTRA;08-01-2018 00:00:00;8206755;SAFM"
                "MAAGA;;;JPAXT;01-Aug-2018;31-Aug-2018;CY / CY;FAK;DPA,ERS,OPA,SBF,;GTE;TON;;;34 MAD;;QT-SAFM-30513238-2;INTTRA;08-01-2018 00:00:00;8206755;SAFM"
                "MAAGA;;;CNAQG;01-Aug-2018;31-Aug-2018;CY / CY;FAK;DPA,ERS,OPA,SBF,;BAS;PER_CONTAINER;1155 USD;1700 USD;1700 USD;2200 USD;QT-SAFM-30513238-2;INTTRA;08-01-2018 00:00:00;8206755;SAFM"
                "MAAGA;;;CNAQG;01-Aug-2018;31-Aug-2018;CY / CY;FAK;DPA,ERS,OPA,SBF,;CFD;PER_CONTAINER;0 USD;0 USD;0 USD;0 USD;QT-SAFM-30513238-2;INTTRA;08-01-2018 00:00:00;8206755;SAFM"
                "MAAGA;;;CNAQG;01-Aug-2018;31-Aug-2018;CY / CY;FAK;DPA,ERS,OPA,SBF,;CFO;PER_CONTAINER;0 USD;0 USD;0 USD;0 USD;QT-SAFM-30513238-2;INTTRA;08-01-2018 00:00:00;8206755;SAFM"
                "MAAGA;;;CNAQG;01-Aug-2018;31-Aug-2018;CY / CY;FAK;DPA,ERS,OPA,SBF,;DDF;PER_DOC;450 CNY;450 CNY;450 CNY;450 CNY;QT-SAFM-30513238-2;INTTRA;08-01-2018 00:00:00;8206755;SAFM"
                "MAAGA;;;CNAQG;01-Aug-2018;31-Aug-2018;CY / CY;FAK;DPA,ERS,OPA,SBF,;DHC;PER_CONTAINER;625 CNY;980 CNY;980 CNY;1380 CNY;QT-SAFM-30513238-2;INTTRA;08-01-2018 00:00:00;8206755;SAFM"
                "MAAGA;;;CNAQG;01-Aug-2018;31-Aug-2018;CY / CY;FAK;DPA,ERS,OPA,SBF,;IMP;PER_CONTAINER;74 CNY;111 CNY;111 CNY;111 CNY;QT-SAFM-30513238-2;INTTRA;08-01-2018 00:00:00;8206755;SAFM"
                "MAAGA;;;CNAQG;01-Aug-2018;31-Aug-2018;CY / CY;FAK;DPA,ERS,OPA,SBF,;ODF;PER_DOC;310 MAD;310 MAD;310 MAD;310 MAD;QT-SAFM-30513238-2;INTTRA;08-01-2018 00:00:00;8206755;SAFM"
                "MAAGA;;;CNAQG;01-Aug-2018;31-Aug-2018;CY / CY;FAK;DPA,ERS,OPA,SBF,;PSS;PER_CONTAINER;0 USD;0 USD;0 USD;0 USD;QT-SAFM-30513238-2;INTTRA;08-01-2018 00:00:00;8206755;SAFM"
                "MAAGA;;;CNAQG;01-Aug-2018;31-Aug-2018;CY / CY;FAK;DPA,ERS,OPA,SBF,;OHC;PER_CONTAINER;1110 MAD;1205 MAD;1205 MAD;1205 MAD;QT-SAFM-30513238-2;INTTRA;08-01-2018 00:00:00;8206755;SAFM"
                "MAAGA;;;CNAQG;01-Aug-2018;31-Aug-2018;CY / CY;FAK;DPA,ERS,OPA,SBF,;EBS;PER_CONTAINER;60 USD;120 USD;120 USD;120 USD;QT-SAFM-30513238-2;INTTRA;08-01-2018 00:00:00;8206755;SAFM"
                "MAAGA;;;CNAQG;01-Aug-2018;31-Aug-2018;CY / CY;FAK;DPA,ERS,OPA,SBF,;FRI;PER_CONTAINER;230 MAD;860 MAD;860 MAD;860 MAD;QT-SAFM-30513238-2;INTTRA;08-01-2018 00:00:00;8206755;SAFM"
                "MAAGA;;;CNAQG;01-Aug-2018;31-Aug-2018;CY / CY;FAK;DPA,ERS,OPA,SBF,;GTE;PER_CONTAINER;9 MAD;34 MAD;34 MAD;34 MAD;QT-SAFM-30513238-2;INTTRA;08-01-2018 00:00:00;8206755;SAFM"
                "MAAGA;;;THBKK;01-Aug-2018;31-Aug-2018;CY / CY;FAK;DPA,ERS,OPA,SBF,;BAS;PER_CONTAINER;1070 USD;1475 USD;1475 USD;1975 USD;QT-SAFM-30513238-2;INTTRA;08-01-2018 00:00:00;8206755;SAFM"
                "MAAGA;;;THBKK;01-Aug-2018;31-Aug-2018;CY / CY;FAK;DPA,ERS,OPA,SBF,;CFD;PER_CONTAINER;0 USD;0 USD;0 USD;0 USD;QT-SAFM-30513238-2;INTTRA;08-01-2018 00:00:00;8206755;SAFM"
                "MAAGA;;;THBKK;01-Aug-2018;31-Aug-2018;CY / CY;FAK;DPA,ERS,OPA,SBF,;CFO;PER_CONTAINER;0 USD;0 USD;0 USD;0 USD;QT-SAFM-30513238-2;INTTRA;08-01-2018 00:00:00;8206755;SAFM"
                "MAAGA;;;THBKK;01-Aug-2018;31-Aug-2018;CY / CY;FAK;DPA,ERS,OPA,SBF,;DDF;PER_DOC;1200 THB;1200 THB;1200 THB;1200 THB;QT-SAFM-30513238-2;INTTRA;08-01-2018 00:00:00;8206755;SAFM"
                "MAAGA;;;THBKK;01-Aug-2018;31-Aug-2018;CY / CY;FAK;DPA,ERS,OPA,SBF,;DHC;PER_CONTAINER;2800 THB;4300 THB;4300 THB;4300 THB;QT-SAFM-30513238-2;INTTRA;08-01-2018 00:00:00;8206755;SAFM"
                "MAAGA;;;THBKK;01-Aug-2018;31-Aug-2018;CY / CY;FAK;DPA,ERS,OPA,SBF,;IMP;PER_CONTAINER;1950 THB;3330 THB;3330 THB;3330 THB;QT-SAFM-30513238-2;INTTRA;08-01-2018 00:00:00;8206755;SAFM"
                "MAAGA;;;THBKK;01-Aug-2018;31-Aug-2018;CY / CY;FAK;DPA,ERS,OPA,SBF,;ODF;PER_DOC;310 MAD;310 MAD;310 MAD;310 MAD;QT-SAFM-30513238-2;INTTRA;08-01-2018 00:00:00;8206755;SAFM"
                "MAAGA;;;THBKK;01-Aug-2018;31-Aug-2018;CY / CY;FAK;DPA,ERS,OPA,SBF,;PSS;PER_CONTAINER;0 USD;0 USD;0 USD;0 USD;QT-SAFM-30513238-2;INTTRA;08-01-2018 00:00:00;8206755;SAFM"
                "MAAGA;;;THBKK;01-Aug-2018;31-Aug-2018;CY / CY;FAK;DPA,ERS,OPA,SBF,;OHC;PER_CONTAINER;1110 MAD;1205 MAD;1205 MAD;1205 MAD;QT-SAFM-30513238-2;INTTRA;08-01-2018 00:00:00;8206755;SAFM"
                "MAAGA;;;THBKK;01-Aug-2018;31-Aug-2018;CY / CY;FAK;DPA,ERS,OPA,SBF,;EBS;PER_CONTAINER;60 MRU;120 USD;120 USD;120 USD;QT-SAFM-30513238-2;INTTRA;08-01-2018 00:00:00;8206755;SAFM"
                "MAAGA;;;THBKK;01-Aug-2018;31-Aug-2018;CY / CY;FAK;DPA,ERS,OPA,SBF,;FRI;PER_CONTAINER;230 MAD;860 MAD;860 MAD;860 MAD;QT-SAFM-30513238-2;INTTRA;08-01-2018 00:00:00;8206755;SAFM"
                "MAAGA;;;THBKK;01-Aug-2018;31-Aug-2018;CY / CY;FAK;DPA,ERS,OPA,SBF,;GTE;PER_CONTAINER;9 MAD;34 MAD;34 MAD;34 MAD;QT-SAFM-30513238-2;INTTRA;08-01-2018 00:00:00;8206755;SAFM"""".trimIndent()
    }

    private fun createCsvWithDuplicates(): String {
        return """Receipt;Port of Loading;Port Of Discharge;Delivery;Effective Date;Expiry Date;Service Mode;Commodity Name;Inclusive Surcharge;Charge;Rate Basis;CNTR_20DRY;CNTR_40DRY;CNTR_40HDRY;CNTR_20REEF   NOR;Quote Number;Customer Name;Last Acceptance Date;Contract Number;Carrier
                "MAAGA;;;JPAXT;01-Aug-2018;31-Aug-2018;CY / CY;FAK;DPA,ERS,OPA,SBF,;BAS;PER_CONTAINER;;;2200 USD;;QT-SAFM-30513238-2;INTTRA;08-01-2018 00:00:00;8206755;SAFM"
                "MAAGA;;;JPAXT;01-Aug-2018;31-Aug-2018;CY / CY;FAK;DPA,ERS,OPA,SBF,;CFD;PER_CONTAINER;;;0 USD;;QT-SAFM-30513238-2;INTTRA;08-01-2018 00:00:00;8206755;SAFM"
                "MAAGA;;;JPAXT;01-Aug-2018;31-Aug-2018;CY / CY;FAK;DPA,ERS,OPA,SBF,;CFO;PER_CONTAINER;;;0 USD;;QT-SAFM-30513238-2;INTTRA;08-01-2018 00:00:00;8206755;SAFM"
                "MAAGA;;;JPAXT;01-Aug-2018;31-Aug-2018;CY / CY;FAK;DPA,ERS,OPA,SBF,;DDF;PER_DOC;;;3000 JPY;;QT-SAFM-30513238-2;INTTRA;08-01-2018 00:00:00;8206755;SAFM"
                "MAAGA;;;JPAXT;01-Aug-2018;31-Aug-2018;CY / CY;FAK;DPA,ERS,OPA,SBF,;DHC;PER_CONTAINER;;;48000 JPY;;QT-SAFM-30513238-2;INTTRA;08-01-2018 00:00:00;8206755;SAFM"
                "MAAGA;;;JPAXT;01-Aug-2018;31-Aug-2018;CY / CY;FAK;DPA,ERS,OPA,SBF,;ODF;PER_DOC;;;310 MAD;;QT-SAFM-30513238-2;INTTRA;08-01-2018 00:00:00;8206755;SAFM"
                "MAAGA;;;JPAXT;01-Aug-2018;31-Aug-2018;CY / CY;FAK;DPA,ERS,OPA,SBF,;PSS;PER_CONTAINER;;;0 USD;;QT-SAFM-30513238-2;INTTRA;08-01-2018 00:00:00;8206755;SAFM"
                "MAAGA;;;JPAXT;01-Aug-2018;31-Aug-2018;CY / CY;FAK;DPA,ERS,OPA,SBF,;OHC;PER_CONTAINER;;;1205 MAD;;QT-SAFM-30513238-2;INTTRA;08-01-2018 00:00:00;8206755;SAFM"
                "MAAGA;;;JPAXT;01-Aug-2018;31-Aug-2018;CY / CY;FAK;DPA,ERS,OPA,SBF,;EBS;PER_CONTAINER;;;120 USD;;QT-SAFM-30513238-2;INTTRA;08-01-2018 00:00:00;8206755;SAFM"
                "MAAGA;;;JPAXT;01-Aug-2018;31-Aug-2018;CY / CY;FAK;DPA,ERS,OPA,SBF,;FRI;PER_CONTAINER;;;860 MAD;;QT-SAFM-30513238-2;INTTRA;08-01-2018 00:00:00;8206755;SAFM"
                "MAAGA;;;JPAXT;01-Aug-2018;31-Aug-2018;CY / CY;FAK;DPA,ERS,OPA,SBF,;GTE;TON;;;34 MAD;;QT-SAFM-30513238-2;INTTRA;08-01-2018 00:00:00;8206755;SAFM"
                "MAAGA;;;CNAQG;01-Aug-2018;31-Aug-2018;CY / CY;FAK;DPA,ERS,OPA,SBF,;BAS;PER_CONTAINER;1155 USD;1700 USD;1700 USD;2200 USD;QT-SAFM-30513238-2;INTTRA;08-01-2018 00:00:00;8206755;SAFM"
                "MAAGA;;;CNAQG;01-Aug-2018;31-Aug-2018;CY / CY;FAK;DPA,ERS,OPA,SBF,;CFD;PER_CONTAINER;0 USD;0 USD;0 USD;0 USD;QT-SAFM-30513238-2;INTTRA;08-01-2018 00:00:00;8206755;SAFM"
                "MAAGA;;;CNAQG;01-Aug-2018;31-Aug-2018;CY / CY;FAK;DPA,ERS,OPA,SBF,;CFO;PER_CONTAINER;0 USD;0 USD;0 USD;0 USD;QT-SAFM-30513238-2;INTTRA;08-01-2018 00:00:00;8206755;SAFM"
                "MAAGA;;;CNAQG;01-Aug-2018;31-Aug-2018;CY / CY;FAK;DPA,ERS,OPA,SBF,;DDF;PER_DOC;450 CNY;450 CNY;450 CNY;450 CNY;QT-SAFM-30513238-2;INTTRA;08-01-2018 00:00:00;8206755;SAFM"
                "MAAGA;;;CNAQG;01-Aug-2018;31-Aug-2018;CY / CY;FAK;DPA,ERS,OPA,SBF,;DHC;PER_CONTAINER;625 CNY;980 CNY;980 CNY;1380 CNY;QT-SAFM-30513238-2;INTTRA;08-01-2018 00:00:00;8206755;SAFM"
                "MAAGA;;;CNAQG;01-Aug-2018;31-Aug-2018;CY / CY;FAK;DPA,ERS,OPA,SBF,;IMP;PER_CONTAINER;74 CNY;111 CNY;111 CNY;111 CNY;QT-SAFM-30513238-2;INTTRA;08-01-2018 00:00:00;8206755;SAFM"
                "MAAGA;;;CNAQG;01-Aug-2018;31-Aug-2018;CY / CY;FAK;DPA,ERS,OPA,SBF,;ODF;PER_DOC;310 MAD;310 MAD;310 MAD;310 MAD;QT-SAFM-30513238-2;INTTRA;08-01-2018 00:00:00;8206755;SAFM"
                "MAAGA;;;CNAQG;01-Aug-2018;31-Aug-2018;CY / CY;FAK;DPA,ERS,OPA,SBF,;PSS;PER_CONTAINER;0 USD;0 USD;0 USD;0 USD;QT-SAFM-30513238-2;INTTRA;08-01-2018 00:00:00;8206755;SAFM"
                "MAAGA;;;CNAQG;01-Aug-2018;31-Aug-2018;CY / CY;FAK;DPA,ERS,OPA,SBF,;OHC;PER_CONTAINER;1110 MAD;1205 MAD;1205 MAD;1205 MAD;QT-SAFM-30513238-2;INTTRA;08-01-2018 00:00:00;8206755;SAFM"
                "MAAGA;;;CNAQG;01-Aug-2018;31-Aug-2018;CY / CY;FAK;DPA,ERS,OPA,SBF,;EBS;PER_CONTAINER;60 USD;120 USD;120 USD;120 USD;QT-SAFM-30513238-2;INTTRA;08-01-2018 00:00:00;8206755;SAFM"
                "MAAGA;;;CNAQG;01-Aug-2018;31-Aug-2018;CY / CY;FAK;DPA,ERS,OPA,SBF,;FRI;PER_CONTAINER;230 MAD;860 MAD;860 MAD;860 MAD;QT-SAFM-30513238-2;INTTRA;08-01-2018 00:00:00;8206755;SAFM"
                "MAAGA;;;CNAQG;01-Aug-2018;31-Aug-2018;CY / CY;FAK;DPA,ERS,OPA,SBF,;GTE;PER_CONTAINER;9 MAD;34 MAD;34 MAD;34 MAD;QT-SAFM-30513238-2;INTTRA;08-01-2018 00:00:00;8206755;SAFM"
                "MAAGA;;;JPAXT;01-Aug-2018;31-Aug-2018;CY / CY;FAK;DPA,ERS,OPA,SBF,;BAS;PER_CONTAINER;;;1900 USD;;QT-SAFM-30513238-2;INTTRA;08-01-2018 00:00:00;8206755;SAFM"
                "MAAGA;;;JPAXT;01-Aug-2018;31-Aug-2018;CY / CY;FAK;DPA,ERS,OPA,SBF,;CFD;PER_CONTAINER;;;0 USD;;QT-SAFM-30513238-2;INTTRA;08-01-2018 00:00:00;8206755;SAFM"
                "MAAGA;;;JPAXT;01-Aug-2018;31-Aug-2018;CY / CY;FAK;DPA,ERS,OPA,SBF,;CFO;PER_CONTAINER;;;0 USD;;QT-SAFM-30513238-2;INTTRA;08-01-2018 00:00:00;8206755;SAFM"
                "MAAGA;;;JPAXT;01-Aug-2018;31-Aug-2018;CY / CY;FAK;DPA,ERS,OPA,SBF,;DDF;PER_DOC;;;3000 JPY;;QT-SAFM-30513238-2;INTTRA;08-01-2018 00:00:00;8206755;SAFM"
                "MAAGA;;;JPAXT;01-Aug-2018;31-Aug-2018;CY / CY;FAK;DPA,ERS,OPA,SBF,;DHC;PER_CONTAINER;;;48000 JPY;;QT-SAFM-30513238-2;INTTRA;08-01-2018 00:00:00;8206755;SAFM"
                "MAAGA;;;JPAXT;01-Aug-2018;31-Aug-2018;CY / CY;FAK;DPA,ERS,OPA,SBF,;ODF;PER_DOC;;;310 MAD;;QT-SAFM-30513238-2;INTTRA;08-01-2018 00:00:00;8206755;SAFM"
                "MAAGA;;;JPAXT;01-Aug-2018;31-Aug-2018;CY / CY;FAK;DPA,ERS,OPA,SBF,;PSS;PER_CONTAINER;;;0 USD;;QT-SAFM-30513238-2;INTTRA;08-01-2018 00:00:00;8206755;SAFM"
                "MAAGA;;;JPAXT;01-Aug-2018;31-Aug-2018;CY / CY;FAK;DPA,ERS,OPA,SBF,;OHC;PER_CONTAINER;;;1205 MAD;;QT-SAFM-30513238-2;INTTRA;08-01-2018 00:00:00;8206755;SAFM"
                "MAAGA;;;JPAXT;01-Aug-2018;31-Aug-2018;CY / CY;FAK;DPA,ERS,OPA,SBF,;EBS;PER_CONTAINER;;;120 USD;;QT-SAFM-30513238-2;INTTRA;08-01-2018 00:00:00;8206755;SAFM"
                "MAAGA;;;JPAXT;01-Aug-2018;31-Aug-2018;CY / CY;FAK;DPA,ERS,OPA,SBF,;FRI;PER_CONTAINER;;;860 MAD;;QT-SAFM-30513238-2;INTTRA;08-01-2018 00:00:00;8206755;SAFM"
                "MAAGA;;;JPAXT;01-Aug-2018;31-Aug-2018;CY / CY;FAK;DPA,ERS,OPA,SBF,;GTE;TON;;;34 MAD;;QT-SAFM-30513238-2;INTTRA;08-01-2018 00:00:00;8206755;SAFM"""".trimIndent()
    }
}