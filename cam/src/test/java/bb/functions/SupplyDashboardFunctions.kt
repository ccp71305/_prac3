package bb.functions

import com.inttra.mercury.cam.core.model.RateType
import com.inttra.mercury.cam.dashboards.supply.model.SupplyDashboardExpansion
import io.restassured.RestAssured
import javax.ws.rs.core.HttpHeaders

object SupplyDashboardFunctions {

    fun getDashboardExpansion(week: Int, tradeLane: String, rateType: RateType, serviceId: Int): SupplyDashboardExpansion {
        return RestAssured.given()
                .contentType("application/json")
                .header(HttpHeaders.AUTHORIZATION, userAccessToken)
                .param("yearAndWeek", week)
                .param("tradeLane", tradeLane)
                .param("rateType", rateType.name)
                .param("serviceId", serviceId)
                .`when`()
                .get("/cam/supplies/dashboard/expansion")
                .then()
                .extract().body().`as`(SupplyDashboardExpansion::class.java)
    }
}