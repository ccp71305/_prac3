package com.inttra.mercury.cam.forecast;

import com.inttra.mercury.cam.HttpResponse;
import org.junit.Test;

import javax.ws.rs.client.Entity;

import static com.inttra.mercury.cam.TestUtil.executeRequest;
import static com.inttra.mercury.cam.TestUtil.prettify;
import static com.inttra.mercury.cam.TestUtil.readFile;
import static org.assertj.core.api.Assertions.assertThat;

public class ForecastValidationFunctionalTest extends ForecastTestFixture {

    @Test
    public void shouldValidateCustomer() throws Exception {
        // given
        String request = readFile("validation/post_invalid_customer_forecast_request.json", getClass());

        //when
        HttpResponse response = executeRequest(() -> resources.target("/forecasts").request()
                .header("Authorization", "Bearer TOKEN")
                .post(Entity.json(request)));

        //then
        assertThat(response.getStatus()).isEqualTo(400);
        assertThat(prettify(response.getBody())).contains("Provided customer does not exists");
    }
}
