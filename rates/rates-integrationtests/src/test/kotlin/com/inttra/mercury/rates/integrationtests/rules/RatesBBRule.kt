package com.inttra.mercury.rates.integrationtests.rules

import com.inttra.atlantida.rules.EmbeddedDynamoDBRule
import com.inttra.atlantida.rules.EmbeddedS3Rule
import com.inttra.atlantida.rules.EmbeddedSQSRule
import com.inttra.atlantida.rules.FileBasedClockRule
import com.inttra.atlantida.rules.RestAssuredRule
import com.inttra.atlantida.rules.SnsToFileLoggerRule
import com.inttra.atlantida.rules.WireMockServerRule
import com.inttra.mercury.rates.api.infrastructure.persistence.SearchHistoryResourceCreator
import com.inttra.mercury.rates.commons.infrastructure.repository.DynamoResourceCreator
import com.inttra.mercury.rates.integrationtests.rules.apps.RatesAPIRuleFactory
import com.inttra.mercury.rates.integrationtests.rules.apps.RatesBatchRuleFactory
import org.junit.rules.RuleChain
import org.junit.rules.TestRule
import org.junit.runner.Description
import org.junit.runners.model.Statement

class RatesBBRule : TestRule {
    val ratesApi = RatesAPIRuleFactory()
    val ratesBatch = RatesBatchRuleFactory()

    val wireMockServerRule = WireMockServerRule(
            "src/test/kotlin/com/inttra/mercury/rates/integrationtests/wiremock")

    val tablePrefix = "bb_test_"

    val fileStorageBucket = "test-rates-workspace"

    val initTime = "2018-08-06T10:15:30.00Z"
    val clockRule = FileBasedClockRule(initTime)

    val embeddedDynamoDBRule = EmbeddedDynamoDBRule {
        DynamoResourceCreator().createResources(this, tablePrefix)
        SearchHistoryResourceCreator().createResource(this, tablePrefix)
    }

    val embeddedS3Rule = EmbeddedS3Rule {
        createBucket(fileStorageBucket)
    }

    val inboundQueue = "test_sqs_rates_inbound"

    val embeddedSqsRule = EmbeddedSQSRule {
        arrayOf(inboundQueue,
                "test_sqs_rates_inbound_dlq",
                "test_sqs_rates_dynamo",
                "test_sqs_rates_dynamo_dlq")
                .forEach { createQueue(it) }
    }

    val snsLogRule = SnsToFileLoggerRule(arrayOf(":${embeddedSqsRule.port}" to ":sqs"))

    private val ruleChain = RuleChain
            .outerRule(wireMockServerRule)
            .around(embeddedDynamoDBRule)
            .around(clockRule)
            .around(embeddedS3Rule)
            .around(embeddedSqsRule)
            .around(snsLogRule)
            .around(ratesBatch.create(wireMockServerRule.port, embeddedDynamoDBRule.port,
                    embeddedSqsRule.port, embeddedS3Rule.port, snsLogRule.fileName,
                    clockRule.fileName, tablePrefix, initTime))
            .around(ratesApi.create(wireMockServerRule.port, embeddedDynamoDBRule.port, tablePrefix,
                    clockRule.fileName, initTime))
            .around(RestAssuredRule(ratesApi.appPort))

    override fun apply(base: Statement?, description: Description?): Statement {
        return ruleChain.apply(base, description)
    }
}