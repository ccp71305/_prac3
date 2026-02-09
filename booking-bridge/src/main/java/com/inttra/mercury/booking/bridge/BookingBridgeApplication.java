package com.inttra.mercury.booking.bridge;

import com.google.inject.Injector;
import com.google.inject.Key;
import com.google.inject.name.Names;
import com.inttra.mercury.InttraServer;
import com.inttra.mercury.booking.bridge.common.listener.Listener;
import com.inttra.mercury.booking.bridge.common.listener.support.ListenerManager;
import com.inttra.mercury.booking.bridge.config.BookingBridgeAppLifecycleListener;
import com.inttra.mercury.booking.bridge.config.BookingBridgeApplicationInjector;
import com.inttra.mercury.booking.bridge.config.BookingBridgeApplicationModule;
import com.inttra.mercury.booking.bridge.config.BookingBridgeConfig;
import com.inttra.mercury.booking.bridge.config.BookingBridgeDynamoModule;
import com.inttra.mercury.booking.bridge.config.BookingBridgeMessagingModule;
import com.inttra.mercury.booking.bridge.dynamo.CreateTables;
import com.inttra.mercury.booking.bridge.mq.MQService;
import io.dropwizard.core.setup.Environment;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Queue;
import java.util.concurrent.ExecutorService;

@Slf4j
public class BookingBridgeApplication {
    private static final Logger logger = LoggerFactory.getLogger(BookingBridgeApplication.class);

    private static void startListener(BookingBridgeConfig config, Environment env, Injector injector)
            throws Exception {

        if (config.isListenerEnabled()) {
            final ListenerManager listenerManager = new ListenerManager(injector.getInstance(Listener.class));
            env.lifecycle().manage(listenerManager);
            log.info("starting listener manager");
            listenerManager.start();
        }
        else {
            logger.info("Not starting Booking Bridge listener");
        }

    }

    public static InttraServer<BookingBridgeConfig> newServer() {
        InttraServer<BookingBridgeConfig> server = InttraServer.<BookingBridgeConfig>builder()
                .moduleGenerator(BookingBridgeApplicationInjector::generator)
                .command(new CreateTables())
                .configurationClass(BookingBridgeConfig.class)
                .moduleGenerator((c, e) -> new BookingBridgeApplicationModule(e))
                .moduleGenerator((c, e) -> new BookingBridgeMessagingModule(c))
                .moduleGenerator((c, e) -> new BookingBridgeDynamoModule(c, e))
                .postSetupHook(BookingBridgeApplication::configureLifecycle)
                .postSetupHook(BookingBridgeApplication::startListener)
                .build();

        return server;
    }

    private static void configureLifecycle(BookingBridgeConfig bookingConfig, Environment environment, Injector injector) {
        environment.lifecycle().addEventListener(new BookingBridgeAppLifecycleListener(
                environment,
                injector.getInstance(Key.get(ExecutorService.class, Names.named("processor"))),
                injector.getInstance(Key.get(Queue.class, Names.named("processor"))),
                injector.getInstance(MQService.class)));
    }


    public static void main(final String[] args) throws Exception {
        logger.info("Cores available: " + Runtime.getRuntime().availableProcessors());
        logger.info("Total max memory the JVM can grow to = {} MB ", Runtime.getRuntime().maxMemory() /(1024 * 1024));
        logger.info("Total memory currently available = {} MB", Runtime.getRuntime().totalMemory() /(1024 * 1024));
        InttraServer<BookingBridgeConfig> server = newServer();
        server.run(args);
    }
}
