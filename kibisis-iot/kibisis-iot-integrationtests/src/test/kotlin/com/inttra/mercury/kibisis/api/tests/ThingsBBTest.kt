package com.inttra.mercury.kibisis.api.tests

import com.inttra.atlantida.utils.shouldBe
import com.inttra.atlantida.utils.toJson
import com.inttra.mercury.kibisis.api.KibisisBBRule
import com.inttra.mercury.kibisis.api.functions.KibisisFunctions
import com.inttra.mercury.kibisis.api.model.LastReading
import com.inttra.mercury.kibisis.api.model.Thing
import org.junit.Rule
import org.junit.Test

class ThingsBBTest {
    @get:Rule
    val bbRule = KibisisBBRule()
    val dynamoMapper = bbRule.embeddedDynamoDBRule.createDynamoDbMapper(bbRule.tablePrefix)

    @Test
    fun `should read things from database`() {
        //given
        val thing1 = createThing("thingId1234")
        val thing2 = createThing("thingId7890")
        dynamoMapper.save(thing1)
        dynamoMapper.save(thing2)

        //when
        val things = KibisisFunctions.getThings()

        //then
        things.toJson() shouldBe """
            [
              {
                "thingId": "thingId1234",
                "lastUpdateTime": 1552566071,
                "lastReading": {
                  "time": 1551225402,
                  "lat": 33.643538,
                  "lng": -117.739689,
                  "vbatt": 30
                }
              },
              {
                "thingId": "thingId7890",
                "lastUpdateTime": 1552566071,
                "lastReading": {
                  "time": 1551225402,
                  "lat": 33.643538,
                  "lng": -117.739689,
                  "vbatt": 30
                }
              }
            ]
        """.trimIndent()
    }

    @Test
    fun `should return empty on empty db`() {
        //when
        val things = KibisisFunctions.getThings()

        //then
        things.toJson() shouldBe "[]"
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