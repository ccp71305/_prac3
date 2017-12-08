package com.inttra.mercury.cam;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTableMapper;
import com.amazonaws.services.dynamodbv2.model.ProvisionedThroughput;
import com.google.common.collect.ImmutableMap;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.cam.bookingnotice.model.BookingNotice;
import com.inttra.mercury.cam.bookingnotice.persistence.BookingNoticeDao;
import com.inttra.mercury.cam.contract.model.Contract;
import com.inttra.mercury.cam.contract.model.ContractTracker;
import com.inttra.mercury.cam.contract.persistence.ContractDao;
import com.inttra.mercury.cam.contract.persistence.ContractTrackerDao;
import com.inttra.mercury.cam.core.exceptions.NetworkParticipantNotFoundException;
import com.inttra.mercury.cam.core.model.Alias;
import com.inttra.mercury.cam.core.model.CarrierService;
import com.inttra.mercury.cam.core.model.CarrierServicePort;
import com.inttra.mercury.cam.core.model.ContainerType;
import com.inttra.mercury.cam.core.model.Geography;
import com.inttra.mercury.cam.core.model.LocationFunction;
import com.inttra.mercury.cam.core.model.NetworkParticipant;
import com.inttra.mercury.cam.core.model.RateType;
import com.inttra.mercury.cam.core.model.Seaport;
import com.inttra.mercury.cam.core.model.TradeLane;
import com.inttra.mercury.cam.core.rules.LocalDynamoDBCreationRule;
import com.inttra.mercury.cam.core.service.external.CarrierServiceServiceClient;
import com.inttra.mercury.cam.core.service.external.GeographyClient;
import com.inttra.mercury.cam.core.service.external.NetworkParticipantServiceClient;
import com.inttra.mercury.cam.forecast.model.AllocationPreference;
import com.inttra.mercury.cam.forecast.model.Forecast;
import com.inttra.mercury.cam.forecast.model.ForecastDetails;
import com.inttra.mercury.cam.forecast.persistence.ForecastDao;
import com.inttra.mercury.cam.supply.model.Supply;
import com.inttra.mercury.cam.supply.persistence.SupplyDao;
import org.junit.After;
import org.junit.Before;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;

import static java.util.Arrays.asList;
import static java.util.Collections.emptyList;
import static java.util.Collections.singletonList;
import static java.util.stream.Collectors.toMap;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.mock;

public abstract class TestDataContext {

    protected static final Clock CLOCK = Clock.fixed(Instant.parse("2017-10-09T10:15:30.00Z"), ZoneOffset.UTC);
    protected static final String USNYC_UNLOCODE = "USNYC";
    protected static final String CNNGB_UNLOCODE = "CNNGB";
    protected static final String MAERSK_SCAC = "MAEU";
    protected static final int MAERSK_SERVICE_ID = 242;
    protected static final String MAERSK_SERVICE_NAME = "Amazonia Caribbean Express - Southbound";
    protected static final int MAERSK_INTTRA_ID = 800000;
    protected static final int JAS_INTTRA_ID = 896990;
    protected static final int GLOBAL_PARTICIPANT_ID = 190;
    protected static final int MAERSK_PARTICIPANT_ID = 120;
    protected static final int CMA_PARTICIPANT_ID = 124;
    protected static final int CUSTOMER_PARTICIPANT_1_ID = 100;
    protected static final int CUSTOMER_PARTICIPANT_2_ID = 101;
    protected static final String CUSTOMER_PARTICIPANT_1_NAME = "INTTRA";
    protected static final String CUSTOMER_PARTICIPANT_2_NAME = "JAZ";
    protected static final int COMPANY_ID = 123;
    protected static final int YEARANDWEEK = 201747;
    public final LocalDynamoDBCreationRule dynamoDB = new LocalDynamoDBCreationRule();
    private final DynamoDBMapper dbMapper = createDynamoDBMapper();
    protected User user = createUser();

    protected NetworkParticipantServiceClient networkParticipantClientMock = mock(NetworkParticipantServiceClient.class);
    protected CarrierServiceServiceClient carrierServiceClientMock = mock(CarrierServiceServiceClient.class);
    protected GeographyClient geographyClientMock = mock(GeographyClient.class);

    private DynamoDBTableMapper<Supply, String, ?> supplyTableMapper = createSupplyMapper();
    protected SupplyDao supplyDao = new SupplyDao(supplyTableMapper);
    private DynamoDBTableMapper<Contract, String, ?> contractTableMapper = createContractMapper();
    protected ContractDao contractDao = new ContractDao(contractTableMapper);
    private DynamoDBTableMapper<Forecast, String, ?> forecastTableMapper = createForecastMapper();
    protected ForecastDao forecastDao = new ForecastDao(forecastTableMapper);
    private DynamoDBTableMapper<BookingNotice, String, ?> bookingNoticeTableMapper = createBookingNoticeMapper();
    protected BookingNoticeDao bookingNoticeDao = new BookingNoticeDao(bookingNoticeTableMapper);
    private DynamoDBTableMapper<ContractTracker, String, ?> contractTrackerTableMapper = createContractTrackerMapper();
    protected ContractTrackerDao contractTrackerDao = new ContractTrackerDao(contractTrackerTableMapper);

    @Before
    public void setUp() throws Exception {
        initDynamoRepositories();
        initGeographyData();
        initNetworkParticipantConnectionsData();
        initNetworkParticipantData();
        initNetworkParticipantAliasData();
        initCarrierParticipantData();
        initCarrierServiceData();
    }

    @After
    public void shutdown() {
        dynamoDB.stop();
    }

    private DynamoDBMapper createDynamoDBMapper() {
        dynamoDB.start();
        return new DynamoDBMapper(dynamoDB.getAmazonDynamoDB());
    }

    private void initDynamoRepositories() {
        DynamoDBTableMapper<Supply, String, ?> supplyTableMapper = createSupplyMapper();
        DynamoDBTableMapper<Contract, String, ?> contractTableMapper = createContractMapper();
        DynamoDBTableMapper<Forecast, String, ?> forecastTableMapper = createForecastMapper();
        supplyDao = new SupplyDao(supplyTableMapper);
        contractDao = new ContractDao(contractTableMapper);
        forecastDao = new ForecastDao(forecastTableMapper);
    }

    private User createUser() {
        User user = new User();
        user.setCompanyId(COMPANY_ID);
        user.setNetworkParticipantId(123);
        return user;
    }

    protected Forecast createForecast() {
        Forecast forecast = new Forecast();
        forecast.setYearAndWeek(YEARANDWEEK);
        forecast.setGlobalParticipantId(GLOBAL_PARTICIPANT_ID);
        Seaport seaport1 = new Seaport(1, "unlocode1", "portname1", 100, "AF");
        Seaport seaport2 = new Seaport(2, "unlocode2", "portname2", 200, "AF");
        List<AllocationPreference> allocationPreferences = Collections.singletonList(
                AllocationPreference.builder()
                        .rateType(RateType.NAC)
                        .contractId("119|1CONTRACT112|17178|17543")
                        .build());
        forecast.setDetails(new ForecastDetails(1, "cuname", seaport1, seaport2, "R2D2", "Hemisphere Cylinder", "comments...", allocationPreferences));
        return forecast;
    }

    protected Contract createContract() {
        return new Contract("123", GLOBAL_PARTICIPANT_ID, MAERSK_PARTICIPANT_ID, "", null, null, "", "", null, emptyList(), null, null, false);
    }

    private void initGeographyData() {
        Geography locationNY = Geography.builder()
                .locationId(1)
                .locationName("New York")
                .subdivisionName("NY")
                .countryName("United States")
                .countryId(100)
                .functions(singletonList(LocationFunction.builder()
                        .functionCode(LocationFunction.Code.SEAPORT)
                        .build()))
                .unLocode(USNYC_UNLOCODE)
                .build();
        Geography locationNingboLishe = Geography.builder()
                .locationId(2)
                .locationName("Ningbo Lishe International Apt")
                .countryId(200)
                .functions(singletonList(LocationFunction.builder()
                        .functionCode(LocationFunction.Code.SEAPORT)
                        .build()))
                .unLocode(CNNGB_UNLOCODE)
                .build();

        given(geographyClientMock.getGeographyById(1)).willReturn(Optional.of(locationNY));
        given(geographyClientMock.getGeographyById(2)).willReturn(Optional.of(locationNingboLishe));

        given(geographyClientMock.getByUnlocCode(USNYC_UNLOCODE)).willReturn(Optional.of(locationNY));
        given(geographyClientMock.getByUnlocCode(CNNGB_UNLOCODE)).willReturn(Optional.of(locationNingboLishe));
    }

    private void initNetworkParticipantConnectionsData() {
        Map<Integer, List<Integer>> connections = ImmutableMap.<Integer, List<Integer>>builder()
                .put(GLOBAL_PARTICIPANT_ID, asList(CUSTOMER_PARTICIPANT_1_ID, CUSTOMER_PARTICIPANT_2_ID, MAERSK_PARTICIPANT_ID, CMA_PARTICIPANT_ID))
                .build();

        given(networkParticipantClientMock.verifyConnectionBetweenParticipants(eq(GLOBAL_PARTICIPANT_ID), anyString(), anyList())).willAnswer(a -> {
            Integer globalParticipantIdArg = a.getArgument(0);
            List<Integer> participantIdsArg = a.getArgument(2);
            if (connections.containsKey(globalParticipantIdArg)) {
                return participantIdsArg.stream()
                        .collect(toMap(Function.identity(), (id) -> connections.get(globalParticipantIdArg).contains(id)));
            }
            return new HashMap<Integer, Boolean>();
        });
    }

    private void initNetworkParticipantData() throws NetworkParticipantNotFoundException {
        NetworkParticipant jasParticipant = new NetworkParticipant(CUSTOMER_PARTICIPANT_2_ID, "JAZ", JAS_INTTRA_ID, null, GLOBAL_PARTICIPANT_ID);
        NetworkParticipant inttraParticipant = new NetworkParticipant(CUSTOMER_PARTICIPANT_1_ID, CUSTOMER_PARTICIPANT_1_NAME, null, "companyid", GLOBAL_PARTICIPANT_ID);
        NetworkParticipant maerskParticipant = new NetworkParticipant(MAERSK_PARTICIPANT_ID, "Maersk", MAERSK_INTTRA_ID, MAERSK_SCAC, GLOBAL_PARTICIPANT_ID);

        given(networkParticipantClientMock.getGlobalParticipantId(COMPANY_ID)).willReturn(GLOBAL_PARTICIPANT_ID);
        given(networkParticipantClientMock.getNetworkParticipantById(CUSTOMER_PARTICIPANT_1_ID)).willReturn(Optional.of(inttraParticipant));
        given(networkParticipantClientMock.getNetworkParticipantById(CUSTOMER_PARTICIPANT_2_ID)).willReturn(Optional.of(jasParticipant));
        given(networkParticipantClientMock.getNetworkParticipantById(MAERSK_PARTICIPANT_ID)).willReturn(Optional.of(maerskParticipant));

        given(networkParticipantClientMock.getNetworkParticipantByInttraCompanyId(MAERSK_INTTRA_ID)).willReturn(Optional.of(maerskParticipant));
        given(networkParticipantClientMock.getNetworkParticipantByInttraCompanyId(JAS_INTTRA_ID)).willReturn(Optional.of(jasParticipant));
        given(networkParticipantClientMock.findNetworkParticipantsByGlobalParentId(GLOBAL_PARTICIPANT_ID)).willReturn(singletonList(jasParticipant));
        given(networkParticipantClientMock.getNetworkParticipantById(GLOBAL_PARTICIPANT_ID)).willReturn(Optional.of(jasParticipant));

        ContainerType containerType42R1 = new ContainerType("42R1", 40, 8.5f, "40 Reefer", 1, "", 2);
        ContainerType containerType22U0 = new ContainerType("22U0", 20, 8.5f, "20 Open Top", 0, "22U1", 1);
        given(networkParticipantClientMock.getContainerTypes()).willReturn(asList(containerType42R1, containerType22U0));
    }

    private void initNetworkParticipantAliasData() throws NetworkParticipantNotFoundException {
        String aliasName1 = "my_customer1";
        String aliasName2 = "my_customer2";

        Alias alias1 = new Alias(GLOBAL_PARTICIPANT_ID, CUSTOMER_PARTICIPANT_1_ID, aliasName1, false, true);
        Alias alias2 = new Alias(GLOBAL_PARTICIPANT_ID, CUSTOMER_PARTICIPANT_2_ID, aliasName2, false, true);

        given(networkParticipantClientMock.findAlias(aliasName1, GLOBAL_PARTICIPANT_ID)).willReturn(Optional.of(alias1));
        given(networkParticipantClientMock.findAlias(aliasName2, GLOBAL_PARTICIPANT_ID)).willReturn(Optional.of(alias2));
    }

    private void initCarrierParticipantData() throws NetworkParticipantNotFoundException {
        NetworkParticipant cmaParticipant = new NetworkParticipant();
        cmaParticipant.setId(124);
        cmaParticipant.setName("CMA CGM");

        NetworkParticipant maerskParticipant = new NetworkParticipant();
        maerskParticipant.setId(120);
        maerskParticipant.setName("MAERSK LINE");

        given(networkParticipantClientMock.findNetworkParticipantByScac("CMDU")).willReturn(Optional.of(cmaParticipant));
        given(networkParticipantClientMock.findNetworkParticipantByScac("MAEU")).willReturn(Optional.of(maerskParticipant));
    }

    private void initCarrierServiceData() {
        String cmaServiceName = "AAX ANL";

        CarrierService maerskService = new CarrierService();
        maerskService.setId(MAERSK_SERVICE_ID);
        maerskService.setCarrierParticipantId(MAERSK_PARTICIPANT_ID);
        maerskService.setName(MAERSK_SERVICE_NAME);

        CarrierService cmaService = new CarrierService();
        cmaService.setCarrierParticipantId(CMA_PARTICIPANT_ID);
        cmaService.setName(cmaServiceName);

        CarrierServicePort carrierServicePort1 = new CarrierServicePort(MAERSK_SERVICE_ID, 1);
        CarrierServicePort carrierServicePort2 = new CarrierServicePort(MAERSK_SERVICE_ID, 2);
        maerskService.setPorts(asList(carrierServicePort1, carrierServicePort2));

        given(carrierServiceClientMock.getServiceById(MAERSK_SERVICE_ID)).willReturn(Optional.of(maerskService));

        given(carrierServiceClientMock.findServicesBy(eq(MAERSK_PARTICIPANT_ID), isNull(), isNull(), isNull(), eq(MAERSK_SERVICE_NAME))).willReturn(singletonList(maerskService));
        given(carrierServiceClientMock.findServicesBy(eq(CMA_PARTICIPANT_ID), isNull(), isNull(), isNull(), eq(cmaServiceName))).willReturn(singletonList(cmaService));
        given(carrierServiceClientMock.getTradeLane(eq(MAERSK_SERVICE_ID), anyInt()))
                .willReturn(Optional.of(new TradeLane("AS-OC", "Asia - Oceania")));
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

    private DynamoDBTableMapper<BookingNotice, String, Object> createBookingNoticeMapper() {
        DynamoDBTableMapper<BookingNotice, String, Object> mapper = dbMapper.newTableMapper(BookingNotice.class);
        mapper.createTableIfNotExists(new ProvisionedThroughput(5L, 5L));
        return mapper;
    }

    private DynamoDBTableMapper<ContractTracker, String, Object> createContractTrackerMapper() {
        DynamoDBTableMapper<ContractTracker, String, Object> mapper = dbMapper.newTableMapper(ContractTracker.class);
        mapper.createTableIfNotExists(new ProvisionedThroughput(5L, 5L));
        return mapper;
    }
}
