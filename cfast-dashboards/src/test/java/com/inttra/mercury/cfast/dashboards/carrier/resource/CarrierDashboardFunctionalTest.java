package com.inttra.mercury.cfast.dashboards.carrier.resource;

import com.amazonaws.services.dynamodbv2.AmazonDynamoDB;
import com.amazonaws.services.dynamodbv2.datamodeling.ConversionSchemas;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapperConfig;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTypeConverterFactory;
import com.amazonaws.services.dynamodbv2.document.DynamoDB;
import com.amazonaws.services.dynamodbv2.local.embedded.DynamoDBEmbedded;
import com.amazonaws.services.dynamodbv2.local.shared.access.AmazonDynamoDBLocal;
import com.amazonaws.services.dynamodbv2.model.CreateTableRequest;
import com.amazonaws.services.dynamodbv2.model.DescribeStreamRequest;
import com.amazonaws.services.dynamodbv2.model.ListStreamsRequest;
import com.amazonaws.services.dynamodbv2.model.ProvisionedThroughput;
import com.amazonaws.services.dynamodbv2.model.Stream;
import com.amazonaws.services.dynamodbv2.model.StreamSpecification;
import com.amazonaws.services.dynamodbv2.model.StreamStatus;
import com.amazonaws.services.dynamodbv2.model.StreamViewType;
import com.amazonaws.services.dynamodbv2.streamsadapter.AmazonDynamoDBStreamsAdapterClient;
import com.amazonaws.services.kinesis.metrics.impl.NullMetricsFactory;
import com.amazonaws.services.kinesis.metrics.interfaces.IMetricsFactory;
import com.fasterxml.jackson.core.type.TypeReference;
import com.google.inject.AbstractModule;
import com.google.inject.Guice;
import com.google.inject.Injector;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.cfast.dashboards.carrier.model.CarrierSummary;
import com.inttra.mercury.cfast.dashboards.config.CarrierDashboardStoreModule;
import com.inttra.mercury.cfast.dashboards.config.CfastDashboardsConfig;
import com.inttra.mercury.cfast.dashboards.config.CustomerDashboardStoreModule;
import com.inttra.mercury.cfast.dashboards.config.DynamoDbModule;
import com.inttra.mercury.cfast.dashboards.config.StreamWorkersModule;
import com.inttra.mercury.cfast.dashboards.core.StreamingStarter;
import com.inttra.mercury.cfast.ddbmodel.Contract;
import com.inttra.mercury.cfast.ddbmodel.Forecast;
import com.inttra.mercury.cfast.ddbmodel.MqcType;
import com.inttra.mercury.cfast.ddbmodel.Supply;
import com.inttra.mercury.cfast.networkclients.AuthClient;
import com.inttra.mercury.cfast.networkclients.continent.CountryToContinentMapper;
import com.inttra.mercury.cfast.networkclients.participant.NetworkParticipant;
import com.inttra.mercury.cfast.networkclients.participant.NetworkParticipantServiceClient;
import io.dropwizard.auth.AuthValueFactoryProvider;
import io.dropwizard.auth.oauth.OAuthCredentialAuthFilter;
import io.dropwizard.lifecycle.setup.LifecycleEnvironment;
import io.dropwizard.setup.Environment;
import io.dropwizard.testing.junit.ResourceTestRule;
import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;

import static com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapperConfig.TableNameOverride.withTableNamePrefix;
import static com.inttra.mercury.cfast.dashboards.carrier.resource.TestUtil.executeRequest;
import static com.inttra.mercury.cfast.dashboards.carrier.resource.TestUtil.fromJson;
import static com.jayway.awaitility.Awaitility.await;
import static java.util.Collections.emptyList;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.BDDMockito.given;

public class CarrierDashboardFunctionalTest {

    private static final int GLOBAL_PARTICIPANT_ID = 123;
    private static final String TABLE_NAME_PREFIX = "";
    private static final int COMPANY_ID = 808080;

    private AmazonDynamoDBLocal amazonDynamoDBLocal = createEmbeddedDynamoDB();

    private Injector injector = createDependencyInjector();

    @Mock
    private AuthClient authClientMock;
    @Mock
    private NetworkParticipantServiceClient networkParticipantServiceClientMock;
    @Mock
    private CountryToContinentMapper countryToContinentMapperMock;


    @Rule
    public final ResourceTestRule resource = ResourceTestRule.builder()
            .setTestContainerFactory(SocketUtils.createTestContainerFactory())
            .addProvider(new AuthValueFactoryProvider.Binder<>(User.class))
            .addProvider(new OAuthCredentialAuthFilter.Builder<User>()
                    .setAuthenticator(credentials -> Optional.of(createUser()))
                    .setPrefix("Bearer")
                    .buildAuthFilter())
            .addResource(injector.getInstance(CarrierDashboardResource.class))
            .build();

    private StreamingStarter streamingStarter;
    private DynamoDBMapper mapper;

    @Before
    public void setUp() {
        NetworkParticipant networkParticipant = new NetworkParticipant();
        networkParticipant.setId(GLOBAL_PARTICIPANT_ID);
        given(networkParticipantServiceClientMock.getNetworkParticipantByInttraCompanyId(COMPANY_ID)).willReturn(Optional.of(networkParticipant));
        streamingStarter = injector.getInstance(StreamingStarter.class);
    }

    @Test
    public void shouldRunStreamReadersAfterTableReadersAreDone() {
        //given
        Contract contract1 = createContract(100);
        Contract contract2 = createContract(200);

        //when
        mapper.save(contract1);
        streamingStarter.start();

        //then: table scan should be complete if this condition was met
        await().timeout(20, TimeUnit.SECONDS).until(() -> assertSummaries(list ->
                assertThat(list).hasSize(1)));

        //when
        await().timeout(10, TimeUnit.SECONDS).until(() -> isStreamEnabled(Contract.TABLE_NAME));

        mapper.save(contract2);

        //then
        await().timeout(60, TimeUnit.SECONDS).until(() -> assertSummaries(list ->
                assertThat(list).hasSize(2)));
    }

    @Test
    public void shouldReceiveStreamsOfAddition() {
        //given
        Contract contract1 = createContract(100);

        //when
        streamingStarter.start();

        await().timeout(10, TimeUnit.SECONDS).until(() -> assertSummaries(list ->
                assertThat(list).hasSize(0)));

        mapper.save(contract1);

        //then: table scan should be complete if this condition was met
        await().timeout(60, TimeUnit.SECONDS).until(() -> assertSummaries(list ->
                assertThat(list).hasSize(1)));
    }

    @Test
    public void shouldReceiveStreamsOfUpdate() {
        //given
        Contract contract1 = createContract(100);

        //when
        mapper.save(contract1);
        streamingStarter.start();

        //then: table scan should be complete if this condition was met
        await().timeout(10, TimeUnit.SECONDS).until(() -> assertSummaries(list -> {
            assertThat(list).hasSize(1);
            assertThat(list.get(0).getTotalMqc()).isEqualTo(10);
        }));

        //when
        contract1.setContractLevelMqcs(100);
        contract1.setVersion(2);
        mapper.save(contract1);
        Contract load = mapper.load(contract1);
        assertThat(load.getContractLevelMqcs()).isEqualTo(100);
        assertThat(load.getVersion()).isEqualTo(2);

        //then
        await().timeout(60, TimeUnit.SECONDS).until(() -> assertSummaries(list -> {
            assertThat(list).hasSize(1);
            assertThat(list.get(0).getTotalMqc()).isEqualTo(100);
        }));
    }

    @Test
    public void shouldReceiveStreamsOfDeletion() {
        //given
        Contract contract1 = createContract(100);

        //when
        mapper.save(contract1);
        streamingStarter.start();

        //then: table scan should be complete if this condition was met
        await().timeout(10, TimeUnit.SECONDS).until(() -> assertSummaries(list ->
                assertThat(list).hasSize(1)));

        //when
        mapper.delete(contract1);

        //then
        await().timeout(60, TimeUnit.SECONDS).until(() -> assertSummaries(list ->
                assertThat(list).isEmpty()));
    }

    private Boolean isStreamEnabled(String tableName) {
        List<Stream> streams = amazonDynamoDBLocal.amazonDynamoDBStreams()
                .listStreams(new ListStreamsRequest().withTableName(tableName))
                .getStreams();

        return streams.stream().map(Stream::getStreamArn)
                .allMatch(arn -> amazonDynamoDBLocal.amazonDynamoDBStreams()
                        .describeStream(new DescribeStreamRequest().withStreamArn(arn))
                        .getStreamDescription().getStreamStatus().equals(StreamStatus.ENABLED.toString()));
    }

    private void assertSummaries(Consumer<List<CarrierSummary>> assertingConsumer) {
        HttpResponse response = executeRequest(() -> resource.target("/carriers")
                .queryParam("tradeLane", "AF-AS").request()
                .header("Authorization", "Bearer TOKEN")
                .get());

        List<CarrierSummary> actual = fromJson(response.getBody(), new TypeReference<List<CarrierSummary>>() {
        });
        assertingConsumer.accept(actual);
    }

    private Contract createContract(int carrierParticipantId) {
        Contract contract = new Contract();
        contract.setGlobalParticipantId(GLOBAL_PARTICIPANT_ID);
        contract.setEffectiveFrom(LocalDate.MIN);
        contract.setEffectiveUntil(LocalDate.MAX);
        contract.setContractNumber(UUID.randomUUID().toString());
        contract.setCommitments(emptyList());
        contract.setUniqueId(contract.constructPrimaryKey());
        contract.setCarrierParticipantId(carrierParticipantId);
        contract.setMqcType(MqcType.CONTRACT);
        contract.setContractLevelMqcs(10);
        contract.setVersion(1);
        return contract;
    }

    private User createUser() {
        User user = new User();
        user.setLoginName("test@inttra.com");
        user.setFirstName("Somename");
        user.setSurName("Somelastname");
        user.setCompanyId(COMPANY_ID);
        user.setNetworkParticipantId(GLOBAL_PARTICIPANT_ID);
        return user;
    }

    private Injector createDependencyInjector() {
        MockitoAnnotations.initMocks(this);

        CfastDashboardsConfig cfastDashboardsConfig = new CfastDashboardsConfig();
        cfastDashboardsConfig.setReactorQueueSize(10);

        DynamoDBMapperConfig dynamoDBMapperConfig = DynamoDBMapperConfig.builder()
                .withTypeConverterFactory(DynamoDBTypeConverterFactory.standard())
                .withTableNameOverride(withTableNamePrefix(TABLE_NAME_PREFIX))
                .withConversionSchema(ConversionSchemas.V2_COMPATIBLE)
                .build();

        final AmazonDynamoDB dynamoDB = amazonDynamoDBLocal.amazonDynamoDB();
        mapper = new DynamoDBMapper(dynamoDB, dynamoDBMapperConfig);

        createTable(Supply.class);
        createTable(Forecast.class);
        createTable(Contract.class);

        Environment environmentMock = Mockito.mock(Environment.class);
        LifecycleEnvironment lifecycleEnvironmentMock = Mockito.mock(LifecycleEnvironment.class);

        given(environmentMock.lifecycle()).willReturn(lifecycleEnvironmentMock);

        AbstractModule abstractModule = new AbstractModule() {
            @Override
            protected void configure() {
                bind(IMetricsFactory.class).toInstance(new NullMetricsFactory());
            }
        };

        DynamoDbModule dynamoDbModule = new DynamoDbModule(null, environmentMock) {
            @Override
            protected void configure() {
                bind(NetworkParticipantServiceClient.class).toInstance(networkParticipantServiceClientMock);
                bind(CountryToContinentMapper.class).toInstance(countryToContinentMapperMock);
                bind(AuthClient.class).toInstance(authClientMock);

                bind(Environment.class).toInstance(environmentMock);
                bind(DynamoDBMapperConfig.class).toInstance(dynamoDBMapperConfig);

                bind(DynamoDBMapper.class).toInstance(new DynamoDBMapper(dynamoDB));
                bind(AmazonDynamoDB.class).toInstance(dynamoDB);
                bind(DynamoDB.class).toInstance(new DynamoDB(dynamoDB));
                bind(CfastDashboardsConfig.class).toInstance(cfastDashboardsConfig);

                bind(AmazonDynamoDBStreamsAdapterClient.class).toInstance(new AmazonDynamoDBStreamsAdapterClient(amazonDynamoDBLocal.amazonDynamoDBStreams()));
            }
        };

        return Guice.createInjector(abstractModule, dynamoDbModule, new CustomerDashboardStoreModule(),
                new CarrierDashboardStoreModule(), new StreamWorkersModule(environmentMock));
    }

    private void createTable(Class clz) {
        ProvisionedThroughput provisionedThroughput = new ProvisionedThroughput(5L, 5L);
        CreateTableRequest createTableRequest = mapper.generateCreateTableRequest(clz)
                .withProvisionedThroughput(provisionedThroughput)
                .withStreamSpecification(new StreamSpecification()
                        .withStreamEnabled(true)
                        .withStreamViewType(StreamViewType.NEW_AND_OLD_IMAGES));

        createTableRequest.getGlobalSecondaryIndexes()
                .forEach(index -> index.setProvisionedThroughput(provisionedThroughput));

        amazonDynamoDBLocal.amazonDynamoDB().createTable(createTableRequest);
    }

    @After
    public void destroy() {
        amazonDynamoDBLocal.shutdown();
    }

    private AmazonDynamoDBLocal createEmbeddedDynamoDB() {
        System.setProperty("sqlite4java.library.path", "native-libs");
        return DynamoDBEmbedded.create();
    }
}