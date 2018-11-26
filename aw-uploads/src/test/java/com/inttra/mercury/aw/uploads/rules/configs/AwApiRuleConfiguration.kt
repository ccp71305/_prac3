package com.inttra.mercury.aw.uploads.rules.configs

import com.inttra.mercury.aw.uploads.utils.SocketUtils

data class AwApiRuleConfiguration(
        val appConfiguration: AppConfiguration,
        val s3Configuration: S3Configuration,
        val wireMockPort: Int) {
    companion object {
        fun createDefault(): AwApiRuleConfiguration {
            return AwApiRuleConfiguration(
                    appConfiguration = AppConfiguration(SocketUtils.findFreePort(), SocketUtils.findFreePort()),
                    s3Configuration = S3Configuration.createDefault(),
                    wireMockPort = SocketUtils.findFreePort()
            )
        }
    }
}