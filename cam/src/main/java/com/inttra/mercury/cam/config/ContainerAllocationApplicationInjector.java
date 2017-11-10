package com.inttra.mercury.cam.config;

import com.amazonaws.auth.DefaultAWSCredentialsProviderChain;
import com.amazonaws.regions.Regions;
import com.amazonaws.services.dynamodbv2.AmazonDynamoDB;
import com.amazonaws.services.dynamodbv2.AmazonDynamoDBClientBuilder;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapperConfig;
import com.google.inject.AbstractModule;
import com.inttra.mercury.cam.redshift.MyBatisRedshiftModule;
import com.inttra.mercury.cam.redshift.mapper.BookingRepository;
import io.dropwizard.setup.Environment;
import org.glassfish.jersey.media.multipart.MultiPartFeature;

import javax.sql.DataSource;

public class ContainerAllocationApplicationInjector extends AbstractModule {
    private final ContainerAllocationConfig config;
    private final Environment environment;

    private static final String REDSHIFT_DATASOURCE_NAME = "redshift";

    public ContainerAllocationApplicationInjector(ContainerAllocationConfig config, Environment environment) {
        this.config = config;
        this.environment = environment;
    }

    @Override
    protected void configure() {
        bind(Environment.class).toInstance(environment);

        // DynamoDB client
        AmazonDynamoDB client = AmazonDynamoDBClientBuilder.standard()
                .withRegion(Regions.US_EAST_1)
                .withCredentials(new DefaultAWSCredentialsProviderChain())
                .build();

        final String prefix = (config.getDynamoDBPrefix() != null) ? config.getDynamoDBPrefix() : "";

        DynamoDBMapperConfig.Builder builder = DynamoDBMapperConfig.builder();
        builder.setTableNameResolver((cl, c) -> prefix + cl.getSimpleName().toLowerCase());
        builder.setObjectTableNameResolver((o, c) -> prefix + o.getClass().getSimpleName().toLowerCase());

        DynamoDBMapperConfig dynamoDBMapperConfig = builder.build();

        // Reuse mapper for ORM as documented in aws
        DynamoDBMapper mapper = new DynamoDBMapper(client, dynamoDBMapperConfig);
        bind(AmazonDynamoDB.class).toInstance(client);
        bind(DynamoDBMapper.class).toInstance(mapper);

        environment.jersey().register(MultiPartFeature.class);

        if (config.getRedshiftDataSource() != null) {
            DataSource redshiftDatasource = config.getRedshiftDataSource().build(environment.metrics(), REDSHIFT_DATASOURCE_NAME);
            install(new MyBatisRedshiftModule(redshiftDatasource));
        } else {
            bind(BookingRepository.class).toInstance((processIds, bookerIds, bookingStatuses, referenceTypes, partyTypes) -> {
                throw new RuntimeException("Redshift datasource is not configured");
            });
        }
    }
}
