package com.inttra.mercury.watermill.booking;

import com.google.inject.Injector;
import com.inttra.mercury.InttraServer;
import com.inttra.mercury.watermill.booking.config.WatermillBKApplicationInjector;
import com.inttra.mercury.watermill.booking.config.WatermillBookingConfig;
import com.inttra.mercury.watermill.commons.sqs.ListenerManager;
import io.dropwizard.core.setup.Environment;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class WatermillBKApplication {

    public static InttraServer<WatermillBookingConfig> newServer() {
        return InttraServer.<WatermillBookingConfig>builder()
                .configurationClass(WatermillBookingConfig.class)
                .moduleGenerator(WatermillBKApplicationInjector::generator)
                .postSetupHook(WatermillBKApplication::startListener)
                .build();
    }

    public static void main(final String[] args) throws Exception {
        log.info("Starting Watermill Publisher for Booking...");
        InttraServer<WatermillBookingConfig> server = newServer();
        server.run(args);
    }

    private static void startListener(WatermillBookingConfig config, Environment env, Injector injector)
            throws Exception {
        final ListenerManager listenerManager = injector.getInstance(ListenerManager.class);
        env.lifecycle().manage(listenerManager);
    }
}
