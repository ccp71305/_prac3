package com.inttra.mercury.rates.integrationtests.rules.configs

import com.inttra.mercury.rates.integrationtests.utils.SocketUtils

data class SQSConfiguration(val port: Int, val inboundQueueName: String, val dynamoQueueName: String) {
    companion object {
        fun createDefault(): SQSConfiguration {
            return SQSConfiguration(
                    port = SocketUtils.findFreePort(),
                    inboundQueueName = "test_sqs_rates_inbound",
                    dynamoQueueName = "test_sqs_rates_dynamo"
            )
        }
    }
}