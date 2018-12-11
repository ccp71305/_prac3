package bb.tests.bookingnotice

import bb.BlackBoxRule
import bb.functions.*
import com.inttra.mercury.cam.bookingnotice.model.BookingNotice
import com.inttra.mercury.cam.contract.model.Contract
import com.inttra.mercury.cam.customer.model.Customer
import com.inttra.mercury.cam.forecast.model.MultiForecast
import com.inttra.mercury.cam.supply.model.MultiSupply
import io.restassured.RestAssured
import io.restassured.parsing.Parser
import org.junit.Before
import org.junit.Rule
import org.junit.Test

class RemoveBookedAllocationBBTest {

    @get:Rule
    val bbRule = BlackBoxRule("/bookingnotice/wiremock")

    @Before
    fun setUp() {
        RestAssured.baseURI = bbRule.appUrl
        RestAssured.defaultParser = Parser.JSON
    }

    @Test
    fun `should remove allocation booking from contract when allocation removed`() {
        //given
        val contract = ContractFunctions.save(createContract())
        val customer = CustomerFunctions.save(createCustomer())
        val forecasts = ForecastFunctions.save(createForecast(customer))
        val supplies = SupplyFunctions.save(createSupply(contract))
        val allocation = AllocationFunctions.allocate(forecasts.first(), supplies.first(), 10)
        BookingNoticeFunctions.save(createBookingNoticeRequest())
        BookingNoticeFunctions.save(createBookingNoticeConfirm())
        val contracts = ContractFunctions.findAll()
        contracts.toJson() shouldBe """
        [{
            "uniqueId" : "119|CONTRACT100|17600|17975",
            "globalParticipantId" : 119,
            "carrierParticipantId" : 171,
            "contractNumber" : "CONTRACT100",
            "effectiveFrom" : "2018-03-10",
            "effectiveUntil" : "2019-03-20",
            "carrierName" : "COSCO",
            "mqcType" : "CONTRACT",
            "contractLevelMqcs" : 21,
            "audit" : {
                "createdBy" : "dev test",
                "createdDateUtc" : "2018-04-09T10:15:30",
                "lastModifiedBy" : "dev test",
                "lastModifiedDateUtc" : "2018-04-09T10:15:30"
            },
            "commitments" : [ {
                "rateType" : "FAK",
                "accounts" : [ ]
            } ],
            "bookings" : [ {
                "matchId" : "4",
                "bookingRequestId" : "3",
                "allocationId" : "${allocation?.allocationId}",
                "bookedTeu" : 5,
                "ffreferenceNumber" : "FFREF1"
            } ],
            "version" : 2,
            "associationExists" : false,
            "totalBookedTeu" : 5
        }]
        """

        //when
        AllocationFunctions.allocate(forecasts.first(), supplies.first(), 0)

        //then
        val actualContracts = ContractFunctions.findAll()
        actualContracts.toJson() shouldBe """
        [ {
            "uniqueId" : "119|CONTRACT100|17600|17975",
            "globalParticipantId" : 119,
            "carrierParticipantId" : 171,
            "contractNumber" : "CONTRACT100",
            "effectiveFrom" : "2018-03-10",
            "effectiveUntil" : "2019-03-20",
            "carrierName" : "COSCO",
            "mqcType" : "CONTRACT",
            "contractLevelMqcs" : 21,
            "audit" : {
                "createdBy" : "dev test",
                "createdDateUtc" : "2018-04-09T10:15:30",
                "lastModifiedBy" : "dev test",
                "lastModifiedDateUtc" : "2018-04-09T10:15:30"
            },
            "commitments" : [ {
                "rateType" : "FAK",
                "accounts" : [ ]
            } ],
            "bookings" : [ ],
            "version" : 3,
            "associationExists" : false,
            "totalBookedTeu" : 0
        } ]
        """
    }

    private fun createBookingNoticeConfirm() : Array<BookingNotice> {
        return """
        [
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
    }

    private fun createBookingNoticeRequest() : Array<BookingNotice> {
        return """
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
    }

    private fun createSupply(contract: Contract) : MultiSupply {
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
                }
            ]
        }
        """.fromJson(MultiSupply::class.java)
    }

    private fun createForecast(customer: Customer) : MultiForecast {
        return """
        {
            "forecasts": [
                {
                "yearAndWeek": 201819,
                "quantity": 1024
                }
            ],
            "details": {
                "customerKey": "${customer.customerKey}",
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
    }

    private fun createCustomer() : Customer {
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

    private fun createContract() : Contract {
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