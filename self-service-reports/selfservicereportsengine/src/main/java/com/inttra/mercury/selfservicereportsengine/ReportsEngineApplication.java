package com.inttra.mercury.selfservicereportsengine;

import com.google.inject.Injector;
import com.inttra.mercury.InttraServer;
import com.inttra.mercury.listener.Listener;
import com.inttra.mercury.selfservicereportsengine.engine.common.SelfServiceReportConfig;
import com.inttra.mercury.selfservicereportsengine.engine.listener.ListenerManager;
import io.dropwizard.setup.Environment;

public class ReportsEngineApplication {

    public static void main(String[] args) throws Exception {
        InttraServer<SelfServiceReportConfig> server = InttraServer.<SelfServiceReportConfig>builder()
                .configurationClass(SelfServiceReportConfig.class)
                .postSetupHook(ReportsEngineApplication::startListener)
                .build();
        server.run(args);
    }

    private static void startListener(SelfServiceReportConfig config, Environment env, Injector injector)
            throws Exception {
        final ListenerManager listenerManager = new ListenerManager(injector.getInstance(Listener.class), 10);
        env.lifecycle().manage(listenerManager);
        listenerManager.start();
    }
}
