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

class StatusPagingBBTest {
    @get:Rule
    val bbRule = AwUploadsBBRule()

    @Test
    fun `should page through results properly`() {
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
        bbRule.clockRule.tickHour()
        UploadFunctions.uploadJson(json, application, type, fileName) {
            statusCode(Response.Status.OK.statusCode)
            body(Matchers.equalTo("""{"uploadTrackingId":"1"}"""))
        }
        bbRule.clockRule.tickHour()
        UploadFunctions.uploadJson(json, application, type, fileName) {
            statusCode(Response.Status.OK.statusCode)
            body(Matchers.equalTo("""{"uploadTrackingId":"2"}"""))
        }

        //then
        val response1 = StatusFunctions.statusByApplication(application, 1)
        response1.toJson() shouldBe
                """{
                        "cursorNextPage": "${response1.cursorNextPage}",
                        "hasNextPage": true,
                        "uploadStatuses": [{
                            "fileName": "forecasts20181011.xlsx",
                            "dataApplication": "cfast",
                            "type": "forecast",
                            "uploadTrackingId": "2",
                            "uploadDate": "2018-11-19 12:15:30",
                            "lastUpdateDateTime": "2018-11-19 12:15:30",
                            "globalParticipantId": 119,
                            "uploadedBy": "dev test",
                            "statusType": "PROCESSING",
                            "errors": []
                        }]
                    }""".trimIndent()
        val response2 = StatusFunctions.statusByApplication(application, 1, response1.cursorNextPage)
        response2.toJson() shouldBe
                """{
                        "cursorNextPage": "${response2.cursorNextPage}",
                        "hasNextPage": true,
                        "uploadStatuses": [{
                            "fileName": "forecasts20181011.xlsx",
                            "dataApplication": "cfast",
                            "type": "forecast",
                            "uploadTrackingId": "1",
                            "uploadDate": "2018-11-19 11:15:30",
                            "lastUpdateDateTime": "2018-11-19 11:15:30",
                            "globalParticipantId": 119,
                            "uploadedBy": "dev test",
                            "statusType": "PROCESSING",
                            "errors": []
                        }]
                    }""".trimIndent()
        val response3 = StatusFunctions.statusByApplication(application, 1, response2.cursorNextPage)
        response3.toJson() shouldBe
                """{
                        "cursorNextPage": "${response3.cursorNextPage}",
                        "hasNextPage": true,
                        "uploadStatuses": [{
                            "fileName": "forecasts20181011.xlsx",
                            "dataApplication": "cfast",
                            "type": "forecast",
                            "uploadTrackingId": "0",
                            "uploadDate": "2018-11-19 10:15:30",
                            "lastUpdateDateTime": "2018-11-19 10:15:30",
                            "globalParticipantId": 119,
                            "uploadedBy": "dev test",
                            "statusType": "PROCESSING",
                            "errors": []
                        }]
                    }""".trimIndent()
        val response4 = StatusFunctions.statusByApplication(application, 1, response3.cursorNextPage)
        response4.toJson() shouldBe
                """{
                        "hasNextPage": false,
                        "uploadStatuses": []
                    }""".trimIndent()
    }
}