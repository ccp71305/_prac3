package com.inttra.mercury.rates.integrationtests.rules.misc

import io.restassured.RestAssured
import io.restassured.parsing.Parser
import org.junit.rules.ExternalResource

class RestAssuredRule(val endpoint: String): ExternalResource() {
    override fun before() {
        RestAssured.baseURI = endpoint
        RestAssured.defaultParser = Parser.JSON
    }
}