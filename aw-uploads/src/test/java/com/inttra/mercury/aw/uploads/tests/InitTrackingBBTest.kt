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

class InitTrackingBBTest {
    @get:Rule
    val bbRule = AwUploadsBBRule()

    @Test
    fun `should init tracking`() {
        //given
        val uniqueId = "supahsecret"
        val fileName = "lefile.xlsx"
        val type = "forecast"
        val application = "cfast"
        val inttraCompanyId = 1000

        //when/then
        StatusFunctions.initTracking(uniqueId, application, type, fileName, inttraCompanyId) {
            statusCode(Response.Status.OK.statusCode)
        }

        //then
        StatusFunctions.statusById(uniqueId)!!.toJson() shouldBe
                """{
                        "fileName": "$fileName",
                        "dataApplication": "$application",
                        "type": "$type",
                        "uploadTrackingId": "$uniqueId",
                        "uploadDate": "2018-11-19 10:15:30",
                        "lastUpdateDateTime": "2018-11-19 10:15:30",
                        "globalParticipantId": 119,
                        "uploadedBy": "John Connor",
                        "statusType": "PROCESSING",
                        "errors": []
                    }
                    """.trimIndent()
    }

    @Test
    fun `should be idempotent`() {
        //given
        val uniqueId = "supahsecret"
        val fileName = "lefile.xlsx"
        val type = "forecast"
        val application = "cfast"
        val inttraCompanyId = 1000
        StatusFunctions.initTracking(uniqueId, application, type, fileName, inttraCompanyId) {
            println(extract().body().asString())
            statusCode(Response.Status.OK.statusCode)
        }

        //when/then
        StatusFunctions.initTracking(uniqueId, application, type, fileName, inttraCompanyId) {
            statusCode(Response.Status.OK.statusCode)
        }

        //then
        StatusFunctions.statusById(uniqueId)!!.toJson() shouldBe
                """{
                        "fileName": "$fileName",
                        "dataApplication": "$application",
                        "type": "$type",
                        "uploadTrackingId": "$uniqueId",
                        "uploadDate": "2018-11-19 10:15:30",
                        "lastUpdateDateTime": "2018-11-19 10:15:30",
                        "globalParticipantId": 119,
                        "uploadedBy": "John Connor",
                        "statusType": "PROCESSING",
                        "errors": []
                    }
                    """.trimIndent()
    }

    @Test
    fun `should init tracking after upload`() {
        //given
        val json = """{"forecast": "it will be sunny tomorrow"}"""
        val fileName = "forecasts20181011.xlsx"
        val application = "cfast"
        val type = "forecast"
        val uniqueId = "0"
        val inttraCompanyId = 1000

        //when/then
        UploadFunctions.uploadJson(json, application, type, fileName) {
            statusCode(Response.Status.OK.statusCode)
            body(Matchers.equalTo("""{"uploadTrackingId":"${uniqueId}"}"""))
        }
        StatusFunctions.initTracking(uniqueId, application, type, fileName, inttraCompanyId) {
            statusCode(Response.Status.OK.statusCode)
        }

        //then
        StatusFunctions.statusById(uniqueId)!!.toJson() shouldBe
                """{
                        "fileName": "$fileName",
                        "dataApplication": "$application",
                        "type": "$type",
                        "uploadTrackingId": "$uniqueId",
                        "uploadDate": "2018-11-19 10:15:30",
                        "lastUpdateDateTime": "2018-11-19 10:15:30",
                        "globalParticipantId": 119,
                        "uploadedBy": "dev test",
                        "statusType": "PROCESSING",
                        "errors": []
                    }
                    """.trimIndent()
    }

    @Test
    fun `should init tracking after upload with failed uploadstatus write`() {
        //given
        val json = """{"forecast": "it will be sunny tomorrow"}"""
        val fileName = "forecasts20181011.xlsx"
        val application = "cfast"
        val type = "forecast"
        val uniqueId = "0"
        val inttraCompanyId = 1000

        //when/then
        bbRule.embeddedDynamoDBRule.stop()
        UploadFunctions.uploadJson(json, application, type, fileName) {
            statusCode(Response.Status.OK.statusCode)
            body(Matchers.equalTo("""{"uploadTrackingId":"${uniqueId}"}"""))
        }
        bbRule.embeddedDynamoDBRule.start()
        StatusFunctions.initTracking(uniqueId, application, type, fileName, inttraCompanyId) {
            statusCode(Response.Status.OK.statusCode)
        }

        //then
        StatusFunctions.statusById(uniqueId)!!.toJson() shouldBe
                """{
                        "fileName": "$fileName",
                        "dataApplication": "$application",
                        "type": "$type",
                        "uploadTrackingId": "$uniqueId",
                        "uploadDate": "2018-11-19 10:15:30",
                        "lastUpdateDateTime": "2018-11-19 10:15:30",
                        "globalParticipantId": 119,
                        "uploadedBy": "John Connor",
                        "statusType": "PROCESSING",
                        "errors": []
                    }
                    """.trimIndent()
    }
}