package com.inttra.mercury.aw.uploads.tests

import com.github.tomakehurst.wiremock.client.WireMock.equalTo
import com.github.tomakehurst.wiremock.client.WireMock.matching
import com.inttra.atlantida.appianway.AppianWayConstants.Projection
import com.inttra.atlantida.appianway.AppianWayConstants.Token
import com.inttra.atlantida.utils.awaitUntilAsserted
import com.inttra.atlantida.utils.shouldBe
import com.inttra.atlantida.utils.toJson
import com.inttra.mercury.aw.uploads.functions.StatusFunctions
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
                "size" to equalTo("50")))
        wireMockFunctions.mock(workflowsByFailureResponse, mapOf(
                Token.UPLOAD_TRACKING_FAILURE to equalTo(uniqueId),
                "size" to equalTo("50"),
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
                        "uploadDate": "2018-11-19 13:15:30",
                        "lastUpdateDateTime": "2018-11-19 15:15:30",
                        "globalParticipantId": 119,
                        "uploadedBy": "dev test",
                        "statusType": "FAILED",
                        "errors": ["Row 2: Account Alias 'c401sssssssss' is invalid.",
                        "Row 2: Port of Discharge must be a water port.",
                        "Row 3: Port of Discharge must be a water port.",
                        "Row 4: Port of Discharge must be a water port.",
                        "Row 5: Port of Discharge must be a water port.",
                        "Row 6: Port of Discharge must be a water port.",
                        "Row 7: Port of Discharge must be a water port.",
                        "Row 8: Port of Discharge must be a water port.",
                        "Row 9: Port of Discharge must be a water port.",
                        "Row 10: Port of Discharge must be a water port.",
                        "Row 11: Port of Discharge must be a water port.",
                        "Row 12: Port of Discharge must be a water port.",
                        "Row 13: Port of Discharge must be a water port.",
                        "Row 14: Port of Discharge must be a water port.",
                        "Row 15: Port of Discharge must be a water port.",
                        "Row 16: Port of Discharge must be a water port.",
                        "Row 17: Port of Discharge must be a water port.",
                        "Row 18: Port of Discharge must be a water port.",
                        "Row 19: Port of Discharge must be a water port.",
                        "Row 20: Port of Discharge must be a water port.",
                        "Row 21: Port of Discharge must be a water port.",
                        "Row 22: Port of Discharge must be a water port.",
                        "Row 23: Port of Discharge must be a water port.",
                        "Row 24: Port of Discharge must be a water port.",
                        "Row 25: Port of Discharge must be a water port.",
                        "Row 26: Port of Discharge must be a water port.",
                        "Row 27: Port of Discharge must be a water port.",
                        "Row 28: Port of Discharge must be a water port.",
                        "Row 29: Port of Discharge must be a water port.",
                        "Row 30: Port of Discharge must be a water port.",
                        "Row 31: Port of Discharge must be a water port.",
                        "Row 32: Port of Discharge must be a water port.",
                        "Row 33: Port of Discharge must be a water port.",
                        "Row 34: Port of Discharge must be a water port.",
                        "Row 35: Port of Discharge must be a water port.",
                        "Row 36: Port of Discharge must be a water port.",
                        "Row 37: Port of Discharge must be a water port.",
                        "Row 38: Port of Discharge must be a water port.",
                        "Row 39: Port of Discharge must be a water port.",
                        "Row 40: Port of Discharge must be a water port.",
                        "Row 41: Port of Discharge must be a water port.",
                        "Row 42: Port of Discharge must be a water port.",
                        "Row 43: Port of Discharge must be a water port.",
                        "Row 44: Port of Discharge must be a water port.",
                        "Row 45: Port of Discharge must be a water port.",
                        "Row 46: Port of Discharge must be a water port.",
                        "Row 47: Port of Discharge must be a water port.",
                        "Row 48: Port of Discharge must be a water port.",
                        "Row 49: Port of Discharge must be a water port.",
                        "Row 50: Port of Discharge must be a water port."]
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
                            "uploadDate": "2018-11-19 13:15:30",
                            "lastUpdateDateTime": "2018-11-19 15:15:30",
                            "globalParticipantId": 119,
                            "uploadedBy": "dev test",
                            "statusType": "FAILED",
                            "errors": []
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
                        "uploadDate": "2018-11-19 13:15:30",
                        "lastUpdateDateTime": "2018-11-19 15:15:30",
                        "globalParticipantId": 119,
                        "uploadedBy": "dev test",
                        "statusType": "FAILED",
                        "errors": []
                    }]
                }""".trimIndent()
        }
    }

    private val workflowsByIdResponse = """{
        "total": 2,
        "workflows": [
            {
                "aw-uploads-batch-size": "57",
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
        "total": 57,
        "workflows": []
    }""".trimIndent()

    private val workflowsByFailureInitResponse = """{
        "total": 57,
        "workflows": [
            { "comment": "does not matter for this test as tail of 7 -> 57 has to be fetched." }
        ]
    }""".trimIndent()

    private val workflowsByFailureResponse = """{
        "total": 57,
        "workflows": [
            {
                "aw-uploads-error-message": "Row 50: Port of Discharge must be a water port.",
                "aw-uploads-tracking-failure": "0",
                "endTimestamp": "2018-12-17 19:01:21.14",
                "parentWorkflowId": "e65ba5a1-4756-4c87-8bef-80c4c0cb9dc6",
                "rootWorkflowId": "27c28762-cbdf-4b55-926f-8f0f7c42a234",
                "startTimestamp": "2018-12-17 19:01:21.11",
                "status": "failure",
                "type": "child",
                "workflowId": "fee447a6-8b1c-4ae0-b475-0b6a7da8cfb5"
            },
            {
                "aw-uploads-error-message": "Row 49: Port of Discharge must be a water port.",
                "aw-uploads-tracking-failure": "0",
                "endTimestamp": "2018-12-17 19:01:21.08",
                "parentWorkflowId": "e65ba5a1-4756-4c87-8bef-80c4c0cb9dc6",
                "rootWorkflowId": "27c28762-cbdf-4b55-926f-8f0f7c42a234",
                "startTimestamp": "2018-12-17 19:01:21.05",
                "status": "failure",
                "type": "child",
                "workflowId": "e17e35cc-e746-4272-82ed-ee725dde3688"
            },
            {
                "aw-uploads-error-message": "Row 48: Port of Discharge must be a water port.",
                "aw-uploads-tracking-failure": "0",
                "endTimestamp": "2018-12-17 19:01:21.02",
                "parentWorkflowId": "e65ba5a1-4756-4c87-8bef-80c4c0cb9dc6",
                "rootWorkflowId": "27c28762-cbdf-4b55-926f-8f0f7c42a234",
                "startTimestamp": "2018-12-17 19:01:21.00",
                "status": "failure",
                "type": "child",
                "workflowId": "a7d885c7-2281-4456-a333-2ee03d79d095"
            },
            {
                "aw-uploads-error-message": "Row 47: Port of Discharge must be a water port.",
                "aw-uploads-tracking-failure": "0",
                "endTimestamp": "2018-12-17 19:01:20.97",
                "parentWorkflowId": "e65ba5a1-4756-4c87-8bef-80c4c0cb9dc6",
                "rootWorkflowId": "27c28762-cbdf-4b55-926f-8f0f7c42a234",
                "startTimestamp": "2018-12-17 19:01:20.94",
                "status": "failure",
                "type": "child",
                "workflowId": "081dc717-6302-41da-bad4-90b2bc09ce69"
            },
            {
                "aw-uploads-error-message": "Row 46: Port of Discharge must be a water port.",
                "aw-uploads-tracking-failure": "0",
                "endTimestamp": "2018-12-17 19:01:20.91",
                "parentWorkflowId": "e65ba5a1-4756-4c87-8bef-80c4c0cb9dc6",
                "rootWorkflowId": "27c28762-cbdf-4b55-926f-8f0f7c42a234",
                "startTimestamp": "2018-12-17 19:01:20.88",
                "status": "failure",
                "type": "child",
                "workflowId": "339241e8-c767-42a4-9652-49d268297e3f"
            },
            {
                "aw-uploads-error-message": "Row 45: Port of Discharge must be a water port.",
                "aw-uploads-tracking-failure": "0",
                "endTimestamp": "2018-12-17 19:01:20.85",
                "parentWorkflowId": "e65ba5a1-4756-4c87-8bef-80c4c0cb9dc6",
                "rootWorkflowId": "27c28762-cbdf-4b55-926f-8f0f7c42a234",
                "startTimestamp": "2018-12-17 19:01:20.82",
                "status": "failure",
                "type": "child",
                "workflowId": "d99bc5ad-fd57-4f7d-be98-d3c4b2776dcf"
            },
            {
                "aw-uploads-error-message": "Row 44: Port of Discharge must be a water port.",
                "aw-uploads-tracking-failure": "0",
                "endTimestamp": "2018-12-17 19:01:20.79",
                "parentWorkflowId": "e65ba5a1-4756-4c87-8bef-80c4c0cb9dc6",
                "rootWorkflowId": "27c28762-cbdf-4b55-926f-8f0f7c42a234",
                "startTimestamp": "2018-12-17 19:01:20.76",
                "status": "failure",
                "type": "child",
                "workflowId": "5e8ab96d-7b64-4c45-ac7d-b95d89fb985c"
            },
            {
                "aw-uploads-error-message": "Row 43: Port of Discharge must be a water port.",
                "aw-uploads-tracking-failure": "0",
                "endTimestamp": "2018-12-17 19:01:20.73",
                "parentWorkflowId": "e65ba5a1-4756-4c87-8bef-80c4c0cb9dc6",
                "rootWorkflowId": "27c28762-cbdf-4b55-926f-8f0f7c42a234",
                "startTimestamp": "2018-12-17 19:01:20.70",
                "status": "failure",
                "type": "child",
                "workflowId": "c8d9d3a8-71b7-4342-a9e0-2d05d2baff6e"
            },
            {
                "aw-uploads-error-message": "Row 42: Port of Discharge must be a water port.",
                "aw-uploads-tracking-failure": "0",
                "endTimestamp": "2018-12-17 19:01:20.68",
                "parentWorkflowId": "e65ba5a1-4756-4c87-8bef-80c4c0cb9dc6",
                "rootWorkflowId": "27c28762-cbdf-4b55-926f-8f0f7c42a234",
                "startTimestamp": "2018-12-17 19:01:20.65",
                "status": "failure",
                "type": "child",
                "workflowId": "4a95a95a-ebe3-4bcb-939b-8619e623a86c"
            },
            {
                "aw-uploads-error-message": "Row 41: Port of Discharge must be a water port.",
                "aw-uploads-tracking-failure": "0",
                "endTimestamp": "2018-12-17 19:01:20.62",
                "parentWorkflowId": "e65ba5a1-4756-4c87-8bef-80c4c0cb9dc6",
                "rootWorkflowId": "27c28762-cbdf-4b55-926f-8f0f7c42a234",
                "startTimestamp": "2018-12-17 19:01:20.60",
                "status": "failure",
                "type": "child",
                "workflowId": "66ee8bb1-67ed-4605-9548-aa754cd2ac67"
            },
            {
                "aw-uploads-error-message": "Row 40: Port of Discharge must be a water port.",
                "aw-uploads-tracking-failure": "0",
                "endTimestamp": "2018-12-17 19:01:20.56",
                "parentWorkflowId": "e65ba5a1-4756-4c87-8bef-80c4c0cb9dc6",
                "rootWorkflowId": "27c28762-cbdf-4b55-926f-8f0f7c42a234",
                "startTimestamp": "2018-12-17 19:01:20.53",
                "status": "failure",
                "type": "child",
                "workflowId": "f5bdc280-eaa9-4d83-b7bc-81aedc952d61"
            },
            {
                "aw-uploads-error-message": "Row 39: Port of Discharge must be a water port.",
                "aw-uploads-tracking-failure": "0",
                "endTimestamp": "2018-12-17 19:01:20.50",
                "parentWorkflowId": "e65ba5a1-4756-4c87-8bef-80c4c0cb9dc6",
                "rootWorkflowId": "27c28762-cbdf-4b55-926f-8f0f7c42a234",
                "startTimestamp": "2018-12-17 19:01:20.47",
                "status": "failure",
                "type": "child",
                "workflowId": "165a1aa2-6871-4c58-9ced-d2b30769c5cd"
            },
            {
                "aw-uploads-error-message": "Row 38: Port of Discharge must be a water port.",
                "aw-uploads-tracking-failure": "0",
                "endTimestamp": "2018-12-17 19:01:20.45",
                "parentWorkflowId": "e65ba5a1-4756-4c87-8bef-80c4c0cb9dc6",
                "rootWorkflowId": "27c28762-cbdf-4b55-926f-8f0f7c42a234",
                "startTimestamp": "2018-12-17 19:01:20.42",
                "status": "failure",
                "type": "child",
                "workflowId": "ee7590db-6776-4f5e-a243-cc08956a12c4"
            },
            {
                "aw-uploads-error-message": "Row 37: Port of Discharge must be a water port.",
                "aw-uploads-tracking-failure": "0",
                "endTimestamp": "2018-12-17 19:01:20.39",
                "parentWorkflowId": "e65ba5a1-4756-4c87-8bef-80c4c0cb9dc6",
                "rootWorkflowId": "27c28762-cbdf-4b55-926f-8f0f7c42a234",
                "startTimestamp": "2018-12-17 19:01:20.36",
                "status": "failure",
                "type": "child",
                "workflowId": "32491879-dc11-4d41-a24a-5ab8accef764"
            },
            {
                "aw-uploads-error-message": "Row 36: Port of Discharge must be a water port.",
                "aw-uploads-tracking-failure": "0",
                "endTimestamp": "2018-12-17 19:01:20.33",
                "parentWorkflowId": "e65ba5a1-4756-4c87-8bef-80c4c0cb9dc6",
                "rootWorkflowId": "27c28762-cbdf-4b55-926f-8f0f7c42a234",
                "startTimestamp": "2018-12-17 19:01:20.29",
                "status": "failure",
                "type": "child",
                "workflowId": "4f21d679-e817-4b18-9166-c4774447f172"
            },
            {
                "aw-uploads-error-message": "Row 35: Port of Discharge must be a water port.",
                "aw-uploads-tracking-failure": "0",
                "endTimestamp": "2018-12-17 19:01:20.26",
                "parentWorkflowId": "e65ba5a1-4756-4c87-8bef-80c4c0cb9dc6",
                "rootWorkflowId": "27c28762-cbdf-4b55-926f-8f0f7c42a234",
                "startTimestamp": "2018-12-17 19:01:20.24",
                "status": "failure",
                "type": "child",
                "workflowId": "b3093ae5-5847-4025-b097-888a8b4353b5"
            },
            {
                "aw-uploads-error-message": "Row 34: Port of Discharge must be a water port.",
                "aw-uploads-tracking-failure": "0",
                "endTimestamp": "2018-12-17 19:01:20.21",
                "parentWorkflowId": "e65ba5a1-4756-4c87-8bef-80c4c0cb9dc6",
                "rootWorkflowId": "27c28762-cbdf-4b55-926f-8f0f7c42a234",
                "startTimestamp": "2018-12-17 19:01:20.18",
                "status": "failure",
                "type": "child",
                "workflowId": "827cdf1a-f220-43a1-a976-cc58fac4f85a"
            },
            {
                "aw-uploads-error-message": "Row 33: Port of Discharge must be a water port.",
                "aw-uploads-tracking-failure": "0",
                "endTimestamp": "2018-12-17 19:01:20.14",
                "parentWorkflowId": "e65ba5a1-4756-4c87-8bef-80c4c0cb9dc6",
                "rootWorkflowId": "27c28762-cbdf-4b55-926f-8f0f7c42a234",
                "startTimestamp": "2018-12-17 19:01:20.11",
                "status": "failure",
                "type": "child",
                "workflowId": "05b508dd-c9a1-4f40-a39e-70b0eb3c3d18"
            },
            {
                "aw-uploads-error-message": "Row 32: Port of Discharge must be a water port.",
                "aw-uploads-tracking-failure": "0",
                "endTimestamp": "2018-12-17 19:01:20.08",
                "parentWorkflowId": "e65ba5a1-4756-4c87-8bef-80c4c0cb9dc6",
                "rootWorkflowId": "27c28762-cbdf-4b55-926f-8f0f7c42a234",
                "startTimestamp": "2018-12-17 19:01:20.06",
                "status": "failure",
                "type": "child",
                "workflowId": "08f07ad9-a2e8-4404-a9db-4df1fc1b4169"
            },
            {
                "aw-uploads-error-message": "Row 31: Port of Discharge must be a water port.",
                "aw-uploads-tracking-failure": "0",
                "endTimestamp": "2018-12-17 19:01:19.98",
                "parentWorkflowId": "e65ba5a1-4756-4c87-8bef-80c4c0cb9dc6",
                "rootWorkflowId": "27c28762-cbdf-4b55-926f-8f0f7c42a234",
                "startTimestamp": "2018-12-17 19:01:19.95",
                "status": "failure",
                "type": "child",
                "workflowId": "2a3d50b9-a258-45f9-a5ec-1132b5482dd9"
            },
            {
                "aw-uploads-error-message": "Row 30: Port of Discharge must be a water port.",
                "aw-uploads-tracking-failure": "0",
                "endTimestamp": "2018-12-17 19:01:19.92",
                "parentWorkflowId": "e65ba5a1-4756-4c87-8bef-80c4c0cb9dc6",
                "rootWorkflowId": "27c28762-cbdf-4b55-926f-8f0f7c42a234",
                "startTimestamp": "2018-12-17 19:01:19.90",
                "status": "failure",
                "type": "child",
                "workflowId": "1d686280-c120-4810-81d6-d1d747886e7b"
            },
            {
                "aw-uploads-error-message": "Row 29: Port of Discharge must be a water port.",
                "aw-uploads-tracking-failure": "0",
                "endTimestamp": "2018-12-17 19:01:19.86",
                "parentWorkflowId": "e65ba5a1-4756-4c87-8bef-80c4c0cb9dc6",
                "rootWorkflowId": "27c28762-cbdf-4b55-926f-8f0f7c42a234",
                "startTimestamp": "2018-12-17 19:01:19.84",
                "status": "failure",
                "type": "child",
                "workflowId": "e34a6777-fe1f-4122-bace-a7c08fbf4f56"
            },
            {
                "aw-uploads-error-message": "Row 28: Port of Discharge must be a water port.",
                "aw-uploads-tracking-failure": "0",
                "endTimestamp": "2018-12-17 19:01:19.81",
                "parentWorkflowId": "e65ba5a1-4756-4c87-8bef-80c4c0cb9dc6",
                "rootWorkflowId": "27c28762-cbdf-4b55-926f-8f0f7c42a234",
                "startTimestamp": "2018-12-17 19:01:19.78",
                "status": "failure",
                "type": "child",
                "workflowId": "bf6e6be2-88ff-4c63-9e83-01d396710e0d"
            },
            {
                "aw-uploads-error-message": "Row 27: Port of Discharge must be a water port.",
                "aw-uploads-tracking-failure": "0",
                "endTimestamp": "2018-12-17 19:01:19.76",
                "parentWorkflowId": "e65ba5a1-4756-4c87-8bef-80c4c0cb9dc6",
                "rootWorkflowId": "27c28762-cbdf-4b55-926f-8f0f7c42a234",
                "startTimestamp": "2018-12-17 19:01:19.69",
                "status": "failure",
                "type": "child",
                "workflowId": "42b5bf28-b338-44ba-81a8-88d020fa3432"
            },
            {
                "aw-uploads-error-message": "Row 26: Port of Discharge must be a water port.",
                "aw-uploads-tracking-failure": "0",
                "endTimestamp": "2018-12-17 19:01:19.66",
                "parentWorkflowId": "e65ba5a1-4756-4c87-8bef-80c4c0cb9dc6",
                "rootWorkflowId": "27c28762-cbdf-4b55-926f-8f0f7c42a234",
                "startTimestamp": "2018-12-17 19:01:19.60",
                "status": "failure",
                "type": "child",
                "workflowId": "eb83ad1c-3e86-4068-be32-4f2d94105be6"
            },
            {
                "aw-uploads-error-message": "Row 25: Port of Discharge must be a water port.",
                "aw-uploads-tracking-failure": "0",
                "endTimestamp": "2018-12-17 19:01:19.56",
                "parentWorkflowId": "e65ba5a1-4756-4c87-8bef-80c4c0cb9dc6",
                "rootWorkflowId": "27c28762-cbdf-4b55-926f-8f0f7c42a234",
                "startTimestamp": "2018-12-17 19:01:19.53",
                "status": "failure",
                "type": "child",
                "workflowId": "903bfe7c-7288-48d9-bf53-9ebd46561d2f"
            },
            {
                "aw-uploads-error-message": "Row 24: Port of Discharge must be a water port.",
                "aw-uploads-tracking-failure": "0",
                "endTimestamp": "2018-12-17 19:01:19.49",
                "parentWorkflowId": "e65ba5a1-4756-4c87-8bef-80c4c0cb9dc6",
                "rootWorkflowId": "27c28762-cbdf-4b55-926f-8f0f7c42a234",
                "startTimestamp": "2018-12-17 19:01:19.43",
                "status": "failure",
                "type": "child",
                "workflowId": "c900a284-6de5-4c45-9477-6c07a330e569"
            },
            {
                "aw-uploads-error-message": "Row 23: Port of Discharge must be a water port.",
                "aw-uploads-tracking-failure": "0",
                "endTimestamp": "2018-12-17 19:01:19.39",
                "parentWorkflowId": "e65ba5a1-4756-4c87-8bef-80c4c0cb9dc6",
                "rootWorkflowId": "27c28762-cbdf-4b55-926f-8f0f7c42a234",
                "startTimestamp": "2018-12-17 19:01:19.36",
                "status": "failure",
                "type": "child",
                "workflowId": "ec940df5-0e3c-4728-a87f-63e70a0a8058"
            },
            {
                "aw-uploads-error-message": "Row 22: Port of Discharge must be a water port.",
                "aw-uploads-tracking-failure": "0",
                "endTimestamp": "2018-12-17 19:01:19.32",
                "parentWorkflowId": "e65ba5a1-4756-4c87-8bef-80c4c0cb9dc6",
                "rootWorkflowId": "27c28762-cbdf-4b55-926f-8f0f7c42a234",
                "startTimestamp": "2018-12-17 19:01:19.28",
                "status": "failure",
                "type": "child",
                "workflowId": "12dab2e3-5a8b-429d-ae99-0978c6c21f73"
            },
            {
                "aw-uploads-error-message": "Row 21: Port of Discharge must be a water port.",
                "aw-uploads-tracking-failure": "0",
                "endTimestamp": "2018-12-17 19:01:19.24",
                "parentWorkflowId": "e65ba5a1-4756-4c87-8bef-80c4c0cb9dc6",
                "rootWorkflowId": "27c28762-cbdf-4b55-926f-8f0f7c42a234",
                "startTimestamp": "2018-12-17 19:01:19.20",
                "status": "failure",
                "type": "child",
                "workflowId": "0f951d4d-6f30-4a9d-8941-3c6b3be67e43"
            },
            {
                "aw-uploads-error-message": "Row 20: Port of Discharge must be a water port.",
                "aw-uploads-tracking-failure": "0",
                "endTimestamp": "2018-12-17 19:01:19.16",
                "parentWorkflowId": "e65ba5a1-4756-4c87-8bef-80c4c0cb9dc6",
                "rootWorkflowId": "27c28762-cbdf-4b55-926f-8f0f7c42a234",
                "startTimestamp": "2018-12-17 19:01:19.12",
                "status": "failure",
                "type": "child",
                "workflowId": "c9961e4a-725e-4fa8-bfff-e13cd48d46ba"
            },
            {
                "aw-uploads-error-message": "Row 19: Port of Discharge must be a water port.",
                "aw-uploads-tracking-failure": "0",
                "endTimestamp": "2018-12-17 19:01:19.08",
                "parentWorkflowId": "e65ba5a1-4756-4c87-8bef-80c4c0cb9dc6",
                "rootWorkflowId": "27c28762-cbdf-4b55-926f-8f0f7c42a234",
                "startTimestamp": "2018-12-17 19:01:19.05",
                "status": "failure",
                "type": "child",
                "workflowId": "988cf836-8359-4a4c-bfa2-b9d86e78ff92"
            },
            {
                "aw-uploads-error-message": "Row 18: Port of Discharge must be a water port.",
                "aw-uploads-tracking-failure": "0",
                "endTimestamp": "2018-12-17 19:01:19.02",
                "parentWorkflowId": "e65ba5a1-4756-4c87-8bef-80c4c0cb9dc6",
                "rootWorkflowId": "27c28762-cbdf-4b55-926f-8f0f7c42a234",
                "startTimestamp": "2018-12-17 19:01:18.97",
                "status": "failure",
                "type": "child",
                "workflowId": "43e34391-97a2-4562-a0d6-82525c829fbe"
            },
            {
                "aw-uploads-error-message": "Row 17: Port of Discharge must be a water port.",
                "aw-uploads-tracking-failure": "0",
                "endTimestamp": "2018-12-17 19:01:18.94",
                "parentWorkflowId": "e65ba5a1-4756-4c87-8bef-80c4c0cb9dc6",
                "rootWorkflowId": "27c28762-cbdf-4b55-926f-8f0f7c42a234",
                "startTimestamp": "2018-12-17 19:01:18.91",
                "status": "failure",
                "type": "child",
                "workflowId": "221b8a76-5210-4ceb-bb00-ba3eceb57f26"
            },
            {
                "aw-uploads-error-message": "Row 16: Port of Discharge must be a water port.",
                "aw-uploads-tracking-failure": "0",
                "endTimestamp": "2018-12-17 19:01:18.88",
                "parentWorkflowId": "e65ba5a1-4756-4c87-8bef-80c4c0cb9dc6",
                "rootWorkflowId": "27c28762-cbdf-4b55-926f-8f0f7c42a234",
                "startTimestamp": "2018-12-17 19:01:18.85",
                "status": "failure",
                "type": "child",
                "workflowId": "a171826c-8098-4247-9f62-7771f8232400"
            },
            {
                "aw-uploads-error-message": "Row 15: Port of Discharge must be a water port.",
                "aw-uploads-tracking-failure": "0",
                "endTimestamp": "2018-12-17 19:01:18.81",
                "parentWorkflowId": "e65ba5a1-4756-4c87-8bef-80c4c0cb9dc6",
                "rootWorkflowId": "27c28762-cbdf-4b55-926f-8f0f7c42a234",
                "startTimestamp": "2018-12-17 19:01:18.77",
                "status": "failure",
                "type": "child",
                "workflowId": "40e27a70-8f49-4437-a600-cb4e9244ed7e"
            },
            {
                "aw-uploads-error-message": "Row 14: Port of Discharge must be a water port.",
                "aw-uploads-tracking-failure": "0",
                "endTimestamp": "2018-12-17 19:01:18.74",
                "parentWorkflowId": "e65ba5a1-4756-4c87-8bef-80c4c0cb9dc6",
                "rootWorkflowId": "27c28762-cbdf-4b55-926f-8f0f7c42a234",
                "startTimestamp": "2018-12-17 19:01:18.70",
                "status": "failure",
                "type": "child",
                "workflowId": "eedf3e1c-27b4-4209-836e-caf989db49ed"
            },
            {
                "aw-uploads-error-message": "Row 13: Port of Discharge must be a water port.",
                "aw-uploads-tracking-failure": "0",
                "endTimestamp": "2018-12-17 19:01:18.66",
                "parentWorkflowId": "e65ba5a1-4756-4c87-8bef-80c4c0cb9dc6",
                "rootWorkflowId": "27c28762-cbdf-4b55-926f-8f0f7c42a234",
                "startTimestamp": "2018-12-17 19:01:18.62",
                "status": "failure",
                "type": "child",
                "workflowId": "b291859a-b585-4005-b0e7-55cdd56feda6"
            },
            {
                "aw-uploads-error-message": "Row 12: Port of Discharge must be a water port.",
                "aw-uploads-tracking-failure": "0",
                "endTimestamp": "2018-12-17 19:01:18.59",
                "parentWorkflowId": "e65ba5a1-4756-4c87-8bef-80c4c0cb9dc6",
                "rootWorkflowId": "27c28762-cbdf-4b55-926f-8f0f7c42a234",
                "startTimestamp": "2018-12-17 19:01:18.56",
                "status": "failure",
                "type": "child",
                "workflowId": "a6afa310-59db-4a7a-a7c7-63b468715d7a"
            },
            {
                "aw-uploads-error-message": "Row 11: Port of Discharge must be a water port.",
                "aw-uploads-tracking-failure": "0",
                "endTimestamp": "2018-12-17 19:01:18.52",
                "parentWorkflowId": "e65ba5a1-4756-4c87-8bef-80c4c0cb9dc6",
                "rootWorkflowId": "27c28762-cbdf-4b55-926f-8f0f7c42a234",
                "startTimestamp": "2018-12-17 19:01:18.48",
                "status": "failure",
                "type": "child",
                "workflowId": "d419c778-18b4-4bd5-b7b0-fea706fc664d"
            },
            {
                "aw-uploads-error-message": "Row 10: Port of Discharge must be a water port.",
                "aw-uploads-tracking-failure": "0",
                "endTimestamp": "2018-12-17 19:01:18.44",
                "parentWorkflowId": "e65ba5a1-4756-4c87-8bef-80c4c0cb9dc6",
                "rootWorkflowId": "27c28762-cbdf-4b55-926f-8f0f7c42a234",
                "startTimestamp": "2018-12-17 19:01:18.41",
                "status": "failure",
                "type": "child",
                "workflowId": "a5c1885d-9684-49ff-a626-0b70e833f2e0"
            },
            {
                "aw-uploads-error-message": "Row 9: Port of Discharge must be a water port.",
                "aw-uploads-tracking-failure": "0",
                "endTimestamp": "2018-12-17 19:01:18.36",
                "parentWorkflowId": "e65ba5a1-4756-4c87-8bef-80c4c0cb9dc6",
                "rootWorkflowId": "27c28762-cbdf-4b55-926f-8f0f7c42a234",
                "startTimestamp": "2018-12-17 19:01:18.33",
                "status": "failure",
                "type": "child",
                "workflowId": "cd648761-c40f-4d99-b2a0-532ced00de9b"
            },
            {
                "aw-uploads-error-message": "Row 8: Port of Discharge must be a water port.",
                "aw-uploads-tracking-failure": "0",
                "endTimestamp": "2018-12-17 19:01:18.17",
                "parentWorkflowId": "e65ba5a1-4756-4c87-8bef-80c4c0cb9dc6",
                "rootWorkflowId": "27c28762-cbdf-4b55-926f-8f0f7c42a234",
                "startTimestamp": "2018-12-17 19:01:18.13",
                "status": "failure",
                "type": "child",
                "workflowId": "cc53ecf8-bf49-4be4-9c1e-b318e032bb0a"
            },
            {
                "aw-uploads-error-message": "Row 7: Port of Discharge must be a water port.",
                "aw-uploads-tracking-failure": "0",
                "endTimestamp": "2018-12-17 19:01:18.10",
                "parentWorkflowId": "e65ba5a1-4756-4c87-8bef-80c4c0cb9dc6",
                "rootWorkflowId": "27c28762-cbdf-4b55-926f-8f0f7c42a234",
                "startTimestamp": "2018-12-17 19:01:18.07",
                "status": "failure",
                "type": "child",
                "workflowId": "0fb594d8-eb9f-4979-8ff7-c04c01cd6157"
            },
            {
                "aw-uploads-error-message": "Row 6: Port of Discharge must be a water port.",
                "aw-uploads-tracking-failure": "0",
                "endTimestamp": "2018-12-17 19:01:18.03",
                "parentWorkflowId": "e65ba5a1-4756-4c87-8bef-80c4c0cb9dc6",
                "rootWorkflowId": "27c28762-cbdf-4b55-926f-8f0f7c42a234",
                "startTimestamp": "2018-12-17 19:01:17.96",
                "status": "failure",
                "type": "child",
                "workflowId": "09879299-8029-4c1e-a6a1-515909c7236a"
            },
            {
                "aw-uploads-error-message": "Row 5: Port of Discharge must be a water port.",
                "aw-uploads-tracking-failure": "0",
                "endTimestamp": "2018-12-17 19:01:17.91",
                "parentWorkflowId": "e65ba5a1-4756-4c87-8bef-80c4c0cb9dc6",
                "rootWorkflowId": "27c28762-cbdf-4b55-926f-8f0f7c42a234",
                "startTimestamp": "2018-12-17 19:01:17.84",
                "status": "failure",
                "type": "child",
                "workflowId": "b7a6d3ab-c81f-43d0-95e2-0c3cc0ae8b77"
            },
            {
                "aw-uploads-error-message": "Row 4: Port of Discharge must be a water port.",
                "aw-uploads-tracking-failure": "0",
                "endTimestamp": "2018-12-17 19:01:17.79",
                "parentWorkflowId": "e65ba5a1-4756-4c87-8bef-80c4c0cb9dc6",
                "rootWorkflowId": "27c28762-cbdf-4b55-926f-8f0f7c42a234",
                "startTimestamp": "2018-12-17 19:01:17.71",
                "status": "failure",
                "type": "child",
                "workflowId": "8ce46349-79a2-4342-8667-7ccab9bc31e5"
            },
            {
                "aw-uploads-error-message": "Row 3: Port of Discharge must be a water port.",
                "aw-uploads-tracking-failure": "0",
                "endTimestamp": "2018-12-17 19:01:17.67",
                "parentWorkflowId": "e65ba5a1-4756-4c87-8bef-80c4c0cb9dc6",
                "rootWorkflowId": "27c28762-cbdf-4b55-926f-8f0f7c42a234",
                "startTimestamp": "2018-12-17 19:01:17.61",
                "status": "failure",
                "type": "child",
                "workflowId": "283fbed6-5c8a-4959-aa7d-fe9f0807c943"
            },
            {
                "aw-uploads-error-message": "Row 2: Port of Discharge must be a water port.",
                "aw-uploads-tracking-failure": "0",
                "endTimestamp": "2018-12-17 19:01:17.55",
                "parentWorkflowId": "e65ba5a1-4756-4c87-8bef-80c4c0cb9dc6",
                "rootWorkflowId": "27c28762-cbdf-4b55-926f-8f0f7c42a234",
                "startTimestamp": "2018-12-17 19:01:17.50",
                "status": "failure",
                "type": "child",
                "workflowId": "80155551-6d09-4a1c-a531-afaa40dc1a04"
            },
            {
                "aw-uploads-error-message": "Row 2: Account Alias 'c401sssssssss' is invalid.",
                "aw-uploads-tracking-failure": "0",
                "endTimestamp": "2018-12-17 19:01:17.44",
                "parentWorkflowId": "e65ba5a1-4756-4c87-8bef-80c4c0cb9dc6",
                "rootWorkflowId": "27c28762-cbdf-4b55-926f-8f0f7c42a234",
                "startTimestamp": "2018-12-17 19:01:17.31",
                "status": "failure",
                "type": "child",
                "workflowId": "f21ceb0f-db5f-4672-b596-0a3440b1ca65"
            }
        ]
    }""".trimIndent()

    private val workflowsBySuccessResponse = """{
        "total": 0,
        "workflows": []
    }""".trimIndent()
}