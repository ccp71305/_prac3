package bb.functions

import com.inttra.mercury.cam.supply.model.MultiSupply
import com.inttra.mercury.cam.supply.model.Supply
import io.restassured.RestAssured
import javax.ws.rs.core.HttpHeaders

object SupplyFunctions {
    private val accessToken = "Bearer {{user_access_token}}"

    fun save(supplies: MultiSupply) : Array<Supply> {
        return RestAssured.given()
                .contentType("application/json")
                .header(HttpHeaders.AUTHORIZATION, accessToken)
                .body(supplies)
                .`when`()
                .post("/cam/supplies")
                .then()
                .extract().body().`as`(Array<Supply>::class.java)
    }

    fun findByDateRange(yearAndWeekFrom: Int, yearAndWeekTo: Int) : Array<Supply> {
        return RestAssured.given()
                .contentType("application/json")
                .header(HttpHeaders.AUTHORIZATION, accessToken)
                .param("from", yearAndWeekFrom)
                .param("to", yearAndWeekTo)
                .`when`()
                .get("/cam/supplies")
                .then()
                .extract().body().`as`(Array<Supply>::class.java)
    }
}