package bb.tests.bookingnotice

import bb.BlackBoxRule
import bb.functions.AllocationFunctions
import bb.functions.BookingNoticeFunctions
import bb.functions.ContractFunctions
import bb.functions.CustomerFunctions
import bb.functions.ForecastFunctions
import bb.functions.SupplyFunctions
import bb.functions.fromJson
import bb.functions.shouldBe
import bb.functions.toJson
import com.inttra.mercury.cam.bookingnotice.model.BookingNotice
import com.inttra.mercury.cam.contract.model.Contract
import com.inttra.mercury.cam.customer.model.Customer
import com.inttra.mercury.cam.forecast.model.MultiForecast
import com.inttra.mercury.cam.supply.model.MultiSupply
import io.restassured.RestAssured
import io.restassured.parsing.Parser
import org.assertj.core.api.Assertions
import org.junit.Before
import org.junit.Rule
import org.junit.Test

class SaveBookingNoticeAllocationBBTest {
    @get:Rule
    val bbRule = BlackBoxRule("/bookingnotice/wiremock")

    @Before
    fun setUp() {
        RestAssured.baseURI = bbRule.appUrl
        RestAssured.defaultParser = Parser.JSON
    }

    @Test
    fun `should not save ff ref number on allocation if no bn confirmation is in yet`() {
        //given
        val contractToSave = """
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
        val savedContract = ContractFunctions.save(contractToSave)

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
        val savedCustomer = CustomerFunctions.save(customerToSave)

        val suppliesToSave = """
        {
            "details": {
            "supplyBy": "PORT",
            "contractId": "${savedContract.uniqueId}",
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
                }
            ]
        }
        """.fromJson(MultiSupply::class.java)
        val savedSupplies = SupplyFunctions.save(suppliesToSave)

        val forecastsToSave = """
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
                "containerType": "22G0",
                "allocationPreferences": [
                    {
                    "rateType": "FAK"
                    }
                ]
            }
        }
        """.fromJson(MultiForecast::class.java)
        val savedForecasts = ForecastFunctions.save(forecastsToSave)

        val savedAllocation = AllocationFunctions.allocate(savedForecasts.first(), savedSupplies.first(), 10)

        //when
        val bookingNoticesToSave = """
        [
            {
                "state": "Request",
                "createdDateTimeUTC": "2018-03-29T02:00:00.000",
                "carrier": {
                    "scac": "COSU"
                },
                "parties": [
                    {
                        "partyType": "Consignor",
                        "partnerAlias": "CONSIGN1"
                    }
                ],
                "firstMainCarriage": {
                    "portOfLoadUNLoc": "CNSHG",
                    "estimatedDepartureDateTimeUTC": "2018-05-07T02:00:00",
                    "vesselName": "ABC",
                    "lloydsCode": 0,
                    "voyageNumber": "XYZ"
                },
                "lastMainCarriage": {
                    "portOfDischargeUNLoc": "CNTAO"
                },
                "containers": [
                    {
                        "containerISOCode": "22G0",
                        "count": 5
                    }
                ],
                "references": [
                    {
                        "type": "FFReferenceNumber",
                        "value": "FFREF1"
                    },
                    {
                        "type": "CarrierContractNumber",
                        "value": "CONTRACT100"
                    }
                ]
            }
        ]
        """.fromJson(Array<BookingNotice>::class.java)
        val response = BookingNoticeFunctions.save(bookingNoticesToSave)

        //then
        Assertions.assertThat(response.errors).isNullOrEmpty()

        val actualAllocations = AllocationFunctions.findByWeekRange(201819, 201819)
        actualAllocations.toJson() shouldBe """
            [
              {
                "allocationId": "${savedAllocation?.allocationId}",
                "supplyId": "${savedSupplies.first().uniqueId}",
                "forecastId": "${savedForecasts.first().uniqueId}",
                "yearAndWeek": 201819,
                "containerQuantity": 10,
                "allocatedTeu": 10,
                "bookedTeu": 0,
                "rateType": "FAK",
                "containerType": "22G0",
                "containerTypeDescription": "20 Standard Dry (22G0)",
                "customerKey": "${savedCustomer.customerKey}",
                "customerName": "John The Consignor",
                "customerAlias": "CONSIGN1",
                "portOfLoad": {
                  "locationId": 222100,
                  "unlocCode": "CNSGH",
                  "countryId": 1890,
                  "locationName": "Shanghai",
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
                "carrierId": 171,
                "carrierName": "COSCO",
                "contractNumber": "CONTRACT100",
                "tradeLane": "AS-AS",
                "carrierServiceId": 1827,
                "carrierServiceName": "AWE1",
                "audit": {
                  "createdBy": "dev test",
                  "createdDateUtc": "2018-04-09T10:15:30",
                  "lastModifiedBy": "dev test",
                  "lastModifiedDateUtc": "2018-04-09T10:15:30"
                },
                "ffreferenceNumbers": [
                ]
              }
            ]
            """
    }

    @Test
    fun `should save ff ref number on allocation once booking notice confirmation comes in`() {
        //given
        val contractToSave = """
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
        val savedContract = ContractFunctions.save(contractToSave)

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
        val savedCustomer = CustomerFunctions.save(customerToSave)

        val suppliesToSave = """
        {
            "details": {
            "supplyBy": "PORT",
            "contractId": "${savedContract.uniqueId}",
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
                }
            ]
        }
        """.fromJson(MultiSupply::class.java)
        val savedSupplies = SupplyFunctions.save(suppliesToSave)

        val forecastsToSave = """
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
                "containerType": "22G0",
                "allocationPreferences": [
                    {
                    "rateType": "FAK"
                    }
                ]
            }
        }
        """.fromJson(MultiForecast::class.java)
        val savedForecasts = ForecastFunctions.save(forecastsToSave)

        val savedAllocation = AllocationFunctions.allocate(savedForecasts.first(), savedSupplies.first(), 10)

        //when
        val bookingNoticesToSave = """
        [
            {
                "state": "Request",
                "createdDateTimeUTC": "2018-03-29T02:00:00.000",
                "carrier": {
                    "scac": "COSU"
                },
                "parties": [
                    {
                        "partyType": "Consignor",
                        "partnerAlias": "CONSIGN1"
                    }
                ],
                "firstMainCarriage": {
                    "portOfLoadUNLoc": "CNSHG",
                    "estimatedDepartureDateTimeUTC": "2018-05-07T02:00:00",
                    "vesselName": "ABC",
                    "lloydsCode": 0,
                    "voyageNumber": "XYZ"
                },
                "lastMainCarriage": {
                    "portOfDischargeUNLoc": "CNTAO"
                },
                "containers": [
                    {
                        "containerISOCode": "22G0",
                        "count": 5
                    }
                ],
                "references": [
                    {
                        "type": "FFReferenceNumber",
                        "value": "FFREF1"
                    },
                    {
                        "type": "CarrierContractNumber",
                        "value": "CONTRACT100"
                    }
                ]
            },
            {
                "state": "Confirm",
                "createdDateTimeUTC":"2018-04-18T03:00:00.000",
                "references": [
                  {
                    "type": "FFReferenceNumber",
                    "value": "FFREF1"
                  }
                ]
            }
        ]
        """.fromJson(Array<BookingNotice>::class.java)
        val response = BookingNoticeFunctions.save(bookingNoticesToSave)

        //then
        Assertions.assertThat(response.errors).isNullOrEmpty()

        val actualAllocations = AllocationFunctions.findByWeekRange(201819, 201819)
        actualAllocations.toJson() shouldBe """
            [
              {
                "allocationId": "${savedAllocation?.allocationId}",
                "supplyId": "${savedSupplies.first().uniqueId}",
                "forecastId": "${savedForecasts.first().uniqueId}",
                "yearAndWeek": 201819,
                "containerQuantity": 10,
                "allocatedTeu": 10,
                "bookedTeu": 5,
                "rateType": "FAK",
                "containerType": "22G0",
                "containerTypeDescription": "20 Standard Dry (22G0)",
                "customerKey": "${savedCustomer.customerKey}",
                "customerName": "John The Consignor",
                "customerAlias": "CONSIGN1",
                "portOfLoad": {
                  "locationId": 222100,
                  "unlocCode": "CNSGH",
                  "countryId": 1890,
                  "locationName": "Shanghai",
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
                "carrierId": 171,
                "carrierName": "COSCO",
                "contractNumber": "CONTRACT100",
                "tradeLane": "AS-AS",
                "carrierServiceId": 1827,
                "carrierServiceName": "AWE1",
                "audit": {
                  "createdBy": "dev test",
                  "createdDateUtc": "2018-04-09T10:15:30",
                  "lastModifiedBy": "dev test",
                  "lastModifiedDateUtc": "2018-04-09T10:15:30"
                },
                "ffreferenceNumbers": [
                    "FFREF1"
                ]
              }
            ]
            """
    }
}