package bb.functions

import com.inttra.mercury.cam.bookingnotice.model.BookingNotice
import com.inttra.mercury.cam.bookingnotice.model.BookingNoticeResponse
import com.inttra.mercury.cam.bookingnotice.persistence.PaginatedResult
import com.inttra.mercury.cam.bookingnotice.service.exception.BookingNoticeExceptionEntry
import io.restassured.RestAssured
import io.restassured.response.ValidatableResponse
import javax.ws.rs.core.HttpHeaders

object BookingNoticeFunctions {

    fun save(bookingNotices: Array<BookingNotice>, sync: Boolean = true,
             assertBlock: ValidatableResponse.() -> Unit = {}): BookingNoticeResponse {
        val then = RestAssured.given()
                .contentType("application/json")
                .header(HttpHeaders.AUTHORIZATION, userAccessToken)
                .body(bookingNotices)
                .`when`()
                .post("/cam/booking-notices?sync=$sync")
                .then()
        then.apply(assertBlock)
        return then.extract().body().`as`(BookingNoticeResponse::class.java)
    }

    fun findById(uniqueId: String): BookingNotice {
        val extract = RestAssured.given()
                .contentType("application/json")
                .header(HttpHeaders.AUTHORIZATION, userAccessToken)
                .`when`()
                .get("/cam/booking-notices/id/$uniqueId")
                .then().extract()
        if (extract.statusCode() == 200) {
            return extract.body().`as`(BookingNotice::class.java)
        } else if (extract.statusCode() == 404) {
            throw NotFound404Exception()
        }
        throw UnexpectedWebException()
    }

    fun findByTrackingId(trackingId: String): Array<BookingNotice> {
        return RestAssured.given()
                .contentType("application/json")
                .header(HttpHeaders.AUTHORIZATION, userAccessToken)
                .`when`()
                .get("/cam/booking-notices/track/$trackingId")
                .then()
                .extract().body().`as`(Array<BookingNotice>::class.java)
    }

    fun findByDateRange(dateFrom: String, dateTo: String): Array<BookingNotice> {
        val extract = RestAssured.given()
                .contentType("application/json")
                .header(HttpHeaders.AUTHORIZATION, userAccessToken)
                .`when`()
                .get("/cam/booking-notices/date?from=$dateFrom&to=$dateTo")
                .then()
                .extract()
        if (extract.statusCode() == 200) {
            return extract.body().`as`(Array<BookingNotice>::class.java)
        } else if (extract.statusCode() == 400) {
            throw BadRequest400Exception(extract.response().prettyPrint())
        }
        throw UnexpectedWebException("Status code" + extract.statusCode())
    }

    fun findByFFRefId(ffRef: String): Array<BookingNotice> {
        return RestAssured.given()
                .contentType("application/json")
                .header(HttpHeaders.AUTHORIZATION, userAccessToken)
                .`when`()
                .get("/cam/booking-notices/ffref/$ffRef")
                .then()
                .extract().body().`as`(Array<BookingNotice>::class.java)
    }

    fun findExceptions(from: String, to: String, pageSize: Int? = null, pageCursor: String? = null): PaginatedResult<List<BookingNoticeExceptionEntry>> {
        val request = RestAssured.given()
                .contentType("application/json")
                .header(HttpHeaders.AUTHORIZATION, userAccessToken)
                .`when`()
                .queryParam("from", from)
                .queryParam("to", to)
        if (pageSize != null) {
            request.queryParam("size", pageSize)
        }
        if (pageCursor != null) {
            request.queryParam("cursor", pageCursor)
        }

        return request
                .get("/cam/booking-notices/exceptions")
                .then()
                .extract().body().`as`(BookingNoticeExceptionsResult::class.java)
    }

    fun dismiss(uniqueId: String) {
        RestAssured.given()
                .contentType("application/json")
                .header(HttpHeaders.AUTHORIZATION, userAccessToken)
                .`when`()
                .put("/cam/booking-notices/exceptions/$uniqueId/dismiss")
                .then().assertThat().statusCode(200)
    }
}