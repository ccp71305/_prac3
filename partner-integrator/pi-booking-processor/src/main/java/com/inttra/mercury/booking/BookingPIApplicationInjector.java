package com.inttra.mercury.booking;

import com.google.inject.AbstractModule;
import com.google.inject.Provides;
import com.google.inject.Singleton;
import com.inttra.mercury.listener.BridgeListener;
import com.inttra.mercury.listener.Listener;
import com.inttra.mercury.mq.MQService;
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
    public BridgeListener bridgeListener() throws Exception {
       // AppianWayConfig awConfig = bookingConfig.getAppianWayConfig();
        if (System.getenv("MQ_USER_ID") == null || System.getenv("MQ_PASSWORD") == null) {
            throw new RuntimeException("MQ Credentials not found");
        }
        bookingPIApplicationConfig.getMqPickupConfig().setUserId(System.getenv("MQ_USER_ID"));
        bookingPIApplicationConfig.getMqPickupConfig().setPassword(System.getenv("MQ_PASSWORD"));

        return new BridgeListener(
                bookingPIApplicationConfig,
                new MQService(bookingPIApplicationConfig),
                null);

    }

    @Override
    public void configure() {

        bind(Listener.class).to(BridgeListener.class);
    }

}
