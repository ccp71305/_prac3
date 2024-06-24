package com.inttra.mercury.bkfeed;

import com.google.inject.Injector;
import com.google.inject.Key;
import com.google.inject.TypeLiteral;
import com.inttra.mercury.InttraServer;
import com.inttra.mercury.bkfeed.config.BookingApplicationConfig;
import com.inttra.mercury.bkfeed.config.BookingApplicationInjector;
import com.inttra.mercury.bkfeed.resources.BookingFeedResource;
import com.inttra.mercury.common.listener.mq.Listener;
import com.inttra.mercury.common.listener.mq.ListenerManager;
import com.inttra.mercury.common.networkservices.LocalCacheModule;
import io.dropwizard.core.setup.Environment;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

public class BookingPIApplication {

    private static final Logger logger = LoggerFactory.getLogger(BookingPIApplication.class);

    public static InttraServer<BookingApplicationConfig> newServer() {
        return InttraServer.<BookingApplicationConfig>builder()
                .configurationClass(BookingApplicationConfig.class)
                .moduleGenerator((c, e) -> new LocalCacheModule(e))
                .moduleGenerator(BookingApplicationInjector::generator)
                .postSetupHook(BookingPIApplication::startListener)
                .resource(BookingFeedResource.class)
                .build();
    }

    public static void main(final String[] args) throws Exception {
        logger.info("Starting BookingPIApplication...");
        InttraServer<BookingApplicationConfig> server = newServer();
        server.run(args);
    }

    private static void startListener(BookingApplicationConfig config, Environment env, Injector injector)
            throws Exception {
        List listeners = injector.getInstance(Key.get(new TypeLiteral<List<Listener>>() {
        }));
        final ListenerManager listenerManager = new ListenerManager(listeners);
        env.lifecycle().manage(listenerManager);
        listenerManager.start();
    }
}
