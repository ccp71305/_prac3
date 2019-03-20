package com.inttra.mercury.aw.uploads.tests

import com.inttra.atlantida.utils.shouldBe
import com.inttra.atlantida.utils.toJson
import com.inttra.mercury.aw.uploads.functions.StatusFunctions
import com.inttra.mercury.aw.uploads.rules.AwUploadsBBRule
import org.junit.Rule
import org.junit.Test
import javax.ws.rs.core.Response

class InitTrackingForRatesBBTest {
    @get:Rule
    val bbRule = AwUploadsBBRule()

    @Test
    fun `should init tracking for rates`() {
        //given
        val fileName = "JF HILLEBRAND_MAEU_E2W_FAK_293908218_56.2751084677.csv"
        val application = "rates"
        val type = "rate"
        val uniqueId = "0"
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
}