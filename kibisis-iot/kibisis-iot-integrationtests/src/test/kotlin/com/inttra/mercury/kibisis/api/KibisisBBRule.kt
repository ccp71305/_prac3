package com.inttra.mercury.kibisis.api

import com.inttra.atlantida.rules.EmbeddedDynamoDBRule
import com.inttra.atlantida.rules.FileBasedClockRule
import com.inttra.atlantida.rules.RestAssuredRule
import com.inttra.atlantida.rules.WireMockServerRule
import org.junit.rules.RuleChain
import org.junit.rules.TestRule
import org.junit.runner.Description
import org.junit.runners.model.Statement

class KibisisBBRule : TestRule {
    val api = KibisisAPIRuleFactory()

    val wireMockServerRule = WireMockServerRule(
            "src/test/kotlin/com/inttra/mercury/kibisis/api/wiremock")

    val fileStorageBucket = "test-ais-workspace"

    val initTime = "2019-02-27T04:40:30.023Z"
    val clockRule = FileBasedClockRule(initTime)

    val tablePrefix = "test_"

    val embeddedDynamoDBRule = EmbeddedDynamoDBRule {
        DynamoResourceCreator().createResources(this, tablePrefix)
    }

    private val ruleChain = RuleChain
            .outerRule(wireMockServerRule)
            .around(clockRule)
            .around(embeddedDynamoDBRule)
            .around(api.create(wireMockServerRule.port, embeddedDynamoDBRule.port, clockRule.fileName, initTime))
            .around(RestAssuredRule(api.appPort))

    override fun apply(base: Statement?, description: Description?): Statement {
        return ruleChain.apply(base, description)
    }
}