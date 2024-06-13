package com.inttra.mercury.watermill.bookingaperak;

import com.google.inject.Injector;
import com.inttra.mercury.InttraServer;
import com.inttra.mercury.watermill.bookingaperak.config.WatermillBKAperakApplicationInjector;
import com.inttra.mercury.watermill.bookingaperak.config.WatermillBookingAperakConfig;
import com.inttra.mercury.watermill.commons.sqs.ListenerManager;
import io.dropwizard.core.setup.Environment;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class WatermillBKAperakApplication {

    public static InttraServer<WatermillBookingAperakConfig> newServer() {
        return InttraServer.<WatermillBookingAperakConfig>builder()
                .configurationClass(WatermillBookingAperakConfig.class)
                .moduleGenerator(WatermillBKAperakApplicationInjector::generator)
                .postSetupHook(WatermillBKAperakApplication::startListener)
                .build();
    }

    public static void main(final String[] args) throws Exception {
        log.info("Starting Watermill Publisher for Booking Aperak...");
        InttraServer<WatermillBookingAperakConfig> server = newServer();
        server.run(args);
    }

    private static void startListener(WatermillBookingAperakConfig config, Environment env, Injector injector)
            throws Exception {
        final ListenerManager listenerManager = injector.getInstance(ListenerManager.class);
        env.lifecycle().manage(listenerManager);
    }
}
