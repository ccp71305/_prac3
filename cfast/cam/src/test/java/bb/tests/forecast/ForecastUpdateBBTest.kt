package bb.tests.forecast

import bb.BlackBoxRule
import bb.functions.CustomerFunctions
import bb.functions.ForecastFunctions
import bb.functions.fromJson
import bb.functions.shouldBe
import com.inttra.mercury.cam.customer.model.Customer
import com.inttra.mercury.cam.forecast.model.MultiForecast
import io.restassured.RestAssured
import io.restassured.parsing.Parser
import org.assertj.core.api.Assertions.assertThat
import org.junit.Before
import org.junit.Rule
import org.junit.Test

class ForecastUpdateBBTest {

    @get:Rule
    val bbRule = BlackBoxRule("/bookingnotice/wiremock")

    @Before
    fun setUp() {
        RestAssured.baseURI = bbRule.appUrl
        RestAssured.defaultParser = Parser.JSON
    }


    @Test
    fun `should fail to update forecast to the existing header equivalent`() {
        val customerToSave = createCustomer()
        val savedCustomer = CustomerFunctions.save(customerToSave)

        val forecastsToSave1 = createMultiForecast(savedCustomer, "22G0")
        val savedForecasts1 = ForecastFunctions.save(forecastsToSave1)
        val forecastsToSave2 = createMultiForecast(savedCustomer, "P5G0")
        val savedForecasts2 = ForecastFunctions.save(forecastsToSave2)

        val forecast1 = savedForecasts1.first()
        forecast1.quantity = 32

        ForecastFunctions.update(forecast1) {
            extract().body().asString() shouldBe """
            {
               "uniqueId": "0",
               "globalParticipantId": 119,
               "yearAndWeek": 201819,
               "quantity": 32,
               "teuQuantity": 32.0,
               "details": {
                  "customerKey": "${savedCustomer.customerKey}",
                  "customerName": "John The Consignor",
                  "customerAlias": "CONSIGN1",
                  "portOfLoad": {
                     "locationId": 222102,
                     "unlocCode": "CNSHG",
                     "countryId": 1890,
                     "continent": "AS",
                     "locationName": "Shanghai Pt",
                     "subdivisionName": "Shanghai",
                     "countryName": "CHINA"
                  },
                  "portOfDischarge": {
                     "locationId": 221999,
                     "unlocCode": "CNTAO",
                     "countryId": 1890,
                     "continent": "AS",
                     "locationName": "Qingdao Liuting International Apt",
                     "subdivisionName": "Shandong",
                     "countryName": "CHINA"
                  },
                  "containerType": "22G0",
                  "containerTypeDescription": "20 Standard Dry (22G0)",
                  "containerTypeTeuSize": 1.0,
                  "allocationPreferences": [
                     {
                        "rateType": "FAK"
                     }
                  ]
               },
               "audit": {
                  "createdBy": "dev test",
                  "createdDateUtc": "2018-04-09T10:15:30",
                  "lastModifiedBy": "dev test",
                  "lastModifiedDateUtc": "2018-04-09T10:15:30"
               },
               "version": 2
            }
            """.trimIndent()
        }

        forecast1.details.containerType = savedForecasts2.first().details.containerType
        ForecastFunctions.update(forecast1) {
            assertThat(extract().body().asString()).contains("Forecast with the same header already exists")
        }
    }

    private fun createCustomer(): Customer {
        val customerToSave = """
            {
                "address": {
                    "city": "Jersey City",
                    "country": "UNITED STATES",
                    "postalCode": "90-210",
                    "street1": "Parsipanny",
                    "subdivision": "New Jersey"
                },
                "alias": "CONSIGN1",
                "globalParent": true,
                "name": "John The Consignor"
            }
            """.fromJson(Customer::class.java)
        return customerToSave
    }

    private fun createMultiForecast(savedCustomer: Customer, containerType: String): MultiForecast {
        return """
            {
                "forecasts": [
                    {
                    "yearAndWeek": 201819,
                    "quantity": 1024
                    }
                ],
                "details": {
                    "customerKey": "${savedCustomer.customerKey}",
                    "portOfLoad": {
                        "locationId": 222102
                    },
                    "portOfDischarge": {
                        "locationId": 221999
                    },
                    "containerType": "$containerType",
                    "allocationPreferences": [
                        {
                        "rateType": "FAK"
                        }
                    ]
                }
            }
            """.fromJson(MultiForecast::class.java)
    }
}