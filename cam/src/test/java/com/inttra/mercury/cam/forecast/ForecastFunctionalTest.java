package com.inttra.mercury.cam.forecast;

import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.cam.contract.persistence.ContractDao;
import com.inttra.mercury.cam.contract.service.ContractService;
import com.inttra.mercury.cam.core.exceptions.NetworkParticipantNotFoundException;
import com.inttra.mercury.cam.core.model.ContainerType;
import com.inttra.mercury.cam.core.model.Location;
import com.inttra.mercury.cam.core.model.LocationFunction;
import com.inttra.mercury.cam.core.model.NetworkParticipant;
import com.inttra.mercury.cam.core.service.AuditService;
import com.inttra.mercury.cam.core.service.ContainerTypeService;
import com.inttra.mercury.cam.core.service.external.CarrierServiceServiceClient;
import com.inttra.mercury.cam.core.service.external.GeographyClient;
import com.inttra.mercury.cam.core.service.external.NetworkParticipantServiceClient;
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

    private static final int GLOBAL_PARTICIPANT_ID = 1;
    private static final int CUSTOMER_PARTICIPANT_ID = 100;
    private static final int COMPANY_ID = 123;

    private ForecastDao forecastDaoMock = mock(ForecastDao.class);
    private ContractDao contractDaoMock = mock(ContractDao.class);
    private NetworkParticipantServiceClient networkParticipantClientMock = mock(NetworkParticipantServiceClient.class);
    private GeographyClient geographyClientMock = mock(GeographyClient.class);
    private CarrierServiceServiceClient carrierServiceClientMock = mock(CarrierServiceServiceClient.class);

    private AuditService auditService = new AuditService();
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
        given(forecastDaoMock.saveAll(any())).willAnswer(a -> a.getArgument(0));
    }

    @Test
    public void shouldStoreForecasts() throws Exception {
        // given
        initGeographyClient();
        initNetworkParticipantClient();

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
    public void shouldRetrieveForecasts() throws Exception {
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

    private String executeRequest(Supplier<String> supplier) throws Exception {
        try {
            return supplier.get();
        } catch (WebApplicationException e) {
            InputStreamReader inputStreamReader = new InputStreamReader(((ByteArrayInputStream) e.getResponse().getEntity()));
            IOUtils.readLines(inputStreamReader).forEach(System.out::println);
            throw new AssertionError(e.getMessage());
        }
    }

    private void initGeographyClient() {
        given(geographyClientMock.getLocationById(1)).willReturn(Optional.of(new Location(1, "port name 1", singletonList(LocationFunction.builder().functionCode(LocationFunction.Code.SEAPORT).build()), emptyList())));
        given(geographyClientMock.getLocationById(2)).willReturn(Optional.of(new Location(2, "port name 2", singletonList(LocationFunction.builder().functionCode(LocationFunction.Code.SEAPORT).build()), emptyList())));
    }

    private void initNetworkParticipantClient() throws NetworkParticipantNotFoundException {
        given(networkParticipantClientMock.getGlobalParticipantId(COMPANY_ID)).willReturn(GLOBAL_PARTICIPANT_ID);
        given(networkParticipantClientMock.getNetworkParticipantById(CUSTOMER_PARTICIPANT_ID)).willReturn(Optional.of(new NetworkParticipant(CUSTOMER_PARTICIPANT_ID, "customername", "companyid", GLOBAL_PARTICIPANT_ID)));
        given(networkParticipantClientMock.verifyConnectionBetweenParticipants(GLOBAL_PARTICIPANT_ID, "customer", singletonList(CUSTOMER_PARTICIPANT_ID))).willReturn(singletonMap(CUSTOMER_PARTICIPANT_ID, true));
        given(networkParticipantClientMock.getContainerTypes()).willReturn(singletonList(new ContainerType("42R1", 5, 0, "", 0, "")));
    }
}
