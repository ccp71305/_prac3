package com.inttra.mercury.sifeed.outprocessor;

import com.google.inject.Injector;
import com.inttra.mercury.InttraServer;
import com.inttra.mercury.common.listener.sqs.ListenerManager;
import com.inttra.mercury.sifeed.outprocessor.command.CreateTables;
import com.inttra.mercury.sifeed.outprocessor.command.DeleteTables;
import com.inttra.mercury.sifeed.outprocessor.config.SIFeedApplicationConfig;
import com.inttra.mercury.sifeed.outprocessor.config.SIFeedApplicationInjector;
import com.inttra.mercury.sifeed.outprocessor.resource.SIResource;
import io.dropwizard.setup.Environment;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Slf4j
public class SIPIOBApplication {

    private static final Logger logger = LoggerFactory.getLogger(SIPIOBApplication.class);

    public static InttraServer<SIFeedApplicationConfig> newServer() {
        return InttraServer.<SIFeedApplicationConfig>builder()
                .configurationClass(SIFeedApplicationConfig.class)
                .command(new CreateTables())
                .command(new DeleteTables())
                .moduleGenerator(SIFeedApplicationInjector::generator)
                .postSetupHook(SIPIOBApplication::startListener)
                .resource(SIResource.class)
                .build();
    }

    public static void main(final String[] args) throws Exception {
        logger.info("Starting StatusEventPIOBApplication...");
        InttraServer<SIFeedApplicationConfig> server = newServer();
        server.run(args);
    }

    private static void startListener(SIFeedApplicationConfig config, Environment env, Injector injector)
            throws Exception {
        final ListenerManager listenerManager = injector.getInstance(ListenerManager.class);
        env.lifecycle().manage(listenerManager);
        listenerManager.start();
    }
}
