package com.inttra.mercury.kibisis.api.tests

import com.inttra.atlantida.utils.shouldBe
import com.inttra.atlantida.utils.toJson
import com.inttra.mercury.kibisis.api.KibisisBBRule
import com.inttra.mercury.kibisis.api.functions.KibisisFunctions
import com.inttra.mercury.kibisis.api.model.ThingData
import org.junit.Rule
import org.junit.Test

class ThingDataBBTest {
    @get:Rule
    val bbRule = KibisisBBRule()
    val dynamoMapper = bbRule.embeddedDynamoDBRule.createDynamoDbMapper(bbRule.tablePrefix)

    @Test
    fun `should read thing data from database`() {
        //given
        val thingData2 = createThingData("thingId1234", 1552566002)
        val thingData1 = createThingData("thingId1234", 1552566001)
        dynamoMapper.save(thingData1)
        dynamoMapper.save(thingData2)

        //when
        val thingData = KibisisFunctions.getThingData("thingId1234")

        //then
        thingData.toJson() shouldBe """
            [
              {
                "thingId": "thingId1234",
                "time": 1552566001,
                "lat": 33.643538,
                "lng": -117.739689,
                "vbatt": 30,
                "receiveTime": 1552566001
              },
              {
                "thingId": "thingId1234",
                "time": 1552566002,
                "lat": 33.643538,
                "lng": -117.739689,
                "vbatt": 30,
                "receiveTime": 1552566002
              }
            ]
        """.trimIndent()
    }

    @Test
    fun `should read thing data with last days`() {
        //given
        val y2019_2_26: Long = 1551139200
        val y2019_2_27: Long = 1551225600
        val thingData2 = createThingData("thingId1234", y2019_2_26)
        val thingData1 = createThingData("thingId1234", y2019_2_27)
        dynamoMapper.save(thingData1)
        dynamoMapper.save(thingData2)

        //when actual time is @bbRule.initTime = 2019-02-27T04:40:30.023Z
        val thingData = KibisisFunctions.getThingData("thingId1234", 1)

        //then
        thingData.toJson() shouldBe """
            [
              {
                "thingId": "thingId1234",
                "time": $y2019_2_27,
                "lat": 33.643538,
                "lng": -117.739689,
                "vbatt": 30,
                "receiveTime": 1551225600
              }
            ]
        """.trimIndent()
    }

    @Test
    fun `should return empty on empty db`() {
        //when
        val thingData = KibisisFunctions.getThingData("non existing")

        //then
        thingData.toJson() shouldBe "[]"
    }

    private fun createThingData(thingId: String, receiveTime: Long): ThingData {
        return ThingData.builder()
                .thingId(thingId)
                .time(receiveTime)
                .lat(33.643538)
                .lng(-117.739689)
                .vbatt(30)
                .receiveTime(receiveTime)
                .build()
    }
}