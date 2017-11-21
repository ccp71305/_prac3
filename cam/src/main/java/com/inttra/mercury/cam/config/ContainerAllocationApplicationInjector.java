package com.inttra.mercury.cam.config;

import com.amazonaws.auth.DefaultAWSCredentialsProviderChain;
import com.amazonaws.regions.Regions;
import com.amazonaws.services.dynamodbv2.AmazonDynamoDB;
import com.amazonaws.services.dynamodbv2.AmazonDynamoDBClientBuilder;
import com.amazonaws.services.dynamodbv2.AmazonDynamoDBLockClient;
import com.amazonaws.services.dynamodbv2.AmazonDynamoDBLockClientOptions;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapperConfig;
import com.amazonaws.services.s3.AmazonS3;
import com.amazonaws.services.s3.AmazonS3ClientBuilder;
import com.coreoz.wisp.Job;
import com.coreoz.wisp.Scheduler;
import com.google.inject.AbstractModule;
import com.google.inject.Provides;
import com.google.inject.Singleton;
import com.google.inject.name.Named;
import com.inttra.mercury.cam.audit.MyBatisAuditModule;
import com.inttra.mercury.cam.audit.mapper.AuditRepository;
import com.inttra.mercury.cam.bookingnotice.BookingNoticePoller;
import com.inttra.mercury.cam.bookingnotice.LockClient;
import com.inttra.mercury.cam.redshift.MyBatisRedshiftModule;
import com.inttra.mercury.cam.redshift.mapper.BookingRepository;
import io.dropwizard.setup.Environment;
import org.glassfish.jersey.media.multipart.MultiPartFeature;

import javax.sql.DataSource;
import java.time.Duration;
import java.util.concurrent.TimeUnit;

import static com.coreoz.wisp.schedule.Schedules.fixedDelaySchedule;
import static org.mockito.Mockito.mock;

public class ContainerAllocationApplicationInjector extends AbstractModule {

    private final ContainerAllocationConfig config;
    private final Environment environment;

    private static final String REDSHIFT_DATASOURCE_NAME = "redshiftDatasource";
    private static final String AUDIT_DATASOURCE_NAME = "auditDatasource";

    public ContainerAllocationApplicationInjector(ContainerAllocationConfig config, Environment environment) {
        this.config = config;
        this.environment = environment;
    }

    @Override
    protected void configure() {
        bind(Environment.class).toInstance(environment);

        final AmazonDynamoDB dynamoDbClient = AmazonDynamoDBClientBuilder.standard()
                .withRegion(Regions.US_EAST_1)
                .withCredentials(new DefaultAWSCredentialsProviderChain())
                .build();

        final AmazonS3 s3Client = AmazonS3ClientBuilder.standard()
                .withRegion(Regions.US_EAST_1)
                .withCredentials(new DefaultAWSCredentialsProviderChain())
                .build();

        final AmazonDynamoDBLockClient dynamoDBLockClient = new AmazonDynamoDBLockClient(
                AmazonDynamoDBLockClientOptions.builder(dynamoDbClient, config.getDynamoDBPrefix() + LockClient.LOCK_TABLE)
                        .withTimeUnit(TimeUnit.SECONDS)
                        .withLeaseDuration(10L)
                        .withHeartbeatPeriod(1L)
                        .withCreateHeartbeatBackgroundThread(true)
                        .build());

        final String prefix = (config.getDynamoDBPrefix() != null) ? config.getDynamoDBPrefix() : "";

        DynamoDBMapperConfig.Builder builder = DynamoDBMapperConfig.builder();
        builder.setTableNameResolver((cl, c) -> prefix + cl.getSimpleName().toLowerCase());
        builder.setObjectTableNameResolver((o, c) -> prefix + o.getClass().getSimpleName().toLowerCase());

        DynamoDBMapperConfig dynamoDBMapperConfig = builder.build();

        // Reuse mapper for ORM as documented in aws
        DynamoDBMapper mapper = new DynamoDBMapper(dynamoDbClient, dynamoDBMapperConfig);
        bind(AmazonDynamoDB.class).toInstance(dynamoDbClient);
        bind(AmazonS3.class).toInstance(s3Client);
        bind(DynamoDBMapper.class).toInstance(mapper);
        bind(AmazonDynamoDBLockClient.class).toInstance(dynamoDBLockClient);

        if (config.getBookingNoticePollerConfig() != null) {
            bind(BookingNoticePollerConfig.class).toInstance(config.getBookingNoticePollerConfig());
        }

        bindRedshiftDatasource();
        bindAuditDatasource();

        environment.jersey().register(MultiPartFeature.class);
    }

    @Provides
    @Singleton
    @Named("bookingLoadTrigger")
    private Job bookingLoadTrigger(BookingNoticePoller bookingNoticePoller, BookingNoticePollerConfig config) {
        if (config.getBookingNoticePollIntervalInSec() == null) {
            throw new MisconfigurationException("Booking notice polling interval is not configured");
        }

        if (config.getBookingNoticePollIntervalInSec() == -1) {
            return mock(Job.class);
        }

        Integer pollIntervalInSec = config.getBookingNoticePollIntervalInSec();

        Scheduler scheduler = new Scheduler();

        return scheduler.schedule(bookingNoticePoller::loadNewBookingNotices,
                fixedDelaySchedule(Duration.ofSeconds(pollIntervalInSec)));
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

}
