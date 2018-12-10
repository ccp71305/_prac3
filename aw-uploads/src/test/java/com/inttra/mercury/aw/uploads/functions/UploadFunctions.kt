package com.inttra.mercury.aw.uploads.functions

import io.restassured.RestAssured
import io.restassured.http.ContentType
import io.restassured.response.ValidatableResponse
import javax.ws.rs.core.HttpHeaders

object UploadFunctions {
    private val userAccessToken = "Bearer {{user_access_token}}"

    fun uploadJson(json: String, application: String, type: String, fileName: String, assertBlock: ValidatableResponse.() -> Unit = {}) {
        val then = RestAssured.given()
                .contentType(ContentType.JSON)
                .header(HttpHeaders.AUTHORIZATION, userAccessToken)
                .queryParam("fileName", fileName)
                .body(json)
                .`when`()
                .post("/uploads/${application}/${type}/json")
                .then()

        then.apply(assertBlock)
    }
}