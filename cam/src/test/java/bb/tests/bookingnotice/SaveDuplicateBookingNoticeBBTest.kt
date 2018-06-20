package bb.tests.bookingnotice

import bb.BlackBoxRule
import bb.functions.BookingNoticeFunctions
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
        BookingNoticeFunctions.save(createBookingNotice())
        BookingNoticeFunctions.save(createBookingNotice())
        BookingNoticeFunctions.save(createBookingNotice())

        //when
        val response = BookingNoticeFunctions.save(createBookingNotice())

        //then
        response.toJson() shouldBe """
            {
                "trackingId" : "6",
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
}