package com.inttra.mercury.rates.integrationtests.rules.configs

import com.inttra.mercury.rates.integrationtests.utils.SocketUtils

data class RatesRuleConfiguration(val apiApp: AppConfiguration, val batchApp: AppConfiguration, val dynamoPort: Int,
                                  val wireMockPort: Int, val sqs: SQSConfiguration, val s3: S3Configuration) {
    companion object {
        fun createDefault(): RatesRuleConfiguration {
            return RatesRuleConfiguration(
                    apiApp = AppConfiguration(SocketUtils.findFreePort(), SocketUtils.findFreePort()),
                    batchApp = AppConfiguration(SocketUtils.findFreePort(), SocketUtils.findFreePort()),
                    dynamoPort = SocketUtils.findFreePort(),
                    wireMockPort = SocketUtils.findFreePort(),
                    sqs = SQSConfiguration.createDefault(),
                    s3 = S3Configuration.createDefault()
            )
        }
    }

    fun toRatesBatchRuleConfiguration(): RatesBatchRuleConfiguration {
        return RatesBatchRuleConfiguration(batchApp, dynamoPort, wireMockPort, sqs, s3)
    }

    fun toRatesApiRuleConfiguration(): RatesAPIRuleConfiguration {
        return RatesAPIRuleConfiguration(apiApp, dynamoPort, wireMockPort)
    }
}