package com.inttra.mercury.rates.integrationtests.rules.configs

import com.inttra.mercury.rates.integrationtests.utils.SocketUtils

data class RatesAPIRuleConfiguration(val app: AppConfiguration, val dynamoPort: Int, val wireMockPort: Int) {
    companion object {
        fun createDefault(): RatesAPIRuleConfiguration {
            return RatesAPIRuleConfiguration(
                    app = AppConfiguration(SocketUtils.findFreePort(), SocketUtils.findFreePort()),
                    dynamoPort = SocketUtils.findFreePort(),
                    wireMockPort = SocketUtils.findFreePort()
            )
        }
    }
}