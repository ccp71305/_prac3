package com.inttra.mercury.watermill.booking;

import com.google.inject.Injector;
import com.inttra.mercury.InttraServer;
import com.inttra.mercury.watermill.booking.config.WatermillBKApplicationConfig;
import com.inttra.mercury.watermill.booking.config.WatermillBKApplicationInjector;
import com.inttra.mercury.watermill.commons.sqs.ListenerManager;
import io.dropwizard.setup.Environment;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class WatermillBKApplication {

    private static final Logger logger = LoggerFactory.getLogger(WatermillBKApplication.class);

    public static InttraServer<WatermillBKApplicationConfig> newServer() {
        return InttraServer.<WatermillBKApplicationConfig>builder()
                .configurationClass(WatermillBKApplicationConfig.class)
                .moduleGenerator(WatermillBKApplicationInjector::generator)
                .postSetupHook(WatermillBKApplication::startListener)
                .build();
    }

    public static void main(final String[] args) throws Exception {
        logger.info("Starting Watermill Publisher for Booking...");
        InttraServer<WatermillBKApplicationConfig> server = newServer();
        server.run(args);
    }

    private static void startListener(WatermillBKApplicationConfig config, Environment env, Injector injector)
            throws Exception {
        final ListenerManager listenerManager = injector.getInstance(ListenerManager.class);
        env.lifecycle().manage(listenerManager);
    }
}
