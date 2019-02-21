package com.inttra.mercury.rates.integrationtests.functions

import com.inttra.mercury.rates.api.resources.response.AddonsSearchResponse
import com.inttra.mercury.rates.commons.domain.model.CanonicalAddon
import io.restassured.RestAssured
import io.restassured.http.ContentType
import io.restassured.response.ValidatableResponse
import javax.ws.rs.core.HttpHeaders

object AddonsFunctions {
    private val userAccessToken = "Bearer {{user_access_token}}"

    fun searchAddons(addonLocation: String,
                     portLocation: String,
                     from: String,
                     to: String,
                     assertBlock: ValidatableResponse.() -> Unit = {}): AddonsSearchResponse {
        val then = RestAssured.given()
                .contentType(ContentType.JSON)
                .header(HttpHeaders.AUTHORIZATION, userAccessToken)
                .`when`()
                .get("/rates/search/addons?addonLocation=$addonLocation&portLocation=$portLocation&effectiveFrom=$from&effectiveUntil=$to")
                .then()

        then.apply(assertBlock)

        return then.extract().body().`as`(AddonsSearchResponse::class.java)
    }

    fun addonById(id: String, assertBlock: ValidatableResponse.() -> Unit = {}): CanonicalAddon {
        val then = RestAssured.given()
                .contentType(ContentType.JSON)
                .header(HttpHeaders.AUTHORIZATION, userAccessToken)
                .`when`()
                .get("/rates/addons/$id")
                .then()

        then.apply(assertBlock)

        return then.extract().body().`as`(CanonicalAddon::class.java)
    }
}