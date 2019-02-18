package com.inttra.mercury.rates.integrationtests.rates

import com.inttra.atlantida.utils.awaitUntilAsserted
import com.inttra.atlantida.utils.shouldBe
import com.inttra.atlantida.utils.toJson
import com.inttra.mercury.rates.integrationtests.functions.RatesFunctions
import com.inttra.mercury.rates.integrationtests.functions.RatesXmlTemplates
import com.inttra.mercury.rates.integrationtests.rules.RatesBBRule
import org.junit.Rule
import org.junit.Test

class EvergreenOceanFreightChargeBBTest {
    @get:Rule
    val bbRule = RatesBBRule()
    val sqsClient = bbRule.embeddedSqsRule.createSQSClient()
    val s3Client = bbRule.embeddedS3Rule.createS3Client()

    @Test
    fun `should calculate price per ocean freight charge correctly`() {
        //given
        val fileName = "INTTRA_EGLV_201909221322.xml"
        val ratesXml = RatesXmlTemplates.createOceanFreightRate()
        val notification = createNotification(bbRule.fileStorageBucket, fileName)

        //when
        s3Client.putObject(bbRule.fileStorageBucket, fileName, ratesXml)
        sqsClient.sendMessage("queue/${bbRule.inboundQueue}", notification)

        //then
        awaitUntilAsserted {
            val rates = RatesFunctions.searchRates("BEANR", "USNYC", "2018-09-01", "2018-10-01")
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
                     "contractNumber": "7720006",
                     "effectiveFrom": "2018-09-01",
                     "effectiveUntil": "2018-10-01",
                     "containerType": "4EG0",
                     "containerTypeDescription": "40 High Cube Dry (4EG0)",
                     "containerDisplayCategory": "General Purpose",
                     "tradeLane": "AW",
                     "tradeLaneDescription": "CANADA TO WEST COAST OF SOUTH AMERICA, EAST CARIBBEAN AND CENTRAL AMERICA",
                     "moveType": "PORT_TO_PORT",
                     "moveTypeDescription": "Port To Port",
                     "routing": [],
                     "transshipments": [],
                     "totalRate": {
                        "amount": 1690.5,
                        "currency": "USD"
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
                              "amount": 220.5,
                              "currency": "USD"
                           },
                           "percentage": {
                              "percentage": 15.0
                           },
                           "rateBasis": "PER_OCEAN_FREIGHT",
                           "fxRate": 1.0,
                           "baseCurrencyCost": {
                              "amount": 220.5,
                              "currency": "USD"
                           },
                           "included": false,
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
                        "metaData":{},
                        "lastUpdatedUtc": "2018-08-06T10:15:30",
                        "createdUtc": "2018-08-06T10:15:30"
                     },
                     "hashKey": "2",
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