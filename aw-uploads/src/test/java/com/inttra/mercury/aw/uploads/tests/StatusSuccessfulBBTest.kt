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

class StatusSuccessfulBBTest {
    @get:Rule
    val bbRule = AwUploadsBBRule()

    private val wireMockFunctions = TxWorkflowMockFunctions(bbRule.wireMockServerRule.rule)

    @Test
    fun `should update upload status to successful eventually`() {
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
        wireMockFunctions.mock(workflowsByFailureResponse, mapOf(
                Token.UPLOAD_TRACKING_FAILURE to equalTo(uniqueId),
                "size" to equalTo("0")))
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
                        "statusType": "SUCCESSFUL",
                        "errors": [],
                        "amountOfItems": 3,
                        "amountOfSuccessfulItems": 3,
                        "amountOfFailedItems": 0
                    }
                    """.trimIndent()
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
                            "statusType": "SUCCESSFUL",
                            "errors": [],
                            "amountOfItems": 3,
                            "amountOfSuccessfulItems": 3,
                            "amountOfFailedItems": 0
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
                        "statusType": "SUCCESSFUL",
                        "errors": [],
                        "amountOfItems": 3,
                        "amountOfSuccessfulItems": 3,
                        "amountOfFailedItems": 0
                    }]
                }""".trimIndent()
        }
    }

    private val workflowsByIdResponse = """{
        "total": 2,
        "workflows": [
            {
                "aw-uploads-batch-size": "3",
                "aw-uploads-tracking-id": "0",
                "context": "publishCFast",
                "direction": "inbound",
                "endTimestamp": "2018-12-14 15:43:59.73",
                "format": "CFast_Forecast",
                "parentWorkflowId": "c97f7e7d-65a3-44cb-a258-bea35310fd36",
                "rootWorkflowId": "c97f7e7d-65a3-44cb-a258-bea35310fd36",
                "startTimestamp": "2018-12-14 15:43:57.06",
                "type": "child",
                "workflowId": "e756e12d-43e7-4b53-94c1-b5012595c82a"
            },
            {
                "aw-uploads-company-id": "1000",
                "aw-uploads-firstname": "dev",
                "aw-uploads-loginname": "devtest@inttra.com",
                "aw-uploads-surname": "test",
                "aw-uploads-tracking-id": "0",
                "aw-uploads-user-id": "100000",
                "endTimestamp": "2018-12-14 15:43:57.18",
                "fileType": "CFast_Forecast",
                "inboundS3FileName": "CFast_Forecast/20181214/internal/CFast_UI_Submission/forecasts20181011.xlsx_0",
                "integrationProfileId": "143",
                "integrationProfileName": "CFast_UI_Submission",
                "mftId": "CFast_UI_Submission",
                "parentWorkflowId": "c97f7e7d-65a3-44cb-a258-bea35310fd36",
                "base64-pickup-filename": "Zm9yZWNhc3RzMjAxODEwMTEueGxzeA==",
                "rootWorkflowId": "c97f7e7d-65a3-44cb-a258-bea35310fd36",
                "startTimestamp": "2018-12-14 15:43:55.72",
                "type": "root",
                "workflowId": "c97f7e7d-65a3-44cb-a258-bea35310fd36"
            }
        ]
    }""".trimIndent()

    private val workflowsBySuccessResponse = """{
        "total": 3,
        "workflows": [
            {
                "aw-uploads-tracking-success": "0",
                "endTimestamp": "2018-12-14 15:44:02.68",
                "parentWorkflowId": "e756e12d-43e7-4b53-94c1-b5012595c82a",
                "rootWorkflowId": "c97f7e7d-65a3-44cb-a258-bea35310fd36",
                "startTimestamp": "2018-12-14 15:43:59.66",
                "type": "child",
                "workflowId": "6490ca1c-b13b-44b2-a6d7-5b18ab2efff2"
            },
            {
                "aw-uploads-tracking-success": "0",
                "endTimestamp": "2018-12-14 15:44:01.70",
                "parentWorkflowId": "e756e12d-43e7-4b53-94c1-b5012595c82a",
                "rootWorkflowId": "c97f7e7d-65a3-44cb-a258-bea35310fd36",
                "startTimestamp": "2018-12-14 15:43:59.63",
                "type": "child",
                "workflowId": "92780f48-705b-4892-91f5-3c769cc0cca2"
            },
            {
                "aw-uploads-tracking-success": "0",
                "endTimestamp": "2018-12-14 15:44:02.35",
                "parentWorkflowId": "e756e12d-43e7-4b53-94c1-b5012595c82a",
                "rootWorkflowId": "c97f7e7d-65a3-44cb-a258-bea35310fd36",
                "startTimestamp": "2018-12-14 15:43:59.59",
                "type": "child",
                "workflowId": "da6a11e6-01fb-4f74-9d9c-9d2ad7d7b17c"
            }
        ]
    }""".trimIndent()

    private val workflowsByFailureResponse = """{
        "total": 0,
        "workflows": []
    }""".trimIndent()
}