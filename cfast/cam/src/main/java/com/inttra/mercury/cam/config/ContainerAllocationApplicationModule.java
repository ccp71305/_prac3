package com.inttra.mercury.cam.config;

import com.amazonaws.auth.DefaultAWSCredentialsProviderChain;
import com.amazonaws.client.builder.AwsClientBuilder;
import com.amazonaws.services.dynamodbv2.AmazonDynamoDB;
import com.amazonaws.services.dynamodbv2.AmazonDynamoDBClientBuilder;
import com.amazonaws.services.dynamodbv2.AmazonDynamoDBLockClient;
import com.amazonaws.services.dynamodbv2.AmazonDynamoDBLockClientOptions;
import com.amazonaws.services.dynamodbv2.AmazonDynamoDBStreams;
import com.amazonaws.services.dynamodbv2.AmazonDynamoDBStreamsClientBuilder;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTableMapper;
import com.amazonaws.services.dynamodbv2.document.DynamoDB;
import com.amazonaws.services.dynamodbv2.streamsadapter.AmazonDynamoDBStreamsAdapterClient;
import com.amazonaws.services.kinesis.clientlibrary.lib.worker.InitialPositionInStream;
import com.amazonaws.services.kinesis.clientlibrary.lib.worker.KinesisClientLibConfiguration;
import com.amazonaws.services.kinesis.clientlibrary.lib.worker.Worker;
import com.amazonaws.services.s3.AmazonS3;
import com.amazonaws.services.s3.AmazonS3ClientBuilder;
import com.coreoz.wisp.Job;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.inject.AbstractModule;
import com.google.inject.Provider;
import com.google.inject.Singleton;
import com.google.inject.TypeLiteral;
import com.google.inject.servlet.GuiceFilter;
import com.inttra.atlantida.clock.DeterministicClockProvider;
import com.inttra.atlantida.id.CompactIntegerIdFactory;
import com.inttra.atlantida.id.IdFactory;
import com.inttra.atlantida.id.RandomIdFactory;
import com.inttra.mercury.cam.GuiceServletModule;
import com.inttra.mercury.cam.audit.MyBatisAuditModule;
import com.inttra.mercury.cam.audit.mapper.AuditRepository;
import com.inttra.mercury.cam.bookingnotice.LockClient;
import com.inttra.mercury.cam.bookingnotice.persistence.PersistenceModule;
import com.inttra.mercury.cam.customer.model.Customer;
import com.inttra.mercury.cam.forecast.model.Forecast;
import com.inttra.mercury.cam.redshift.MyBatisRedshiftModule;
import com.inttra.mercury.cam.redshift.mapper.BookingRepository;
import com.inttra.mercury.cam.supply.model.Supply;
import com.inttra.mercury.module.JestModule;
import io.dropwizard.setup.Environment;
import org.glassfish.jersey.media.multipart.MultiPartFeature;

import javax.servlet.DispatcherType;
import javax.sql.DataSource;
import java.time.Clock;
import java.util.EnumSet;
import java.util.Optional;
import java.util.concurrent.Executor;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import static com.inttra.mercury.cam.config.CustomerStreamWorkerConfig.IDLE_TIME_BETWEEN_READS;
import static com.inttra.mercury.cam.config.CustomerStreamWorkerConfig.LOCK_TABLE_NAME;
import static com.inttra.mercury.cam.config.CustomerStreamWorkerConfig.MAX_RECORDS;
import static com.inttra.mercury.cam.config.CustomerStreamWorkerConfig.WORKER_ID;
import static org.apache.commons.lang.StringUtils.isBlank;

public class ContainerAllocationApplicationModule extends AbstractModule {

    private final ContainerAllocationConfig config;
    private final Environment environment;

    private static final String REDSHIFT_DATASOURCE_NAME = "redshiftDatasource";
    private static final String AUDIT_DATASOURCE_NAME = "auditDatasource";

    public ContainerAllocationApplicationModule(ContainerAllocationConfig config, Environment environment) {
        this.config = config;
        this.environment = environment;
    }

    @Override
    protected void configure() {
        install(new GuiceServletModule(environment));

        bind(Environment.class).toInstance(environment);
        bind(ObjectMapper.class).toInstance(environment.getObjectMapper());

        final AmazonDynamoDB dynamoDbClient = AmazonDynamoDBClientBuilder.standard()
                .withEndpointConfiguration(getEndpointConfiguration().orElse(null))
                .build();

        final AmazonS3 s3Client = AmazonS3ClientBuilder.defaultClient();

        final AmazonDynamoDBLockClient dynamoDBLockClient = new AmazonDynamoDBLockClient(
                AmazonDynamoDBLockClientOptions.builder(dynamoDbClient, config.getDynamoDBPrefix() + LockClient.LOCK_TABLE)
                        .withTimeUnit(TimeUnit.SECONDS)
                        .withLeaseDuration(30L)
                        .withHeartbeatPeriod(3L)
                        .withCreateHeartbeatBackgroundThread(true)
                        .build());

        final String prefix = (config.getDynamoDBPrefix() != null) ? config.getDynamoDBPrefix() : "";

        DynamoDbConfig dynamoDbConfig = new DynamoDbConfig(dynamoDbClient, prefix);

        ExecutorService executorService = Executors.newCachedThreadPool();

        // Reuse mapper for ORM as documented in aws
        DynamoDBMapper mapper = dynamoDbConfig.createMapper();
        bind(AmazonDynamoDB.class).toInstance(dynamoDbClient);
        bind(DynamoDB.class).toInstance(new DynamoDB(dynamoDbClient));
        bind(DynamoDbConfig.class).toInstance(dynamoDbConfig);
        bind(AmazonS3.class).toInstance(s3Client);
        bind(new TypeLiteral<DynamoDBTableMapper<Forecast, String, ?>>() {
        })
                .toInstance(mapper.newTableMapper(Forecast.class));
        bind(new TypeLiteral<DynamoDBTableMapper<Supply, String, ?>>() {
        })
                .toInstance(mapper.newTableMapper(Supply.class));
        bind(DynamoDBMapper.class).toInstance(mapper);
        bind(AmazonDynamoDBLockClient.class).toInstance(dynamoDBLockClient);

        bind(Executor.class).toInstance(executorService);
        bind(ExecutorService.class).toInstance(executorService);
        bind(Clock.class).toProvider(clockProvider());
        bind(IdFactory.class).to(getIdFactory()).in(Singleton.class);

        BookingNoticePollerConfig bookingNoticePollerConfig = config.getBookingNoticePollerConfig();
        if (bookingNoticePollerConfig != null) {
            bind(BookingNoticePollerConfig.class).toInstance(bookingNoticePollerConfig);

            if (bookingNoticePollerConfig.getBookingNoticePollIntervalInSec() != null) {
                bind(Job.class).toProvider(PollerJobProvider.class).asEagerSingleton();
            }
        }

        bindRedshiftDatasource();
        bindAuditDatasource();
        install(new JestModule(config.getElasticSearchServiceConfig()));
        install(new PersistenceModule());

        environment.jersey().register(MultiPartFeature.class);

        environment.servlets().addFilter("guice-filter", GuiceFilter.class)
                .addMappingForUrlPatterns(EnumSet.of(DispatcherType.REQUEST), true, "*");

        bindDynamoStreamWorker(dynamoDbConfig);
    }

    private Class<? extends IdFactory> getIdFactory() {
        if (config.getTestingConfig() != null && config.getTestingConfig().isUseCompactIntegerIdGenerator()) {
            return CompactIntegerIdFactory.class;
        }
        return RandomIdFactory.class;
    }

    private void bindDynamoStreamWorker(DynamoDbConfig dynamoDbConfig) {
        String tableName = dynamoDbConfig.getTableName(Customer.class);
        String latestStreamArn = dynamoDbConfig.getClient().describeTable(tableName)
                .getTable().getLatestStreamArn();

        if (isBlank(latestStreamArn)) {
            throw new RuntimeException("Unable to start application without stream enabled: " + tableName);
        }
        final AmazonDynamoDBStreams dynamoDBStreams = AmazonDynamoDBStreamsClientBuilder.standard()
                .withEndpointConfiguration(getEndpointConfiguration().orElse(null))
                .build();
        bind(AmazonDynamoDBStreamsAdapterClient.class).toInstance(new AmazonDynamoDBStreamsAdapterClient(dynamoDBStreams));
        bind(KinesisClientLibConfiguration.class).toInstance(
                new KinesisClientLibConfiguration(dynamoDbConfig.getResourcePrefix() + LOCK_TABLE_NAME,
                        latestStreamArn, new DefaultAWSCredentialsProviderChain(), WORKER_ID)
                        .withMaxRecords(MAX_RECORDS)
                        .withIdleTimeBetweenReadsInMillis(IDLE_TIME_BETWEEN_READS)
                        .withInitialPositionInStream(InitialPositionInStream.TRIM_HORIZON));

        bind(Worker.class).toProvider(CustomerStreamWorkerProvider.class).asEagerSingleton();
    }

    private void bindRedshiftDatasource() {
        if (config.getRedshiftDataSource() != null) {
            DataSource redshiftDatasource = config.getRedshiftDataSource().build(environment.metrics(), REDSHIFT_DATASOURCE_NAME);
            install(new MyBatisRedshiftModule(redshiftDatasource));
        } else {
            bind(BookingRepository.class).toInstance((processIds, bookerIds, bookingStatuses, referenceTypes, partyTypes) -> {
                throw new MisconfigurationException("Redshift datasource is not configured");
            });
        }
    }

    private void bindAuditDatasource() {
        if (config.getAuditDataSource() != null) {
            DataSource auditDataSource = config.getAuditDataSource().build(environment.metrics(), AUDIT_DATASOURCE_NAME);
            install(new MyBatisAuditModule(auditDataSource));
        } else {
            bind(AuditRepository.class).toInstance((fromProcessId, loadType, targetName, batchLoadStatus, batchName) -> {
                throw new MisconfigurationException("Audit datasource is not configured");
            });
        }
    }

    private Optional<AwsClientBuilder.EndpointConfiguration> getEndpointConfiguration() {
        TestingPurposeConfig testingConfig = config.getTestingConfig();
        if (testingConfig != null && testingConfig.getServiceEndpoint() != null && testingConfig.getSigningRegion() != null) {
            return Optional.of(new AwsClientBuilder.EndpointConfiguration(testingConfig.getServiceEndpoint(), testingConfig.getSigningRegion()));
        }
        return Optional.empty();
    }

    private Provider<Clock> clockProvider() {
        TestingPurposeConfig testingConfig = config.getTestingConfig();
        return testingConfig != null ? deterministicClockProvider(testingConfig) : Clock::systemUTC;
    }

    private Provider<Clock> deterministicClockProvider(TestingPurposeConfig testingPurposeConfig) {
        DeterministicClockProvider deterministicClockProvider =
                new DeterministicClockProvider(testingPurposeConfig.getClockFilePath());
        return deterministicClockProvider::get;
    }
}
