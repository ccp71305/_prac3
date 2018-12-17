package com.inttra.mercury.aw.uploads.tests

import com.inttra.atlantida.utils.shouldBe
import com.inttra.atlantida.utils.toJson
import com.inttra.mercury.aw.uploads.functions.StatusFunctions
import com.inttra.mercury.aw.uploads.functions.UploadFunctions
import com.inttra.mercury.aw.uploads.rules.AwUploadsBBRule
import org.hamcrest.Matchers
import org.junit.Rule
import org.junit.Test
import javax.ws.rs.core.Response

class StatusOrderingBBTest {
    @get:Rule
    val bbRule = AwUploadsBBRule()

    @Test
    fun `should return status in time descending order`() {
        //given
        val json = """{"forecast": "it will be sunny tomorrow"}"""
        val fileName = "forecasts20181011.xlsx"
        val application = "cfast"
        val type = "forecast"

        //when/then
        UploadFunctions.uploadJson(json, application, type, fileName) {
            statusCode(Response.Status.OK.statusCode)
            body(Matchers.equalTo("""{"uploadTrackingId":"0"}"""))
        }
        UploadFunctions.uploadJson(json, application, type, fileName) {
            statusCode(Response.Status.OK.statusCode)
            body(Matchers.equalTo("""{"uploadTrackingId":"1"}"""))
        }
        UploadFunctions.uploadJson(json, application, type, fileName) {
            statusCode(Response.Status.OK.statusCode)
            body(Matchers.equalTo("""{"uploadTrackingId":"2"}"""))
        }

        //then
        StatusFunctions.statusByApplication(application).toJson() shouldBe
                """{
                        "hasNextPage": false,
                        "uploadStatuses": [{
                            "fileName": "forecasts20181011.xlsx",
                            "dataApplication": "cfast",
                            "type": "forecast",
                            "uploadTrackingId": "2",
                            "uploadDate": "2018-11-19 18:15:30",
                            "lastUpdateDateTime": "2018-11-19 18:15:30",
                            "globalParticipantId": 119,
                            "uploadedBy": "dev test",
                            "statusType": "PROCESSING",
                            "errors": []
                        },
                        {
                            "fileName": "forecasts20181011.xlsx",
                            "dataApplication": "cfast",
                            "type": "forecast",
                            "uploadTrackingId": "1",
                            "uploadDate": "2018-11-19 16:15:30",
                            "lastUpdateDateTime": "2018-11-19 16:15:30",
                            "globalParticipantId": 119,
                            "uploadedBy": "dev test",
                            "statusType": "PROCESSING",
                            "errors": []
                        },
                        {
                            "fileName": "forecasts20181011.xlsx",
                            "dataApplication": "cfast",
                            "type": "forecast",
                            "uploadTrackingId": "0",
                            "uploadDate": "2018-11-19 14:15:30",
                            "lastUpdateDateTime": "2018-11-19 14:15:30",
                            "globalParticipantId": 119,
                            "uploadedBy": "dev test",
                            "statusType": "PROCESSING",
                            "errors": []
                        }]
                    }""".trimIndent()

        StatusFunctions.statusByApplicationAndType(application, type).toJson() shouldBe
                """{
                        "hasNextPage": false,
                        "uploadStatuses": [{
                            "fileName": "forecasts20181011.xlsx",
                            "dataApplication": "cfast",
                            "type": "forecast",
                            "uploadTrackingId": "2",
                            "uploadDate": "2018-11-19 18:15:30",
                            "lastUpdateDateTime": "2018-11-19 18:15:30",
                            "globalParticipantId": 119,
                            "uploadedBy": "dev test",
                            "statusType": "PROCESSING",
                            "errors": []
                        },
                        {
                            "fileName": "forecasts20181011.xlsx",
                            "dataApplication": "cfast",
                            "type": "forecast",
                            "uploadTrackingId": "1",
                            "uploadDate": "2018-11-19 16:15:30",
                            "lastUpdateDateTime": "2018-11-19 16:15:30",
                            "globalParticipantId": 119,
                            "uploadedBy": "dev test",
                            "statusType": "PROCESSING",
                            "errors": []
                        },
                        {
                            "fileName": "forecasts20181011.xlsx",
                            "dataApplication": "cfast",
                            "type": "forecast",
                            "uploadTrackingId": "0",
                            "uploadDate": "2018-11-19 14:15:30",
                            "lastUpdateDateTime": "2018-11-19 14:15:30",
                            "globalParticipantId": 119,
                            "uploadedBy": "dev test",
                            "statusType": "PROCESSING",
                            "errors": []
                        }]
                    }""".trimIndent()
    }
}