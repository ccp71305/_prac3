package com.inttra.mercury.cfast.dashboards;

import com.amazonaws.services.dynamodbv2.datamodeling.ConversionSchemas;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapperConfig;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTypeConverterFactory;
import com.amazonaws.services.dynamodbv2.local.embedded.DynamoDBEmbedded;
import com.amazonaws.services.dynamodbv2.local.shared.access.AmazonDynamoDBLocal;
import com.amazonaws.services.dynamodbv2.model.CreateTableRequest;
import com.amazonaws.services.dynamodbv2.model.ProvisionedThroughput;
import com.amazonaws.services.dynamodbv2.model.StreamSpecification;
import com.amazonaws.services.dynamodbv2.model.StreamViewType;
import com.google.inject.Guice;
import com.google.inject.Injector;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.cfast.dashboards.config.CfastDashboardsConfig;
import com.inttra.mercury.cfast.dashboards.core.Reactor;
import com.inttra.mercury.cfast.dashboards.core.StreamingStarter;
import com.inttra.mercury.cfast.dashboards.util.Continent;
import com.inttra.mercury.cfast.ddbmodel.Contract;
import com.inttra.mercury.cfast.ddbmodel.Forecast;
import com.inttra.mercury.cfast.ddbmodel.Supply;
import com.inttra.mercury.cfast.networkclients.continent.CountryToContinentMapper;
import com.inttra.mercury.cfast.networkclients.participant.NetworkParticipant;
import com.inttra.mercury.cfast.networkclients.participant.NetworkParticipantServiceClient;
import com.jayway.awaitility.core.ConditionTimeoutException;
import lombok.extern.slf4j.Slf4j;
import org.junit.After;
import org.junit.Before;

import java.util.List;
import java.util.Optional;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

import static com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapperConfig.TableNameOverride.withTableNamePrefix;
import static com.inttra.mercury.cfast.dashboards.TestModule.TABLE_NAME_PREFIX;
import static com.jayway.awaitility.Awaitility.await;
import static org.mockito.BDDMockito.given;

@Slf4j
public abstract class TestFixture {

    protected static final int GLOBAL_PARTICIPANT_ID = 123;
    protected static final int COMPANY_ID = 808080;

    protected AmazonDynamoDBLocal amazonDynamoDBLocal = createEmbeddedDynamoDB();

    protected User user = User.builder()
            .loginName("test@inttra.com")
            .firstName("Somename")
            .surName("Somelastname")
            .companyId(COMPANY_ID)
            .networkParticipantId(GLOBAL_PARTICIPANT_ID)
            .build();

    protected Injector injector = createDependencyInjector();

    protected DynamoDBMapper mapper = injector.getInstance(DynamoDBMapper.class);
    protected StreamingStarter streamingStarter = injector.getInstance(StreamingStarter.class);
    protected Reactor reactor = injector.getInstance(Reactor.class);
    protected NetworkParticipantServiceClient networkParticipantServiceClient = injector.getInstance(NetworkParticipantServiceClient.class);
    protected CountryToContinentMapper countryToContinentMapper = injector.getInstance(CountryToContinentMapper.class);

    @Before
    public void setUp() {
        given(networkParticipantServiceClient.getNetworkParticipantByInttraCompanyId(COMPANY_ID))
                .willReturn(Optional.of(NetworkParticipant.builder().id(GLOBAL_PARTICIPANT_ID).build()));
        given(countryToContinentMapper.getContinentByCountry(1850)).willReturn(Optional.of(Continent.AS));
        given(countryToContinentMapper.getContinentByCountry(1851)).willReturn(Optional.of(Continent.AF));
    }

    private Injector createDependencyInjector() {
        CfastDashboardsConfig cfastDashboardsConfig = new CfastDashboardsConfig();
        cfastDashboardsConfig.setReactorQueueSize(10);

        createTable(Supply.class);
        createTable(Forecast.class);
        createTable(Contract.class);

        return Guice.createInjector(new TestModule(amazonDynamoDBLocal, cfastDashboardsConfig));
    }

    private void createTable(Class clz) {
        DynamoDBMapperConfig dynamoDBMapperConfig = DynamoDBMapperConfig.builder()
                .withTypeConverterFactory(DynamoDBTypeConverterFactory.standard())
                .withTableNameOverride(withTableNamePrefix(TABLE_NAME_PREFIX))
                .withConversionSchema(ConversionSchemas.V2_COMPATIBLE)
                .build();

        mapper = new DynamoDBMapper(amazonDynamoDBLocal.amazonDynamoDB(), dynamoDBMapperConfig);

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

    private AmazonDynamoDBLocal createEmbeddedDynamoDB() {
        System.setProperty("sqlite4java.library.path", "native-libs");
        return DynamoDBEmbedded.create();
    }

    @After
    public void destroy() {
        amazonDynamoDBLocal.shutdown();
        streamingStarter.getAsyncProcesses().forEach(future -> {
            try {
                future.get(0, TimeUnit.SECONDS);
            } catch (ExecutionException executionException) {
                executionException.printStackTrace();
            } catch (InterruptedException | TimeoutException e) {
                //DO NOTHING
            }
        });
    }

    protected void processData(Object... objects) {
        List<DynamoDBMapper.FailedBatch> failedBatches = mapper.batchSave(objects);
        if (!failedBatches.isEmpty()) throw new IllegalStateException("Failed to save entities to the database", failedBatches.get(0).getException());

        int currentAmountOfEventsProcessed = reactor.getProcessedEventsCount();
        streamingStarter.start();

        try {
            await()
                    .timeout(20, TimeUnit.SECONDS)
                    .until(() -> reactor.getProcessedEventsCount() - currentAmountOfEventsProcessed >= objects.length);
        } catch(ConditionTimeoutException e) {
            log.error("Data could not be processed by the reactor (#dataprocessed = " + reactor.getProcessedEventsCount() + ")", e);
            throw e;
        }
    }
}
