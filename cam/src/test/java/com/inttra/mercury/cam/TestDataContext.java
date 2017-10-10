package com.inttra.mercury.cam;

import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.cam.contract.model.Contract;
import com.inttra.mercury.cam.contract.persistence.ContractDao;
import com.inttra.mercury.cam.core.exceptions.NetworkParticipantNotFoundException;
import com.inttra.mercury.cam.core.model.CarrierService;
import com.inttra.mercury.cam.core.model.CarrierServicePort;
import com.inttra.mercury.cam.core.model.ContainerType;
import com.inttra.mercury.cam.core.model.Location;
import com.inttra.mercury.cam.core.model.LocationFunction;
import com.inttra.mercury.cam.core.model.LocationIdentifier;
import com.inttra.mercury.cam.core.model.NetworkParticipant;
import com.inttra.mercury.cam.core.model.Seaport;
import com.inttra.mercury.cam.core.service.external.CarrierServiceServiceClient;
import com.inttra.mercury.cam.core.service.external.GeographyClient;
import com.inttra.mercury.cam.core.service.external.NetworkParticipantServiceClient;
import com.inttra.mercury.cam.forecast.model.Forecast;
import com.inttra.mercury.cam.forecast.model.ForecastDetails;
import com.inttra.mercury.cam.forecast.persistence.ForecastDao;
import com.inttra.mercury.cam.supply.persistence.SupplyDao;
import org.junit.Before;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Optional;

import static java.util.Arrays.asList;
import static java.util.Collections.emptyList;
import static java.util.Collections.singletonList;
import static java.util.Collections.singletonMap;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.mock;

public abstract class TestDataContext {

    protected static final Clock CLOCK = Clock.fixed(Instant.parse("2017-10-09T10:15:30.00Z"), ZoneOffset.UTC);

    protected static final int GLOBAL_PARTICIPANT_ID = 1;
    protected static final int CARRIER_PARTICIPANT_ID = 120;
    protected static final int CUSTOMER_PARTICIPANT_ID = 100;
    protected static final int COMPANY_ID = 123;

    protected User user = createUser();

    protected SupplyDao supplyDaoMock = mock(SupplyDao.class);

    protected ContractDao contractDaoMock = mock(ContractDao.class);
    protected ForecastDao forecastDaoMock = mock(ForecastDao.class);

    protected NetworkParticipantServiceClient networkParticipantClientMock = mock(NetworkParticipantServiceClient.class);
    protected CarrierServiceServiceClient carrierServiceClientMock = mock(CarrierServiceServiceClient.class);
    protected GeographyClient geographyClientMock = mock(GeographyClient.class);

    @Before
    public void setUp() throws Exception {
        initGeographyData();
        initNetworkParticipantData();
        initCarrierServiceData();
        initContractData();

        given(forecastDaoMock.save(any())).willAnswer(a -> a.getArgument(0));
        given(forecastDaoMock.saveAll(any())).willAnswer(a -> a.getArgument(0));

        given(supplyDaoMock.save(any())).willAnswer(a -> a.getArgument(0));
        given(supplyDaoMock.saveAll(any())).willAnswer(a -> a.getArgument(0));
    }

    private User createUser() {
        User user = new User();
        user.setCompanyId(COMPANY_ID);
        return user;
    }

    protected Forecast createForecast() {
        Forecast forecast = new Forecast();
        forecast.setGlobalParticipantId(1);
        Seaport seaport1 = new Seaport(1, "unlocode1", "portname1");
        Seaport seaport2 = new Seaport(2, "unlocode2", "portname2");
        forecast.setDetails(new ForecastDetails(1, "cuname", seaport1, seaport2, "R2D2", "Hemisphere Cylinder", "comments...", emptyList()));
        return forecast;
    }

    private void initGeographyData() {
        given(geographyClientMock.getLocationById(1)).willReturn(Optional.of(new Location(1, "New York", singletonList(LocationFunction.builder().functionCode(LocationFunction.Code.SEAPORT).build()), singletonList(LocationIdentifier.builder().type(Location.UNLOCODE).value("USNYC").build()))));
        given(geographyClientMock.getLocationById(2)).willReturn(Optional.of(new Location(2, "Ningbo Lishe International Apt", singletonList(LocationFunction.builder().functionCode(LocationFunction.Code.SEAPORT).build()), singletonList(LocationIdentifier.builder().type(Location.UNLOCODE).value("CNNGB").build()))));
    }

    private void initNetworkParticipantData() throws NetworkParticipantNotFoundException {
        given(networkParticipantClientMock.getGlobalParticipantId(COMPANY_ID)).willReturn(GLOBAL_PARTICIPANT_ID);
        given(networkParticipantClientMock.getNetworkParticipantById(CUSTOMER_PARTICIPANT_ID)).willReturn(Optional.of(new NetworkParticipant(CUSTOMER_PARTICIPANT_ID, "HAPAG-LLOYD", "companyid", GLOBAL_PARTICIPANT_ID)));
        given(networkParticipantClientMock.getNetworkParticipantById(CARRIER_PARTICIPANT_ID)).willReturn(Optional.of(new NetworkParticipant(CARRIER_PARTICIPANT_ID, "Maersk", "companyid", GLOBAL_PARTICIPANT_ID)));
        given(networkParticipantClientMock.verifyConnectionBetweenParticipants(GLOBAL_PARTICIPANT_ID, "customer", singletonList(CUSTOMER_PARTICIPANT_ID))).willReturn(singletonMap(CUSTOMER_PARTICIPANT_ID, true));
        given(networkParticipantClientMock.verifyConnectionBetweenParticipants(GLOBAL_PARTICIPANT_ID, "carrier", singletonList(CARRIER_PARTICIPANT_ID))).willReturn(singletonMap(CARRIER_PARTICIPANT_ID, true));
        given(networkParticipantClientMock.getContainerTypes()).willReturn(singletonList(new ContainerType("42R1", 40, 8.5f, "40 Reefer", 1, "")));
    }

    private void initCarrierServiceData() {
        CarrierService carrierService = new CarrierService();
        carrierService.setCarrierParticipantId(CARRIER_PARTICIPANT_ID);
        CarrierServicePort carrierServicePort1 = new CarrierServicePort(420, 1);
        CarrierServicePort carrierServicePort2 = new CarrierServicePort(420, 2);
        carrierService.setPorts(asList(carrierServicePort1, carrierServicePort2));

        given(carrierServiceClientMock.getServiceById(242)).willReturn(Optional.of(carrierService));
    }

    private void initContractData() {
        given(contractDaoMock.findByIds(singletonList("119"))).willReturn(singletonList(new Contract("", GLOBAL_PARTICIPANT_ID, CARRIER_PARTICIPANT_ID, "", null, null, "", "", null, emptyList(), null)));
    }
}
