package com.inttra.mercury.aw.uploads.tests

import com.amazonaws.services.s3.model.S3Object
import com.inttra.mercury.aw.uploads.functions.UploadFunctions
import com.inttra.mercury.aw.uploads.rules.AwApiBBRule
import com.inttra.mercury.aw.uploads.utils.S3ClientFactory
import org.assertj.core.api.Assertions.assertThat
import org.assertj.core.api.Assertions.entry
import org.hamcrest.Matchers.equalTo
import org.junit.Rule
import org.junit.Test
import java.io.InputStreamReader
import java.util.stream.Collectors.joining
import javax.ws.rs.core.Response

class UploadIntegrationTest {
    @get:Rule
    val bbRule = AwApiBBRule()

    private val s3Configuration = bbRule.configuration.s3Configuration
    private val s3Client = S3ClientFactory().create(s3Configuration.port)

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
        val key = "CFast_Forecast/20181119/internal/CFast_Submission/${fileName}_0"
        assertThat(s3Client.doesObjectExist(s3Configuration.bucket, key)).isTrue()
        val s3Object = s3Client.getObject(s3Configuration.bucket, key)
        assertThat(readFrom(s3Object)).isEqualTo(json)
        assertThat(s3Object.objectMetadata.userMetadata)
                .containsOnly(
                        entry("inttraCompanyId", "1000"),
                        entry("source", "aw-uploads"),
                        entry("uploadTrackingId", "0"),
                        entry("fileName", fileName)
                )
    }

    private fun readFrom(s3Object: S3Object): String {
        return InputStreamReader(s3Object.objectContent).buffered().use { reader ->
            reader.lines().collect(joining("\n"))
        }
    }
}