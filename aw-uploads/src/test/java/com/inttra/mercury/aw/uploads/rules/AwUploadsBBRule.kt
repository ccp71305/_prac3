package com.inttra.mercury.aw.uploads.rules

import com.inttra.atlantida.rules.EmbeddedDynamoDBRule
import com.inttra.atlantida.rules.EmbeddedS3Rule
import com.inttra.atlantida.rules.FileBasedClockRule
import com.inttra.atlantida.rules.RestAssuredRule
import com.inttra.atlantida.rules.WireMockServerRule
import com.inttra.mercury.aw.uploads.infrastructure.persistence.TableCreator
import org.junit.rules.RuleChain
import org.junit.rules.TestRule
import org.junit.runner.Description
import org.junit.runners.model.Statement

class AwUploadsBBRule : TestRule {
    private val awUploadsAppRuleFactory = AwUploadsAppRuleFactory()

    val wireMockServerRule = WireMockServerRule(
            "src/test/java/com/inttra/mercury/aw/uploads/wiremock")

    val tablePrefix = "bb_test_"

    val fileStorageBucket = "bb-test-bucket"

    val clockRule = FileBasedClockRule("2018-11-19T10:15:30.00Z")

    val embeddedDynamoDBRule = EmbeddedDynamoDBRule {
        TableCreator.createFrom(this, tablePrefix).run()
    }

    val embeddedS3Rule = EmbeddedS3Rule {
        createBucket(fileStorageBucket)
    }

    private val ruleChain = RuleChain
            .outerRule(wireMockServerRule)
            .around(embeddedDynamoDBRule)
            .around(clockRule)
            .around(embeddedS3Rule)
            .around(awUploadsAppRuleFactory.create(wireMockServerRule.port, embeddedS3Rule.port,
                    embeddedDynamoDBRule.port, tablePrefix, fileStorageBucket, clockRule.fileName))
            .around(RestAssuredRule(awUploadsAppRuleFactory.appPort))

    override fun apply(base: Statement?, description: Description?): Statement {
        return ruleChain.apply(base, description)
    }
}