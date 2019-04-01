package com.inttra.mercury.kibisis.api.tests

import com.inttra.mercury.kibisis.api.KibisisBBRule
import com.inttra.mercury.kibisis.api.functions.KibisisFunctions
import com.inttra.mercury.kibisis.api.model.LastReading
import com.inttra.mercury.kibisis.api.model.Thing
import org.junit.Rule
import org.junit.Test

class ThingDeteteBBTest {
    @get:Rule
    val bbRule = KibisisBBRule()
    val dynamoMapper = bbRule.embeddedDynamoDBRule.createDynamoDbMapper(bbRule.tablePrefix)

    @Test
    fun `should delete thing by id from database`() {
        //given
        val thing1 = createThing("thingId1234")
        dynamoMapper.save(thing1)

        //when/then
        KibisisFunctions.deleteThing("thingId1234") {
            statusCode(200)
        }

        KibisisFunctions.deleteThing("thingId1234") {
            statusCode(404)
        }
    }

    @Test
    fun `should return 404 for non existing thing`() {
        KibisisFunctions.deleteThing("non existing") {
            statusCode(404)
        }
    }

    private fun createThing(thingId: String): Thing? {
        val thing = Thing.builder()
                .thingId(thingId)
                .lastReading(LastReading.builder()
                        .time(1551225402)
                        .lat(33.643538)
                        .lng(-117.739689)
                        .vbatt(30)
                        .build())
                .lastUpdateTime(1552566071)
                .build()
        return thing
    }
}