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

class SearchByUniqueIdBBTest {

    @get:Rule
    val bbRule = BlackBoxRule("/bookingnotice/wiremock")

    @Before
    fun setUp() {
        RestAssured.baseURI = bbRule.appUrl
        RestAssured.defaultParser = Parser.JSON
    }

    @Test
    fun `should find by unique id`() {
        //given
        val bookingNotices = """
        [
            {
                "state": "Confirm",
                "createdDateTimeUTC":"2018-04-18T03:00:12.325",
                "references": [
                    {
                        "type": "FFReferenceNumber",
                        "value": "FFREF1"
                    }
                ]
            }
        ]
        """.fromJson(Array<BookingNotice>::class.java)
        val response = BookingNoticeFunctions.save(bookingNotices)
        val list = BookingNoticeFunctions.findByTrackingId(response.trackingId)
        val uniqueId = list.first().uniqueId

        //when
        val bookingNotice = BookingNoticeFunctions.findById(uniqueId)

        //then
        bookingNotice.toJson() shouldBe """
          {
              "uniqueId": "1",
              "globalParticipantId": 119,
              "bookerParticipantId": 119,
              "state": "Confirm",
              "source": "External",
              "trackingId": "0",
              "createdDateTimeUTC": "2018-04-18T03:00:12.325",
              "references": [
                {
                  "type": "FFReferenceNumber",
                  "value": "FFREF1"
                }
              ],
              "version": 2,
              "audit": {
                "createdBy": "dev test",
                "createdDateUtc": "2018-04-09T10:15:30",
                "lastModifiedBy": "dev test",
                "lastModifiedDateUtc": "2018-04-09T10:15:30"
              },
              "freightForwarderReference": "FFREF1",
              "bookingEvents": [
                {
                  "@type": "ConfirmAccepted",
                  "tenantContext": {
                    "globalParticipantId": 119,
                    "networkParticipantId": 119,
                    "companyId": 1000,
                    "userId": 100000,
                    "loginName": "devtest@inttra.com",
                    "firstName": "dev",
                    "surName": "test",
                    "shipper": false
                  },
                  "sourceBookingNoticeId": "1",
                  "created": "2018-04-09T10:15:30.000"
                }
              ],
                "dismissed": false,
                "exception": true
            }
       """
    }

    @Test
    fun `should find nothing by non existing unique id`() {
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
        val response = BookingNoticeFunctions.save(bookingNotices)
        val list = BookingNoticeFunctions.findByTrackingId(response.trackingId)
        val uniqueId = "non existings"

        //when
        assertThatThrownBy {
            BookingNoticeFunctions.findById(uniqueId)
        }.isInstanceOf(NotFound404Exception::class.java)

        //then
        assertThat(uniqueId).isNotEqualTo(list.first().uniqueId)
    }
}
