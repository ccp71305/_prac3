package com.inttra.mercury.rates.bb.functions

import com.inttra.mercury.rates.bb.utils.XmlJacksonFactory
import com.inttra.mercury.rates.domain.model.Rate
import io.restassured.RestAssured
import io.restassured.internal.mapping.Jackson2Mapper
import io.restassured.response.ValidatableResponse
import javax.ws.rs.core.HttpHeaders

object RatesFunctions {

    fun importRate(rate: Rate, assertBlock: ValidatableResponse.() -> Unit = {}): Array<Rate> {
        val then = RestAssured.given()
                .contentType("application/xml")
                .header(HttpHeaders.AUTHORIZATION, userAccessToken)
                .body(rate, Jackson2Mapper(XmlJacksonFactory()))
                .`when`()
                .post("/rates/import")
                .then()

        then.apply(assertBlock)

        return then.extract().body().`as`(Array<Rate>::class.java)
    }
}