package com.inttra.mercury.rates.integrationtests.rules.external.resources

import com.google.inject.AbstractModule
import com.inttra.mercury.rates.commons.infrastructure.UniqueIdFactory
import com.inttra.mercury.rates.commons.infrastructure.dropwizard.TestingPurposeConfig
import com.inttra.mercury.rates.commons.infrastructure.repository.DynamoDbOptions
import com.inttra.mercury.rates.commons.infrastructure.utils.CompactIntegerIdFactory
import com.inttra.mercury.rates.commons.infrastructure.utils.RandomUniqueIdFactory
import java.time.Clock
import java.time.Instant
import java.time.ZoneOffset

class DynamoDBBootstrapModule(val dynamoDbOptions: DynamoDbOptions, val testConfiguration: TestingPurposeConfig): AbstractModule() {
    override fun configure() {
        bind(DynamoDbOptions::class.java).toInstance(dynamoDbOptions)
        bind(Clock::class.java).toInstance(clock())
        bind(UniqueIdFactory::class.java).toInstance(idFactory())
    }

    private fun clock(): Clock {
        return Clock.fixed(Instant.parse(testConfiguration.getClockTime()), ZoneOffset.UTC)
    }

    private fun idFactory(): UniqueIdFactory {
        return if (testConfiguration.isUseIntegerIdGenerator) CompactIntegerIdFactory() else RandomUniqueIdFactory()
    }
}