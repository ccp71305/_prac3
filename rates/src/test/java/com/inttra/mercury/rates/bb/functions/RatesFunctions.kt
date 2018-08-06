package com.inttra.mercury.rates.bb.functions

import com.inttra.mercury.rates.bb.utils.XmlJacksonFactory
import com.inttra.mercury.rates.resources.response.RateIngestionResponse
import io.restassured.RestAssured
import io.restassured.http.ContentType
import io.restassured.internal.mapping.Jackson2Mapper
import io.restassured.response.ValidatableResponse
import javax.ws.rs.core.HttpHeaders

object RatesFunctions {

    fun importRate(ratesXml: String, assertBlock: ValidatableResponse.() -> Unit = {}): RateIngestionResponse {
        val jackson2Mapper = Jackson2Mapper(XmlJacksonFactory())
        val then = RestAssured.given()
                .contentType(ContentType.XML)
                .header(HttpHeaders.AUTHORIZATION, userAccessToken)
                .body(ratesXml)
                .`when`()
                .post("/rates/xml")
                .then()

        then.apply(assertBlock)

        return then.extract().body().`as`(RateIngestionResponse::class.java, jackson2Mapper)
    }
}