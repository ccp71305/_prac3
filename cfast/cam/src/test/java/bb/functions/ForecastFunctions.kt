package bb.functions

import com.inttra.mercury.cam.forecast.model.Forecast
import com.inttra.mercury.cam.forecast.model.MultiForecast
import io.restassured.RestAssured
import io.restassured.response.ValidatableResponse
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

    fun update(forecast: Forecast, assertBlock: ValidatableResponse.() -> Unit = {}) {
        val then = RestAssured.given()
                .contentType("application/json")
                .header(HttpHeaders.AUTHORIZATION, userAccessToken)
                .body(forecast)
                .`when`()
                .put("/cam/forecasts/${forecast.uniqueId}")
                .then()
        then.apply(assertBlock)
    }
}