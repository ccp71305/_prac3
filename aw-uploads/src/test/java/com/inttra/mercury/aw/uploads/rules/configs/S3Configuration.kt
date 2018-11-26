package com.inttra.mercury.aw.uploads.rules.configs

import com.inttra.mercury.aw.uploads.utils.SocketUtils

data class S3Configuration(val port: Int, val bucket: String) {
    companion object {
        fun createDefault(): S3Configuration {
            return S3Configuration(
                    port = SocketUtils.findFreePort(),
                    bucket = "inttra2-pr-inbound-pickup"
            )
        }
    }
}