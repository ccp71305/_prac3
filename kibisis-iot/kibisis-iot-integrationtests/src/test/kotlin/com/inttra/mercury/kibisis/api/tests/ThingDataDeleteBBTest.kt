package com.inttra.mercury.kibisis.api.tests

import com.inttra.mercury.kibisis.api.KibisisBBRule
import com.inttra.mercury.kibisis.api.functions.KibisisFunctions
import com.inttra.mercury.kibisis.api.model.ThingData
import org.assertj.core.api.Assertions.assertThat
import org.junit.Rule
import org.junit.Test

class ThingDataDeleteBBTest {
    @get:Rule
    val bbRule = KibisisBBRule()
    val dynamoMapper = bbRule.embeddedDynamoDBRule.createDynamoDbMapper(bbRule.tablePrefix)

    @Test
    fun `should delete thing data from database`() {
        //given
        val thingData1 = createThingData("thingId1234", 1552566001)
        dynamoMapper.save(thingData1)

        //when/then
        KibisisFunctions.deleteThingData("thingId1234") {
            statusCode(200)
        }
        KibisisFunctions.deleteThingData("thingId1234") {
            statusCode(404)
        }

        val thingData = KibisisFunctions.getThingData("thingId1234")
        assertThat(thingData).isEmpty()
    }

    @Test
    fun `should return 404 on empty db`() {
        //when/then
        KibisisFunctions.deleteThingData("non existing") {
            statusCode(404)
        }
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