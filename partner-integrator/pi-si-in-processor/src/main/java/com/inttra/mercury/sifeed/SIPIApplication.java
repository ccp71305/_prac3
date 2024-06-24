package com.inttra.mercury.sifeed;

import com.google.inject.Injector;
import com.google.inject.Key;
import com.google.inject.TypeLiteral;
import com.inttra.mercury.InttraServer;
import com.inttra.mercury.common.listener.mq.Listener;
import com.inttra.mercury.common.listener.mq.ListenerManager;
import com.inttra.mercury.common.networkservices.LocalCacheModule;
import com.inttra.mercury.sifeed.config.SIApplicationConfig;
import com.inttra.mercury.sifeed.config.SIApplicationInjector;
import io.dropwizard.core.setup.Environment;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

public class SIPIApplication {

    private static final Logger logger = LoggerFactory.getLogger(SIPIApplication.class);

    public static InttraServer<SIApplicationConfig> newServer() {
        return InttraServer.<SIApplicationConfig>builder()
                .configurationClass(SIApplicationConfig.class)
                .moduleGenerator((c, e) -> new LocalCacheModule(e))
                .moduleGenerator(SIApplicationInjector::generator)
                .postSetupHook(SIPIApplication::startListener)
                .build();
    }

    public static void main(final String[] args) throws Exception {
        logger.info("Starting SIPIApplication...");
        InttraServer<SIApplicationConfig> server = newServer();
        server.run(args);
    }

    private static void startListener(SIApplicationConfig config, Environment env, Injector injector)
            throws Exception {
        List listeners = injector.getInstance(Key.get(new TypeLiteral<List<Listener>>() {
        }));
        final ListenerManager listenerManager = new ListenerManager(listeners);
        env.lifecycle().manage(listenerManager);
        listenerManager.start();
    }
}
