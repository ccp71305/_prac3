package com.inttra.mercury.cam.forecast;

import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.cam.contract.persistence.ContractDao;
import com.inttra.mercury.cam.contract.service.ContractService;
import com.inttra.mercury.cam.core.exceptions.NetworkParticipantNotFoundException;
import com.inttra.mercury.cam.core.model.ContainerType;
import com.inttra.mercury.cam.core.model.Location;
import com.inttra.mercury.cam.core.model.LocationFunction;
import com.inttra.mercury.cam.core.model.LocationIdentifier;
import com.inttra.mercury.cam.core.model.NetworkParticipant;
import com.inttra.mercury.cam.core.model.Seaport;
import com.inttra.mercury.cam.core.model.YearAndWeek;
import com.inttra.mercury.cam.core.service.AuditService;
import com.inttra.mercury.cam.core.service.ContainerTypeService;
import com.inttra.mercury.cam.core.service.external.CarrierServiceServiceClient;
import com.inttra.mercury.cam.core.service.external.GeographyClient;
import com.inttra.mercury.cam.core.service.external.NetworkParticipantServiceClient;
import com.inttra.mercury.cam.forecast.model.Forecast;
import com.inttra.mercury.cam.forecast.model.ForecastDetails;
import com.inttra.mercury.cam.forecast.persistence.ForecastDao;
import com.inttra.mercury.cam.forecast.resources.ForecastResource;
import com.inttra.mercury.cam.forecast.service.ForecastEnricher;
import com.inttra.mercury.cam.forecast.service.ForecastExternalDataReceiver;
import com.inttra.mercury.cam.forecast.service.ForecastExternalDataValidator;
import com.inttra.mercury.cam.forecast.service.ForecastService;
import io.dropwizard.auth.AuthValueFactoryProvider;
import io.dropwizard.auth.oauth.OAuthCredentialAuthFilter;
import io.dropwizard.testing.junit.ResourceTestRule;
import org.apache.commons.io.IOUtils;
import org.glassfish.jersey.test.grizzly.GrizzlyWebTestContainerFactory;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;

import javax.ws.rs.WebApplicationException;
import javax.ws.rs.client.Entity;
import java.io.ByteArrayInputStream;
import java.io.InputStreamReader;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Optional;
import java.util.function.Supplier;

import static com.inttra.mercury.cam.TestUtil.prettify;
import static com.inttra.mercury.cam.TestUtil.readFile;
import static java.util.Collections.emptyList;
import static java.util.Collections.singletonList;
import static java.util.Collections.singletonMap;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.mock;

public class ForecastFunctionalTest {
    private static final Clock CLOCK = Clock.fixed(Instant.parse("2017-10-09T10:15:30.00Z"), ZoneOffset.UTC);

    private static final int GLOBAL_PARTICIPANT_ID = 1;
    private static final int CUSTOMER_PARTICIPANT_ID = 100;
    private static final int COMPANY_ID = 123;

    private ForecastDao forecastDaoMock = mock(ForecastDao.class);
    private ContractDao contractDaoMock = mock(ContractDao.class);
    private NetworkParticipantServiceClient networkParticipantClientMock = mock(NetworkParticipantServiceClient.class);
    private GeographyClient geographyClientMock = mock(GeographyClient.class);
    private CarrierServiceServiceClient carrierServiceClientMock = mock(CarrierServiceServiceClient.class);

    private AuditService auditService = new AuditService(CLOCK);
    private ContainerTypeService containerTypeService = new ContainerTypeService(networkParticipantClientMock);
    private ContractService contractService = new ContractService(contractDaoMock, auditService, networkParticipantClientMock);
    private ForecastExternalDataReceiver externalDataReceiver = new ForecastExternalDataReceiver(geographyClientMock, networkParticipantClientMock, contractService, containerTypeService);
    private ForecastExternalDataValidator forecastExternalDataValidator = new ForecastExternalDataValidator(carrierServiceClientMock);
    private ForecastEnricher forecastEnricher = new ForecastEnricher();
    private ForecastService forecastService = new ForecastService(forecastDaoMock, auditService, networkParticipantClientMock, externalDataReceiver, forecastExternalDataValidator, forecastEnricher);

    @Rule
    public final ResourceTestRule resources = ResourceTestRule.builder()
            .setTestContainerFactory(new GrizzlyWebTestContainerFactory())
            .addProvider(new AuthValueFactoryProvider.Binder<>(User.class))
            .addProvider(new OAuthCredentialAuthFilter.Builder<User>()
                    .setAuthenticator(credentials -> {
                        User user = new User();
                        user.setCompanyId(COMPANY_ID);
                        return Optional.of(user);
                    })
                    .setPrefix("Bearer")
                    .buildAuthFilter())
            .addResource(new ForecastResource(forecastService))
            .build();

    @Before
    public void setUp() throws Exception {
        initGeographyData();
        initNetworkParticipantData();

        given(forecastDaoMock.save(any())).willAnswer(a -> a.getArgument(0));
        given(forecastDaoMock.saveAll(any())).willAnswer(a -> a.getArgument(0));
    }

    @Test
    public void shouldStoreForecasts() throws Exception {
        // given
        String request = readFile("post_forecast_request.json", getClass());
        String expectedResponse = readFile("post_forecast_response.json", getClass());

        //when
        String response = executeRequest(() -> resources.target("/forecasts").request()
                .header("Authorization", "Bearer TOKEN")
                .post(Entity.json(request), String.class));

        //then
        assertThat(prettify(response)).isEqualTo(prettify(expectedResponse));
    }

    @Test
    public void shouldUpdateForecast() throws Exception {
        // given
        String request = readFile("put_forecast_request.json", getClass());
        String expectedResponse = readFile("put_forecast_response.json", getClass());

        //when
        String response = executeRequest(() -> resources.target("/forecasts/42").request()
                .header("Authorization", "Bearer TOKEN")
                .put(Entity.json(request), String.class));

        //then
        assertThat(prettify(response)).isEqualTo(prettify(expectedResponse));
    }

    @Test
    public void shouldRetrieveForecasts() throws Exception {
        //given
        String expectedResponse = readFile("get_forecast_response.json", getClass());

        Forecast forecast = createForecast();
        given(forecastDaoMock.findForecasts(GLOBAL_PARTICIPANT_ID, YearAndWeek.valueOf(201747), YearAndWeek.valueOf(201747)))
                .willReturn(singletonList(forecast));

        //when
        String response = executeRequest(() -> resources.target("/forecasts")
                .queryParam("from", 201747).queryParam("to", 201747).request()
                .header("Authorization", "Bearer TOKEN")
                .get(String.class));

        //then
        assertThat(prettify(response)).isEqualTo(prettify(expectedResponse));
    }

    private String executeRequest(Supplier<String> supplier) throws Exception {
        try {
            return supplier.get();
        } catch (WebApplicationException e) {
            InputStreamReader inputStreamReader = new InputStreamReader(((ByteArrayInputStream) e.getResponse().getEntity()));
            IOUtils.readLines(inputStreamReader).forEach(System.out::println);
            throw new AssertionError(e.getMessage());
        }
    }

    private void initGeographyData() {
        given(geographyClientMock.getLocationById(1)).willReturn(Optional.of(new Location(1, "New York", singletonList(LocationFunction.builder().functionCode(LocationFunction.Code.SEAPORT).build()), singletonList(LocationIdentifier.builder().type(Location.UNLOCODE).value("USNYC").build()))));
        given(geographyClientMock.getLocationById(2)).willReturn(Optional.of(new Location(2, "Ningbo Lishe International Apt", singletonList(LocationFunction.builder().functionCode(LocationFunction.Code.SEAPORT).build()), singletonList(LocationIdentifier.builder().type(Location.UNLOCODE).value("CNNGB").build()))));
    }

    private void initNetworkParticipantData() throws NetworkParticipantNotFoundException {
        given(networkParticipantClientMock.getGlobalParticipantId(COMPANY_ID)).willReturn(GLOBAL_PARTICIPANT_ID);
        given(networkParticipantClientMock.getNetworkParticipantById(CUSTOMER_PARTICIPANT_ID)).willReturn(Optional.of(new NetworkParticipant(CUSTOMER_PARTICIPANT_ID, "HAPAG-LLOYD", "companyid", GLOBAL_PARTICIPANT_ID)));
        given(networkParticipantClientMock.verifyConnectionBetweenParticipants(GLOBAL_PARTICIPANT_ID, "customer", singletonList(CUSTOMER_PARTICIPANT_ID))).willReturn(singletonMap(CUSTOMER_PARTICIPANT_ID, true));
        given(networkParticipantClientMock.getContainerTypes()).willReturn(singletonList(new ContainerType("42R1", 5, 0, "", 0, "")));
    }

    private Forecast createForecast() {
        Forecast forecast = new Forecast();
        forecast.setGlobalParticipantId(1);
        forecast.setDetails(new ForecastDetails(1, "cuname", new Seaport(1, "unlocode1", "portname1"), new Seaport(2, "unlocode2", "portname2"), "R2D2", "comments...", emptyList()));
        return forecast;
    }
}
