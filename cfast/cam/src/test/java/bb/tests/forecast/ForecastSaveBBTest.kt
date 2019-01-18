package bb.tests.forecast

import bb.BlackBoxRule
import bb.functions.CustomerFunctions
import bb.functions.ForecastFunctions
import bb.functions.fromJson
import bb.functions.shouldBe
import bb.functions.toJson
import com.inttra.mercury.cam.core.model.RateType
import com.inttra.mercury.cam.core.model.Seaport
import com.inttra.mercury.cam.customer.model.Customer
import com.inttra.mercury.cam.forecast.model.AllocationPreference
import com.inttra.mercury.cam.forecast.model.ForecastDetails
import com.inttra.mercury.cam.forecast.model.MultiForecast
import com.inttra.mercury.cam.forecast.model.WeeklyQuantity
import io.restassured.RestAssured
import io.restassured.parsing.Parser
import org.junit.Before
import org.junit.Rule
import org.junit.Test

class ForecastSaveBBTest {
    @get:Rule
    val bbRule = BlackBoxRule("/bookingnotice/wiremock")

    @Before
    fun setUp() {
        RestAssured.baseURI = bbRule.appUrl
        RestAssured.defaultParser = Parser.JSON
    }

    @Test
    fun `should save successfully`() {
        //given
        val savedCustomer = CustomerFunctions.save(createCustomer())
        val details = ForecastDetails.builder()
                .containerType("22G0")
                .customerKey(savedCustomer.customerKey)
                .portOfLoad(Seaport.builder().locationId(222100).build())
                .portOfDischarge(Seaport.builder().locationId(222102).build())
                .allocationPreferences(listOf(AllocationPreference.builder()
                        .rateType(RateType.FAK)
                        .build()))
                .build()
        val multiForecast = MultiForecast.builder()
                .details(details)
                .forecasts(listOf(WeeklyQuantity(201901, 8)))
                .build()

        //when
        val result = ForecastFunctions.saveExtended(multiForecast)

        //then
        result.toJson() shouldBe """
            {
                "hasGlobalErrors": false,
                "results": [{
                    "yearAndWeek": 201901,
                    "forecast": {
                        "uniqueId": "0",
                        "globalParticipantId": 119,
                        "yearAndWeek": 201901,
                        "quantity": 8,
                        "teuQuantity": 8.0,
                        "details": {
                            "customerKey": "${savedCustomer.customerKey}",
                            "customerName": "John The Consignor",
                            "customerAlias": "CONSIGN1",
                            "portOfLoad": {
                                "locationId": 222100,
                                "unlocCode": "CNSGH",
                                "countryId": 1890,
                                "continent": "AS",
                                "locationName": "Shanghai",
                                "subdivisionName": "Shanghai",
                                "countryName": "CHINA"
                            },
                            "portOfDischarge": {
                                "locationId": 222102,
                                "unlocCode": "CNSHG",
                                "countryId": 1890,
                                "continent": "AS",
                                "locationName": "Shanghai Pt",
                                "subdivisionName": "Shanghai",
                                "countryName": "CHINA"
                            },
                            "containerType": "22G0",
                            "containerTypeDescription": "20 Standard Dry (22G0)",
                            "containerTypeTeuSize": 1.0,
                            "allocationPreferences": [{
                                "rateType": "FAK"
                            }]
                        },
                        "audit": {
                            "createdBy": "dev test",
                            "createdDateUtc": "2018-04-09T10:15:30",
                            "lastModifiedBy": "dev test",
                            "lastModifiedDateUtc": "2018-04-09T10:15:30"
                        },
                        "version": 1
                    },
                    "success": true
                }]
            }
        """.trimIndent()
    }

    @Test
    fun `should return failure on invalid details`() {
        //given
        val details = ForecastDetails.builder()
                .containerType("22G0")
                .customerKey("INVALIDKEY")
                .portOfLoad(Seaport.builder().locationId(222100).build())
                .portOfDischarge(Seaport.builder().locationId(222102).build())
                .allocationPreferences(listOf(AllocationPreference.builder()
                        .rateType(RateType.FAK)
                        .build()))
                .build()
        val multiForecast = MultiForecast.builder()
                .details(details)
                .forecasts(listOf(WeeklyQuantity(201901, 8)))
                .build()

        //when
        val result = ForecastFunctions.saveExtended(multiForecast)

        //then
        result.toJson() shouldBe """
            {
                "hasGlobalErrors": true,
                "globalErrors": ["Validation errors: [Customer is invalid.]"]
            }
        """.trimIndent()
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
}