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
    val port = SocketUtils.findFreePort()

    private val rule = WireMockRule(
            WireMockConfiguration.wireMockConfig()
                    .mappingSource(JsonFileMappingsSource(SingleRootFileSource(pathStartingWithSrc)))
                    .notifier(ConsoleNotifier(true))
                    .port(port)
    )

    override fun apply(base: Statement?, description: Description?): Statement {
        return rule.apply(base, description)
    }
}