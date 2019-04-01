package com.inttra.mercury.aw.uploads.tests

import com.github.tomakehurst.wiremock.client.WireMock.equalTo
import com.github.tomakehurst.wiremock.client.WireMock.matching
import com.inttra.atlantida.appianway.AppianWayConstants.Projection
import com.inttra.atlantida.appianway.AppianWayConstants.Token
import com.inttra.atlantida.utils.awaitUntilAsserted
import com.inttra.atlantida.utils.shouldBe
import com.inttra.atlantida.utils.toJson
import com.inttra.mercury.aw.uploads.functions.StatusFunctions
import com.inttra.mercury.aw.uploads.functions.TxWorkflowMockFunctions
import com.inttra.mercury.aw.uploads.functions.UploadFunctions
import com.inttra.mercury.aw.uploads.rules.AwUploadsBBRule
import org.hamcrest.Matchers
import org.junit.Rule
import org.junit.Test
import javax.ws.rs.core.Response

class StatusFailedBBTest {
    @get:Rule
    val bbRule = AwUploadsBBRule()

    private val wireMockFunctions = TxWorkflowMockFunctions(bbRule.wireMockServerRule.rule)

    @Test
    fun `should update upload status to failed eventually`() {
        //given
        val json = """{"forecast": "it will be sunny tomorrow"}"""
        val fileName = "forecasts20181011.xlsx"
        val application = "cfast"
        val type = "forecast"
        val uniqueId = "0"

        wireMockFunctions.mock(workflowsByIdResponse, mapOf(
                Projection.UPLOAD_TRACKING_ID to equalTo(uniqueId),
                "size" to matching("\\d+")))
        wireMockFunctions.mock(workflowsBySuccessResponse, mapOf(
                Token.UPLOAD_TRACKING_SUCCESS to equalTo(uniqueId),
                "size" to matching("\\d+")))
        wireMockFunctions.mock(workflowsByFailureCountResponse, mapOf(
                Token.UPLOAD_TRACKING_FAILURE to equalTo(uniqueId),
                "size" to equalTo("0")))
        wireMockFunctions.mock(workflowsByFailureInitResponse, mapOf(
                Token.UPLOAD_TRACKING_FAILURE to equalTo(uniqueId),
                "size" to equalTo("1000")))
        wireMockFunctions.mock(workflowsByFailureResponse, mapOf(
                Token.UPLOAD_TRACKING_FAILURE to equalTo(uniqueId),
                "size" to equalTo("1000"),
                "from" to equalTo("7")))

        //when/then
        UploadFunctions.uploadJson(json, application, type, fileName) {
            statusCode(Response.Status.OK.statusCode)
            body(Matchers.equalTo("""{"uploadTrackingId":"${uniqueId}"}"""))
        }

        //then
        awaitUntilAsserted {
            StatusFunctions.statusById(uniqueId)!!.toJson() shouldBe
                    """{
                        "fileName": "forecasts20181011.xlsx",
                        "dataApplication": "cfast",
                        "type": "forecast",
                        "uploadTrackingId": "0",
                        "uploadDate": "2018-11-19 10:15:30",
                        "lastUpdateDateTime": "2018-11-19 10:15:30",
                        "globalParticipantId": 119,
                        "uploadedBy": "dev test",
                        "statusType": "FAILED",
                        "errors": ["Errors fetched ok."],
                        "amountOfItems": 1007,
                        "amountOfSuccessfulItems": 0,
                        "amountOfFailedItems": 1007
                    }""".trimIndent()
        }

        awaitUntilAsserted {
            StatusFunctions.statusByApplication(application).toJson() shouldBe
                    """{
                        "hasNextPage": false,
                        "uploadStatuses": [{
                            "fileName": "forecasts20181011.xlsx",
                            "dataApplication": "cfast",
                            "type": "forecast",
                            "uploadTrackingId": "0",
                            "uploadDate": "2018-11-19 10:15:30",
                            "lastUpdateDateTime": "2018-11-19 10:15:30",
                            "globalParticipantId": 119,
                            "uploadedBy": "dev test",
                            "statusType": "FAILED",
                            "errors": [],
                            "amountOfItems": 1007,
                            "amountOfSuccessfulItems": 0,
                            "amountOfFailedItems": 1007
                        }]
                    }""".trimIndent()
        }

        awaitUntilAsserted {
            StatusFunctions.statusByApplicationAndType(application, type).toJson() shouldBe
                    """{
                    "hasNextPage": false,
                    "uploadStatuses": [{
                        "fileName": "forecasts20181011.xlsx",
                        "dataApplication": "cfast",
                        "type": "forecast",
                        "uploadTrackingId": "0",
                        "uploadDate": "2018-11-19 10:15:30",
                        "lastUpdateDateTime": "2018-11-19 10:15:30",
                        "globalParticipantId": 119,
                        "uploadedBy": "dev test",
                        "statusType": "FAILED",
                        "errors": [],
                        "amountOfItems": 1007,
                        "amountOfSuccessfulItems": 0,
                        "amountOfFailedItems": 1007
                    }]
                }""".trimIndent()
        }
    }

    private val workflowsByIdResponse = """{
        "total": 2,
        "workflows": [
            {
                "aw-uploads-batch-size": "1007",
                "aw-uploads-tracking-id": "0",
                "context": "publishCFast",
                "direction": "inbound",
                "endTimestamp": "2018-12-17 19:01:21.78",
                "format": "CFast_Forecast",
                "parentWorkflowId": "27c28762-cbdf-4b55-926f-8f0f7c42a234",
                "rootWorkflowId": "27c28762-cbdf-4b55-926f-8f0f7c42a234",
                "startTimestamp": "2018-12-17 19:01:08.52",
                "status": "failure",
                "type": "child",
                "workflowId": "e65ba5a1-4756-4c87-8bef-80c4c0cb9dc6"
            },
            {
                "aw-uploads-company-id": "942247",
                "aw-uploads-firstname": "apple",
                "aw-uploads-loginname": "venkat.ganga+1@inttra.com",
                "aw-uploads-surname": "???",
                "aw-uploads-tracking-id": "0",
                "aw-uploads-user-id": "100300",
                "endTimestamp": "2018-12-17 19:01:08.62",
                "fileType": "CFast_Forecast",
                "inboundS3FileName": "CFast_Forecast/20181217/internal/CFast_UI_Submission/forecast prod templates - with more than 50 errors.xlsx_0",
                "integrationProfileId": "48",
                "integrationProfileName": "CFast_UI_Submission",
                "mftId": "CFast_UI_Submission",
                "parentWorkflowId": "27c28762-cbdf-4b55-926f-8f0f7c42a234",
                "pickupfilename": "forecast prod templates - with more than 50 errors.xlsx",
                "rootWorkflowId": "27c28762-cbdf-4b55-926f-8f0f7c42a234",
                "startTimestamp": "2018-12-17 19:01:08.23",
                "type": "root",
                "workflowId": "27c28762-cbdf-4b55-926f-8f0f7c42a234"
            }
        ]
    }""".trimIndent()

    private val workflowsByFailureCountResponse = """{
        "total": 1007,
        "workflows": []
    }""".trimIndent()

    private val workflowsByFailureInitResponse = """{
        "total": 1007,
        "workflows": [
            { "comment": "does not matter for this test as tail of 7 -> 1007 has to be fetched." }
        ]
    }""".trimIndent()

    private val workflowsByFailureResponse = """{
        "total": 1007,
        "workflows": [
            {
                "aw-uploads-error-message": "Errors fetched ok.",
                "aw-uploads-tracking-failure": "0"
            }
        ]
    }""".trimIndent()

    private val workflowsBySuccessResponse = """{
        "total": 0,
        "workflows": []
    }""".trimIndent()
}