package com.inttra.mercury.aw.uploads.tests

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

class StatusBBTest {
    @get:Rule
    val bbRule = AwUploadsBBRule()

    @Test
    fun `should have upload status entry after upload`() {
        //given
        val json = """{"forecast": "it will be sunny tomorrow"}"""
        val fileName = "forecasts20181011.xlsx"
        val application = "cfast"
        val type = "forecast"
        val uniqueId = "0"

        //when/then
        UploadFunctions.uploadJson(json, application, type, fileName) {
            statusCode(Response.Status.OK.statusCode)
            body(Matchers.equalTo("""{"uploadTrackingId":"$uniqueId"}"""))
        }

        //then
        StatusFunctions.statusById(uniqueId)!!.toJson() shouldBe
                """{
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
                    }
                    """.trimIndent()

        StatusFunctions.statusByApplication(application).toJson() shouldBe
                """{
                        "hasNextPage": false,
                        "uploadStatuses": [{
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

    /*@Test
    fun `should update upload status to sucessfull eventually`() {
        //given
        val json = """{"forecast": "it will be sunny tomorrow"}"""
        val fileName = "forecasts20181011.xlsx"
        val application = "cfast"
        val type = "forecast"
        val uniqueId = "0"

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
                        "uploadDate": "2018-11-19 11:15:30",
                        "globalParticipantId": 119,
                        "uploadedBy": "dev test",
                        "statusType": "SUCCESSFUL",
                        "errors": []
                    }
                    """.trimIndent()
        }
    }*/
}