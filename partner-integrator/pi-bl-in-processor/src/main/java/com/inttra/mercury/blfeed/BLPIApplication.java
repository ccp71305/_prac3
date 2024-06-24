package com.inttra.mercury.blfeed;

import com.google.inject.Injector;
import com.google.inject.Key;
import com.google.inject.TypeLiteral;
import com.inttra.mercury.InttraServer;
import com.inttra.mercury.blfeed.command.CreateTables;
import com.inttra.mercury.blfeed.command.DeleteTables;
import com.inttra.mercury.blfeed.config.BLApplicationConfig;
import com.inttra.mercury.blfeed.config.BLApplicationInjector;
import com.inttra.mercury.blfeed.elasticsearch.CreateIndex;
import com.inttra.mercury.blfeed.elasticsearch.ReIndexBL;
import com.inttra.mercury.common.listener.mq.Listener;
import com.inttra.mercury.common.listener.mq.ListenerManager;
import com.inttra.mercury.common.networkservices.LocalCacheModule;
import io.dropwizard.core.setup.Environment;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

public class BLPIApplication {

    private static final Logger logger = LoggerFactory.getLogger(BLPIApplication.class);

    public static InttraServer<BLApplicationConfig> newServer() {
        return InttraServer.<BLApplicationConfig>builder()
                .configurationClass(BLApplicationConfig.class)
                .command(new CreateTables())
                .command(new ReIndexBL())
                .command(new DeleteTables())
                .command(new CreateIndex())
                .moduleGenerator((c, e) -> new LocalCacheModule(e))
                .moduleGenerator(BLApplicationInjector::generator)
                .postSetupHook(BLPIApplication::startListener)
                .build();
    }

    public static void main(final String[] args) throws Exception {
        logger.info("Starting BLPIApplication...");
        InttraServer<BLApplicationConfig> server = newServer();
        server.run(args);
    }

    private static void startListener(BLApplicationConfig config, Environment env, Injector injector)
            throws Exception {
        List listeners = injector.getInstance(Key.get(new TypeLiteral<List<Listener>>() {
        }));
        final ListenerManager listenerManager = new ListenerManager(listeners);
        env.lifecycle().manage(listenerManager);
        listenerManager.start();
    }
}
