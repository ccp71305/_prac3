package bb.functions

import com.inttra.mercury.cam.core.model.Geography
import io.restassured.RestAssured
import javax.ws.rs.core.HttpHeaders


object GeographyFunctions {

    fun findByUnloc(unloc: String): Array<Geography> {
        return RestAssured.given()
                .contentType("application/json")
                .header(HttpHeaders.AUTHORIZATION, userAccessToken)
                .`when`()
                .get("/network/reference/geography/$unloc")
                .`as`(Array<Geography>::class.java)
    }
}