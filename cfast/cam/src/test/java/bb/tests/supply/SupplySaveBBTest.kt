package bb.tests.supply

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

class SupplySaveBBTest {
    @get:Rule
    val bbRule = BlackBoxRule("/bookingnotice/wiremock")

    @Before
    fun setUp() {
        RestAssured.baseURI = bbRule.appUrl
        RestAssured.defaultParser = Parser.JSON
    }

    @Test
    fun `should save supply by port successfully`() {
        //given
        ContractFunctions.save(createContract())
        val details = SupplyDetails.builder()
                .contractId("119|CONTRACT100|17600|18341")
                .tradeLane("EU-NA")
                .carrierParticipantId(171)
                .serviceId(1827)
                .supplyBy(SupplyBy.PORT)
                .build()
        val multiSupply = MultiSupply.builder()
                .details(details)
                .supplies(listOf(RatedWeeklyQuantity(RateType.FAK, 4, 201811, 281269)))
                .build()

        //when
        val result = SupplyFunctions.saveExtended(multiSupply)

        //then
        result.toJson() shouldBe """
            {
                "hasGlobalErrors": false,
                "results": [{
                    "yearAndWeek": 201811,
                    "rateType": "FAK",
		            "portLocationId": 281269,
                    "supply": {
                        "uniqueId": "0",
                        "globalParticipantId": 119,
                        "yearAndWeek": 201811,
                        "details": {
                            "carrierParticipantId": 171,
                            "carrierName": "COSCO",
                            "contractId": "119|CONTRACT100|17600|18341",
                            "contractNumber": "CONTRACT100",
                            "contractFrom": "2018-03-10",
                            "contractUntil": "2020-03-20",
                            "tradeLane": "EU-NA",
                            "serviceId": 1827,
                            "serviceName": "AWE1",
                            "supplyBy": "PORT"
                        },
                        "rateType": "FAK",
                        "teuQuantity": 4,
                        "port": {
                            "locationId": 281269,
                            "unlocCode": "PAONX",
                            "countryId": 2015,
                            "locationName": "Colon",
                            "subdivisionName": "Colón",
                            "countryName": "PANAMA"
                        },
                        "audit": {
                            "createdBy": "dev test",
                            "createdDateUtc": "2018-04-09T10:15:30",
                            "lastModifiedBy": "dev test",
                            "lastModifiedDateUtc": "2018-04-09T10:15:30"
                        },
                        "version": 1,
                        "teuBooked": 0,
                        "teuAllocated": 0
                    },
                    "success": true
                }]
            }
        """.trimIndent()
    }

    @Test
    fun `should save supply by service properly`() {
        //given
        ContractFunctions.save(createContract())
        val details = SupplyDetails.builder()
                .contractId("119|CONTRACT100|17600|18341")
                .tradeLane("AS-NA")
                .carrierParticipantId(171)
                .serviceId(1827)
                .supplyBy(SupplyBy.SERVICE)
                .build()
        val multiSupply = MultiSupply.builder()
                .details(details)
                .supplies(listOf(
                        RatedWeeklyQuantity.builder().rateType(RateType.FAK).teuQuantity(10).yearAndWeek(201901).build(),
                        RatedWeeklyQuantity.builder().rateType(RateType.NAC).teuQuantity(5).yearAndWeek(201901).build()))
                .build()

        //when
        val result = SupplyFunctions.saveExtended(multiSupply)

        //then
        result.toJson() shouldBe """
            {
                  "hasGlobalErrors": false,
                  "results": [
                    {
                      "yearAndWeek": 201901,
                      "rateType": "FAK",
                      "supply": {
                        "uniqueId": "0",
                        "globalParticipantId": 119,
                        "yearAndWeek": 201901,
                        "details": {
                          "carrierParticipantId": 171,
                          "carrierName": "COSCO",
                          "contractId": "119|CONTRACT100|17600|18341",
                          "contractNumber": "CONTRACT100",
                          "contractFrom": "2018-03-10",
                          "contractUntil": "2020-03-20",
                          "tradeLane": "AS-NA",
                          "serviceId": 1827,
                          "serviceName": "AWE1",
                          "supplyBy": "SERVICE"
                        },
                        "rateType": "FAK",
                        "teuQuantity": 10,
                        "audit": {
                          "createdBy": "dev test",
                          "createdDateUtc": "2018-04-09T10:15:30",
                          "lastModifiedBy": "dev test",
                          "lastModifiedDateUtc": "2018-04-09T10:15:30"
                        },
                        "version": 1,
                        "portsOfLoad": [
                          221998,
                          221929,
                          222100,
                          274446,
                          281326,
                          281269,
                          307477,
                          294560,
                          304030
                        ],
                        "teuAllocated": 0,
                        "teuBooked": 0
                      },
                      "success": true
                    },
                    {
                      "yearAndWeek": 201901,
                      "rateType": "NAC",
                      "supply": {
                        "uniqueId": "1",
                        "globalParticipantId": 119,
                        "yearAndWeek": 201901,
                        "details": {
                          "carrierParticipantId": 171,
                          "carrierName": "COSCO",
                          "contractId": "119|CONTRACT100|17600|18341",
                          "contractNumber": "CONTRACT100",
                          "contractFrom": "2018-03-10",
                          "contractUntil": "2020-03-20",
                          "tradeLane": "AS-NA",
                          "serviceId": 1827,
                          "serviceName": "AWE1",
                          "supplyBy": "SERVICE"
                        },
                        "rateType": "NAC",
                        "teuQuantity": 5,
                        "audit": {
                          "createdBy": "dev test",
                          "createdDateUtc": "2018-04-09T10:15:30",
                          "lastModifiedBy": "dev test",
                          "lastModifiedDateUtc": "2018-04-09T10:15:30"
                        },
                        "version": 1,
                        "portsOfLoad": [
                          221998,
                          221929,
                          222100,
                          274446,
                          281326,
                          281269,
                          307477,
                          294560,
                          304030
                        ],
                        "teuAllocated": 0,
                        "teuBooked": 0
                      },
                      "success": true
                    }
                  ]
                }
        """.trimIndent()
    }

    @Test
    fun `should return failure on invalid details`() {
        ContractFunctions.save(createContract())
        val details = SupplyDetails.builder()
                .contractId("TOTALLYNOTAVALIDCONTRACTJUSTSAIYAN")
                .tradeLane("EU-NA")
                .carrierParticipantId(171)
                .serviceId(1827)
                .supplyBy(SupplyBy.PORT)
                .build()
        val multiSupply = MultiSupply.builder()
                .details(details)
                .supplies(listOf(RatedWeeklyQuantity(RateType.FAK, 4, 201811, 281269)))
                .build()

        //when
        val result = SupplyFunctions.saveExtended(multiSupply)

        //then
        result.toJson() shouldBe """
            {
                "hasGlobalErrors": true,
                "globalErrors": ["Validation errors: [Contract is not found.]"]
            }
        """.trimIndent()
    }

    @Test
    fun `should return failure for new quantity below allocated quantity`() {
        //given
        val savedCustomer = CustomerFunctions.save(createCustomer())
        val multiForecast = MultiForecast.builder()
                .details(ForecastDetails.builder()
                        .containerType("22G0")
                        .customerKey(savedCustomer.customerKey)
                        .portOfLoad(Seaport.builder().locationId(281269).build())
                        .portOfDischarge(Seaport.builder().locationId(222102).build())
                        .allocationPreferences(listOf(AllocationPreference.builder()
                                .rateType(RateType.FAK)
                                .build()))
                        .build())
                .forecasts(listOf(WeeklyQuantity(201901, 8)))
                .build()
        val forecasts = ForecastFunctions.save(multiForecast)

        ContractFunctions.save(createContract())
        val details = SupplyDetails.builder()
                .contractId("119|CONTRACT100|17600|18341")
                .tradeLane("EU-NA")
                .carrierParticipantId(171)
                .serviceId(1827)
                .supplyBy(SupplyBy.PORT)
                .build()
        val multiSupply1 = MultiSupply.builder()
                .details(details)
                .supplies(listOf(
                        RatedWeeklyQuantity(RateType.FAK, 20, 201901, 281269)))
                .build()
        val supplies = SupplyFunctions.save(multiSupply1)

        AllocationFunctions.allocate(forecasts.first(), supplies.first(), 8)


        //when
        val multiSupply2 = MultiSupply.builder()
                .details(details)
                .supplies(listOf(
                        RatedWeeklyQuantity(RateType.FAK, 4, 201901, 281269),
                        RatedWeeklyQuantity(RateType.FAK, 9, 201902, 281269)))
                .build()
        val result = SupplyFunctions.saveExtended(multiSupply2)

        //then
        result.toJson() shouldBe """
            {
                "hasGlobalErrors": false,
                "results": [{
                    "yearAndWeek": 201901,
                    "rateType": "FAK",
                    "portLocationId": 281269,
                    "errors": ["Cannot reduce containerQuantity below total allocated containerQuantity"],
                    "success": false
                },
                {
                    "yearAndWeek": 201902,
                    "rateType": "FAK",
                    "portLocationId": 281269,
                    "supply": {
                        "uniqueId": "4",
                        "globalParticipantId": 119,
                        "yearAndWeek": 201902,
                        "details": {
                            "carrierParticipantId": 171,
                            "carrierName": "COSCO",
                            "contractId": "119|CONTRACT100|17600|18341",
                            "contractNumber": "CONTRACT100",
                            "contractFrom": "2018-03-10",
                            "contractUntil": "2020-03-20",
                            "tradeLane": "EU-NA",
                            "serviceId": 1827,
                            "serviceName": "AWE1",
                            "supplyBy": "PORT"
                        },
                        "rateType": "FAK",
                        "teuQuantity": 9,
                        "port": {
                            "locationId": 281269,
                            "unlocCode": "PAONX",
                            "countryId": 2015,
                            "locationName": "Colon",
                            "subdivisionName": "Colón",
                            "countryName": "PANAMA"
                        },
                        "audit": {
                            "createdBy": "dev test",
                            "createdDateUtc": "2018-04-09T10:15:30",
                            "lastModifiedBy": "dev test",
                            "lastModifiedDateUtc": "2018-04-09T10:15:30"
                        },
                        "version": 1,
                        "teuBooked": 0,
                        "teuAllocated": 0
                    },
                    "success": true
                }]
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