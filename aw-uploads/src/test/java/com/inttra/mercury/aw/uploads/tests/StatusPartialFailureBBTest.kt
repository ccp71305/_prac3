package com.inttra.mercury.aw.uploads.tests

import com.github.tomakehurst.wiremock.client.WireMock
import com.inttra.atlantida.appianway.AppianWayConstants
import com.inttra.atlantida.utils.awaitUntilAsserted
import com.inttra.atlantida.utils.shouldBe
import com.inttra.atlantida.utils.toJson
import com.inttra.mercury.aw.uploads.functions.StatusFunctions
import com.inttra.mercury.aw.uploads.functions.TxWorkflowMockFunctions
import com.inttra.mercury.aw.uploads.rules.AwUploadsBBRule
import org.junit.Rule
import org.junit.Test

class StatusPartialFailureBBTest {
    @get:Rule
    val bbRule = AwUploadsBBRule()

    private val wireMockFunctions = TxWorkflowMockFunctions(bbRule.wireMockServerRule.rule)

    @Test
    fun `should process events for partial success`() {
        //given
        val uniqueId = "0"
        val application = "rates"
        StatusFunctions.initTracking(uniqueId, application, "rate", "rates.csv",
                1000, "", "", "") {
            statusCode(200)
        }

        //when
        wireMockFunctions.mock(workflowsByIdResponse, mapOf(
                AppianWayConstants.Projection.UPLOAD_TRACKING_ID to WireMock.equalTo(uniqueId),
                "size" to WireMock.matching("\\d+")))
        wireMockFunctions.mock(workflowsBySuccessResponse, mapOf(
                AppianWayConstants.Token.UPLOAD_TRACKING_SUCCESS to WireMock.equalTo(uniqueId),
                "size" to WireMock.matching("\\d+")))
        wireMockFunctions.mock(workflowsByFailureResponse, mapOf(
                AppianWayConstants.Token.UPLOAD_TRACKING_FAILURE to WireMock.equalTo(uniqueId),
                "size" to WireMock.matching("\\d+")))

        //then
        awaitUntilAsserted {
            val uploadStatus = StatusFunctions.statusByApplication(application)
            uploadStatus.toJson() shouldBe
                    """
                    {
                        "hasNextPage": false,
                        "uploadStatuses": [
                            {
                                "fileName": "rates.csv",
                                "dataApplication": "rates",
                                "type": "rate",
                                "uploadTrackingId": "0",
                                "uploadDate": "2018-11-19 10:15:30",
                                "lastUpdateDateTime": "2018-11-19 10:15:30",
                                "globalParticipantId": 119,
                                "uploadedBy": "SYSTEM",
                                "statusType": "FAILED",
                                "errors": [],
                                "amountOfItems": 3,
                                "amountOfSuccessfulItems": 2,
                                "amountOfFailedItems": 1
                            }
                        ]
                    }""".trimIndent()

            StatusFunctions.statusById(uploadStatus.uploadStatuses.first().uploadTrackingId)!!.toJson() shouldBe """
                {
                    "fileName": "rates.csv",
                    "dataApplication": "rates",
                    "type": "rate",
                    "uploadTrackingId": "0",
                    "uploadDate": "2018-11-19 10:15:30",
                    "lastUpdateDateTime": "2018-11-19 10:15:30",
                    "globalParticipantId": 119,
                    "uploadedBy": "SYSTEM",
                    "statusType": "FAILED",
                    "errors": ["Base charge code BAS is not present."],
                    "amountOfItems": 3,
                    "amountOfSuccessfulItems": 2,
                    "amountOfFailedItems": 1
                }
            """.trimIndent()
        }
    }

    private val workflowsByIdResponse = """
    {
        "total": 1,
        "workflows": [
            {
                "aw-uploads-batch-size": "3",
                "aw-uploads-tracking-id": "054a1cb7-a50e-4bf4-9030-95b9fa8c13bc",
                "context": "publishRate",
                "direction": "inbound",
                "endTimestamp": "2019-03-19 14:54:03.28",
                "format": "RATES",
                "inboundS3FileName": "Rates_v1/20190319/carriers/mram5167/JF HILLEBRAND_MAEU_E2W_FAK_293908218_7.csv",
                "mftId": "mram5167",
                "parentWorkflowId": "63b814c9-f0a7-42ec-afb6-6a0a046375af",
                "rootWorkflowId": "63b814c9-f0a7-42ec-afb6-6a0a046375af",
                "startTimestamp": "2019-03-19 14:54:02.73",
                "type": "child",
                "workflowId": "6de25f56-fb95-4a0d-afa0-453acf6366ae"
            }
        ]
    }
    """.trimIndent()

    private val workflowsBySuccessResponse = """
    {
        "total": 2,
        "workflows": [
            {
                "aw-uploads-tracking-success": "054a1cb7-a50e-4bf4-9030-95b9fa8c13bc",
                "endTimestamp": "2019-03-19 14:54:03.62",
                "parentWorkflowId": "6de25f56-fb95-4a0d-afa0-453acf6366ae",
                "rootWorkflowId": "63b814c9-f0a7-42ec-afb6-6a0a046375af",
                "startTimestamp": "2019-03-19 14:54:03.16",
                "type": "child",
                "workflowId": "f3990ec3-b635-4637-91bb-2c341636318e"
            },
            {
                "aw-uploads-tracking-success": "054a1cb7-a50e-4bf4-9030-95b9fa8c13bc",
                "endTimestamp": "2019-03-19 14:54:03.28",
                "parentWorkflowId": "6de25f56-fb95-4a0d-afa0-453acf6366ae",
                "rootWorkflowId": "63b814c9-f0a7-42ec-afb6-6a0a046375af",
                "startTimestamp": "2019-03-19 14:54:03.11",
                "type": "child",
                "workflowId": "33969bf9-c273-4226-be8e-e0895d31d33e"
            }
        ]
    }
    """.trimIndent()

    private val workflowsByFailureResponse = """
    {
        "total": 1,
        "workflows": [
            {
                "aw-uploads-tracking-failure": "054a1cb7-a50e-4bf4-9030-95b9fa8c13bc",
                "aw-uploads-error-message" : "Base charge code BAS is not present.",
                "endTimestamp": "2019-03-19 14:54:03.62",
                "parentWorkflowId": "6de25f56-fb95-4a0d-afa0-453acf6366ae",
                "rootWorkflowId": "63b814c9-f0a7-42ec-afb6-6a0a046375af",
                "startTimestamp": "2019-03-19 14:54:03.16",
                "type": "child",
                "workflowId": "b4990ec3-b635-4637-91bb-2c341636318e"
            }
        ]
    }
    """.trimIndent()
}