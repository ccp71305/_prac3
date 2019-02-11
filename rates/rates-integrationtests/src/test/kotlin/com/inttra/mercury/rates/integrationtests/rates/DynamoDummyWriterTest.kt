package com.inttra.mercury.rates.integrationtests.rates

import com.inttra.atlantida.rules.EmbeddedDynamoDBRule
import com.inttra.mercury.rates.commons.infrastructure.repository.DynamoDummyWriterFactory
import com.inttra.mercury.rates.commons.infrastructure.repository.DynamoResourceCreator
import org.junit.Rule
import org.junit.Test

class DynamoDummyWriterTest {
    @get:Rule
    val embeddedDynamoDB = EmbeddedDynamoDBRule {
        DynamoResourceCreator().createResources(this, "test_")
    }
    val factory = DynamoDummyWriterFactory(embeddedDynamoDB.createDynamoDbMapper("test_"))


    @Test
    fun `should write failing rate dummy`() {

        //given
        val rateDummyWriter = factory.createRateDummyWriter()

        //when/then
        rateDummyWriter.run()
    }

    @Test
    fun `should write failing addon dummy`() {
        //given
        val addonDummyWriter = factory.createAddonDummyWriter()

        //when/then
        addonDummyWriter.run()
    }
}