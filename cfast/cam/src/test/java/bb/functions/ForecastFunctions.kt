package bb.functions

import com.inttra.mercury.cam.forecast.model.Forecast
import com.inttra.mercury.cam.forecast.model.ForecastHeader
import com.inttra.mercury.cam.forecast.model.MultiForecast
import com.inttra.mercury.cam.forecast.service.MultiForecastSaveResult
import io.restassured.RestAssured
import io.restassured.response.ValidatableResponse
import javax.ws.rs.core.HttpHeaders

object ForecastFunctions {
    fun saveExtended(forecasts: MultiForecast): MultiForecastSaveResult {
        return RestAssured.given()
                .contentType("application/json")
                .header(HttpHeaders.AUTHORIZATION, userAccessToken)
                .body(forecasts)
                .`when`()
                .post("/cam/forecasts")
                .then()
                .extract().body().`as`(MultiForecastSaveResult::class.java)
    }

    fun save(forecasts: MultiForecast): Array<Forecast> {
        val result = saveExtended(forecasts)
        if (result.isHasGlobalErrors) {
            throw Exception(result.globalErrors.joinToString())
        }
        return result.results.map { result -> result.forecast }.toTypedArray()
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

    fun equivalent(forecastHeader: ForecastHeader,
                   yearAndWeekFrom: Int,
                   yearAndWeekTo: Int,
                   assertBlock: ValidatableResponse.() -> Unit = {}): Array<Forecast> {
        val then = RestAssured.given()
                .contentType("application/json")
                .header(HttpHeaders.AUTHORIZATION, userAccessToken)
                .body(forecastHeader)
                .queryParam("from", yearAndWeekFrom)
                .queryParam("to", yearAndWeekTo)
                .`when`()
                .post("/cam/forecasts/equivalent")
                .then()
        then.apply(assertBlock)
        return then.extract().body().`as`(Array<Forecast>::class.java)
    }

    fun find(yearAndWeekFrom: Int, yearAndWeekTo: Int, assertBlock: ValidatableResponse.() -> Unit = {}): Array<Forecast> {
        val then = RestAssured.given()
                .contentType("application/json")
                .header(HttpHeaders.AUTHORIZATION, userAccessToken)
                .queryParam("from", yearAndWeekFrom)
                .queryParam("to", yearAndWeekTo)
                .`when`()
                .get("/cam/forecasts")
                .then()
        then.apply(assertBlock)
        return then.extract().body().`as`(Array<Forecast>::class.java)
    }
}