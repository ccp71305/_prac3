package com.inttra.mercury.cam;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.github.tomakehurst.wiremock.WireMockServer;
import com.google.inject.AbstractModule;
import com.google.inject.Guice;
import com.google.inject.Injector;
import com.google.inject.Module;
import com.google.inject.util.Modules;
import com.inttra.atlantida.id.RandomIdFactory;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.cam.allocation.persistence.AllocationDao;
import com.inttra.mercury.cam.config.DynamoDbConfig;
import com.inttra.mercury.cam.config.ddbmigrations.DynamoTableCommand;
import com.inttra.mercury.cam.contract.model.Contract;
import com.inttra.mercury.cam.contract.persistence.ContractDao;
import com.inttra.mercury.cam.contract.persistence.ContractTrackerDao;
import com.inttra.mercury.cam.core.model.MqcType;
import com.inttra.mercury.cam.core.model.RateType;
import com.inttra.mercury.cam.core.model.Seaport;
import com.inttra.mercury.cam.core.rules.LocalDynamoDBCreationRule;
import com.inttra.mercury.cam.core.service.es.ElasticSearchRepository;
import com.inttra.mercury.cam.core.tenant.TenantContext;
import com.inttra.mercury.cam.customer.persistence.CustomerDao;
import com.inttra.mercury.cam.customer.persistence.CustomerReferenceDao;
import com.inttra.mercury.cam.forecast.model.AllocationPreference;
import com.inttra.mercury.cam.forecast.model.Forecast;
import com.inttra.mercury.cam.forecast.model.ForecastDetails;
import com.inttra.mercury.cam.forecast.model.ForecastHeaderMapper;
import com.inttra.mercury.cam.forecast.persistence.ForecastDao;
import com.inttra.mercury.cam.forecast.persistence.ForecastHeaderKeyFactory;
import com.inttra.mercury.cam.guice.ElasticSearchStubModule;
import com.inttra.mercury.cam.guice.GuiceTestModule;
import com.inttra.mercury.cam.supply.model.SupplyHeaderMapper;
import com.inttra.mercury.cam.supply.persistence.SupplyDao;
import com.inttra.mercury.cam.supply.persistence.SupplyHeaderKeyFactory;
import org.junit.After;
import org.junit.Before;

import java.util.Collections;
import java.util.List;

import static com.inttra.mercury.cam.CarrierServiceResourceStubs.MAERSK_PARTICIPANT_ID;
import static com.inttra.mercury.cam.NetworkParticipantResourceStubs.COMPANY_ID;
import static com.inttra.mercury.cam.NetworkParticipantResourceStubs.GLOBAL_PARTICIPANT_ID;
import static java.util.Collections.emptyList;
import static java.util.Collections.singletonList;

public abstract class TestDataContext {

    protected static final String CUSTOMER_1_KEY = "customerHashKey1";
    protected static final String CUSTOMER_2_KEY = "customerHashKey2";
    protected static final String CUSTOMER_2_NAME = "JAZ";
    protected static final int YEARANDWEEK = 201747;
    public final LocalDynamoDBCreationRule dynamoDB = new LocalDynamoDBCreationRule();
    protected final DynamoDBMapper dbMapper = createDynamoDBMapper();

    protected AllocationDao allocationDao = new AllocationDao(dbMapper, dynamoDB.getDynamoDB(), dynamoDB.getDynamoDbConfig());
    protected ForecastDao forecastDao = new ForecastDao(dbMapper, allocationDao, new ForecastHeaderKeyFactory(), new ForecastHeaderMapper());
    protected SupplyDao supplyDao = new SupplyDao(dbMapper, allocationDao, new SupplyHeaderKeyFactory(), new SupplyHeaderMapper());
    protected ContractDao contractDao = new ContractDao(dbMapper);
    protected ContractTrackerDao contractTrackerDao = new ContractTrackerDao(dbMapper);
    protected CustomerDao customerDao = new CustomerDao(dbMapper);
    protected CustomerReferenceDao customerReferenceDao = new CustomerReferenceDao(dbMapper);
    protected User user = createUser();
    protected TenantContext tenant = createTenant();

    protected Injector injector = createDependencyInjector();

    protected final ElasticSearchRepository elasticSearchRepository = injector.getInstance(ElasticSearchRepository.class);
    protected final MutableClock clock = injector.getInstance(MutableClock.class);

    protected WireMockServer networkServices = injector.getInstance(WireMockServer.class);

    private GeographyResourceStubs geographyResourceStubs = new GeographyResourceStubs();
    private CarrierServiceResourceStubs carrierServiceResourceStubs = new CarrierServiceResourceStubs();
    private NetworkParticipantResourceStubs networkParticipantResourceStubs = new NetworkParticipantResourceStubs();
    private ContainerTypeResourceStubs containerTypeResourceStubs = new ContainerTypeResourceStubs();

    private Injector createDependencyInjector() {
        GuiceTestModule mainModule = new GuiceTestModule(user, dbMapper, dynamoDB);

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
        networkServices.resetMappings();
        geographyResourceStubs.getStubMappings().forEach(stub -> networkServices.addStubMapping(stub));
        carrierServiceResourceStubs.getStubMappings().forEach(stub -> networkServices.addStubMapping(stub));
        networkParticipantResourceStubs.getStubMappings().forEach(stub -> networkServices.addStubMapping(stub));
        containerTypeResourceStubs.getStubMappings().forEach(stub -> networkServices.addStubMapping(stub));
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

    private TenantContext createTenant() {
        return TenantContext.builder()
                .globalParticipantId(GLOBAL_PARTICIPANT_ID)
                .companyId(COMPANY_ID)
                .firstName("Somename")
                .surName("Somelastname")
                .networkParticipantId(123)
                .build();
    }

    protected Forecast createForecast() {
        Forecast forecast = new Forecast();
        forecast.setUniqueId(new RandomIdFactory().get());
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
}
