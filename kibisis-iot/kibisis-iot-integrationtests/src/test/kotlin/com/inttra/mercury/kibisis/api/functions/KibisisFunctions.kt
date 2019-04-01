package com.inttra.mercury.kibisis.api.functions

import com.inttra.mercury.kibisis.api.model.Thing
import com.inttra.mercury.kibisis.api.model.ThingData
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
                .get("/iot/swagger.json")
                .then()

        then.apply(assertBlock)

        return then.extract().body().asString()
    }


    fun getThings(assertBlock: ValidatableResponse.() -> Unit = {}): Array<Thing> {
        val then = RestAssured.given()
                .contentType(ContentType.JSON)
                .header(HttpHeaders.AUTHORIZATION, userAccessToken)
                .`when`()
                .get("/iot/things")
                .then()

        then.apply(assertBlock)

        return then.extract().body().`as`(Array<Thing>::class.java)
    }

    fun deleteThing(thingId: String, assertBlock: ValidatableResponse.() -> Unit = {}) {
        val then = RestAssured.given()
                .contentType(ContentType.JSON)
                .header(HttpHeaders.AUTHORIZATION, userAccessToken)
                .`when`()
                .delete("/iot/things/$thingId")
                .then()

        then.apply(assertBlock)
    }


    fun getThing(thingId: String, assertBlock: ValidatableResponse.() -> Unit = {}) {
        val then = RestAssured.given()
                .contentType(ContentType.JSON)
                .header(HttpHeaders.AUTHORIZATION, userAccessToken)
                .`when`()
                .get("/iot/things/$thingId")
                .then()

        then.apply(assertBlock)
    }

    fun getThingData(thingId: String, days: Int = 0, assertBlock: ValidatableResponse.() -> Unit = {}): Array<ThingData> {
        val then = RestAssured.given()
                .contentType(ContentType.JSON)
                .header(HttpHeaders.AUTHORIZATION, userAccessToken)
                .`when`()
                .get("/iot/things/$thingId/history?days=$days")
                .then()

        then.apply(assertBlock)

        return then.extract().body().`as`(Array<ThingData>::class.java)
    }

    fun deleteThingData(thingId: String, assertBlock: ValidatableResponse.() -> Unit = {}) {
        val then = RestAssured.given()
                .contentType(ContentType.JSON)
                .header(HttpHeaders.AUTHORIZATION, userAccessToken)
                .`when`()
                .delete("/iot/things/$thingId/history")
                .then()

        then.apply(assertBlock)
    }
}