package bb.tests.bookingnotice

import bb.BlackBoxRule
import bb.functions.*
import com.inttra.mercury.cam.bookingnotice.model.BookingNotice
import io.restassured.RestAssured
import io.restassured.parsing.Parser
import org.assertj.core.api.Assertions.assertThat
import org.junit.Before
import org.junit.Rule
import org.junit.Test

class SearchByFreightForwarderRefBBTest {

    @get:Rule
    val bbRule = BlackBoxRule("/bookingnotice/wiremock")

    @Before
    fun setUp() {
        RestAssured.baseURI = bbRule.appUrl
        RestAssured.defaultParser = Parser.JSON
    }

    @Test
    fun `should find by ff ref id`() {
        //given
        val bookingNotices = """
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
        BookingNoticeFunctions.submit(bookingNotices)

        //when
        val list = BookingNoticeFunctions.findByFFRefId("FFREF1")

        //then
        list.toJson() shouldBe """
          [{
            "uniqueId": "1",
            "globalParticipantId": 119,
            "bookerParticipantId": 119,
            "state": "Confirm",
            "source": "External",
            "trackingId": "0",
            "createdDateTimeUTC": "2018-04-18T03:00:00.000",
            "references": [
              {
                "type": "FFReferenceNumber",
                "value": "FFREF1"
              }
            ],
            "freightForwarderReference": "FFREF1",
            "audit": {
              "createdBy": "dev test",
              "createdDateUtc": "2018-04-09T10:15:30",
              "lastModifiedBy": "dev test",
              "lastModifiedDateUtc": "2018-04-09T10:15:30"
            },
            "version": 1
          }]
       """
    }

    @Test
    fun `should find nothing by non existing ff ref id`() {
        //given
        val bookingNotices = """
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
        BookingNoticeFunctions.submit(bookingNotices)

        //when
        val list = BookingNoticeFunctions.findByFFRefId("non existings")

        //then
        list.toJson() shouldBe "[]"
    }
}
