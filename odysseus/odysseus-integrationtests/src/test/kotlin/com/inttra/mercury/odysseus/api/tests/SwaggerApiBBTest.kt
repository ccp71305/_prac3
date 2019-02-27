package com.inttra.mercury.odysseus.api.tests

import com.inttra.atlantida.utils.fromJson
import com.inttra.atlantida.utils.shouldBe
import com.inttra.atlantida.utils.toJson
import com.inttra.mercury.odysseus.api.OdysseusBBRule
import com.inttra.mercury.odysseus.api.functions.OdysseusFunctions
import org.junit.Rule
import org.junit.Test

class SwaggerApiBBTest {
    @get:Rule
    val bbRule = OdysseusBBRule()

    @Test
    fun `should have swagger api endpoint`() {
        //given
        //when
        val swaggerApi = OdysseusFunctions.getSwagger {
            statusCode(200)
        }

        //then
        swaggerApi.fromJson(Map::class.java).toJson() shouldBe """
            {
                "swagger": "2.0",
                "info": {
                    "version": "1.0",
                    "title": "AIS API"
                },
                "basePath": "/ais",
                "schemes": [
                    "https"
                ],
                "paths": {
                    "/swagger.json": {
                        "get": {
                            "operationId": "getSwagger",
                            "consumes": [
                                "application/json"
                            ],
                            "produces": [
                                "application/json"
                            ],
                            "responses": {
                                "default": {
                                    "description": "successful operation"
                                }
                            }
                        }
                    }
                }
            }
        """
    }
}