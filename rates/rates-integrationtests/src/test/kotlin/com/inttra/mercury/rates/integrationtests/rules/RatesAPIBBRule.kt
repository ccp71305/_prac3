package com.inttra.mercury.rates.integrationtests.rules

import com.inttra.atlantida.rules.EmbeddedDynamoDBRule
import com.inttra.atlantida.rules.FileBasedClockRule
import com.inttra.atlantida.rules.RestAssuredRule
import com.inttra.atlantida.rules.WireMockServerRule
import com.inttra.mercury.rates.api.infrastructure.persistence.SearchHistoryResourceCreator
import com.inttra.mercury.rates.commons.infrastructure.repository.DynamoResourceCreator
import com.inttra.mercury.rates.integrationtests.rules.apps.RatesAPIRuleFactory
import org.junit.rules.RuleChain
import org.junit.rules.TestRule
import org.junit.runner.Description
import org.junit.runners.model.Statement

class RatesAPIBBRule : TestRule {
    val ratesApi = RatesAPIRuleFactory()

    val wireMockServerRule = WireMockServerRule(
            "src/test/kotlin/com/inttra/mercury/rates/integrationtests/wiremock")

    val tablePrefix = "bb_test_"

    val initTime = "2018-08-06T10:15:30.00Z"
    val clockRule = FileBasedClockRule(initTime)

    val embeddedDynamoDBRule = EmbeddedDynamoDBRule {
        DynamoResourceCreator().createResources(this, tablePrefix)
        SearchHistoryResourceCreator().createResource(this, tablePrefix)
    }

    private val ruleChain = RuleChain
            .outerRule(wireMockServerRule)
            .around(embeddedDynamoDBRule)
            .around(clockRule)
            .around(ratesApi.create(wireMockServerRule.port, embeddedDynamoDBRule.port, tablePrefix, clockRule.fileName, initTime))
            .around(RestAssuredRule(ratesApi.appPort))

    override fun apply(base: Statement?, description: Description?): Statement {
        return ruleChain.apply(base, description)
    }
}