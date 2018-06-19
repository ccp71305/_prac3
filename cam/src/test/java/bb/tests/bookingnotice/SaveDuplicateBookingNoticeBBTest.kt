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

class SaveDuplicateBookingNoticeBBTest {

    @get:Rule
    val bbRule = BlackBoxRule("/bookingnotice/wiremock")

    @Before
    fun setUp() {
        RestAssured.baseURI = bbRule.appUrl
        RestAssured.defaultParser = Parser.JSON
    }

    @Test
    fun `should accept duplicate booking notice after invalid one`() {
        //given
        val contract = ContractFunctions.save(createContract())
        val customer = CustomerFunctions.save(createCustomer())
        val forecasts = ForecastFunctions.save(createForecast(customer))
        val supplies = SupplyFunctions.save(createSupply(contract))
        AllocationFunctions.allocate(forecasts.first(), supplies.first(), 10)
        BookingNoticeFunctions.save(createInvalidBookingNotice())

        //when
        val response = BookingNoticeFunctions.save(createBookingNotice())

        //then
        response.toJson() shouldBe """
            {
                "trackingId" : "2",
                "message" : "Request Validated and Accepted."
            }
            """
    }

    @Test
    fun `should return error on duplicate booking notice`() {
        //given
        val contract = ContractFunctions.save(createContract())
        val customer = CustomerFunctions.save(createCustomer())
        val forecasts = ForecastFunctions.save(createForecast(customer))
        val supplies = SupplyFunctions.save(createSupply(contract))
        AllocationFunctions.allocate(forecasts.first(), supplies.first(), 10)
        BookingNoticeFunctions.save(createBookingNotice())

        //when
        val response = BookingNoticeFunctions.save(createBookingNotice())

        //then
        response.toJson() shouldBe """
            {
                "trackingId" : "3",
                "message" : "Validation Error. More information in http://mercury-swagger-ui.s3-website-us-east-1.amazonaws.com/booking-notice-api-0.1.htm",
                "errors" : [ {
                    "freightForwarderReference" : "FFREF1",
                    "message" : "Invalid duplicate freight forwarder reference with booking id=1"
                } ]
            }
            """
    }

    private fun createInvalidBookingNotice() : Array<BookingNotice> {
        return """
            [
                {
                    "state": "Request",
                    "createdDateTimeUTC": "2018-03-29T02:00:00.000",
                    "carrier": {
                        "scac": "XXXX"
                    },
                    "parties": [
                        {
                        "partyType": "Consignor",
                        "partnerAlias": "CONSIGN1"
                        }
                    ],
                    "firstMainCarriage": {
                        "portOfLoadUNLoc": "ZZZZZ",
                        "estimatedDepartureDateTimeUTC": "2018-05-07T02:00:00",
                        "vesselName": "ABC",
                        "lloydsCode": 0,
                        "voyageNumber": "XYZ"
                    },
                    "lastMainCarriage": {
                        "portOfDischargeUNLoc": "AAAAA"
                    },
                    "containers": [
                        {
                        "containerISOCode": "22G0",
                        "count": 190
                        }
                    ],
                    "references": [
                        {
                        "type": "FFReferenceNumber",
                        "value": " "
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

    private fun createBookingNotice() : Array<BookingNotice> {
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