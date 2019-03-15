package com.inttra.mercury.kibisis.api.tests

import com.inttra.atlantida.utils.fromJson
import com.inttra.atlantida.utils.toJson
import com.inttra.mercury.kibisis.api.KibisisBBRule
import com.inttra.mercury.kibisis.api.functions.KibisisFunctions
import org.junit.Rule
import org.junit.Test

class SwaggerApiBBTest {
    @get:Rule
    val bbRule = KibisisBBRule()

    @Test
    fun `should have swagger api endpoint`() {
        //given
        //when
        val swaggerApi = KibisisFunctions.getSwagger {
            statusCode(200)
        }

        //then
        swaggerApi.fromJson(Map::class.java).toJson().contains("Kibisis IoT API")
    }
}