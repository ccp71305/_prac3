package com.inttra.mercury.rates.integrationtests.rules.configs

import com.inttra.mercury.rates.integrationtests.utils.SocketUtils

data class S3Configuration(val port: Int, val bucket: String) {
    companion object {
        fun createDefault(): S3Configuration {
            return S3Configuration(
                    port = SocketUtils.findFreePort(),
                    bucket = "test-rates-workspace"
            )
        }
    }
}