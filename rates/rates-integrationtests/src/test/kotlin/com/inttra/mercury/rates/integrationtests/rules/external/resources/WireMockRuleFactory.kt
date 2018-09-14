package com.inttra.mercury.rates.integrationtests.rules.external.resources

import com.github.tomakehurst.wiremock.common.ConsoleNotifier
import com.github.tomakehurst.wiremock.common.SingleRootFileSource
import com.github.tomakehurst.wiremock.core.WireMockConfiguration
import com.github.tomakehurst.wiremock.junit.WireMockRule
import com.github.tomakehurst.wiremock.standalone.JsonFileMappingsSource

class WireMockRuleFactory {
    private val path = "src/test/kotlin/com/inttra/mercury/rates/integrationtests/wiremock"

    fun create(port: Int): WireMockRule {
        return WireMockRule(
                WireMockConfiguration.wireMockConfig()
                        .mappingSource(JsonFileMappingsSource(SingleRootFileSource(path)))
                        .notifier(ConsoleNotifier(true))
                        .port(port)
        )
    }
}