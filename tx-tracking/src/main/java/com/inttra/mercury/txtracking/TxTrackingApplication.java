package com.inttra.mercury.txtracking;

import com.google.inject.Injector;
import com.inttra.mercury.InttraServer;
import com.inttra.mercury.txtracking.config.TxTrackingConfig;
import com.inttra.mercury.txtracking.config.TxTrackingModule;
import com.inttra.mercury.txtracking.report.ReportScheduler;
import com.inttra.mercury.txtracking.resources.TxTrackingResource;
import io.dropwizard.setup.Environment;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class TxTrackingApplication {

    public static InttraServer<TxTrackingConfig> newServer() {
        return InttraServer.<TxTrackingConfig>builder()
                .configurationClass(TxTrackingConfig.class)
                .moduleGenerator(TxTrackingModule::generator)
                .resource(TxTrackingResource.class)
                .postSetupHook(TxTrackingApplication::startListener)
                .build();
    }

    public static void main(final String[] args) throws Exception {
        log.info("Starting Tx Tracking...");
        InttraServer<TxTrackingConfig> server = newServer();
        server.run(args);
    }

    private static void startListener(TxTrackingConfig config, Environment env, Injector injector)
            throws Exception {
        final ReportScheduler listenerManager = injector.getInstance(ReportScheduler.class);
       // env.lifecycle().manage(listenerManager);
    }
}
