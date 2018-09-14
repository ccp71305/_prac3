package com.inttra.mercury.rates.integrationtests.rules.misc

import com.inttra.mercury.rates.commons.infrastructure.dropwizard.TestingPurposeConfig

class TestingPurposeConfigFactory {
    fun create(): TestingPurposeConfig {
        return TestingPurposeConfig.builder()
                .clockTime("2018-08-06T10:15:30.001Z")
                .useIntegerIdGenerator(true)
                .build()
    }
}