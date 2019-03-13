package com.inttra.mercury.kibisis.api.functions

import io.restassured.RestAssured
import io.restassured.http.ContentType
import io.restassured.response.ValidatableResponse
import javax.ws.rs.core.HttpHeaders

object KibisisFunctions {
    private val userAccessToken = "Bearer {{user_access_token}}"

    fun getSwagger(assertBlock: ValidatableResponse.() -> Unit = {}): String {
        val then = RestAssured.given()
                .contentType(ContentType.JSON)
                .header(HttpHeaders.AUTHORIZATION, userAccessToken)
                .`when`()
                .get("/kibisis/swagger.json")
                .then()

        then.apply(assertBlock)

        return then.extract().body().asString()
    }
}