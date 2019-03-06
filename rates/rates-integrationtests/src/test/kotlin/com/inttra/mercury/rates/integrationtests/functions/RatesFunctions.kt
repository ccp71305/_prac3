package com.inttra.mercury.rates.integrationtests.functions

import com.inttra.atlantida.utils.toJson
import com.inttra.mercury.rates.api.application.queries.getsearchhistory.SearchHistoryDto
import com.inttra.mercury.rates.api.resources.response.RatesSearchResponse
import com.inttra.mercury.rates.commons.api.v1.Rates
import com.inttra.mercury.rates.commons.domain.model.CanonicalRate
import com.inttra.mercury.rates.integrationtests.utils.XmlJacksonFactory
import io.restassured.RestAssured
import io.restassured.http.ContentType
import io.restassured.internal.mapping.Jackson2Mapper
import io.restassured.response.ValidatableResponse
import javax.ws.rs.core.HttpHeaders

object RatesFunctions {
    private val userAccessToken = "Bearer {{user_access_token}}"

    fun importXmlRate(ratesXml: String, assertBlock: ValidatableResponse.() -> Unit = {}): Array<CanonicalRate> {
        val jackson2Mapper = Jackson2Mapper(XmlJacksonFactory())
        val then = RestAssured.given()
                .contentType(ContentType.XML)
                .header(HttpHeaders.AUTHORIZATION, userAccessToken)
                .body(ratesXml)
                .`when`()
                .post("/rates/import/xml")
                .then()

        then.apply(assertBlock)

        return then.extract().body().`as`(Array<CanonicalRate>::class.java, jackson2Mapper)
    }

    fun importJsonRate(rates: Rates, assertBlock: ValidatableResponse.() -> Unit = {}): Array<CanonicalRate> {
        val then = RestAssured.given()
                .contentType(ContentType.JSON)
                .header(HttpHeaders.AUTHORIZATION, userAccessToken)
                .body(rates.toJson())
                .`when`()
                .post("/rates/import/json")
                .then()

        then.apply(assertBlock)

        return then.extract().body().`as`(Array<CanonicalRate>::class.java)
    }

    fun searchRates(originUnloCode: String,
                    destinationUnloCode: String,
                    from: String,
                    to: String,
                    assertBlock: ValidatableResponse.() -> Unit = {}): RatesSearchResponse {
        val then = RestAssured.given()
                .contentType(ContentType.JSON)
                .header(HttpHeaders.AUTHORIZATION, userAccessToken)
                .`when`()
                .get("/rates/search?origin=$originUnloCode&destination=$destinationUnloCode&effectiveFrom=$from&effectiveUntil=$to")
                .then()

        then.apply(assertBlock)

        return then.extract().body().`as`(RatesSearchResponse::class.java)
    }

    fun searchHistory(assertBlock: ValidatableResponse.() -> Unit = {}): SearchHistoryDto {
        val then = RestAssured.given()
                .contentType(ContentType.JSON)
                .header(HttpHeaders.AUTHORIZATION, userAccessToken)
                .`when`()
                .get("/rates/search/history")
                .then()

        then.apply(assertBlock)

        return then.extract().body().`as`(SearchHistoryDto::class.java)
    }
}