package com.inttra.mercury.rates.integrationtests.rates

import com.google.inject.Guice
import com.inttra.mercury.rates.commons.infrastructure.dropwizard.PodConfiguration
import com.inttra.mercury.rates.commons.infrastructure.repository.DynamoDbOptions
import com.inttra.mercury.rates.commons.infrastructure.repository.DynamoDummyWriterFactory
import com.inttra.mercury.rates.integrationtests.rules.external.resources.EmbeddedDynamoDBRule
import com.inttra.mercury.rates.integrationtests.rules.external.resources.StandAloneDynamoDBModule
import com.inttra.mercury.rates.integrationtests.utils.SocketUtils
import org.junit.Rule
import org.junit.Test

class DynamoDummyWriterTest {
    @get:Rule
    val embeddedDynamoDB = EmbeddedDynamoDBRule(SocketUtils.findFreePort())

    private val injector = Guice.createInjector(
            StandAloneDynamoDBModule(
                    DynamoDbOptions.builder()
                            .serviceEndpoint("http://127.0.0.1:${embeddedDynamoDB.port}")
                            .tablesPrefix("test_")
                            .signingRegion("us-east-x")
                            .build(),
                    PodConfiguration.builder()
                            .numberOfApplicationInstances(1)
                            .build(),
                    false)
    )

    @Test
    fun `should write failing rate dummy`() {
        //given
        val factory = injector.getInstance(DynamoDummyWriterFactory::class.java)
        val rateDummyWriter = factory.createRateDummyWriter()

        //when/then
        rateDummyWriter.run()
    }

    @Test
    fun `should write failing addon dummy`() {
        //given
        val factory = injector.getInstance(DynamoDummyWriterFactory::class.java)
        val addonDummyWriter = factory.createAddonDummyWriter()

        //when/then
        addonDummyWriter.run()
    }
}