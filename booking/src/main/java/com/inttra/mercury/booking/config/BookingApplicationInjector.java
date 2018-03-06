package com.inttra.mercury.booking.config;

import com.amazonaws.services.dynamodbv2.AmazonDynamoDB;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.google.inject.AbstractModule;
import com.google.inject.name.Names;
import com.inttra.mercury.booking.dao.DynamoSupport;
import com.inttra.mercury.config.ServiceDefinition;
import com.inttra.mercury.module.JestModule;

import io.dropwizard.setup.Environment;

public class BookingApplicationInjector extends AbstractModule {

    private BookingConfig bookingConfig;

    public BookingApplicationInjector(BookingConfig bookingConfig) {
        this.bookingConfig = bookingConfig;
    }

    public static BookingApplicationInjector generator(BookingConfig bc, Environment environment) {
        return new BookingApplicationInjector(bc);
    }

    @Override
    public void configure() {

        AmazonDynamoDB client = DynamoSupport.newClient(bookingConfig);
        bind(AmazonDynamoDB.class).toInstance(client);

        DynamoDBMapper mapper = DynamoSupport.newMapper(client, bookingConfig);
        bind(DynamoDBMapper.class).toInstance(mapper);

        if (bookingConfig.getServiceDefinitions() != null) {
            bookingConfig.getServiceDefinitions()
                    .forEach(sd -> bind(ServiceDefinition.class)
                            .annotatedWith(Names.named(sd.getName()))
                            .toInstance(sd));
        }
        
        install(new JestModule(bookingConfig.getElasticsearchConfig()));
        
        bind(ElasticsearchConfig.class).toInstance(bookingConfig.getElasticsearchConfig());
        
    }


}
