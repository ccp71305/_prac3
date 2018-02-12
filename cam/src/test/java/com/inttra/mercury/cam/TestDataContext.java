package com.inttra.mercury.cam;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.google.common.collect.ImmutableMap;
import com.google.inject.AbstractModule;
import com.google.inject.Guice;
import com.google.inject.Injector;
import com.google.inject.Module;
import com.google.inject.util.Modules;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.cam.allocation.persistence.AllocationDao;
import com.inttra.mercury.cam.bookingnotice.persistence.BookingNoticeDao;
import com.inttra.mercury.cam.config.DynamoDbConfig;
import com.inttra.mercury.cam.config.DynamoTableCommand;
import com.inttra.mercury.cam.contract.model.Contract;
import com.inttra.mercury.cam.contract.persistence.ContractDao;
import com.inttra.mercury.cam.contract.persistence.ContractTrackerDao;
import com.inttra.mercury.cam.core.exceptions.NetworkParticipantNotFoundException;
import com.inttra.mercury.cam.core.model.CarrierService;
import com.inttra.mercury.cam.core.model.CarrierServicePort;
import com.inttra.mercury.cam.core.model.ContainerType;
import com.inttra.mercury.cam.core.model.Geography;
import com.inttra.mercury.cam.core.model.LocationFunction;
import com.inttra.mercury.cam.core.model.MqcType;
import com.inttra.mercury.cam.core.model.NetworkParticipant;
import com.inttra.mercury.cam.core.model.RateType;
import com.inttra.mercury.cam.core.model.Seaport;
import com.inttra.mercury.cam.core.model.TradeLane;
import com.inttra.mercury.cam.core.rules.LocalDynamoDBCreationRule;
import com.inttra.mercury.cam.core.service.es.ElasticSearchRepository;
import com.inttra.mercury.cam.core.service.external.CarrierServiceServiceClient;
import com.inttra.mercury.cam.core.service.external.GeographyClient;
import com.inttra.mercury.cam.core.service.external.NetworkParticipantServiceClient;
import com.inttra.mercury.cam.customer.persistence.CustomerDao;
import com.inttra.mercury.cam.customer.persistence.CustomerReferenceDao;
import com.inttra.mercury.cam.forecast.model.AllocationPreference;
import com.inttra.mercury.cam.forecast.model.Forecast;
import com.inttra.mercury.cam.forecast.model.ForecastDetails;
import com.inttra.mercury.cam.forecast.persistence.ForecastDao;
import com.inttra.mercury.cam.guice.ElasticSearchStubModule;
import com.inttra.mercury.cam.guice.GuiceTestModule;
import com.inttra.mercury.cam.supply.persistence.SupplyDao;
import org.junit.After;
import org.junit.Before;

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
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.BDDMockito.given;

public abstract class TestDataContext {

    protected static final String USNYC_UNLOCODE = "USNYC";
    protected static final String CNNGB_UNLOCODE = "CNNGB";
    protected static final String MAERSK_SCAC = "MAEU";
    protected static final int MAERSK_SERVICE_ID = 242;
    protected static final String MAERSK_SERVICE_NAME = "Amazonia Caribbean Express - Southbound";
    protected static final String MAERSK_TRADE_LANE = "AS-OC";
    protected static final int MAERSK_INTTRA_ID = 800000;
    protected static final int JAS_INTTRA_ID = 896990;
    protected static final int GLOBAL_PARTICIPANT_ID = 190;
    protected static final int MAERSK_PARTICIPANT_ID = 120;
    protected static final int CMA_PARTICIPANT_ID = 124;
    private static final Integer PARTICIPANT_1_ID = 100;
    private static final Integer PARTICIPANT_2_ID = 101;
    protected static final String CUSTOMER_1_KEY = "customerHashKey1";
    protected static final String CUSTOMER_2_KEY = "customerHashKey2";
    protected static final String CUSTOMER_1_NAME = "INTTRA";
    protected static final String CUSTOMER_2_NAME = "JAZ";
    protected static final int COMPANY_ID = 123;
    protected static final int YEARANDWEEK = 201747;
    public final LocalDynamoDBCreationRule dynamoDB = new LocalDynamoDBCreationRule();
    protected final DynamoDBMapper dbMapper = createDynamoDBMapper();

    protected AllocationDao allocationDao = new AllocationDao(dbMapper, dynamoDB.getDynamoDB() , dynamoDB.getDynamoDbConfig());
    protected ForecastDao forecastDao = new ForecastDao(dbMapper, allocationDao);
    protected SupplyDao supplyDao = new SupplyDao(dbMapper, allocationDao);
    protected ContractDao contractDao = new ContractDao(dbMapper);
    protected BookingNoticeDao bookingNoticeDao = new BookingNoticeDao(dbMapper);
    protected ContractTrackerDao contractTrackerDao = new ContractTrackerDao(dbMapper);
    protected CustomerDao customerDao = new CustomerDao(dbMapper);
    protected CustomerReferenceDao customerReferenceDao = new CustomerReferenceDao(dbMapper);
    protected User user = createUser();

    protected Injector injector = createDependencyInjector();

    protected final NetworkParticipantServiceClient networkParticipantClientMock = injector.getInstance(NetworkParticipantServiceClient.class);
    protected final CarrierServiceServiceClient carrierServiceClientMock = injector.getInstance(CarrierServiceServiceClient.class);
    protected final GeographyClient geographyClientMock = injector.getInstance(GeographyClient.class);
    protected final ElasticSearchRepository elasticSearchRepository = injector.getInstance(ElasticSearchRepository.class);
    protected final MutableClock clock = injector.getInstance(MutableClock.class);

    private Injector createDependencyInjector() {
        GuiceTestModule mainModule = new GuiceTestModule(user, dbMapper, dynamoDB.getDynamoDB(), dynamoDB.getDynamoDbConfig());

        AbstractModule additionalModulesWrapper = new AbstractModule() {
            @Override
            protected void configure() {
                getAdditionalModules().forEach(this::install);
            }
        };

        return Guice.createInjector(Modules.override(mainModule).with(additionalModulesWrapper));
    }

    protected List<Module> getAdditionalModules() {
        return singletonList(new ElasticSearchStubModule());
    }

    @Before
    public void setUp() throws Exception {
        initGeographyData();
        initNetworkParticipantConnectionsData();
        initNetworkParticipantData();
        initCarrierParticipantData();
        initCarrierServiceData();
    }

    @After
    public void shutdown() {
        dynamoDB.stop();
    }

    protected DynamoDBMapper createDynamoDBMapper() {
        dynamoDB.start();
        DynamoDbConfig dynamoDbConfig = dynamoDB.getDynamoDbConfig();
        DynamoTableCommand.createResources(dynamoDbConfig);
        return dynamoDbConfig.createMapper();
    }

    private User createUser() {
        User user = new User();
        user.setLoginName("test@inttra.com");
        user.setFirstName("Somename");
        user.setSurName("Somelastname");
        user.setCompanyId(COMPANY_ID);
        user.setNetworkParticipantId(123);
        return user;
    }

    protected Forecast createForecast() {
        Forecast forecast = new Forecast();
        forecast.setYearAndWeek(YEARANDWEEK);
        forecast.setGlobalParticipantId(GLOBAL_PARTICIPANT_ID);
        Seaport seaport1 = Seaport.builder()
                .locationId(1)
                .unlocCode("unlocode1")
                .locationName("portname1")
                .countryId(100)
                .continent("AF")
                .build();
        Seaport seaport2 = Seaport.builder()
                .locationId(2)
                .unlocCode("unlocode2")
                .locationName("portname2")
                .countryId(200)
                .continent("AF")
                .build();
        List<AllocationPreference> allocationPreferences = Collections.singletonList(
                AllocationPreference.builder()
                        .rateType(RateType.NAC)
                        .contractId("119|1CONTRACT112|17178|17543")
                        .build());
        forecast.setDetails(ForecastDetails.builder()
                .customerKey(CUSTOMER_1_KEY)
                .customerName("cuname")
                .portOfLoad(seaport1).portOfDischarge(seaport2)
                .containerType("42R1")
                .comments("comments...")
                .allocationPreferences(allocationPreferences)
                .build());
        return forecast;
    }

    protected Contract createContract() {
        return Contract.builder()
                .uniqueId("123")
                .globalParticipantId(GLOBAL_PARTICIPANT_ID)
                .carrierParticipantId(MAERSK_PARTICIPANT_ID)
                .contractNumber("")
                .carrierName("")
                .comments("")
                .commitments(emptyList())
                .associationExists(false)
                .mqcType(MqcType.TERM)
                .build();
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
                .identifierAssociations(emptyList())
                .portsOfEquivalence(emptyList())
                .unLocode(USNYC_UNLOCODE)
                .build();
        Geography locationNingboLishe = Geography.builder()
                .locationId(2)
                .locationName("Ningbo Lishe International Apt")
                .countryId(200)
                .functions(singletonList(LocationFunction.builder()
                        .functionCode(LocationFunction.Code.SEAPORT)
                        .build()))
                .identifierAssociations(emptyList())
                .portsOfEquivalence(emptyList())
                .unLocode(CNNGB_UNLOCODE)
                .build();

        given(geographyClientMock.getGeographyById(1)).willReturn(Optional.of(locationNY));
        given(geographyClientMock.getGeographyById(2)).willReturn(Optional.of(locationNingboLishe));

        given(geographyClientMock.getByUnlocCode(USNYC_UNLOCODE)).willReturn(Optional.of(locationNY));
        given(geographyClientMock.getByUnlocCode(CNNGB_UNLOCODE)).willReturn(Optional.of(locationNingboLishe));
    }

    private void initNetworkParticipantConnectionsData() {
        Map<Integer, List<Integer>> connections = ImmutableMap.<Integer, List<Integer>>builder()
                .put(GLOBAL_PARTICIPANT_ID, asList(MAERSK_PARTICIPANT_ID, CMA_PARTICIPANT_ID))
                .build();

        given(networkParticipantClientMock.verifyConnectionBetweenParticipants(eq(GLOBAL_PARTICIPANT_ID), eq("carrier"), anyList())).willAnswer(a -> {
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
        NetworkParticipant jasParticipant = new NetworkParticipant(PARTICIPANT_2_ID, "JAZ", JAS_INTTRA_ID, null, GLOBAL_PARTICIPANT_ID);
        NetworkParticipant inttraParticipant = new NetworkParticipant(PARTICIPANT_1_ID, CUSTOMER_1_NAME, null, "companyid", GLOBAL_PARTICIPANT_ID);
        NetworkParticipant maerskParticipant = new NetworkParticipant(MAERSK_PARTICIPANT_ID, "Maersk", MAERSK_INTTRA_ID, MAERSK_SCAC, GLOBAL_PARTICIPANT_ID);

        NetworkParticipant globalNetworkParticipant = new NetworkParticipant();
        globalNetworkParticipant.setId(GLOBAL_PARTICIPANT_ID);
        given(networkParticipantClientMock.getNetworkParticipantById(PARTICIPANT_1_ID)).willReturn(Optional.of(inttraParticipant));
        given(networkParticipantClientMock.getNetworkParticipantById(PARTICIPANT_2_ID)).willReturn(Optional.of(jasParticipant));
        given(networkParticipantClientMock.getGlobalParticipantId(COMPANY_ID)).willReturn(GLOBAL_PARTICIPANT_ID);
        given(networkParticipantClientMock.getNetworkParticipantByInttraCompanyId(COMPANY_ID)).willReturn(Optional.of(globalNetworkParticipant));
        given(networkParticipantClientMock.getNetworkParticipantById(MAERSK_PARTICIPANT_ID)).willReturn(Optional.of(maerskParticipant));
        given(networkParticipantClientMock.getNetworkParticipantByInttraCompanyId(MAERSK_INTTRA_ID)).willReturn(Optional.of(maerskParticipant));
        given(networkParticipantClientMock.getNetworkParticipantByInttraCompanyId(JAS_INTTRA_ID)).willReturn(Optional.of(jasParticipant));
        given(networkParticipantClientMock.findNetworkParticipantsByGlobalParentId(GLOBAL_PARTICIPANT_ID)).willReturn(singletonList(jasParticipant));
        given(networkParticipantClientMock.getNetworkParticipantById(GLOBAL_PARTICIPANT_ID)).willReturn(Optional.of(jasParticipant));

        ContainerType containerType42R1 = new ContainerType("42R1", 40, 8.5f, "40 Reefer", 1, "", 2);
        ContainerType containerType22U0 = new ContainerType("22U0", 20, 8.5f, "20 Open Top", 0, "22U1", 1);
        given(networkParticipantClientMock.getContainerTypes()).willReturn(asList(containerType42R1, containerType22U0));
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
        given(carrierServiceClientMock.getPorts(MAERSK_SERVICE_ID, MAERSK_TRADE_LANE))
                .willReturn(asList(
                        new CarrierServicePort(MAERSK_SERVICE_ID, 1),
                        new CarrierServicePort(MAERSK_SERVICE_ID, 2)));

        given(carrierServiceClientMock.findServicesBy(eq(MAERSK_PARTICIPANT_ID), isNull(), isNull(), isNull(), eq(MAERSK_SERVICE_NAME))).willReturn(singletonList(maerskService));
        given(carrierServiceClientMock.findServicesBy(eq(CMA_PARTICIPANT_ID), isNull(), isNull(), isNull(), eq(cmaServiceName))).willReturn(singletonList(cmaService));
        given(carrierServiceClientMock.getTradeLane(eq(MAERSK_SERVICE_ID), anyInt()))
                .willReturn(Optional.of(new TradeLane(MAERSK_TRADE_LANE, "Asia - Oceania")));
    }
}
