package com.inttra.mercury.cam.forecast;

import com.inttra.mercury.cam.HttpResponse;
import com.inttra.mercury.cam.forecast.model.Forecast;
import org.junit.Test;

import javax.ws.rs.client.Entity;
import javax.ws.rs.core.GenericType;
import java.util.List;

import static com.inttra.mercury.cam.TestUtil.executeRequest;
import static com.inttra.mercury.cam.TestUtil.fromJson;
import static com.inttra.mercury.cam.TestUtil.readFile;
import static com.inttra.mercury.cam.TestUtil.toJson;
import static org.assertj.core.api.Assertions.assertThat;

public class ForecastFunctionalTest extends ForecastTestFixture {

    @Test
    public void shouldStoreForecasts() throws Exception {
        // given
        String request = readFile("post_forecast_request.json", getClass());
        String expectedResponse = readFile("post_forecast_response.json", getClass());

        //when
        HttpResponse response = executeRequest(() -> resources.target("/forecasts").request()
                .header("Authorization", "Bearer TOKEN")
                .post(Entity.json(request)));

        //then
        assertThat(response.getStatus()).isEqualTo(200);

        List<Forecast> expected = fromJson(expectedResponse, new GenericType<List<Forecast>>() {
        });
        List<Forecast> actual = fromJson(response.getBody(), new GenericType<List<Forecast>>() {
        });

        actual = ignoreUniqueIds(actual);
        assertThat(toJson(actual)).isEqualTo(toJson(expected));
    }

    @Test
    public void shouldUpdateForecast() throws Exception {
        // given
        Forecast forecast = forecastDao.save(createForecast());
        String request = readFile("put_forecast_request.json", getClass());
        String expectedResponse = readFile("put_forecast_response.json", getClass());

        //when
        HttpResponse response = executeRequest(() -> resources.target("/forecasts").path(forecast.getUniqueId()).request()
                .header("Authorization", "Bearer TOKEN")
                .put(Entity.json(request)));

        //then
        assertThat(response.getStatus()).isEqualTo(200);

        Forecast expected = fromJson(expectedResponse, Forecast.class);
        Forecast actual = fromJson(response.getBody(), Forecast.class);

        actual = ignoreUniqueId(actual);
        assertThat(toJson(actual)).isEqualTo(toJson(expected));
    }

    @Test
    public void shouldRetrieveForecasts() throws Exception {
        //given
        Forecast forecast = forecastDao.save(createForecast());
        String expectedResponse = readFile("get_forecast_response.json", getClass());

        //when
        HttpResponse response = executeRequest(() -> resources.target("/forecasts")
                .queryParam("from", forecast.getYearAndWeek()).queryParam("to", forecast.getYearAndWeek()).request()
                .header("Authorization", "Bearer TOKEN")
                .get());

        //then
        assertThat(response.getStatus()).isEqualTo(200);

        List<Forecast> expected = fromJson(expectedResponse, new GenericType<List<Forecast>>() {
        });
        List<Forecast> actual = fromJson(response.getBody(), new GenericType<List<Forecast>>() {
        });

        actual = ignoreUniqueIds(actual);
        assertThat(toJson(actual)).isEqualTo(toJson(expected));
    }

    private List<Forecast> ignoreUniqueIds(List<Forecast> forecasts) {
        forecasts.forEach(f -> f.setUniqueId("$IGNORED$"));
        return forecasts;
    }

    private Forecast ignoreUniqueId(Forecast forecast) {
        forecast.setUniqueId("$IGNORED$");
        return forecast;
    }
}
