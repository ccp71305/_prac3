package com.inttra.mercury.rates.integrationtests.rules

import com.inttra.mercury.rates.integrationtests.rules.apps.RatesAPIRuleFactory
import com.inttra.mercury.rates.integrationtests.rules.configs.RatesAPIRuleConfiguration
import com.inttra.mercury.rates.integrationtests.rules.external.resources.EmbeddedDynamoDBRule
import com.inttra.mercury.rates.integrationtests.rules.misc.TestingPurposeConfigFactory
import com.inttra.mercury.rates.integrationtests.rules.external.resources.WireMockRuleFactory
import com.inttra.mercury.rates.integrationtests.rules.misc.RestAssuredRule
import org.junit.rules.RuleChain
import org.junit.rules.TestRule
import org.junit.runner.Description
import org.junit.runners.model.Statement

class RatesAPIBBRule: TestRule {
    private val log = org.slf4j.LoggerFactory.getLogger(RatesAPIBBRule::class.java)
    val configuration = RatesAPIRuleConfiguration.createDefault()

    private val ruleChain = RuleChain
            .outerRule(RestAssuredRule(configuration.app.url()))
            .around(WireMockRuleFactory().create(configuration.wireMockPort))
            .around(EmbeddedDynamoDBRule(configuration.dynamoPort, TestingPurposeConfigFactory().create()))
            .around(RatesAPIRuleFactory().create(configuration))

    init {
        log.info(configuration.toString())
    }

    override fun apply(base: Statement?, description: Description?): Statement {
        return ruleChain.apply(base, description)
    }
}