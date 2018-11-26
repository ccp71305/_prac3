package com.inttra.mercury.aw.uploads.rules

import com.inttra.mercury.aw.uploads.rules.configs.AwApiRuleConfiguration
import com.inttra.mercury.aw.uploads.rules.rules.AwApiRuleFactory
import com.inttra.mercury.aw.uploads.rules.rules.EmbeddedS3Rule
import com.inttra.mercury.aw.uploads.rules.rules.RestAssuredRule
import com.inttra.mercury.aw.uploads.rules.rules.WireMockRuleFactory
import org.junit.rules.RuleChain
import org.junit.rules.TestRule
import org.junit.runner.Description
import org.junit.runners.model.Statement

class AwApiBBRule: TestRule {
    private val log = org.slf4j.LoggerFactory.getLogger(AwApiBBRule::class.java)
    val configuration = AwApiRuleConfiguration.createDefault()

    private val ruleChain = RuleChain
            .outerRule(RestAssuredRule(configuration.appConfiguration.url()))
            .around(WireMockRuleFactory().create(configuration.wireMockPort))
            .around(EmbeddedS3Rule(configuration.s3Configuration))
            .around(AwApiRuleFactory().create(configuration))

    init {
        log.info(configuration.toString())
    }

    override fun apply(base: Statement?, description: Description?): Statement {
        return ruleChain.apply(base, description)
    }
}