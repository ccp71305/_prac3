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
import org.glassfish.jersey.test.grizzly.GrizzlyWebTestContainerFactory;
import org.junit.Before;
import org.junit.Rule;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Optional;

import static java.util.Collections.emptyList;
import static java.util.Collections.singletonList;
import static java.util.Collections.singletonMap;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.mock;

public abstract class ForecastTestFixture {
    private static final Clock CLOCK = Clock.fixed(Instant.parse("2017-10-09T10:15:30.00Z"), ZoneOffset.UTC);

    static final int GLOBAL_PARTICIPANT_ID = 1;
    static final int CUSTOMER_PARTICIPANT_ID = 100;
    static final int COMPANY_ID = 123;

    protected ForecastDao forecastDaoMock = mock(ForecastDao.class);
    protected ContractDao contractDaoMock = mock(ContractDao.class);
    protected NetworkParticipantServiceClient networkParticipantClientMock = mock(NetworkParticipantServiceClient.class);
    protected GeographyClient geographyClientMock = mock(GeographyClient.class);
    protected CarrierServiceServiceClient carrierServiceClientMock = mock(CarrierServiceServiceClient.class);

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

    private void initGeographyData() {
        given(geographyClientMock.getLocationById(1)).willReturn(Optional.of(new Location(1, "New York", singletonList(LocationFunction.builder().functionCode(LocationFunction.Code.SEAPORT).build()), singletonList(LocationIdentifier.builder().type(Location.UNLOCODE).value("USNYC").build()))));
        given(geographyClientMock.getLocationById(2)).willReturn(Optional.of(new Location(2, "Ningbo Lishe International Apt", singletonList(LocationFunction.builder().functionCode(LocationFunction.Code.SEAPORT).build()), singletonList(LocationIdentifier.builder().type(Location.UNLOCODE).value("CNNGB").build()))));
    }

    private void initNetworkParticipantData() throws NetworkParticipantNotFoundException {
        given(networkParticipantClientMock.getGlobalParticipantId(COMPANY_ID)).willReturn(GLOBAL_PARTICIPANT_ID);
        given(networkParticipantClientMock.getNetworkParticipantById(CUSTOMER_PARTICIPANT_ID)).willReturn(Optional.of(new NetworkParticipant(CUSTOMER_PARTICIPANT_ID, "HAPAG-LLOYD", "companyid", GLOBAL_PARTICIPANT_ID)));
        given(networkParticipantClientMock.verifyConnectionBetweenParticipants(GLOBAL_PARTICIPANT_ID, "customer", singletonList(CUSTOMER_PARTICIPANT_ID))).willReturn(singletonMap(CUSTOMER_PARTICIPANT_ID, true));
        given(networkParticipantClientMock.getContainerTypes()).willReturn(singletonList(new ContainerType("42R1", 40, 8.5f, "40 Reefer", 1, "")));
    }

    protected Forecast createForecast() {
        Forecast forecast = new Forecast();
        forecast.setGlobalParticipantId(1);
        forecast.setDetails(new ForecastDetails(1, "cuname", new Seaport(1, "unlocode1", "portname1"), new Seaport(2, "unlocode2", "portname2"), "R2D2", "Hemisphere Cylinder",  "comments...", emptyList()));
        return forecast;
    }
}
