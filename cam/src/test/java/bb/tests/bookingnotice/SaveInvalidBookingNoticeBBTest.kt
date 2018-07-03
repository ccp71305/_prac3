package bb.tests.bookingnotice

import bb.BlackBoxRule
import bb.functions.BookingNoticeFunctions
import bb.functions.fromJson
import bb.functions.shouldBe
import bb.functions.toJson
import com.inttra.mercury.cam.bookingnotice.model.BookingNotice
import io.restassured.RestAssured
import io.restassured.parsing.Parser
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import javax.ws.rs.core.Response

class SaveInvalidBookingNoticeBBTest {

    @get:Rule
    val bbRule = BlackBoxRule("/bookingnotice/wiremock")

    @Before
    fun setUp() {
        RestAssured.baseURI = bbRule.appUrl
        RestAssured.defaultParser = Parser.JSON
    }

    @Test
    fun `should return error on invalid booking notice`() {
        //given
        val bookingNotices = """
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

        //when
        val response = BookingNoticeFunctions.save(bookingNotices) {
            statusCode(Response.Status.ACCEPTED.statusCode)
        }

        //then
        response.toJson() shouldBe """
        {
            "trackingId" : "0",
            "message" : "Validation Error. More information in http://mercury-swagger-ui.s3-website-us-east-1.amazonaws.com/booking-notice-api-0.1.htm",
            "errors" : [ {
                    "freightForwarderReference" : " ",
                    "message" : "Invalid blank freight forwarder reference"
                }, {
                    "freightForwarderReference" : " ",
                    "message" : "Invalid carrier XXXX"
                }, {
                    "freightForwarderReference" : " ",
                    "message" : "Invalid port of load ZZZZZ"
                }, {
                    "freightForwarderReference" : " ",
                    "message" : "Invalid port of discharge AAAAA"
                }, {
                    "freightForwarderReference" : " ",
                    "message" : "Invalid Consignor customer alias (CONSIGN1)"
                }, {
                    "freightForwarderReference" : " ",
                    "message" : "Invalid contract number CONTRACT100"
                }]
        }
        """
    }
}