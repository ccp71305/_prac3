package com.inttra.mercury.cam.guice;

import com.amazonaws.auth.DefaultAWSCredentialsProviderChain;
import com.amazonaws.services.dynamodbv2.AmazonDynamoDBStreams;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTableMapper;
import com.amazonaws.services.dynamodbv2.document.DynamoDB;
import com.amazonaws.services.dynamodbv2.streamsadapter.AmazonDynamoDBStreamsAdapterClient;
import com.amazonaws.services.kinesis.clientlibrary.lib.worker.InitialPositionInStream;
import com.amazonaws.services.kinesis.clientlibrary.lib.worker.KinesisClientLibConfiguration;
import com.github.tomakehurst.wiremock.WireMockServer;
import com.github.tomakehurst.wiremock.core.Options;
import com.google.common.collect.ImmutableMap;
import com.google.inject.AbstractModule;
import com.google.inject.Singleton;
import com.google.inject.TypeLiteral;
import com.inttra.atlantida.id.CompactIntegerIdFactory;
import com.inttra.atlantida.id.IdFactory;
import com.inttra.mercury.auth.model.Token;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.cam.MutableClock;
import com.inttra.mercury.cam.bookingnotice.report.ReportPresenterFactory;
import com.inttra.mercury.cam.bookingnotice.report.excel.ExcelReportPresenterFactory;
import com.inttra.mercury.cam.config.DynamoDbConfig;
import com.inttra.mercury.cam.core.InttraSecurityContext;
import com.inttra.mercury.cam.core.rules.LocalDynamoDBCreationRule;
import com.inttra.mercury.cam.core.service.external.AuthClient;
import com.inttra.mercury.cam.core.service.external.CarrierServiceServiceClient;
import com.inttra.mercury.cam.core.service.external.NetworkParticipantServiceClient;
import com.inttra.mercury.cam.customer.model.Customer;
import com.inttra.mercury.cam.forecast.model.Forecast;
import com.inttra.mercury.cam.supply.model.Supply;
import com.inttra.mercury.config.ServiceDefinition;
import com.inttra.mercury.rest.ServiceLocator;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.stubbing.Answer;

import javax.ws.rs.client.Client;
import javax.ws.rs.client.ClientBuilder;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Optional;
import java.util.concurrent.Executor;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import static com.inttra.mercury.cam.config.CustomerStreamWorkerConfig.IDLE_TIME_BETWEEN_READS;
import static com.inttra.mercury.cam.config.CustomerStreamWorkerConfig.LOCK_TABLE_NAME;
import static com.inttra.mercury.cam.config.CustomerStreamWorkerConfig.MAX_RECORDS;
import static com.inttra.mercury.cam.config.CustomerStreamWorkerConfig.WORKER_ID;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.BDDMockito.given;

public class GuiceTestModule extends AbstractModule {

    private MutableClock clock = new MutableClock(Clock.fixed(Instant.parse("2017-10-09T10:15:30.00Z"), ZoneOffset.UTC));
    private WireMockServer networkServicesServer = new WireMockServer(Options.DYNAMIC_PORT);

    @Mock
    private NetworkParticipantServiceClient networkParticipantServiceClientMock;
    @Mock
    private CarrierServiceServiceClient carrierServiceClientMock;
    @Mock
    private ServiceLocator serviceLocatorMock;
    @Mock
    private AuthClient authClientMock;

    private final User currentUser;
    private final DynamoDBMapper dbMapper;
    private final DynamoDB dynamoDB;
    private final DynamoDbConfig dynamoDbConfig;
    private final AmazonDynamoDBStreams dynamoStreams;

    public GuiceTestModule(User currentUser,
                           DynamoDBMapper dbMapper,
                           LocalDynamoDBCreationRule dynamoDBCreationRule) {
        MockitoAnnotations.initMocks(this);
        this.currentUser = currentUser;
        this.dbMapper = dbMapper;
        this.dynamoDB = dynamoDBCreationRule.getDynamoDB();
        this.dynamoDbConfig = dynamoDBCreationRule.getDynamoDbConfig();
        this.dynamoStreams = dynamoDBCreationRule.getAmazonDynamoDBStreams();
    }

    @Override
    protected void configure() {
        ExecutorService executorService = Executors.newCachedThreadPool();
        bind(Executor.class).toInstance(executorService);
        bind(ExecutorService.class).toInstance(executorService);
        bind(InttraSecurityContext.class).toInstance(new InttraSecurityContext(() -> currentUser));
        bind(DynamoDBMapper.class).toInstance(dbMapper);
        bind(new TypeLiteral<DynamoDBTableMapper<Forecast, String, ?>>() {
        })
                .toInstance(dbMapper.newTableMapper(Forecast.class));
        bind(new TypeLiteral<DynamoDBTableMapper<Supply, String, ?>>() {
        })
                .toInstance(dbMapper.newTableMapper(Supply.class));
        bind(MutableClock.class).toInstance(clock);
        bind(Clock.class).toInstance(clock);
        bind(IdFactory.class).to(CompactIntegerIdFactory.class).in(Singleton.class);
        bind(DynamoDB.class).toInstance(dynamoDB);
        bind(DynamoDbConfig.class).toInstance(dynamoDbConfig);
        bind(Client.class).toInstance(ClientBuilder.newClient());
        bind(ServiceLocator.class).toInstance(serviceLocatorMock);
        bind(AuthClient.class).toInstance(authClientMock);
        bind(WireMockServer.class).toInstance(networkServicesServer);
        bind(ReportPresenterFactory.class).to(ExcelReportPresenterFactory.class);

        given(authClientMock.getToken()).willReturn(new Token());

        bindDynamoStreamWorker();

        initMockServer();
    }

    private void bindDynamoStreamWorker() {
        String tableName = dynamoDbConfig.getTableName(Customer.class);
        String latestStreamArn = dynamoDbConfig.getClient().describeTable(tableName)
                .getTable().getLatestStreamArn();

        bind(AmazonDynamoDBStreamsAdapterClient.class).toInstance(new AmazonDynamoDBStreamsAdapterClient(dynamoStreams));
        bind(KinesisClientLibConfiguration.class).toInstance(new KinesisClientLibConfiguration(LOCK_TABLE_NAME, latestStreamArn, new DefaultAWSCredentialsProviderChain(), WORKER_ID)
                .withRegionName(null)
                .withMaxRecords(MAX_RECORDS)
                .withIdleTimeBetweenReadsInMillis(IDLE_TIME_BETWEEN_READS)
                .withInitialPositionInStream(InitialPositionInStream.TRIM_HORIZON));
    }

    private void initMockServer() {
        networkServicesServer.start();

        final String networkServicesHostPort = "http://localhost:" + networkServicesServer.port();
        ImmutableMap<String, String> serviceUrls = ImmutableMap.<String, String>builder()
                .put("geography", networkServicesHostPort)
                .put("carrier-service", networkServicesHostPort)
                .put("network-participant", networkServicesHostPort)
                .put("reference-data-service", networkServicesHostPort)
                .build();

        given(serviceLocatorMock.findService(anyString())).willAnswer((Answer<Optional<ServiceDefinition>>) invocation -> {
            String serviceName = invocation.getArgument(0);
            return Optional.of(new ServiceDefinition(serviceName, serviceUrls.get(serviceName)));
        });
    }
}
