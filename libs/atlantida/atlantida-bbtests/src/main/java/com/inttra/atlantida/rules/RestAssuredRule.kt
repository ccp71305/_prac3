package com.inttra.atlantida.rules

import io.restassured.RestAssured
import io.restassured.parsing.Parser
import org.junit.rules.ExternalResource

class RestAssuredRule(val port: Int) : ExternalResource() {
    override fun before() {
        RestAssured.baseURI = "http://127.0.0.1:$port"
        RestAssured.defaultParser = Parser.JSON
    }
}