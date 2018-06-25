package bb.functions

import com.inttra.mercury.cam.forecast.model.Forecast
import com.inttra.mercury.cam.forecast.model.MultiForecast
import io.restassured.RestAssured
import javax.ws.rs.core.HttpHeaders

object ForecastFunctions {

    fun save(forecasts: MultiForecast) : Array<Forecast> {
        return RestAssured.given()
                .contentType("application/json")
                .header(HttpHeaders.AUTHORIZATION, userAccessToken)
                .body(forecasts)
                .`when`()
                .post("/cam/forecasts")
                .then()
                .extract().body().`as`(Array<Forecast>::class.java)
    }
}