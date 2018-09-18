package com.inttra.mercury.rates.integrationtests.rules.configs

import com.inttra.mercury.rates.integrationtests.utils.SocketUtils

data class SQSConfiguration(val port: Int, val inboundQueueName: String, val inboundQueueNameDlq: String,
                            val dynamoQueueName: String, val dynamoQueueNameDlq: String) {
    companion object {
        fun createDefault(): SQSConfiguration {
            return SQSConfiguration(
                    port = SocketUtils.findFreePort(),
                    inboundQueueName = "test_sqs_rates_inbound",
                    inboundQueueNameDlq = "test_sqs_rates_inbound_dlq",
                    dynamoQueueName = "test_sqs_rates_dynamo",
                    dynamoQueueNameDlq = "test_sqs_rates_dynamo_dlq"
            )
        }
    }
}