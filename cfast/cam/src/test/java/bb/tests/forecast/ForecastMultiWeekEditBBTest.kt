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
import com.inttra.mercury.cam.forecast.model.Forecast
import com.inttra.mercury.cam.forecast.model.ForecastDetails
import com.inttra.mercury.cam.forecast.model.ForecastHeader
import com.inttra.mercury.cam.forecast.model.ForecastHeaderMapper
import com.inttra.mercury.cam.forecast.model.MultiForecast
import com.inttra.mercury.cam.forecast.model.WeeklyQuantity
import io.restassured.RestAssured
import io.restassured.parsing.Parser
import org.assertj.core.api.Assertions.assertThat
import org.junit.Before
import org.junit.Rule
import org.junit.Test

class ForecastMultiWeekEditBBTest {
    @get:Rule
    val bbRule = BlackBoxRule("/bookingnotice/wiremock")

    @Before
    fun setUp() {
        RestAssured.baseURI = bbRule.appUrl
        RestAssured.defaultParser = Parser.JSON
    }

    private val forecastHeaderMapper = ForecastHeaderMapper()

    @Test
    fun `should save new forecasts and update existing ones`() {
        //given
        val savedCustomer = CustomerFunctions.save(createCustomer())
        val forecastDetails = forecastDetails(savedCustomer.customerKey)
        val multiForecast1 = multiForecast(forecastDetails, listOf(
                WeeklyQuantity(201901, 12),
                WeeklyQuantity(201903, 18),
                WeeklyQuantity(201905, 6)))
        val existingForecasts = ForecastFunctions.save(multiForecast1)
        val equivalentForecasts = ForecastFunctions.equivalent(
                forecastHeader(forecastDetails), 201901, 201908)
        assertThat(equivalentForecasts)
                .containsExactlyElementsOf(existingForecasts.asIterable())

        //when
        val multiForecast2 = multiForecast(forecastDetails, listOf(
                WeeklyQuantity(201901, 8),
                WeeklyQuantity(201902, 9),
                WeeklyQuantity(201903, 10),
                WeeklyQuantity(201904, 11),
                WeeklyQuantity(201905, 12)))
        ForecastFunctions.save(multiForecast2)

        //then
        val forecastsInDB = ForecastFunctions.find(201805, 201910)
        forecastsInDB.toJson() shouldBe """
        [{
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
                }],
                "sellingRate": "N/A"
            },
            "audit": {
                "createdBy": "dev test",
                "createdDateUtc": "2018-04-09T10:15:30",
                "lastModifiedBy": "dev test",
                "lastModifiedDateUtc": "2018-04-09T10:15:30"
            },
            "version": 2
        },
        {
            "uniqueId": "4",
            "globalParticipantId": 119,
            "yearAndWeek": 201902,
            "quantity": 9,
            "teuQuantity": 9.0,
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
                }],
                "sellingRate": "N/A"
            },
            "audit": {
                "createdBy": "dev test",
                "createdDateUtc": "2018-04-09T10:15:30",
                "lastModifiedBy": "dev test",
                "lastModifiedDateUtc": "2018-04-09T10:15:30"
            },
            "version": 1
        },
        {
            "uniqueId": "1",
            "globalParticipantId": 119,
            "yearAndWeek": 201903,
            "quantity": 10,
            "teuQuantity": 10.0,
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
                }],
                "sellingRate": "N/A"
            },
            "audit": {
                "createdBy": "dev test",
                "createdDateUtc": "2018-04-09T10:15:30",
                "lastModifiedBy": "dev test",
                "lastModifiedDateUtc": "2018-04-09T10:15:30"
            },
            "version": 2
        },
        {
            "uniqueId": "6",
            "globalParticipantId": 119,
            "yearAndWeek": 201904,
            "quantity": 11,
            "teuQuantity": 11.0,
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
                }],
                "sellingRate": "N/A"
            },
            "audit": {
                "createdBy": "dev test",
                "createdDateUtc": "2018-04-09T10:15:30",
                "lastModifiedBy": "dev test",
                "lastModifiedDateUtc": "2018-04-09T10:15:30"
            },
            "version": 1
        },
        {
            "uniqueId": "2",
            "globalParticipantId": 119,
            "yearAndWeek": 201905,
            "quantity": 12,
            "teuQuantity": 12.0,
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
                }],
                "sellingRate": "N/A"
            },
            "audit": {
                "createdBy": "dev test",
                "createdDateUtc": "2018-04-09T10:15:30",
                "lastModifiedBy": "dev test",
                "lastModifiedDateUtc": "2018-04-09T10:15:30"
            },
            "version": 2
        }]
        """.trimIndent()

    }

    private fun forecastHeader(details: ForecastDetails): ForecastHeader {
        return forecastHeaderMapper.toHeader(Forecast.builder()
                .details(details)
                .build())
    }

    private fun multiForecast(forecastDetails: ForecastDetails, weekQuantities: List<WeeklyQuantity>): MultiForecast {
        return MultiForecast.builder()
                .details(forecastDetails)
                .forecasts(weekQuantities)
                .build()
    }

    private fun forecastDetails(customerKey: String): ForecastDetails {
        return ForecastDetails.builder()
                .containerType("22G0")
                .customerKey(customerKey)
                .portOfLoad(Seaport.builder().locationId(222100).build())
                .portOfDischarge(Seaport.builder().locationId(222102).build())
                .allocationPreferences(listOf(AllocationPreference.builder()
                        .rateType(RateType.FAK)
                        .build()))
                .build()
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