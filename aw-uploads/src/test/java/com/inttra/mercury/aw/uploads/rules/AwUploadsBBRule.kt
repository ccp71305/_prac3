package com.inttra.mercury.aw.uploads.rules

import com.inttra.atlantida.rules.EmbeddedDynamoDBRule
import com.inttra.atlantida.rules.EmbeddedS3Rule
import com.inttra.atlantida.rules.RestAssuredRule
import com.inttra.atlantida.rules.WireMockServerRule
import com.inttra.mercury.aw.uploads.infrastructure.filestorage.FileStorageConfiguration
import com.inttra.mercury.aw.uploads.infrastructure.persistence.PersistenceConfiguration
import com.inttra.mercury.aw.uploads.infrastructure.persistence.TableCreator
import org.junit.rules.RuleChain
import org.junit.rules.TestRule
import org.junit.runner.Description
import org.junit.runners.model.Statement

class AwUploadsBBRule : TestRule {
    private val wireMockServerRule = WireMockServerRule(
            "src/test/java/com/inttra/mercury/aw/uploads/wiremock")

    private val awUploadsAppRuleFactory = AwUploadsAppRuleFactory()

    val persistenceConfiguration = PersistenceConfiguration("bb_test_")

    val fileStorageConfiguration = FileStorageConfiguration("bb-test-bucket")

    val embeddedDynamoDBRule = EmbeddedDynamoDBRule {
        TableCreator.createFrom(this, persistenceConfiguration.tablePrefix).run()
    }

    val embeddedS3Rule = EmbeddedS3Rule {
        createBucket(fileStorageConfiguration.bucket)
    }

    private val ruleChain = RuleChain
            .outerRule(wireMockServerRule)
            .around(embeddedDynamoDBRule)
            .around(embeddedS3Rule)
            .around(awUploadsAppRuleFactory.create(wireMockServerRule.port, embeddedS3Rule.port,
                    embeddedDynamoDBRule.port, persistenceConfiguration, fileStorageConfiguration))
            .around(RestAssuredRule(awUploadsAppRuleFactory.appPort))

    override fun apply(base: Statement?, description: Description?): Statement {
        return ruleChain.apply(base, description)
    }
}