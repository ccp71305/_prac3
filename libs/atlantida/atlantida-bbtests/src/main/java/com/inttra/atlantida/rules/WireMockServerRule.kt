package com.inttra.atlantida.rules

import com.github.tomakehurst.wiremock.common.ConsoleNotifier
import com.github.tomakehurst.wiremock.common.SingleRootFileSource
import com.github.tomakehurst.wiremock.core.WireMockConfiguration
import com.github.tomakehurst.wiremock.junit.WireMockRule
import com.github.tomakehurst.wiremock.standalone.JsonFileMappingsSource
import com.inttra.atlantida.utils.SocketUtils
import org.junit.rules.ExternalResource
import org.junit.runner.Description
import org.junit.runners.model.Statement

class WireMockServerRule(pathStartingWithSrc: String) : ExternalResource() {
    private val log = org.slf4j.LoggerFactory.getLogger(WireMockServerRule::class.java)
    val port = SocketUtils.findFreePort()

    val rule = WireMockRule(
            WireMockConfiguration.wireMockConfig()
                    .mappingSource(JsonFileMappingsSource(SingleRootFileSource(pathStartingWithSrc)))
                    .notifier(ConsoleNotifier(true))
                    .port(port)
    )

    override fun before() {
        log.info("Wiremock rule at port $port starting.")
    }

    override fun after() {
        log.info("Wiremock rule at port $port shutdown.")
    }

    override fun apply(base: Statement?, description: Description?): Statement {

        return rule.apply(base, description)
    }
}