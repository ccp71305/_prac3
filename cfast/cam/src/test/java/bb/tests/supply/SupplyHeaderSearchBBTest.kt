package bb.tests.supply

import bb.BlackBoxRule
import bb.functions.AllocationFunctions
import bb.functions.ContractFunctions
import bb.functions.CustomerFunctions
import bb.functions.ForecastFunctions
import bb.functions.SupplyFunctions
import bb.functions.fromJson
import bb.functions.shouldBe
import com.inttra.mercury.cam.contract.model.Contract
import com.inttra.mercury.cam.customer.model.Customer
import com.inttra.mercury.cam.forecast.model.MultiForecast
import com.inttra.mercury.cam.supply.model.MultiSupply
import com.inttra.mercury.cam.supply.model.SupplyHeaderMapper
import io.restassured.RestAssured
import io.restassured.parsing.Parser
import org.junit.Before
import org.junit.Rule
import org.junit.Test

class SupplyHeaderSearchBBTest {

    @get:Rule
    val bbRule = BlackBoxRule("/bookingnotice/wiremock")

    @Before
    fun setUp() {
        RestAssured.baseURI = bbRule.appUrl
        RestAssured.defaultParser = Parser.JSON
    }


    @Test
    fun `should load supplies by header`() {
        val customerToSave = createCustomer()
        val contract = ContractFunctions.save(createContract())
        val savedCustomer = CustomerFunctions.save(customerToSave)

        val forecastsToSave = createMultiForecast(savedCustomer, "22G0", contract)
        val savedForecasts = ForecastFunctions.save(forecastsToSave)

        val suppliesToSave = createSupply(contract)
        val savedSupplies = SupplyFunctions.save(suppliesToSave)

        AllocationFunctions.allocate(savedForecasts.first {
            it.yearAndWeek == 201820
        }, savedSupplies.first(), 10)

        val supplyHeader = SupplyHeaderMapper().toHeader(savedSupplies.first())
        SupplyFunctions.equivalent(supplyHeader, 201820, 201820) {
            extract().body().asString() shouldBe """
               [{
                "uniqueId": "3",
                "globalParticipantId": 119,
                "yearAndWeek": 201820,
                "details": {
                    "carrierParticipantId": 171,
                    "carrierName": "COSCO",
                    "contractId": "119|CONTRACT100|17600|17975",
                    "contractNumber": "CONTRACT100",
                    "contractFrom": "2018-03-10",
                    "contractUntil": "2019-03-20",
                    "tradeLane": "AS-AS",
                    "serviceId": 1827,
                    "serviceName": "AWE1",
                    "supplyBy": "PORT",
                    "comments": null
                },
                "rateType": "FAK",
                "teuQuantity": 3,
                "port": {
                    "locationId": 222100,
                    "unlocCode": "CNSGH",
                    "countryId": 1890,
                    "locationName": "Shanghai",
                    "subdivisionName": "Shanghai",
                    "countryName": "CHINA"
                },
                "audit": {
                    "createdBy": "dev test",
                    "createdDateUtc": "2018-04-09T10:15:30",
                    "lastModifiedBy": "dev test",
                    "lastModifiedDateUtc": "2018-04-09T10:15:30"
                },
                "version": 1,
                "allocations": null,
                "portsOfLoad": null,
                "bookings": null,
                "teuBooked": 0,
                "teuAllocated": 0,
                "allocatedQuantity": null
            }]
                """
        }
    }

    private fun createSupply(contract: Contract): MultiSupply {
        val suppliesToSave = """
            {
                "details": {
                "supplyBy": "PORT",
                "contractId": "${contract.uniqueId}",
                "serviceId": 1827,
                "tradeLane": "AS-AS",
                "carrierParticipantId": 171,
                "comments": ""
                },
                "supplies": [
                    {
                    "yearAndWeek": 201818,
                    "rateType": "FAK",
                    "teuQuantity": 1,
                    "portLocationId": 222100
                    },
                    {
                    "yearAndWeek": 201819,
                    "rateType": "FAK",
                    "teuQuantity": 2,
                    "portLocationId": 222100
                    },
                    {
                    "yearAndWeek": 201820,
                    "rateType": "FAK",
                    "teuQuantity": 3,
                    "portLocationId": 222100
                    },
                    {
                    "yearAndWeek": 201821,
                    "rateType": "FAK",
                    "teuQuantity": 4,
                    "portLocationId": 222100
                    }
                ]
            }
            """.fromJson(MultiSupply::class.java)
        return suppliesToSave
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

    private fun createMultiForecast(savedCustomer: Customer, containerType: String, contract: Contract): MultiForecast {
        return """
            {
                "forecasts": [
                    {
                    "yearAndWeek": 201820,
                    "quantity": 2048
                    }
                ],
                "details": {
                    "customerKey": "${savedCustomer.customerKey}",
                    "portOfLoad": {
                        "locationId": 222100
                    },
                    "portOfDischarge": {
                        "locationId": 221999
                    },
                    "containerType": "$containerType",
                    "allocationPreferences": [
                        {
                        "rateType": "NAC",
                        "carrierParticipantId": 171,
                        "contractId": "${contract.uniqueId}",
                        "serviceId": 1827
                        },
                        {
                        "rateType": "NAC",
                        "carrierParticipantId": 171,
                        "contractId": "${contract.uniqueId}"
                        },
                        {
                        "rateType": "FAK",
                        "carrierParticipantId": 171
                        }
                    ]
                }
            }
            """.fromJson(MultiForecast::class.java)
    }

    private fun createContract(): Contract {
        return """
        {
            "carrierParticipantId": 171,
            "contractNumber": "CONTRACT100",
            "effectiveFrom": "2018-03-10",
            "effectiveUntil": "2019-03-20",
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
}