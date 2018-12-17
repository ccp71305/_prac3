package com.inttra.mercury.cfast.batch

import com.inttra.atlantida.rules.EmbeddedDynamoDBRule
import com.inttra.atlantida.rules.EmbeddedS3Rule
import com.inttra.atlantida.rules.EmbeddedSQSRule
import com.inttra.atlantida.rules.SnsToFileLoggerRule
import com.inttra.atlantida.rules.WireMockServerRule
import com.inttra.mercury.cam.config.DynamoDbConfig
import com.inttra.mercury.cam.config.ddbmigrations.DynamoTableCommand
import org.junit.rules.RuleChain
import org.junit.rules.TestRule
import org.junit.runner.Description
import org.junit.runners.model.Statement

class CfastBatchBBRule : TestRule {
    val tablesPrefix = "test_cfast_"
    val wireMockServerRule = WireMockServerRule("src/test/java/com/inttra/mercury/cfast/batch/wiremock")

    val embeddedDynamoDBRule = EmbeddedDynamoDBRule {
        DynamoTableCommand.createResources(DynamoDbConfig(this, tablesPrefix))
    }
    val dynamoDbMapper = embeddedDynamoDBRule.createDynamoDbMapper(tablesPrefix)

    val embeddedS3Rule = EmbeddedS3Rule {
        createBucket("workspace-bucket")
    }

    val embeddedSQSRule = EmbeddedSQSRule {
        arrayOf("test_file_queue",
                "test_file_queue_dlq",
                "test_dynamo_queue",
                "test_dynamo_queue_dlq")
                .forEach { createQueue(it) }
    }

    val snsLogRule = SnsToFileLoggerRule(arrayOf(":${embeddedSQSRule.port}" to ":sqs"))

    val appRule = CfastBatchRuleFactory().create(wireMockServerRule.port,
            embeddedDynamoDBRule.port,
            embeddedSQSRule.port,
            embeddedS3Rule.port,
            tablesPrefix,
            snsLogRule.fileName)
    private val ruleChain = RuleChain.outerRule(wireMockServerRule)
            .around(embeddedDynamoDBRule)
            .around(embeddedSQSRule)
            .around(embeddedS3Rule)
            .around(snsLogRule)
            .around(appRule)


    override fun apply(base: Statement?, description: Description?): Statement {
        return ruleChain.apply(base, description)
    }
}
