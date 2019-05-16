package com.inttra.mercury.bkfeed.config;

import com.amazonaws.services.dynamodbv2.AmazonDynamoDB;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapperConfig;
import com.google.inject.AbstractModule;
import com.google.inject.Provides;
import com.google.inject.name.Names;
import com.inttra.mercury.bkfeed.listener.CBookingFeedTask;
import com.inttra.mercury.bkfeed.listener.MQListener;
import com.inttra.mercury.booking.dynamodb.DynamoSupport;
import com.inttra.mercury.common.listener.mq.Listener;
import com.inttra.mercury.common.listener.mq.MQConfig;
import com.inttra.mercury.common.listener.mq.MQService;
import com.inttra.mercury.common.networkservices.alias.ParticipantsAliasService;
import com.inttra.mercury.common.networkservices.alias.ParticipantsAliasServiceCacheImpl;
import com.inttra.mercury.common.networkservices.geography.GeographyService;
import com.inttra.mercury.common.networkservices.geography.GeographyServiceCacheImpl;
import com.inttra.mercury.common.networkservices.participant.NetworkParticipantService;
import com.inttra.mercury.common.networkservices.participant.NetworkParticipantServiceCacheImpl;
import com.inttra.mercury.common.networkservices.referencedata.ReferenceDataService;
import com.inttra.mercury.common.networkservices.referencedata.ReferenceDataServiceCacheImpl;
import com.inttra.mercury.config.ServiceDefinition;
import io.dropwizard.jdbi.DBIFactory;
import io.dropwizard.setup.Environment;
import org.skife.jdbi.v2.DBI;

import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

public class BookingPIApplicationInjector extends AbstractModule {

    private BookingPIApplicationConfig bookingPIApplicationConfig;

    private Environment environment;

    BookingPIApplicationInjector(BookingPIApplicationConfig bookingPIApplicationConfig, Environment environment) {
        this.bookingPIApplicationConfig = bookingPIApplicationConfig;
        this.environment = environment;
    }

    public static BookingPIApplicationInjector generator(BookingPIApplicationConfig bc, Environment environment) {
        return new BookingPIApplicationInjector(bc, environment);
    }

    @Provides
    public List<Listener> bridgeListener(CBookingFeedTask bookingFeedTask, BookingPIApplicationConfig bc) throws Exception {
        return IntStream.rangeClosed(1, bc.getListenerThreads())
                .boxed()
                .map(value -> {
                            try {
                                return new MQListener(
                                        bookingPIApplicationConfig,
                                        new MQService(bookingPIApplicationConfig.getMqPickupConfig()), bookingFeedTask);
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
        bind(MQConfig.class).toInstance(bookingPIApplicationConfig.getMqPickupConfig());
        final DBIFactory factory = new DBIFactory();
        try {
            DBI jdbi = factory.build(environment, bookingPIApplicationConfig.getDataSourceFactory(), "oracle");
            bind(DBI.class).toInstance(jdbi);
        } catch (ClassNotFoundException e) {
            throw new RuntimeException(e);
        }


        AmazonDynamoDB client = DynamoSupport.newClient(bookingPIApplicationConfig.getDynamoDbConfig());
        bind(AmazonDynamoDB.class).toInstance(client);

        DynamoDBMapperConfig dynamoDBMapperConfig = DynamoSupport.newDynamoDBMapperConfig(bookingPIApplicationConfig.getDynamoDbConfig());
        bind(DynamoDBMapperConfig.class).toInstance(dynamoDBMapperConfig);

        DynamoDBMapper mapper = DynamoSupport.newMapper(client, bookingPIApplicationConfig.getDynamoDbConfig(), dynamoDBMapperConfig);
        bind(DynamoDBMapper.class).toInstance(mapper);

        if (bookingPIApplicationConfig.getServiceDefinitions() != null) {
            bookingPIApplicationConfig.getServiceDefinitions()
                    .forEach(sd -> bind(ServiceDefinition.class)
                            .annotatedWith(Names.named(sd.getName()))
                            .toInstance(sd));
        }

        bind(GeographyService.class).to(GeographyServiceCacheImpl.class);
        bind(ReferenceDataService.class).to(ReferenceDataServiceCacheImpl.class);
        bind(NetworkParticipantService.class).to(NetworkParticipantServiceCacheImpl.class);
        bind(ParticipantsAliasService.class).to(ParticipantsAliasServiceCacheImpl.class);
    }
}
