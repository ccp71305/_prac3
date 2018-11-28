package com.inttra.mercury.aw.uploads.functions

import com.inttra.mercury.aw.uploads.domain.UploadStatus
import io.restassured.RestAssured
import io.restassured.http.ContentType
import io.restassured.response.ValidatableResponse
import javax.ws.rs.core.HttpHeaders

object StatusFunctions {
    private val userAccessToken = "Bearer {{user_access_token}}"

    fun statusById(id: String, assertBlock: ValidatableResponse.() -> Unit = {}): UploadStatus? {
        val then = RestAssured.given()
                .contentType(ContentType.JSON)
                .header(HttpHeaders.AUTHORIZATION, userAccessToken)
                .`when`()
                .get("/uploads/status/${id}")
                .then()

        then.apply(assertBlock)

        return then.extract().body().`as`(UploadStatus::class.java)
    }

    fun statusByApplication(application: String, assertBlock: ValidatableResponse.() -> Unit = {}): Array<UploadStatus> {
        val then = RestAssured.given()
                .contentType(ContentType.JSON)
                .header(HttpHeaders.AUTHORIZATION, userAccessToken)
                .`when`()
                .get("/uploads/status/search/${application}")
                .then()

        then.apply(assertBlock)

        return then.extract().body().`as`(Array<UploadStatus>::class.java)
    }

    fun statusByApplicationAndType(application: String, type: String, assertBlock: ValidatableResponse.() -> Unit = {}): Array<UploadStatus> {
        val then = RestAssured.given()
                .contentType(ContentType.JSON)
                .header(HttpHeaders.AUTHORIZATION, userAccessToken)
                .`when`()
                .get("/uploads/status/search/${application}/${type}")
                .then()

        then.apply(assertBlock)

        return then.extract().body().`as`(Array<UploadStatus>::class.java)
    }
}