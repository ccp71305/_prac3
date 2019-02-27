package com.inttra.mercury.odysseus.api

import com.inttra.atlantida.rules.EmbeddedS3Rule
import com.inttra.atlantida.rules.FileBasedClockRule
import com.inttra.atlantida.rules.RestAssuredRule
import com.inttra.atlantida.rules.WireMockServerRule
import org.junit.rules.RuleChain
import org.junit.rules.TestRule
import org.junit.runner.Description
import org.junit.runners.model.Statement

class OdysseusBBRule : TestRule {
    val api = OdysseusAPIRuleFactory()

    val wireMockServerRule = WireMockServerRule(
            "src/test/kotlin/com/inttra/mercury/odysseus/api/wiremock")

    val fileStorageBucket = "test-ais-workspace"

    val initTime = "2019-02-27T04:40:30.023Z"
    val clockRule = FileBasedClockRule(initTime)

    val embeddedS3Rule = EmbeddedS3Rule {
        createBucket(fileStorageBucket)
    }

    private val ruleChain = RuleChain
            .outerRule(wireMockServerRule)
            .around(clockRule)
            .around(embeddedS3Rule)
            .around(api.create(wireMockServerRule.port, embeddedS3Rule.port, clockRule.fileName, initTime))
            .around(RestAssuredRule(api.appPort))

    override fun apply(base: Statement?, description: Description?): Statement {
        return ruleChain.apply(base, description)
    }
}