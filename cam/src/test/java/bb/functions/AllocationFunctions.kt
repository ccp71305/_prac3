package bb.functions

import com.inttra.mercury.cam.allocation.model.Allocation
import com.inttra.mercury.cam.allocation.model.AllocationDetails
import com.inttra.mercury.cam.forecast.model.Forecast
import com.inttra.mercury.cam.supply.model.Supply
import io.restassured.RestAssured
import javax.ws.rs.core.HttpHeaders

object AllocationFunctions {
    private val accessToken = "Bearer {{user_access_token}}"

    fun allocate(forecast: Forecast, supply: Supply, teuQuantity: Int) : Allocation {
        val allocations = RestAssured.given()
                .contentType("application/json")
                .header(HttpHeaders.AUTHORIZATION, accessToken)
                .param("forecastId", forecast.getUniqueId())
                .param("supplyId", supply.getUniqueId())
                .param("quantity", teuQuantity)
                .`when`()
                .put("/cam/allocations/allocate-teu")
                .then()
                .extract().body().`as`(Array<Allocation>::class.java)
        return allocations
                .filter { allocation -> allocation.forecastId == forecast.uniqueId
                        && allocation.supplyId == supply.uniqueId  }
                .first()
    }

    fun findByDateRange(yearAndWeekFrom: Int, yearAndWeekTo: Int) : Array<AllocationDetails> {
        return RestAssured.given()
                .contentType("application/json")
                .header(HttpHeaders.AUTHORIZATION, accessToken)
                .param("from", yearAndWeekFrom)
                .param("to", yearAndWeekTo)
                .`when`()
                .get("/cam/allocations")
                .then()
                .extract().body().`as`(Array<AllocationDetails>::class.java)
    }
}