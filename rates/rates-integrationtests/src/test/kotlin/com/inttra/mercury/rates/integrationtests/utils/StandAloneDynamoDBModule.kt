package com.inttra.mercury.rates.integrationtests.utils

import com.google.inject.AbstractModule
import com.inttra.atlantida.id.CompactIntegerIdFactory
import com.inttra.atlantida.id.IdFactory
import com.inttra.mercury.rates.commons.infrastructure.dropwizard.PodConfiguration
import com.inttra.mercury.rates.commons.infrastructure.repository.DynamoDbModule
import java.time.Clock
import java.time.Instant
import java.time.ZoneOffset

class StandAloneDynamoDBModule(
        val podConfiguration: PodConfiguration,
        val fixedClock: Boolean = true) : AbstractModule() {
    override fun configure() {
        bind(PodConfiguration::class.java).toInstance(podConfiguration)
        bind(Clock::class.java).toInstance(clock())
        bind(IdFactory::class.java).toInstance(CompactIntegerIdFactory())

        install(DynamoDbModule())
    }

    private fun clock(): Clock {
        return if (fixedClock) Clock.fixed(Instant.parse("2018-08-06T10:15:30.001Z"), ZoneOffset.UTC) else Clock.systemUTC()
    }
}