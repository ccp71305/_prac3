package bb.functions

import com.inttra.mercury.cam.forecast.model.Forecast
import com.inttra.mercury.cam.forecast.model.MultiForecast
import io.restassured.RestAssured
import javax.ws.rs.core.HttpHeaders

object ForecastFunctions {
    private val accessToken = "Bearer {{user_access_token}}"

    fun save(forecasts: MultiForecast) : Array<Forecast> {
        return RestAssured.given()
                .contentType("application/json")
                .header(HttpHeaders.AUTHORIZATION, accessToken)
                .body(forecasts)
                .`when`()
                .post("/cam/forecasts")
                .then()
                .extract().body().`as`(Array<Forecast>::class.java)
    }
}