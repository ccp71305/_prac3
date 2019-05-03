package com.inttra.mercury.bkfeed;

import com.google.inject.Injector;
import com.inttra.mercury.InttraServer;
import com.inttra.mercury.bkfeed.config.BookingPIApplicationConfig;
import com.inttra.mercury.bkfeed.config.BookingPIApplicationInjector;
import com.inttra.mercury.bkfeed.resources.BookingFeedResource;
import com.inttra.mercury.common.listener.mq.Listener;
import com.inttra.mercury.common.listener.sqs.ListenerManager;
import com.inttra.mercury.common.networkservices.LocalCacheModule;
import io.dropwizard.setup.Environment;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class BookingPIApplication {

    private static final Logger logger = LoggerFactory.getLogger(BookingPIApplication.class);

    public static InttraServer<BookingPIApplicationConfig> newServer() {
        return InttraServer.<BookingPIApplicationConfig>builder()
                .configurationClass(BookingPIApplicationConfig.class)
                .moduleGenerator((c, e) -> new LocalCacheModule(e))
                .moduleGenerator(BookingPIApplicationInjector::generator)
                .postSetupHook(BookingPIApplication::startListener)
                .resource(BookingFeedResource.class)
                .build();
    }

    public static void main(final String[] args) throws Exception {
        logger.info("Starting BookingPIApplication...");
        InttraServer<BookingPIApplicationConfig> server = newServer();
        server.run(args);
    }

    private static void startListener(BookingPIApplicationConfig config, Environment env, Injector injector)
            throws Exception {
        final ListenerManager listenerManager = new ListenerManager(injector.getInstance(Listener.class));
        env.lifecycle().manage(listenerManager);
        listenerManager.start();
    }
}
