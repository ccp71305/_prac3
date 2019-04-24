package com.inttra.mercury.bkfeed.config;

import com.google.inject.AbstractModule;
import com.google.inject.Provides;
import com.google.inject.Singleton;
import com.inttra.mercury.bkfeed.listener.CBookingFeedTask;
import com.inttra.mercury.bkfeed.listener.MQListener;
import com.inttra.mercury.common.listener.MQService;
import com.inttra.mercury.config.ParameterStoreLookup;
import io.dropwizard.jdbi.DBIFactory;
import io.dropwizard.setup.Environment;
import org.skife.jdbi.v2.DBI;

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
    @Singleton
    public MQListener bridgeListener(CBookingFeedTask bookingFeedTask, BookingPIApplicationConfig bc) throws Exception {
        String password;
        if (bc.isUsePassThrough()) {
            password = bc.getMqPickupConfig().getPassword();
        } else {
            ParameterStoreLookup parameterStoreLookup = new ParameterStoreLookup();
            password = parameterStoreLookup.lookup(bc.getMqPickupConfig().getPassword());
        }
        bookingPIApplicationConfig.getMqPickupConfig().setUserId(bc.getMqPickupConfig().getUserId());
        bookingPIApplicationConfig.getMqPickupConfig().setPassword(password);
        return new MQListener(
                bookingPIApplicationConfig,
                new MQService(bookingPIApplicationConfig.getMqPickupConfig()), bookingFeedTask);
    }

    @Override
    public void configure() {
        bind(com.inttra.mercury.common.listener.Listener.class).to(MQListener.class);
        final DBIFactory factory = new DBIFactory();
        try {
            DBI jdbi = factory.build(environment, bookingPIApplicationConfig.getDataSourceFactory(), "oracle");
            bind(DBI.class).toInstance(jdbi);
        } catch (ClassNotFoundException e) {
            throw new RuntimeException(e);
        }
    }
}
