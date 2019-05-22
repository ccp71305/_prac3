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
import com.inttra.mercury.cam.customer.model.Customer
import com.inttra.mercury.cam.forecast.model.MultiForecast
import com.inttra.mercury.cam.supply.model.MultiSupply
import com.inttra.mercury.resources.HttpStatus
import io.restassured.RestAssured
import io.restassured.parsing.Parser
import org.assertj.core.api.Assertions.assertThat
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import javax.ws.rs.core.Response

class SupplyBBTest {
    val BAD_UID = "123"
    val TEU_QUANTITY = 128
    val LARGE_TEU_QUANTITY = 10000
    val NEGATIVE_TEU_QUANTITY = -1
    val NON_EXISTENT_ID = "nonexistent"

    @get:Rule
    val bbRule = BlackBoxRule("/bookingnotice/wiremock")

    @Before
    fun setUp() {
        RestAssured.baseURI = bbRule.appUrl
        RestAssured.defaultParser = Parser.JSON
    }

    @Test
    fun `should store supplies`() {
        val contract = ContractFunctions.save(createContract())
        val supplies = SupplyFunctions.save(createSupplies(contract))
        assertThat(supplies).isNotNull()
        supplies.toJson() shouldBe """
            [ {
                "uniqueId" : "${supplies[0].uniqueId}",
                "globalParticipantId" : 119,
                "yearAndWeek" : 201819,
                "details" : {
                    "carrierParticipantId" : 171,
                    "carrierName" : "COSCO",
                    "contractId" : "119|CONTRACT100|17600|17975",
                    "contractNumber" : "CONTRACT100",
                    "contractFrom": "2018-03-10",
		            "contractUntil": "2019-03-20",
                    "tradeLane" : "AS-AS",
                    "serviceId" : 1827,
                    "serviceName" : "AWE1",
                    "supplyBy" : "PORT",
                    "comments" : ""
                },
                "rateType" : "FAK",
                "teuQuantity" : 2,
                "port" : {
                    "locationId" : 222100,
                    "unlocCode" : "CNSGH",
                    "countryId" : 1890,
                    "locationName" : "Shanghai",
                    "subdivisionName" : "Shanghai",
                    "countryName" : "CHINA"
                },
                "audit" : {
                    "createdBy" : "dev test",
                    "createdDateUtc" : "2018-04-09T10:15:30",
                    "lastModifiedBy" : "dev test",
                    "lastModifiedDateUtc" : "2018-04-09T10:15:30"
                },
                "version" : 1,
                "teuAllocated" : 0,
                "teuBooked" : 0
                }, {
                "uniqueId" : "${supplies[1].uniqueId}",
                "globalParticipantId" : 119,
                "yearAndWeek" : 201819,
                "details" : {
                    "carrierParticipantId" : 171,
                    "carrierName" : "COSCO",
                    "contractId" : "119|CONTRACT100|17600|17975",
                    "contractNumber" : "CONTRACT100",
                    "contractFrom": "2018-03-10",
		            "contractUntil": "2019-03-20",
                    "tradeLane" : "AS-AS",
                    "serviceId" : 1827,
                    "serviceName" : "AWE1",
                    "supplyBy" : "PORT",
                    "comments" : ""
                },
                "rateType" : "NAC",
                "teuQuantity" : 2,
                "port" : {
                    "locationId" : 222100,
                    "unlocCode" : "CNSGH",
                    "countryId" : 1890,
                    "locationName" : "Shanghai",
                    "subdivisionName" : "Shanghai",
                    "countryName" : "CHINA"
                },
                "audit" : {
                    "createdBy" : "dev test",
                    "createdDateUtc" : "2018-04-09T10:15:30",
                    "lastModifiedBy" : "dev test",
                    "lastModifiedDateUtc" : "2018-04-09T10:15:30"
                },
                "version" : 1,
                "teuAllocated" : 0,
                "teuBooked" : 0
            } ]
        """
    }

    @Test
    fun `should fail update supply with large qty`() {
        val contract = ContractFunctions.save(createContract())
        val supplies = SupplyFunctions.save(createSupplies(contract))
        assertThat(supplies).isNotNull()

        supplies[0].teuQuantity = LARGE_TEU_QUANTITY
        SupplyFunctions.updateById(supplies[0]) {
            statusCode(HttpStatus.UNPROCESSABLE_ENTITY)
        }
    }

    @Test
    fun `should fail update supply with negative qty`() {
        val contract = ContractFunctions.save(createContract())
        val supplies = SupplyFunctions.save(createSupplies(contract))
        assertThat(supplies).isNotNull()

        supplies[0].teuQuantity = NEGATIVE_TEU_QUANTITY
        SupplyFunctions.updateById(supplies[0]) {
            statusCode(HttpStatus.UNPROCESSABLE_ENTITY)
        }
    }

    @Test
    fun `should fail update supply with quantity below allocated amount`() {
        //given
        val savedContract = ContractFunctions.save(createContract())
        val savedCustomer = CustomerFunctions.save(createCustomer())
        val savedForecasts = ForecastFunctions.save(createForecasts(savedCustomer))
        val savedSupplies = SupplyFunctions.save(createSupplies(savedContract))
        val savedAllocation = AllocationFunctions.allocate(savedForecasts.first(), savedSupplies.first(), 2)

        //when/then
        val supplyUpdate = savedSupplies.first().toBuilder()
                .teuQuantity(1)
                .build()
        SupplyFunctions.updateById(supplyUpdate) {
            this.statusCode(400)
        }
    }

    private fun createForecasts(savedCustomer: Customer): MultiForecast {
        val forecastsToSave = """
            {
                "forecasts": [
                    {
                    "yearAndWeek": 201819,
                    "quantity": 2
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
                    "containerType": "22G0",
                    "allocationPreferences": [
                        {
                        "rateType": "FAK"
                        }
                    ]
                }
            }
            """.fromJson(MultiForecast::class.java)
        return forecastsToSave
    }

    @Test
    fun `should fail update supply with BAD_REQUEST code`() {
        val contract = ContractFunctions.save(createContract())
        val supplies = SupplyFunctions.save(createSupplies(contract))
        assertThat(supplies).isNotNull()

        supplies[0].uniqueId = BAD_UID
        SupplyFunctions.updateById(supplies[0]) {
            statusCode(Response.Status.BAD_REQUEST.statusCode)
        }
    }

    @Test
    fun `should update supply`() {
        val contract = ContractFunctions.save(createContract())
        val supplies = SupplyFunctions.save(createSupplies(contract))
        assertThat(supplies).isNotNull()

        supplies[0].teuQuantity = TEU_QUANTITY
        val updatedSupply = SupplyFunctions.updateById(supplies[0])

        updatedSupply.toJson() shouldBe """
            {
                "uniqueId" : "${supplies[0].uniqueId}",
                "globalParticipantId" : 119,
                "yearAndWeek" : 201819,
                "details" : {
                  "carrierParticipantId" : 171,
                  "carrierName" : "COSCO",
                  "contractId" : "${contract.uniqueId}",
                  "contractNumber" : "CONTRACT100",
                  "contractFrom" : "2018-03-10",
                  "contractUntil" : "2019-03-20",
                  "tradeLane" : "AS-AS",
                  "serviceId" : 1827,
                  "serviceName" : "AWE1",
                  "supplyBy" : "PORT",
                  "comments":""
                },
                "rateType" : "FAK",
                "teuQuantity" : $TEU_QUANTITY,
                "port" : {
                  "locationId" : 222100,
                  "unlocCode" : "CNSGH",
                  "countryId" : 1890,
                  "locationName" : "Shanghai",
                  "subdivisionName" : "Shanghai",
                  "countryName" : "CHINA"
                },
                "audit" : {
                  "createdBy" : "dev test",
                  "createdDateUtc" : "2018-04-09T10:15:30",
                  "lastModifiedBy" : "dev test",
                  "lastModifiedDateUtc" : "2018-04-09T10:15:30"
                },
                "version" : 2,
                "allocations" : [ ],
                "teuBooked" : 0,
                "teuAllocated" : 0,
                "allocatedQuantity" : 0
            }
            """
    }

    @Test
    fun `should fail delete supply with nonexistent id`() {
        val response = SupplyFunctions.deleteById(NON_EXISTENT_ID)
        assertThat(response).isEqualTo(Response.Status.NOT_FOUND.statusCode)
    }

    private fun createSupplies(contract: Contract): MultiSupply {
        return """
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
                    "yearAndWeek": 201819,
                    "rateType": "FAK",
                    "teuQuantity": 2,
                    "portLocationId": 222100
                },
                {
                    "yearAndWeek": 201819,
                    "rateType": "NAC",
                    "teuQuantity": 2,
                    "portLocationId": 222100
                }
            ]
        }
        """.fromJson(MultiSupply::class.java)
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

    private fun createCustomer(): Customer {
        return """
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
    }
}