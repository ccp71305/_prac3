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

    fun findByTrackingId(trackingId: String): Array<BookingNotice> {
        return RestAssured.given()
                .contentType("application/json")
                .header(HttpHeaders.AUTHORIZATION, accessToken)
                .`when`()
                .get("/cam/booking-notices/track/$trackingId")
                .then()
                .extract().body().`as`(Array<BookingNotice>::class.java)
    }

}