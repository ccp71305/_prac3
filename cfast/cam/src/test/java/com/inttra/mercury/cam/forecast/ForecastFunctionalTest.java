package com.inttra.mercury.cam.forecast;

import com.fasterxml.jackson.core.type.TypeReference;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.cam.HttpResponse;
import com.inttra.mercury.cam.TestDataContext;
import com.inttra.mercury.cam.contract.model.Contract;
import com.inttra.mercury.cam.core.SocketUtils;
import com.inttra.mercury.cam.core.model.Audit;
import com.inttra.mercury.cam.core.model.RateType;
import com.inttra.mercury.cam.customer.model.Address;
import com.inttra.mercury.cam.customer.model.Customer;
import com.inttra.mercury.cam.customer.service.CustomerService;
import com.inttra.mercury.cam.excel.ImportResult;
import com.inttra.mercury.cam.forecast.model.Forecast;
import com.inttra.mercury.cam.forecast.resources.ForecastResource;
import io.dropwizard.auth.AuthValueFactoryProvider;
import io.dropwizard.auth.oauth.OAuthCredentialAuthFilter;
import io.dropwizard.testing.junit.ResourceTestRule;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;

import javax.ws.rs.client.Entity;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import static com.inttra.mercury.cam.CarrierServiceResourceStubs.CMA_PARTICIPANT_ID;
import static com.inttra.mercury.cam.CarrierServiceResourceStubs.MAERSK_SERVICE_ID;
import static com.inttra.mercury.cam.CarrierServiceResourceStubs.MAERSK_SERVICE_NAME;
import static com.inttra.mercury.cam.NetworkParticipantResourceStubs.CUSTOMER_1_NAME;
import static com.inttra.mercury.cam.NetworkParticipantResourceStubs.GLOBAL_PARTICIPANT_ID;
import static com.inttra.mercury.cam.TestUtil.executeRequest;
import static com.inttra.mercury.cam.TestUtil.fromJson;
import static com.inttra.mercury.cam.TestUtil.readFile;
import static com.inttra.mercury.cam.TestUtil.toJson;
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

        List<Forecast> actual = fromJson(response.getBody(), new TypeReference<List<Forecast>>() {
        });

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

    @Test
    public void shouldSuccessfullyImportForecasts() throws Exception {
        contractDao.save(createCmaContract());

        String request = readFile("import/import_forecasts_excel_data.json", getClass());
        String expectedResponse = readFile("import/import_forecasts_response.json", getClass());

        //when
        HttpResponse response = executeRequest(() -> resources.target("/forecasts/import").request()
                .header("Authorization", "Bearer TOKEN")
                .post(Entity.json(request)));

        //then
        assertThat(response.getStatus()).isEqualTo(200);

        ImportResult actual = fromJson(response.getBody(), ImportResult.class);

        assertThat(toJson(actual)).isEqualTo(expectedResponse);

        List<Forecast> actualForecasts = forecastDao.findAll();
        assertThat(actualForecasts).hasSize(10);

        List<Forecast> customer1Forecasts = actualForecasts.stream()
                .filter(f -> f.getDetails().getCustomerKey().equals(CUSTOMER_1_KEY))
                .sorted(Comparator.comparingInt(Forecast::getYearAndWeek))
                .collect(Collectors.toList());
        List<Forecast> customer2Forecasts = actualForecasts.stream()
                .filter(f -> f.getDetails().getCustomerKey().equals(CUSTOMER_2_KEY))
                .sorted(Comparator.comparingInt(Forecast::getYearAndWeek))
                .collect(Collectors.toList());

        assertThat(customer1Forecasts).hasSize(5);
        assertThat(customer2Forecasts).hasSize(5);

        assertThat(customer2Forecasts.get(0).getYearAndWeek()).isEqualTo(201743);
        assertThat(customer2Forecasts.get(0).getQuantity()).isEqualTo(5);
        assertThat(customer2Forecasts.get(0).getGlobalParticipantId()).isEqualTo(GLOBAL_PARTICIPANT_ID);

        assertThat(customer2Forecasts.get(0).getDetails().getCustomerKey()).isEqualTo(CUSTOMER_2_KEY);
        assertThat(customer2Forecasts.get(0).getDetails().getCustomerName()).isEqualTo(CUSTOMER_2_NAME);
        assertThat(customer2Forecasts.get(0).getDetails().getAllocationPreferences()).hasSize(3);
        assertThat(customer2Forecasts.get(0).getDetails().getAllocationPreferences().get(0).getRateType()).isEqualTo(RateType.NAC);
        assertThat(customer2Forecasts.get(0).getDetails().getAllocationPreferences().get(1).getRateType()).isEqualTo(RateType.FAK);
        assertThat(customer2Forecasts.get(0).getDetails().getAllocationPreferences().get(1).getServiceId()).isEqualTo(MAERSK_SERVICE_ID);
        assertThat(customer2Forecasts.get(0).getDetails().getAllocationPreferences().get(1).getServiceName()).isEqualTo(MAERSK_SERVICE_NAME);

        String expectedContractId = Contract
                .constructPrimaryKey(GLOBAL_PARTICIPANT_ID, "123456789111111",
                        LocalDate.of(2017, 10, 5),
                        LocalDate.of(2018, 10, 6));

        assertThat(customer2Forecasts.get(0).getDetails().getAllocationPreferences().get(0).getContractId())
                .isEqualTo(expectedContractId);
    }

    @Test
    public void shouldNotImportForecastsIfValidationFailed() throws Exception {
        String request = readFile("import/import_invalid_forecasts.json", getClass());
        String expectedResponse = readFile("import/import_forecasts_validation_failed_response.json", getClass());

        //when
        HttpResponse response = executeRequest(() -> resources.target("/forecasts/import").request()
                .header("Authorization", "Bearer TOKEN")
                .post(Entity.json(request)));

        //then
        assertThat(response.getStatus()).isEqualTo(422);

        ImportResult actual = fromJson(response.getBody(), ImportResult.class);

        assertThat(toJson(actual)).isEqualTo(expectedResponse);
        assertThat(forecastDao.findAll()).isEmpty();
    }

    @Test
    public void shouldSkipEmptyLinesAndFailPortsAreSame() throws Exception {
        contractDao.save(createCmaContract());

        String request = readFile("import/import_forecast_empty_line_data.json", getClass());
        String expectedResponse = readFile("import/import_forecast_empty_line_response.json", getClass());

        //when
        HttpResponse response = executeRequest(() -> resources.target("/forecasts/import").request()
                .header("Authorization", "Bearer TOKEN")
                .post(Entity.json(request)));

        //then
        assertThat(response.getStatus()).isEqualTo(422);

        ImportResult actual = fromJson(response.getBody(), ImportResult.class);

        assertThat(toJson(actual)).isEqualTo(expectedResponse);
        assertThat(forecastDao.findAll()).isEmpty();
    }


    private Contract createCmaContract() {
        Contract contract = new Contract();
        contract.setGlobalParticipantId(GLOBAL_PARTICIPANT_ID);
        contract.setCarrierParticipantId(CMA_PARTICIPANT_ID);
        contract.setContractNumber("123456789111111");
        contract.setEffectiveFrom(LocalDate.of(2017, 10, 5));
        contract.setEffectiveUntil(LocalDate.of(2018, 10, 6));

        contract.setUniqueId(contract.constructPrimaryKey());
        return contract;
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
