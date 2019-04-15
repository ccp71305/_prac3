package com.inttra.mercury.bkfeed.config;

import com.google.inject.AbstractModule;
import com.google.inject.Provides;
import com.google.inject.Singleton;
import com.inttra.mercury.bkfeed.listener.MQListener;
import com.inttra.mercury.common.listener.MQService;
import io.dropwizard.setup.Environment;

public class BookingPIApplicationInjector extends AbstractModule {

    private BookingPIApplicationConfig bookingPIApplicationConfig;

    private Environment environment;

    public BookingPIApplicationInjector(BookingPIApplicationConfig bookingPIApplicationConfig, Environment environment) {
        this.bookingPIApplicationConfig = bookingPIApplicationConfig;
        this.environment = environment;
    }

    public static BookingPIApplicationInjector generator(BookingPIApplicationConfig bc, Environment environment) {
        return new BookingPIApplicationInjector(bc, environment);
    }

    @Provides
    @Singleton
    public MQListener bridgeListener() throws Exception {
        if (System.getenv("MQ_USER_ID") == null || System.getenv("MQ_PASSWORD") == null) {
            throw new RuntimeException("MQ Credentials not found");
        }
        bookingPIApplicationConfig.getMqPickupConfig().setUserId(System.getenv("MQ_USER_ID"));
        bookingPIApplicationConfig.getMqPickupConfig().setPassword(System.getenv("MQ_PASSWORD"));
        return new MQListener(
                bookingPIApplicationConfig,
                new MQService(bookingPIApplicationConfig.getMqPickupConfig()),
                null);
    }

    @Override
    public void configure() {
        bind(com.inttra.mercury.common.listener.Listener.class).to(MQListener.class);
    }
}
