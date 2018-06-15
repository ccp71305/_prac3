package bb.functions

import com.inttra.mercury.cam.bookingnotice.model.BookingNotice
import com.inttra.mercury.cam.bookingnotice.model.BookingNoticeResponse
import io.restassured.RestAssured
import javax.ws.rs.core.HttpHeaders

object BookingNoticeFunctions {
    private val accessToken = "Bearer {{user_access_token}}"

    fun submit(bookingNotices: Array<BookingNotice>, sync: Boolean = true): BookingNoticeResponse {
        return RestAssured.given()
                .contentType("application/json")
                .header(HttpHeaders.AUTHORIZATION, accessToken)
                .body(bookingNotices)
                .`when`()
                .post("/cam/booking-notices?sync=$sync")
                .then()
                .extract().body().`as`(BookingNoticeResponse::class.java)
    }

    fun findById(uniqueId: String): BookingNotice {
        val extract = RestAssured.given()
                .contentType("application/json")
                .header(HttpHeaders.AUTHORIZATION, accessToken)
                .`when`()
                .get("/cam/booking-notices/id/$uniqueId")
                .then().extract()
        if (extract.statusCode() == 200) {
            return extract.body().`as`(BookingNotice::class.java)
        } else if (extract.statusCode() == 404) {
            throw NotFound404Exception()
        }
        throw UnexpectedWebException();
    }

    fun findByTrackingId(trackingId: String): Array<BookingNotice> {
        return RestAssured.given()
                .contentType("application/json")
                .header(HttpHeaders.AUTHORIZATION, accessToken)
                .`when`()
                .get("/cam/booking-notices/track/$trackingId")
                .then()
                .extract().body().`as`(Array<BookingNotice>::class.java)
    }

    fun findByDateRange(dateFrom: String, dateTo: String): Array<BookingNotice> {
        val extract = RestAssured.given()
                .contentType("application/json")
                .header(HttpHeaders.AUTHORIZATION, accessToken)
                .`when`()
                .get("/cam/booking-notices/date?from=$dateFrom&to=$dateTo")
                .then()
                .extract()
        if (extract.statusCode() == 200) {
            return extract.body().`as`(Array<BookingNotice>::class.java)
        } else if (extract.statusCode() == 400) {
            throw BadRequest400Exception(extract.response().prettyPrint())
        }
        throw UnexpectedWebException()
    }

    fun findByFFRefId(ffRef: String): Array<BookingNotice> {
        return RestAssured.given()
                .contentType("application/json")
                .header(HttpHeaders.AUTHORIZATION, accessToken)
                .`when`()
                .get("/cam/booking-notices/ffref/$ffRef")
                .then()
                .extract().body().`as`(Array<BookingNotice>::class.java)
    }
}