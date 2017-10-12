package com.inttra.mercury.cam;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTableMapper;
import com.amazonaws.services.dynamodbv2.model.ProvisionedThroughput;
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
import com.inttra.mercury.cam.core.rules.LocalDynamoDBCreationRule;
import com.inttra.mercury.cam.core.service.external.CarrierServiceServiceClient;
import com.inttra.mercury.cam.core.service.external.GeographyClient;
import com.inttra.mercury.cam.core.service.external.NetworkParticipantServiceClient;
import com.inttra.mercury.cam.forecast.model.Forecast;
import com.inttra.mercury.cam.forecast.model.ForecastDetails;
import com.inttra.mercury.cam.forecast.persistence.ForecastDao;
import com.inttra.mercury.cam.supply.model.Supply;
import com.inttra.mercury.cam.supply.persistence.SupplyDao;
import org.junit.Before;
import org.junit.ClassRule;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Optional;

import static java.util.Arrays.asList;
import static java.util.Collections.emptyList;
import static java.util.Collections.singletonList;
import static java.util.Collections.singletonMap;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.mock;

public abstract class TestDataContext {

    protected static final Clock CLOCK = Clock.fixed(Instant.parse("2017-10-09T10:15:30.00Z"), ZoneOffset.UTC);

    @ClassRule
    public static final LocalDynamoDBCreationRule dynamoDB = new LocalDynamoDBCreationRule();

    protected static final int GLOBAL_PARTICIPANT_ID = 1;
    protected static final int CARRIER_PARTICIPANT_ID = 120;
    protected static final int CUSTOMER_PARTICIPANT_ID = 100;
    protected static final int COMPANY_ID = 123;

    protected User user = createUser();

    private final DynamoDBMapper dbMapper = new DynamoDBMapper(dynamoDB.getAmazonDynamoDB());

    private DynamoDBTableMapper<Supply, String, ?> supplyTableMapper = createSupplyMapper();
    private DynamoDBTableMapper<Contract, String, ?> contractTableMapper = createContractMapper();
    private DynamoDBTableMapper<Forecast, String, ?> forecastTableMapper = createForecastMapper();

    protected SupplyDao supplyDao = new SupplyDao(supplyTableMapper);
    protected ContractDao contractDao = new ContractDao(contractTableMapper);
    protected ForecastDao forecastDao = new ForecastDao(forecastTableMapper);

    protected NetworkParticipantServiceClient networkParticipantClientMock = mock(NetworkParticipantServiceClient.class);
    protected CarrierServiceServiceClient carrierServiceClientMock = mock(CarrierServiceServiceClient.class);
    protected GeographyClient geographyClientMock = mock(GeographyClient.class);

    @Before
    public void setUp() throws Exception {
        initGeographyData();
        initNetworkParticipantData();
        initCarrierServiceData();
    }

    private User createUser() {
        User user = new User();
        user.setCompanyId(COMPANY_ID);
        return user;
    }

    protected Forecast createForecast() {
        Forecast forecast = new Forecast();
        forecast.setYearAndWeek(201747);
        forecast.setGlobalParticipantId(1);
        Seaport seaport1 = new Seaport(1, "unlocode1", "portname1");
        Seaport seaport2 = new Seaport(2, "unlocode2", "portname2");
        forecast.setDetails(new ForecastDetails(1, "cuname", seaport1, seaport2, "R2D2", "Hemisphere Cylinder", "comments...", emptyList()));
        return forecast;
    }

    protected Contract createContract() {
        return new Contract("123", GLOBAL_PARTICIPANT_ID, CARRIER_PARTICIPANT_ID, "", null, null, "", "", null, emptyList(), null);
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

    private DynamoDBTableMapper<Supply, String, Object> createSupplyMapper() {
        DynamoDBTableMapper<Supply, String, Object> mapper = dbMapper.newTableMapper(Supply.class);
        mapper.createTableIfNotExists(new ProvisionedThroughput(5L, 5L));
        return mapper;
    }

    private DynamoDBTableMapper<Contract, String, Object> createContractMapper() {
        DynamoDBTableMapper<Contract, String, Object> mapper = dbMapper.newTableMapper(Contract.class);
        mapper.createTableIfNotExists(new ProvisionedThroughput(5L, 5L));
        return mapper;
    }

    private DynamoDBTableMapper<Forecast, String, Object> createForecastMapper() {
        DynamoDBTableMapper<Forecast, String, Object> mapper = dbMapper.newTableMapper(Forecast.class);
        mapper.createTableIfNotExists(new ProvisionedThroughput(5L, 5L));
        return mapper;
    }
}
