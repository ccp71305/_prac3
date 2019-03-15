package com.inttra.mercury.kibisis.api.tests

import com.inttra.atlantida.utils.shouldBe
import com.inttra.atlantida.utils.toJson
import com.inttra.mercury.kibisis.api.KibisisBBRule
import com.inttra.mercury.kibisis.api.functions.KibisisFunctions
import com.inttra.mercury.kibisis.api.model.LastReading
import com.inttra.mercury.kibisis.api.model.Thing
import org.junit.Rule
import org.junit.Test

class ThingByIdBBTest {
    @get:Rule
    val bbRule = KibisisBBRule()
    val dynamoMapper = bbRule.embeddedDynamoDBRule.createDynamoDbMapper(bbRule.tablePrefix)

    @Test
    fun `should read thing by id from database`() {
        //given
        val thing1 = createThing("thingId1234")
        val thing2 = createThing("thingId7890")
        dynamoMapper.save(thing1)
        dynamoMapper.save(thing2)

        //when
        KibisisFunctions.getThing("thingId7890") {
            val things = extract().body().`as`(Thing::class.java)

            //then
            things.toJson() shouldBe """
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
            """.trimIndent()
        }
    }

    @Test
    fun `should return 404 for non existing thing`() {
        KibisisFunctions.getThing("non existing") {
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