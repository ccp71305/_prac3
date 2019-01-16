package com.inttra.mercury.aw.uploads.tests

import com.amazonaws.services.s3.model.S3Object
import com.inttra.mercury.aw.uploads.functions.UploadFunctions
import com.inttra.mercury.aw.uploads.rules.AwUploadsBBRule
import org.assertj.core.api.Assertions.assertThat
import org.assertj.core.api.Assertions.entry
import org.hamcrest.Matchers.equalTo
import org.junit.Rule
import org.junit.Test
import java.io.InputStreamReader
import java.util.stream.Collectors.joining
import javax.ws.rs.core.Response

class UploadBBTest {
    @get:Rule
    val bbRule = AwUploadsBBRule()

    private val s3Client = bbRule.embeddedS3Rule.s3Client

    @Test
    fun `should upload json to correct location on s3`() {
        //given
        val json = """{"forecast": "it will be sunny tomorrow"}"""
        val fileName = "forecasts20181011.xlsx"

        //when/then
        UploadFunctions.uploadJson(json, "cfast", "forecast", fileName) {
            statusCode(Response.Status.OK.statusCode)
            body(equalTo("""{"uploadTrackingId":"0"}"""))
        }

        //then
        val key = "CFast_Forecast/20181119/internal/CFast_UI_Submission/0"
        assertThat(s3Client.doesObjectExist(bbRule.fileStorageBucket, key)).isTrue()
        val s3Object = s3Client.getObject(bbRule.fileStorageBucket, key)
        assertThat(readFrom(s3Object)).isEqualTo(json)
        assertThat(s3Object.objectMetadata.userMetadata)
                .containsOnly(
                        entry("aw-uploads-company-id", "1000"),
                        entry("aw-uploads-firstname", "dev"),
                        entry("aw-uploads-loginname", "devtest@inttra.com"),
                        entry("aw-uploads-surname", "test"),
                        entry("aw-uploads-tracking-id", "0"),
                        entry("aw-uploads-user-id", "100000"),
                        entry("base64-pickup-filename", "Zm9yZWNhc3RzMjAxODEwMTEueGxzeA==")
                )
    }

    @Test
    fun `should upload json with foreign characters in filename`() {
        //given
        val json = """{"forecast": "it will be sunny tomorrow"}"""
        val fileName = "forecast prod templates 片仮名, かたかな - with more than 50 errors - Copy.xlsx"

        //when/then
        UploadFunctions.uploadJson(json, "cfast", "forecast", fileName) {
            statusCode(Response.Status.OK.statusCode)
            body(equalTo("""{"uploadTrackingId":"0"}"""))
        }

        //then
        val key = "CFast_Forecast/20181119/internal/CFast_UI_Submission/0"
        assertThat(s3Client.doesObjectExist(bbRule.fileStorageBucket, key)).isTrue()
        val s3Object = s3Client.getObject(bbRule.fileStorageBucket, key)
        assertThat(readFrom(s3Object)).isEqualTo(json)
        assertThat(s3Object.objectMetadata.userMetadata)
                .containsOnly(
                        entry("aw-uploads-company-id", "1000"),
                        entry("aw-uploads-firstname", "dev"),
                        entry("aw-uploads-loginname", "devtest@inttra.com"),
                        entry("aw-uploads-surname", "test"),
                        entry("aw-uploads-tracking-id", "0"),
                        entry("aw-uploads-user-id", "100000"),
                        entry("base64-pickup-filename", "Zm9yZWNhc3QgcHJvZCB0ZW1wbGF0ZXMg54mH5Luu5ZCNLCDjgYvjgZ/jgYvjgao" +
                                "gLSB3aXRoIG1vcmUgdGhhbiA1MCBlcnJvcnMgLSBDb3B5Lnhsc3g=")
                )
    }

    private fun readFrom(s3Object: S3Object): String {
        return InputStreamReader(s3Object.objectContent).buffered().use { reader ->
            reader.lines().collect(joining("\n"))
        }
    }
}