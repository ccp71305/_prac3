package com.inttra.mercury.sefeed.outprocessor;

import com.google.inject.Injector;
import com.inttra.mercury.InttraServer;
import com.inttra.mercury.common.listener.sqs.ListenerManager;
import com.inttra.mercury.sefeed.outprocessor.command.CreateTables;
import com.inttra.mercury.sefeed.outprocessor.command.DeleteTables;
import com.inttra.mercury.sefeed.outprocessor.config.SEFeedApplicationConfig;
import com.inttra.mercury.sefeed.outprocessor.config.SEFeedApplicationInjector;
import com.inttra.mercury.sefeed.outprocessor.resource.ContainerEventResource;
import io.dropwizard.setup.Environment;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Slf4j
public class StatusEventPIOBApplication {

    private static final Logger logger = LoggerFactory.getLogger(StatusEventPIOBApplication.class);

    public static InttraServer<SEFeedApplicationConfig> newServer() {
        return InttraServer.<SEFeedApplicationConfig>builder()
                .configurationClass(SEFeedApplicationConfig.class)
                .command(new CreateTables())
                .command(new DeleteTables())
                .moduleGenerator(SEFeedApplicationInjector::generator)
                .postSetupHook(StatusEventPIOBApplication::startListener)
                .resource(ContainerEventResource.class)
                .build();
    }

    public static void main(final String[] args) throws Exception {
        logger.info("Starting StatusEventPIOBApplication...");
        InttraServer<SEFeedApplicationConfig> server = newServer();
        server.run(args);
    }

    private static void startListener(SEFeedApplicationConfig config, Environment env, Injector injector)
            throws Exception {
        final ListenerManager listenerManager = injector.getInstance(ListenerManager.class);
        env.lifecycle().manage(listenerManager);
        listenerManager.start();
    }
}
