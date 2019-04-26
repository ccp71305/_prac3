package bb.tests.forecast

import bb.BlackBoxRule
import bb.functions.AllocationFunctions
import bb.functions.ContractFunctions
import bb.functions.CustomerFunctions
import bb.functions.ForecastFunctions
import bb.functions.SupplyFunctions
import bb.functions.fromJson
import bb.functions.shouldBe
import bb.functions.toJson
import com.inttra.mercury.cam.contract.model.Contract
import com.inttra.mercury.cam.core.model.RateType
import com.inttra.mercury.cam.core.model.Seaport
import com.inttra.mercury.cam.customer.model.Customer
import com.inttra.mercury.cam.forecast.model.AllocationPreference
import com.inttra.mercury.cam.forecast.model.Carrier
import com.inttra.mercury.cam.forecast.model.ForecastDetails
import com.inttra.mercury.cam.forecast.model.MultiForecast
import com.inttra.mercury.cam.forecast.model.WeeklyQuantity
import com.inttra.mercury.cam.supply.model.MultiSupply
import com.inttra.mercury.cam.supply.model.RatedWeeklyQuantity
import com.inttra.mercury.cam.supply.model.SupplyBy
import com.inttra.mercury.cam.supply.model.SupplyDetails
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
                .carrierExclusion(listOf(
                        Carrier.builder()
                                .carrierParticipantId(120)
                                .build()
                ))
                .controlOffice("Office")
                .requiredTransitTime("18-25")
                .requiredFreeTime("7 days DMR + 7 days DET")
                .requiredDropOff("Drop off")
                .sellingRate("34 USD")
                .customerPriority("LOW")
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
                            }],
                            "carrierExclusion": [
                                {
                                "carrierParticipantId": 120
                                }
                            ],
                            "controlOffice": "Office",
                            "requiredTransitTime": "18-25",
                            "requiredFreeTime": "7 days DMR + 7 days DET",
                            "requiredDropOff": "Drop off",
                            "sellingRate": "34 USD",
                            "customerPriority": "LOW"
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

    @Test
    fun `should return failure for new quantity below allocated quantity`() {
        //given
        val savedCustomer = CustomerFunctions.save(createCustomer())
        val details = ForecastDetails.builder()
                .containerType("22G0")
                .customerKey(savedCustomer.customerKey)
                .portOfLoad(Seaport.builder().locationId(281269).build())
                .portOfDischarge(Seaport.builder().locationId(222102).build())
                .allocationPreferences(listOf(AllocationPreference.builder()
                        .rateType(RateType.FAK)
                        .build()))
                .build()
        val multiForecast1 = MultiForecast.builder()
                .details(details)
                .forecasts(listOf(WeeklyQuantity(201901, 8)))
                .build()
        val forecasts = ForecastFunctions.save(multiForecast1)

        ContractFunctions.save(createContract())
        val multiSupply = MultiSupply.builder()
                .details(SupplyDetails.builder()
                        .contractId("119|CONTRACT100|17600|18341")
                        .tradeLane("EU-NA")
                        .carrierParticipantId(171)
                        .serviceId(1827)
                        .supplyBy(SupplyBy.PORT)
                        .build())
                .supplies(listOf(
                        RatedWeeklyQuantity(RateType.FAK, 20, 201901, 281269)))
                .build()
        val supplies = SupplyFunctions.save(multiSupply)

        AllocationFunctions.allocate(forecasts.first(), supplies.first(), 8)


        //when
        val multiForecast2 = MultiForecast.builder()
                .details(details)
                .forecasts(listOf(
                        WeeklyQuantity(201901, 6),
                        WeeklyQuantity(201902, 56)))
                .build()
        val result = ForecastFunctions.saveExtended(multiForecast2)

        //then
        result.toJson() shouldBe """
        {
            "hasGlobalErrors": false,
            "results": [
                {
                    "yearAndWeek": 201901,
                    "errors": [
                        "Cannot reduce containerQuantity below total allocated containerQuantity"
                    ],
                    "success": false
                },
                {
                    "yearAndWeek": 201902,
                    "forecast": {
                        "uniqueId": "4",
                        "globalParticipantId": 119,
                        "yearAndWeek": 201902,
                        "quantity": 56,
                        "teuQuantity": 56.0,
                        "details": {
                            "customerKey": "${savedCustomer.customerKey}",
                            "customerName": "John The Consignor",
                            "customerAlias": "CONSIGN1",
                            "portOfLoad": {
                                "locationId": 281269,
                                "unlocCode": "PAONX",
                                "countryId": 2015,
                                "continent": "NA",
                                "locationName": "Colon",
                                "subdivisionName": "Colón",
                                "countryName": "PANAMA"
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
                            "allocationPreferences": [
                                {
                                    "rateType": "FAK"
                                }
                            ],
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
                    "success": true
                }
            ]
        }
        """.trimIndent()
    }

    private fun createContract(): Contract {
        return """
        {
            "carrierParticipantId": 171,
            "contractNumber": "CONTRACT100",
            "effectiveFrom": "2018-03-10",
            "effectiveUntil": "2020-03-20",
            "mqcType": "CONTRACT",
            "contractLevelMqcs": "21",
            "commitments": [
                {
                    "rateType": "FAK",
                    "accounts": []
                }
            ]
        }
        """.fromJson(Contract::class.java)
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