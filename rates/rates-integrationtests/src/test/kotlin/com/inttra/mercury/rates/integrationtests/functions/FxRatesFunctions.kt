package com.inttra.mercury.rates.integrationtests.functions

import com.inttra.mercury.rates.api.infrastructure.fxrates.FxRatesConfig
import com.inttra.mercury.rates.integrationtests.utils.userAccessToken
import io.restassured.RestAssured
import io.restassured.response.ValidatableResponse
import javax.ws.rs.core.HttpHeaders

object FxRatesFunctions {

    fun getAllFxRates(assertBlock: ValidatableResponse.() -> Unit = {}): FxRatesConfig {
        val then = RestAssured.given()
                .contentType("application/json")
                .header(HttpHeaders.AUTHORIZATION, userAccessToken)
                .`when`()
                .get("/rates/fx")
                .then()

        then.apply(assertBlock)

        return then.extract().body().`as`(FxRatesConfig::class.java)
    }

    fun getFxRate(currency: String, assertBlock: ValidatableResponse.() -> Unit = {}) {
        val then = RestAssured.given()
                .contentType("application/json")
                .header(HttpHeaders.AUTHORIZATION, userAccessToken)
                .`when`()
                .get("/rates/fx/${currency}")
                .then()

        then.apply(assertBlock)
    }
}