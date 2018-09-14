package com.inttra.mercury.rates.integrationtests.rules.configs

import com.inttra.mercury.rates.integrationtests.utils.SocketUtils

data class RatesBatchRuleConfiguration(val app: AppConfiguration, val dynamoPort: Int, val wireMockPort: Int,
                                       val sqs: SQSConfiguration, val s3: S3Configuration) {
    companion object {
        fun createDefault(): RatesBatchRuleConfiguration {
            return RatesBatchRuleConfiguration(
                    app = AppConfiguration(SocketUtils.findFreePort(), SocketUtils.findFreePort()),
                    dynamoPort = SocketUtils.findFreePort(),
                    wireMockPort = SocketUtils.findFreePort(),
                    sqs = SQSConfiguration.createDefault(),
                    s3 = S3Configuration.createDefault()
            )
        }
    }
}