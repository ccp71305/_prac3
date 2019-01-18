package bb.functions

import com.inttra.mercury.cam.supply.model.MultiSupply
import com.inttra.mercury.cam.supply.model.Supply
import com.inttra.mercury.cam.supply.model.SupplyHeader
import com.inttra.mercury.cam.supply.service.MultiSupplySaveResult
import io.restassured.RestAssured
import io.restassured.response.ValidatableResponse
import javax.ws.rs.core.HttpHeaders

object SupplyFunctions {
    fun saveExtended(supplies: MultiSupply): MultiSupplySaveResult {
        return RestAssured.given()
                .contentType("application/json")
                .header(HttpHeaders.AUTHORIZATION, userAccessToken)
                .body(supplies)
                .`when`()
                .post("/cam/supplies")
                .then()
                .extract().body().`as`(MultiSupplySaveResult::class.java)
    }

    fun save(supplies: MultiSupply): Array<Supply> {
        return saveExtended(supplies).results
                .map { result -> result.supply }.toTypedArray()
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

    fun equivalent(supplyHeader: SupplyHeader,
                   yearAndWeekFrom: Int,
                   yearAndWeekTo: Int,
                   assertBlock: ValidatableResponse.() -> Unit = {}): Array<Supply> {
        val then = RestAssured.given()
                .contentType("application/json")
                .header(HttpHeaders.AUTHORIZATION, userAccessToken)
                .body(supplyHeader)
                .queryParam("from", yearAndWeekFrom)
                .queryParam("to", yearAndWeekTo)
                .`when`()
                .post("/cam/supplies/equivalent")
                .then()
        then.apply(assertBlock)
        return then.extract().body().`as`(Array<Supply>::class.java)
    }
}