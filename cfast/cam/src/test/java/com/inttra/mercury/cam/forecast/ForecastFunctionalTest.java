package com.inttra.mercury.cam.forecast;

import com.fasterxml.jackson.core.type.TypeReference;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.cam.HttpResponse;
import com.inttra.mercury.cam.TestDataContext;
import com.inttra.mercury.cam.core.SocketUtils;
import com.inttra.mercury.cam.core.model.Audit;
import com.inttra.mercury.cam.customer.model.Address;
import com.inttra.mercury.cam.customer.model.Customer;
import com.inttra.mercury.cam.customer.service.CustomerService;
import com.inttra.mercury.cam.forecast.model.Forecast;
import com.inttra.mercury.cam.forecast.resources.ForecastResource;
import com.inttra.mercury.cam.forecast.service.ForecastSaveResult;
import com.inttra.mercury.cam.forecast.service.MultiForecastSaveResult;
import io.dropwizard.auth.AuthValueFactoryProvider;
import io.dropwizard.auth.oauth.OAuthCredentialAuthFilter;
import io.dropwizard.testing.junit.ResourceTestRule;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;

import javax.ws.rs.client.Entity;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import static com.inttra.mercury.cam.NetworkParticipantResourceStubs.CUSTOMER_1_NAME;
import static com.inttra.mercury.cam.TestUtil.executeRequest;
import static com.inttra.mercury.cam.TestUtil.fromJson;
import static com.inttra.mercury.cam.TestUtil.readFile;
import static com.inttra.mercury.cam.TestUtil.toJson;
import static java.util.stream.Collectors.toList;
import static org.assertj.core.api.Assertions.assertThat;

public class ForecastFunctionalTest extends TestDataContext {

    @Rule
    public final ResourceTestRule resources = ResourceTestRule.builder()
            .setTestContainerFactory(SocketUtils.createTestContainerFactory())
            .addProvider(new AuthValueFactoryProvider.Binder<>(User.class))
            .addProvider(new OAuthCredentialAuthFilter.Builder<User>()
                    .setAuthenticator(credentials -> Optional.of(user))
                    .setPrefix("Bearer")
                    .buildAuthFilter())
            .addResource(injector.getInstance(ForecastResource.class))
            .build();

    @Before
    public void setUp() throws Exception {
        super.setUp();
        setUpCustomer();
    }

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

        MultiForecastSaveResult multiForecastSaveResult = fromJson(response.getBody(), MultiForecastSaveResult.class);
        List<Forecast> actual = multiForecastSaveResult.getResults().stream()
                .map(ForecastSaveResult::getForecast).collect(toList());

        actual = ignoreUniqueIds(actual);
        assertThat(toJson(actual)).isEqualTo(expectedResponse);
    }

    @Test
    public void shouldUpdateForecast() throws Exception {
        // given
        Forecast forecast = createForecast();
        forecast.setAudit(new Audit(user.getLoginName(), LocalDateTime.now(clock), user.getLoginName(), LocalDateTime.now(clock)));
        forecastDao.save(forecast);
        String request = readFile("put_forecast_request.json", getClass());
        String expectedResponse = readFile("put_forecast_response.json", getClass());
        clock.offset(Duration.ofDays(1));

        //when
        HttpResponse response = executeRequest(() -> resources.target("/forecasts")
                .path(forecast.getUniqueId()).request()
                .header("Authorization", "Bearer TOKEN")
                .put(Entity.json(request)));

        //then
        assertThat(response.getStatus()).isEqualTo(200);

        Forecast actual = fromJson(response.getBody(), Forecast.class);

        actual = ignoreUniqueId(actual);
        assertThat(toJson(actual)).isEqualTo(expectedResponse);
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

        List<Forecast> actual = fromJson(response.getBody(), new TypeReference<List<Forecast>>() {
        });

        actual = ignoreUniqueIds(actual);
        assertThat(toJson(actual)).isEqualTo(expectedResponse);
    }

    private List<Forecast> ignoreUniqueIds(List<Forecast> forecasts) {
        forecasts.forEach(f -> f.setUniqueId("$IGNORED$"));
        return forecasts;
    }

    private Forecast ignoreUniqueId(Forecast forecast) {
        forecast.setUniqueId("$IGNORED$");
        return forecast;
    }

    private void setUpCustomer() {
        CustomerService customerService = injector.getInstance(CustomerService.class);
        customerService.addCustomer(Customer.builder()
                .customerKey(CUSTOMER_1_KEY)
                .name(CUSTOMER_1_NAME)
                .alias("my_customer_1")
                .address(Address.builder().build())
                .build());

        customerService.addCustomer(Customer.builder()
                .customerKey(CUSTOMER_2_KEY)
                .name(CUSTOMER_2_NAME)
                .alias("my_customer_2")
                .address(Address.builder().build())
                .build());
    }
}
