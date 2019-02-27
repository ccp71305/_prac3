package com.inttra.mercury.odysseus.api.functions

import io.restassured.RestAssured
import io.restassured.http.ContentType
import io.restassured.response.ValidatableResponse
import javax.ws.rs.core.HttpHeaders

object OdysseusFunctions {
    private val userAccessToken = "Bearer {{user_access_token}}"

    fun getSwagger(assertBlock: ValidatableResponse.() -> Unit = {}): String {
        val then = RestAssured.given()
                .contentType(ContentType.JSON)
                .header(HttpHeaders.AUTHORIZATION, userAccessToken)
                .`when`()
                .get("/ais/swagger.json")
                .then()

        then.apply(assertBlock)

        return then.extract().body().asString()
    }
}