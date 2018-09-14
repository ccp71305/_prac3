package com.inttra.mercury.rates.integrationtests.rules

import com.inttra.mercury.rates.integrationtests.rules.apps.RatesAPIRuleFactory
import com.inttra.mercury.rates.integrationtests.rules.apps.RatesBatchRuleFactory
import com.inttra.mercury.rates.integrationtests.rules.configs.RatesRuleConfiguration
import com.inttra.mercury.rates.integrationtests.rules.external.resources.EmbeddedDynamoDBRule
import com.inttra.mercury.rates.integrationtests.rules.external.resources.EmbeddedS3Rule
import com.inttra.mercury.rates.integrationtests.rules.external.resources.EmbeddedSQSRule
import com.inttra.mercury.rates.integrationtests.rules.misc.TestingPurposeConfigFactory
import com.inttra.mercury.rates.integrationtests.rules.external.resources.WireMockRuleFactory
import com.inttra.mercury.rates.integrationtests.rules.misc.RestAssuredRule
import org.junit.rules.RuleChain
import org.junit.rules.TestRule
import org.junit.runner.Description
import org.junit.runners.model.Statement

class RatesBBRule: TestRule {
    private val log = org.slf4j.LoggerFactory.getLogger(RatesBBRule::class.java)
    val configuration = RatesRuleConfiguration.createDefault()

    private val ruleChain = RuleChain
            .outerRule(RestAssuredRule(configuration.apiApp.url()))
            .around(WireMockRuleFactory().create(configuration.wireMockPort))
            .around(EmbeddedDynamoDBRule(configuration.dynamoPort, TestingPurposeConfigFactory().create()))
            .around(EmbeddedSQSRule(configuration.sqs))
            .around(EmbeddedS3Rule(configuration.s3))
            .around(RatesBatchRuleFactory().create(configuration.toRatesBatchRuleConfiguration()))
            .around(RatesAPIRuleFactory().create(configuration.toRatesApiRuleConfiguration()))

    init {
        log.info(configuration.toString())
    }

    override fun apply(base: Statement?, description: Description?): Statement {
        return ruleChain.apply(base, description)
    }
}