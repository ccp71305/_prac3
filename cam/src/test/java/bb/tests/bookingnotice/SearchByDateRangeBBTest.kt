package bb.tests.bookingnotice

import bb.BlackBoxRule
import bb.functions.*
import com.inttra.mercury.cam.bookingnotice.model.BookingNotice
import io.restassured.RestAssured
import io.restassured.parsing.Parser
import org.assertj.core.api.Assertions.assertThat
import org.assertj.core.api.Assertions.assertThatThrownBy
import org.junit.Before
import org.junit.Rule
import org.junit.Test

class SearchByDateRangeBBTest {

    @get:Rule
    val bbRule = BlackBoxRule("/bookingnotice/wiremock")

    @Before
    fun setUp() {
        RestAssured.baseURI = bbRule.appUrl
        RestAssured.defaultParser = Parser.JSON
    }

    @Test
    fun `should find by date range for fixed clock`() {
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
        val list = BookingNoticeFunctions.findByDateRange("2018-04-09", "2018-04-09T10:15:30")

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
    fun `should not find by date future date range`() {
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
        val list = BookingNoticeFunctions.findByDateRange("2020-04-09", "2020-04-09")

        //then
        list.toJson() shouldBe "[]"
    }

    @Test
    fun `should not find by date invalid date range`() {
        assertThatThrownBy {
            BookingNoticeFunctions.findByDateRange("2020-04-09", "1998-04-09")
        }.isInstanceOf(BadRequest400Exception::class.java)
                .hasMessageContaining("Start date should be before or equal to end date")
    }

    @Test
    fun `should not find by date invalid date format`() {
        assertThatThrownBy {
            BookingNoticeFunctions.findByDateRange("09-04-2020", "1998-04-09")
        }.isInstanceOf(BadRequest400Exception::class.java)
                .hasMessageContaining("Invalid date format. Example format: 2018-04-09T10:15:29 or 2018-04-09")
    }
}
