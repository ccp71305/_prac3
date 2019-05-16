package com.inttra.mercury.sefeed.outprocessor;

import com.google.inject.Injector;
import com.inttra.mercury.InttraServer;
import com.inttra.mercury.common.listener.sqs.ListenerManager;
import com.inttra.mercury.sefeed.outprocessor.config.StatusEventPIApplicationConfig;
import com.inttra.mercury.sefeed.outprocessor.config.StatusEventPIApplicationInjector;
import com.inttra.mercury.sefeed.outprocessor.dynamodb.CreateTables;
import com.inttra.mercury.sefeed.outprocessor.dynamodb.DeleteTables;
import com.inttra.mercury.sefeed.outprocessor.resources.StatusEventResources;
import io.dropwizard.setup.Environment;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Slf4j
public class StatusEventPIOBApplication {

    private static final Logger logger = LoggerFactory.getLogger(StatusEventPIOBApplication.class);

    public static InttraServer<StatusEventPIApplicationConfig> newServer() {
        return InttraServer.<StatusEventPIApplicationConfig>builder()
                .configurationClass(StatusEventPIApplicationConfig.class)
                .command(new CreateTables())
                .command(new DeleteTables())
                .moduleGenerator(StatusEventPIApplicationInjector::generator)
                .postSetupHook(StatusEventPIOBApplication::startListener)
                .resource(StatusEventResources.class)
                .build();
    }

    public static void main(final String[] args) throws Exception {
        logger.info("Starting StatusEventPIOBApplication...");
        InttraServer<StatusEventPIApplicationConfig> server = newServer();
        server.run(args);
    }

    private static void startListener(StatusEventPIApplicationConfig config, Environment env, Injector injector)
            throws Exception {
        final ListenerManager listenerManager = injector.getInstance(ListenerManager.class);
        env.lifecycle().manage(listenerManager);
        listenerManager.start();
    }
}
