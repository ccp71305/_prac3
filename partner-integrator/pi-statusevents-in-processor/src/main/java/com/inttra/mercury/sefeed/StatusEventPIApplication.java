package com.inttra.mercury.sefeed;

import com.google.inject.Injector;
import com.google.inject.Key;
import com.google.inject.TypeLiteral;
import com.inttra.mercury.InttraServer;
import com.inttra.mercury.common.listener.mq.Listener;
import com.inttra.mercury.common.listener.mq.ListenerManager;
import com.inttra.mercury.sefeed.config.StatusEventPIApplicationConfig;
import com.inttra.mercury.sefeed.config.StatusEventPIApplicationInjector;
import io.dropwizard.setup.Environment;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

@Slf4j
public class StatusEventPIApplication {

    private static final Logger logger = LoggerFactory.getLogger(StatusEventPIApplication.class);

    public static InttraServer<StatusEventPIApplicationConfig> newServer() {
        return InttraServer.<StatusEventPIApplicationConfig>builder()
                .configurationClass(StatusEventPIApplicationConfig.class)
                .moduleGenerator(StatusEventPIApplicationInjector::generator)
                .postSetupHook(StatusEventPIApplication::startListener)
                .build();
    }

    public static void main(final String[] args) throws Exception {
        logger.info("Starting StatusEventPIApplication...");
        InttraServer<StatusEventPIApplicationConfig> server = newServer();
        server.run(args);
    }

    private static void startListener(StatusEventPIApplicationConfig config, Environment env, Injector injector)
            throws Exception {
        List listeners = injector.getInstance(Key.get(new TypeLiteral<List<Listener>>() {
        }));
        final ListenerManager listenerManager = new ListenerManager(listeners);
        env.lifecycle().manage(listenerManager);
        listenerManager.start();
    }
}
