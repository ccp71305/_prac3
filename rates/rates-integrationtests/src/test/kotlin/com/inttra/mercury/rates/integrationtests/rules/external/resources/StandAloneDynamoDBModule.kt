package com.inttra.mercury.rates.integrationtests.rules.external.resources

import com.google.inject.AbstractModule
import com.inttra.mercury.rates.commons.infrastructure.UniqueIdFactory
import com.inttra.mercury.rates.commons.infrastructure.dropwizard.PodConfiguration
import com.inttra.mercury.rates.commons.infrastructure.repository.DynamoDbModule
import com.inttra.mercury.rates.commons.infrastructure.repository.DynamoDbOptions
import com.inttra.mercury.rates.commons.infrastructure.utils.CompactIntegerIdFactory
import java.time.Clock
import java.time.Instant
import java.time.ZoneOffset

class StandAloneDynamoDBModule(
        val dynamoDbOptions: DynamoDbOptions,
        val podConfiguration: PodConfiguration,
        val fixedClock: Boolean = true): AbstractModule() {
    override fun configure() {
        bind(DynamoDbOptions::class.java).toInstance(dynamoDbOptions)
        bind(PodConfiguration::class.java).toInstance(podConfiguration)
        bind(Clock::class.java).toInstance(clock())
        bind(UniqueIdFactory::class.java).toInstance(CompactIntegerIdFactory())

        install(DynamoDbModule())
    }

    private fun clock(): Clock {
        return if (fixedClock) Clock.fixed(Instant.parse("2018-08-06T10:15:30.001Z"), ZoneOffset.UTC) else Clock.systemUTC()
    }
}