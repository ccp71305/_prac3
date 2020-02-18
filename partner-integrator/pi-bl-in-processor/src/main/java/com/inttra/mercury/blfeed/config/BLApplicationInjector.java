package com.inttra.mercury.blfeed.config;

import com.amazonaws.services.dynamodbv2.AmazonDynamoDB;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapperConfig;
import com.google.inject.AbstractModule;
import com.google.inject.Provides;
import com.google.inject.name.Names;
import com.inttra.mercury.blfeed.listener.MQListener;
import com.inttra.mercury.blfeed.listener.SIFeedTask;
import com.inttra.mercury.common.dynamodb.DynamoSupport;
import com.inttra.mercury.common.listener.mq.Listener;
import com.inttra.mercury.common.listener.mq.MQConfig;
import com.inttra.mercury.common.listener.mq.MQService;
import com.inttra.mercury.common.networkservices.geography.GeographyService;
import com.inttra.mercury.common.networkservices.geography.GeographyServiceCacheImpl;
import com.inttra.mercury.config.ServiceDefinition;
import io.dropwizard.jdbi.DBIFactory;
import io.dropwizard.setup.Environment;
import org.skife.jdbi.v2.DBI;

import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

public class BLApplicationInjector extends AbstractModule {

    private BLApplicationConfig siPIApplicationConfig;

    private Environment environment;

    BLApplicationInjector(BLApplicationConfig siPIApplicationConfig, Environment environment) {
        this.siPIApplicationConfig = siPIApplicationConfig;
        this.environment = environment;
    }

    public static BLApplicationInjector generator(BLApplicationConfig bc, Environment environment) {
        return new BLApplicationInjector(bc, environment);
    }

    @Provides
    public List<Listener> bridgeListener(SIFeedTask siFeedTask, BLApplicationConfig bc) throws Exception {
        return IntStream.rangeClosed(1, bc.getListenerThreads())
                .boxed()
                .map(value -> {
                            try {
                                return new MQListener(
                                        siPIApplicationConfig,
                                        new MQService(siPIApplicationConfig.getMqPickupConfig()), siFeedTask);
                            } catch (Exception e) {
                                throw new RuntimeException(e);
                            }
                        }
                )
                .collect(Collectors.toList());
    }

    @Override
    public void configure() {
        bind(Listener.class).to(MQListener.class);
        bind(MQConfig.class).toInstance(siPIApplicationConfig.getMqPickupConfig());
        final DBIFactory factory = new DBIFactory();
        try {
            DBI jdbi = factory.build(environment, siPIApplicationConfig.getDataSourceFactory(), "oracle");
            bind(DBI.class).toInstance(jdbi);
        } catch (ClassNotFoundException e) {
            throw new RuntimeException(e);
        }

        AmazonDynamoDB client = DynamoSupport.newClient(siPIApplicationConfig.getDynamoDbConfig());
        bind(AmazonDynamoDB.class).toInstance(client);

        DynamoDBMapperConfig dynamoDBMapperConfig = DynamoSupport.newDynamoDBMapperConfig(siPIApplicationConfig.getDynamoDbConfig());
        bind(DynamoDBMapperConfig.class).toInstance(dynamoDBMapperConfig);

        DynamoDBMapper mapper = DynamoSupport.newMapper(client, siPIApplicationConfig.getDynamoDbConfig(), dynamoDBMapperConfig);
        bind(DynamoDBMapper.class).toInstance(mapper);

        if (siPIApplicationConfig.getServiceDefinitions() != null) {
            siPIApplicationConfig.getServiceDefinitions()
                    .forEach(sd -> bind(ServiceDefinition.class)
                            .annotatedWith(Names.named(sd.getName()))
                            .toInstance(sd));
        }

        bind(GeographyService.class).to(GeographyServiceCacheImpl.class);
    }
}
