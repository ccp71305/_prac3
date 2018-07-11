package bb.functions

import com.inttra.mercury.cam.supply.model.MultiSupply
import com.inttra.mercury.cam.supply.model.Supply
import io.restassured.RestAssured
import io.restassured.response.ValidatableResponse
import javax.ws.rs.core.HttpHeaders

object SupplyFunctions {

    fun save(supplies: MultiSupply): Array<Supply> {
        return RestAssured.given()
                .contentType("application/json")
                .header(HttpHeaders.AUTHORIZATION, userAccessToken)
                .body(supplies)
                .`when`()
                .post("/cam/supplies")
                .then()
                .extract().body().`as`(Array<Supply>::class.java)
    }

    fun findByWeekRange(yearAndWeekFrom: Int, yearAndWeekTo: Int): Array<Supply> {
        return RestAssured.given()
                .contentType("application/json")
                .header(HttpHeaders.AUTHORIZATION, userAccessToken)
                .param("from", yearAndWeekFrom)
                .param("to", yearAndWeekTo)
                .`when`()
                .get("/cam/supplies")
                .then()
                .extract().body().`as`(Array<Supply>::class.java)
    }

    fun deleteById(supplyId: String): Int {
        return RestAssured.given()
                .contentType("application/json")
                .header(HttpHeaders.AUTHORIZATION, userAccessToken)
                .`when`()
                .delete("/cam/supplies/$supplyId")
                .then()
                .extract().response().statusCode
    }

    fun updateById(supply: Supply, assertBlock: ValidatableResponse.() -> Unit = {}): Supply {
        val then = RestAssured.given()
                .contentType("application/json")
                .header(HttpHeaders.AUTHORIZATION, userAccessToken)
                .body(supply)
                .`when`()
                .put("/cam/supplies/${supply.uniqueId}")
                .then()
        then.apply(assertBlock)
        return then
                .extract().body().`as`(Supply::class.java)
    }
}