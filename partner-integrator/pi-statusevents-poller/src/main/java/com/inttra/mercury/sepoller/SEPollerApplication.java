package com.inttra.mercury.sepoller;

import com.google.inject.Injector;
import com.google.inject.Key;
import com.google.inject.TypeLiteral;
import com.inttra.mercury.InttraServer;
import com.inttra.mercury.common.listener.mq.Listener;
import com.inttra.mercury.common.listener.mq.ListenerManager;
import com.inttra.mercury.sepoller.config.SEPollerApplicationConfig;
import com.inttra.mercury.sepoller.config.SEPollerApplicationInjector;
import com.inttra.mercury.sepoller.scheduler.StatusEventDataFeedExportJob;
import com.inttra.mercury.sepoller.service.SEFeedService;
import io.dropwizard.setup.Environment;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

@Slf4j
public class SEPollerApplication {

    private static final Logger logger = LoggerFactory.getLogger(SEPollerApplication.class);

    public static InttraServer<SEPollerApplicationConfig> newServer() {
        return InttraServer.<SEPollerApplicationConfig>builder()
                .configurationClass(SEPollerApplicationConfig.class)
                .moduleGenerator(SEPollerApplicationInjector::generator)
                .postSetupHook(SEPollerApplication::resetPendingStatus)
                .postSetupHook(SEPollerApplication::startListener)
                .build();
    }

    public static void main(final String[] args) throws Exception {
        logger.info("Starting SEPollerApplication...");
        InttraServer<SEPollerApplicationConfig> server = newServer();
        server.run(args);
    }

    private static void startListener(SEPollerApplicationConfig config, Environment env, Injector injector)
            throws Exception {
        List listeners = injector.getInstance(Key.get(new TypeLiteral<List<Listener>>() {
        }));
        final ListenerManager listenerManager = new ListenerManager(listeners);
        env.lifecycle().manage(listenerManager);
        listenerManager.start();
    }

    private static void resetPendingStatus(SEPollerApplicationConfig config, Environment env, Injector injector) {
        SEFeedService job = injector.getInstance(SEFeedService.class);
        job.resetSEFeedStatus();
        log.info("Reset Status completed");
    }
}