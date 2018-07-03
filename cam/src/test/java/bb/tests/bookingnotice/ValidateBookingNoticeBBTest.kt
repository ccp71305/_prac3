package bb.tests.bookingnotice

import bb.BlackBoxRule
import bb.functions.*
import com.inttra.mercury.cam.bookingnotice.model.BookingNotice
import com.inttra.mercury.cam.bookingnotice.model.BookingNoticeResponse
import com.inttra.mercury.cam.contract.model.Contract
import com.inttra.mercury.cam.customer.model.Customer
import io.restassured.RestAssured
import io.restassured.parsing.Parser
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import javax.ws.rs.core.HttpHeaders
import javax.ws.rs.core.Response

class ValidateBookingNoticeBBTest {

    @get:Rule
    val bbRule = BlackBoxRule("/bookingnotice/wiremock")

    @Before
    fun setUp() {
        RestAssured.baseURI = bbRule.appUrl
        RestAssured.defaultParser = Parser.JSON

        CustomerFunctions.save(createCustomer())
        ContractFunctions.save(createContract())
    }

    @Test
    fun `should validate on empty array of booking notices`() {
        //when
        val response = BookingNoticeFunctions.save(emptyArray())

        //then
        response.toJson() shouldBe """
        {
          "trackingId" : "0",
          "message" : "Request Validated and Accepted."
        }
        """
    }

    @Test
    fun `should return error message on empty body`() {
        //when
        val response = saveBookingNoticeWithoutBody()

        //then
        response.toJson() shouldBe """
        {
          "trackingId" : "",
          "message" : "Validation Error. More information in http://mercury-swagger-ui.s3-website-us-east-1.amazonaws.com/booking-notice-api-0.1.htm",
          "errors" : [ {
            "message" : "Request payload is empty"
          } ]
        }
        """
    }

    @Test
    fun `should return error message on incorrect state`() {
        //given
        val bookingNotice = """
        {
            "state": "request1",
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
                    "count": 190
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
        """.fromJson(BookingNotice::class.java)

        //when
        val response = BookingNoticeFunctions.save(arrayOf(bookingNotice)) {
            statusCode(Response.Status.ACCEPTED.statusCode)
        }

        //then
        response.toJson() shouldBe """
        {
          "trackingId" : "0",
          "message" : "Validation Error. More information in http://mercury-swagger-ui.s3-website-us-east-1.amazonaws.com/booking-notice-api-0.1.htm",
          "errors" : [ {
            "freightForwarderReference" : "FFREF1",
            "message" : "Invalid booking notice state request1"
          } ]
        }
        """
    }

    @Test
    fun `should return error message on empty state`() {
        //given
        val bookingNotice = """
        {
            "state": "",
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
                    "count": 190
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
        """.fromJson(BookingNotice::class.java)

        //when
        val response = BookingNoticeFunctions.save(arrayOf(bookingNotice)) {
            statusCode(Response.Status.ACCEPTED.statusCode)
        }

        //then
        response.toJson() shouldBe """
        {
          "trackingId" : "0",
          "message" : "Validation Error. More information in http://mercury-swagger-ui.s3-website-us-east-1.amazonaws.com/booking-notice-api-0.1.htm",
          "errors" : [ {
            "freightForwarderReference" : "FFREF1",
            "message" : "Invalid booking notice state null"
          } ]
}
        """
    }

    @Test
    fun `should return error message on empty created date`() {
        //given
        val bookingNotice = """
        {
            "state": "Request",
            "createdDateTimeUTC": "",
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
                    "count": 190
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
        """.fromJson(BookingNotice::class.java)

        //when
        val response = BookingNoticeFunctions.save(arrayOf(bookingNotice)) {
            statusCode(Response.Status.ACCEPTED.statusCode)
        }

        //then
        response.toJson() shouldBe """
        {
          "trackingId" : "0",
          "message" : "Validation Error. More information in http://mercury-swagger-ui.s3-website-us-east-1.amazonaws.com/booking-notice-api-0.1.htm",
          "errors" : [ {
            "freightForwarderReference" : "FFREF1",
            "message" : "Invalid blank created date"
          } ]
        }
        """
    }

    @Test
    fun `should return error message on empty departure date`() {
        //given
        val bookingNotice = """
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
                "estimatedDepartureDateTimeUTC": "",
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
                    "count": 190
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
        """.fromJson(BookingNotice::class.java)

        //when
        val response = BookingNoticeFunctions.save(arrayOf(bookingNotice)) {
            statusCode(Response.Status.ACCEPTED.statusCode)
        }

        //then
        response.toJson() shouldBe """
        {
          "trackingId" : "0",
          "message" : "Validation Error. More information in http://mercury-swagger-ui.s3-website-us-east-1.amazonaws.com/booking-notice-api-0.1.htm",
          "errors" : [ {
            "freightForwarderReference" : "FFREF1",
            "message" : "Invalid blank sail date"
          } ]
        }
        """
    }

    @Test
    fun `should return error message on empty partner alias`() {
        //given
        val bookingNotice = """
        {
            "state": "Request",
            "createdDateTimeUTC": "2018-03-29T02:00:00.000",
            "carrier": {
                "scac": "COSU"
            },
            "parties": [
                {
                    "partyType": "Consignor",
                    "partnerAlias": ""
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
                    "count": 190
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
        """.fromJson(BookingNotice::class.java)

        //when
        val response = BookingNoticeFunctions.save(arrayOf(bookingNotice)) {
            statusCode(Response.Status.ACCEPTED.statusCode)
        }

        //then
        response.toJson() shouldBe """
        {
          "trackingId" : "0",
          "message" : "Validation Error. More information in http://mercury-swagger-ui.s3-website-us-east-1.amazonaws.com/booking-notice-api-0.1.htm",
          "errors" : [ {
            "freightForwarderReference" : "FFREF1",
            "message" : "Invalid Consignor customer alias (null)"
          } ]
        }
        """
    }

    @Test
    fun `should return error message on incorrect container code`() {
        //given
        val bookingNotice = """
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
                    "containerISOCode": "AAAA",
                    "count": 190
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
        """.fromJson(BookingNotice::class.java)

        //when
        val response = BookingNoticeFunctions.save(arrayOf(bookingNotice)) {
            statusCode(Response.Status.ACCEPTED.statusCode)
        }

        //then
        response.toJson() shouldBe """
        {
          "trackingId" : "0",
          "message" : "Validation Error. More information in http://mercury-swagger-ui.s3-website-us-east-1.amazonaws.com/booking-notice-api-0.1.htm",
          "errors" : [ {
            "freightForwarderReference" : "FFREF1",
            "message" : "Invalid container code AAAA"
          } ]
        }
        """
    }

    @Test
    fun `should return error message on no containers`() {
        //given
        val bookingNotice = """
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
        """.fromJson(BookingNotice::class.java)

        //when
        val response = BookingNoticeFunctions.save(arrayOf(bookingNotice)) {
            statusCode(Response.Status.ACCEPTED.statusCode)
        }

        //then
        response.toJson() shouldBe """
        {
          "trackingId" : "0",
          "message" : "Validation Error. More information in http://mercury-swagger-ui.s3-website-us-east-1.amazonaws.com/booking-notice-api-0.1.htm",
          "errors" : [ {
            "freightForwarderReference" : "FFREF1",
            "message" : "Invalid blank containers"
          } ]
        }
        """
    }

    @Test
    fun `should return error message on empty container code`() {
        //given
        val bookingNotice = """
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
                    "containerISOCode": "",
                    "count": 190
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
        """.fromJson(BookingNotice::class.java)

        //when
        val response = BookingNoticeFunctions.save(arrayOf(bookingNotice)) {
            statusCode(Response.Status.ACCEPTED.statusCode)
        }

        //then
        response.toJson() shouldBe """
        {
          "trackingId" : "0",
          "message" : "Validation Error. More information in http://mercury-swagger-ui.s3-website-us-east-1.amazonaws.com/booking-notice-api-0.1.htm",
          "errors" : [ {
            "freightForwarderReference" : "FFREF1",
            "message" : "Invalid blank container code"
          } ]
        }
        """
    }

    @Test
    fun `should not return error message when only one party is valid`() {
        //given
        val bookingNotice = """
        {
            "state": "Request",
            "createdDateTimeUTC": "2018-03-29T02:00:00.000",
            "carrier": {
                "scac": "COSU"
            },
            "parties": [
                {
                    "partyType": "Consignee",
                    "partnerAlias": "NOEXISTERINO"
                },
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
                    "count": 190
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
        """.fromJson(BookingNotice::class.java)

        //when
        val response = BookingNoticeFunctions.save(arrayOf(bookingNotice)) {
            statusCode(Response.Status.OK.statusCode)
        }

        //then
        response.toJson() shouldBe """
        {
          "trackingId" : "0",
          "message" : "Request Validated and Accepted."
        }
        """
    }

    @Test
    fun `should return error message when no valid parties found`() {
        //given
        val bookingNotice = """
        {
            "state": "Request",
            "createdDateTimeUTC": "2018-03-29T02:00:00.000",
            "carrier": {
                "scac": "COSU"
            },
            "parties": [
                {
                    "partyType": "Consignee",
                    "partnerAlias": "NOEXISTERINO"
                },
                {
                    "partyType": "Consignor",
                    "partnerAlias": "NOPENOTHEREEITHER"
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
                    "count": 190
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
        """.fromJson(BookingNotice::class.java)

        //when
        val response = BookingNoticeFunctions.save(arrayOf(bookingNotice)) {
            statusCode(Response.Status.ACCEPTED.statusCode)
        }

        //then
        response.toJson() shouldBe """
        {
          "trackingId" : "0",
          "message" : "Validation Error. More information in http://mercury-swagger-ui.s3-website-us-east-1.amazonaws.com/booking-notice-api-0.1.htm",
          "errors" : [ {
            "freightForwarderReference" : "FFREF1",
            "message" : "Invalid Consignor customer alias (NOPENOTHEREEITHER)"
          }, {
            "freightForwarderReference" : "FFREF1",
            "message" : "Invalid Consignee customer alias (NOEXISTERINO)"
          } ]
        }
        """
    }

    @Test
    fun `should return error message on blank contract number`() {
        //given
        val bookingNotice = """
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
                    "count": 190
                }
            ],
            "references": [
                {
                    "type": "FFReferenceNumber",
                    "value": "FFREF1"
                },
                {
                    "type": "CarrierContractNumber",
                    "value": ""
                }
            ]
        }
        """.fromJson(BookingNotice::class.java)

        //when
        val response = BookingNoticeFunctions.save(arrayOf(bookingNotice)) {
            statusCode(Response.Status.ACCEPTED.statusCode)
        }

        //then
        response.toJson() shouldBe """
        {
          "trackingId" : "0",
          "message" : "Validation Error. More information in http://mercury-swagger-ui.s3-website-us-east-1.amazonaws.com/booking-notice-api-0.1.htm",
          "errors" : [ {
            "freightForwarderReference" : "FFREF1",
            "message" : "Invalid blank contract number"
          } ]
        }
        """
    }

    @Test
    fun `should return error message on no contract resolved`() {
        //given
        val bookingNotice = """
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
                    "count": 190
                }
            ],
            "references": [
                {
                    "type": "FFReferenceNumber",
                    "value": "FFREF1"
                },
                {
                    "type": "CarrierContractNumber",
                    "value": "NOT EXISTING NUMBER"
                }
            ]
        }
        """.fromJson(BookingNotice::class.java)

        //when
        val response = BookingNoticeFunctions.save(arrayOf(bookingNotice)) {
            statusCode(Response.Status.ACCEPTED.statusCode)
        }

        //then
        response.toJson() shouldBe """
        {
          "trackingId" : "0",
          "message" : "Validation Error. More information in http://mercury-swagger-ui.s3-website-us-east-1.amazonaws.com/booking-notice-api-0.1.htm",
          "errors" : [ {
            "freightForwarderReference" : "FFREF1",
            "message" : "Invalid contract number NOT EXISTING NUMBER"
          } ]
        }
        """
    }

    private fun saveBookingNoticeWithoutBody(): BookingNoticeResponse {
        return RestAssured.given()
                .contentType("application/json")
                .header(HttpHeaders.AUTHORIZATION, userAccessToken)
                .`when`()
                .post("/cam/booking-notices?sync=true")
                .then()
                .extract().body().`as`(BookingNoticeResponse::class.java)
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