package com.inttra.mercury.sefeed.config;

import com.amazonaws.services.dynamodbv2.AmazonDynamoDB;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapperConfig;
import com.google.inject.AbstractModule;
import com.google.inject.Provides;
import com.inttra.mercury.common.dynamodb.DynamoSupport;
import com.inttra.mercury.common.listener.mq.Listener;
import com.inttra.mercury.common.listener.mq.MQService;
import com.inttra.mercury.sefeed.listener.CStatusEventFeedTask;
import com.inttra.mercury.sefeed.listener.MQListener;
import io.dropwizard.jdbi.DBIFactory;
import io.dropwizard.setup.Environment;
import lombok.extern.slf4j.Slf4j;
import org.skife.jdbi.v2.DBI;

import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

import static com.inttra.mercury.common.dynamodb.DynamoSupport.newDynamoDBMapperConfig;
import static com.inttra.mercury.common.dynamodb.DynamoSupport.newMapper;

@Slf4j
public class StatusEventPIApplicationInjector extends AbstractModule {

    private StatusEventPIApplicationConfig sePIApplicationConfig;

    private Environment environment;

    StatusEventPIApplicationInjector(StatusEventPIApplicationConfig sePIApplicationConfig, Environment environment) {
        this.sePIApplicationConfig = sePIApplicationConfig;
        this.environment = environment;
    }

    public static StatusEventPIApplicationInjector generator(StatusEventPIApplicationConfig bc, Environment environment) {
        return new StatusEventPIApplicationInjector(bc, environment);
    }

    @Provides
    public List<Listener> bridgeListener(CStatusEventFeedTask statusEventFeedTask, StatusEventPIApplicationConfig seApplicationConfig) throws Exception {
        return IntStream.rangeClosed(1, seApplicationConfig.getListenerThreads())
                .boxed()
                .map(value -> {
                            try {
                                return new MQListener(
                                        seApplicationConfig,
                                        new MQService(seApplicationConfig.getMqPickupConfig()), statusEventFeedTask);
                            } catch (Exception e) {
                                throw new RuntimeException(e);
                            }
                        }
                )
                .collect(Collectors.toList());
    }


    @Override
    public void configure() {
        bind(com.inttra.mercury.common.listener.mq.Listener.class).to(MQListener.class);
        final DBIFactory factory = new DBIFactory();
        try {
            DBI jdbi = factory.build(environment, sePIApplicationConfig.getDataSourceFactory(), "oracle");
            bind(DBI.class).toInstance(jdbi);
        } catch (ClassNotFoundException e) {
            throw new RuntimeException(e);
        }

        AmazonDynamoDB client = DynamoSupport.newClient(sePIApplicationConfig.getDynamoDbConfig());
        bind(AmazonDynamoDB.class).toInstance(client);

        DynamoDBMapperConfig dynamoDBMapperConfig = newDynamoDBMapperConfig(sePIApplicationConfig.getDynamoDbConfig());
        bind(DynamoDBMapperConfig.class).toInstance(dynamoDBMapperConfig);

        DynamoDBMapper mapper = newMapper(client, sePIApplicationConfig.getDynamoDbConfig(), dynamoDBMapperConfig);
        bind(DynamoDBMapper.class).toInstance(mapper);
    }
}
