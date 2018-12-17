package bb.functions

import io.restassured.RestAssured
import java.io.InputStream
import javax.ws.rs.core.HttpHeaders

object BookingNoticeReportFunctions {

    fun excel(dateUtc: String): InputStream {
        val extract = RestAssured.given()
                .contentType("application/json")
                .header(HttpHeaders.AUTHORIZATION, userAccessToken)
                .`when`()
                .get("/cam/booking-notices/report/excel?date=$dateUtc")
                .then().extract()
        if (extract.statusCode() == 200) {
            return extract.response().asInputStream()
        } else if (extract.statusCode() == 400) {
            throw BadRequest400Exception(extract.response().prettyPrint())
        } else if (extract.statusCode() == 404) {
            throw NotFound404Exception()
        }
        throw UnexpectedWebException()
    }
}