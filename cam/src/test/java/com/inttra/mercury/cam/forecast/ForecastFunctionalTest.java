package com.inttra.mercury.cam.forecast;

import com.inttra.mercury.cam.HttpResponse;
import com.inttra.mercury.cam.core.model.YearAndWeek;
import com.inttra.mercury.cam.forecast.model.Forecast;
import org.junit.Test;

import javax.ws.rs.client.Entity;

import static com.inttra.mercury.cam.TestUtil.executeRequest;
import static com.inttra.mercury.cam.TestUtil.prettify;
import static com.inttra.mercury.cam.TestUtil.readFile;
import static java.util.Collections.singletonList;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.BDDMockito.given;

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
        assertThat(prettify(response.getBody())).isEqualTo(prettify(expectedResponse));
    }

    @Test
    public void shouldUpdateForecast() throws Exception {
        // given
        String request = readFile("put_forecast_request.json", getClass());
        String expectedResponse = readFile("put_forecast_response.json", getClass());

        //when
        HttpResponse response = executeRequest(() -> resources.target("/forecasts/42").request()
                .header("Authorization", "Bearer TOKEN")
                .put(Entity.json(request)));

        //then
        assertThat(response.getStatus()).isEqualTo(200);
        assertThat(prettify(response.getBody())).isEqualTo(prettify(expectedResponse));
    }

    @Test
    public void shouldRetrieveForecasts() throws Exception {
        //given
        String expectedResponse = readFile("get_forecast_response.json", getClass());

        Forecast forecast = createForecast();
        given(forecastDaoMock.findForecasts(GLOBAL_PARTICIPANT_ID, YearAndWeek.valueOf(201747), YearAndWeek.valueOf(201747)))
                .willReturn(singletonList(forecast));

        //when
        HttpResponse response = executeRequest(() -> resources.target("/forecasts")
                .queryParam("from", 201747).queryParam("to", 201747).request()
                .header("Authorization", "Bearer TOKEN")
                .get());

        //then
        assertThat(response.getStatus()).isEqualTo(200);
        assertThat(prettify(response.getBody())).isEqualTo(prettify(expectedResponse));
    }

}
