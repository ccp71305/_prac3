package com.inttra.mercury.cargo.visibility;

import com.google.inject.Injector;
import com.inttra.mercury.InttraServer;
import com.inttra.mercury.cargo.visibility.config.CargoVisibilitySubscriptionConfig;
import com.inttra.mercury.cargo.visibility.config.CargoVisibilitySubscriptionTableCommand;
import com.inttra.mercury.cargo.visibility.config.WatermillCargoVisibilitySubscriptionApplicationInjector;
import com.inttra.mercury.watermill.commons.sqs.ListenerManager;
import io.dropwizard.core.setup.Environment;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class WatermillCargoVisibilitySubscriptionPublisherApplication {

    public static InttraServer<CargoVisibilitySubscriptionConfig> newServer() {
        return InttraServer.<CargoVisibilitySubscriptionConfig>builder()
                .configurationClass(CargoVisibilitySubscriptionConfig.class)
                .moduleGenerator(WatermillCargoVisibilitySubscriptionApplicationInjector::generator)
                .postSetupHook(WatermillCargoVisibilitySubscriptionPublisherApplication::startListener)
                .command(new CargoVisibilitySubscriptionTableCommand())
                .build();
    }

    public static void main(final String[] args) throws Exception {
        log.info("Starting Watermill Publisher for Cargo Visibility Subscription...");
        InttraServer<CargoVisibilitySubscriptionConfig> server = newServer();
        server.run(args);
    }

    private static void startListener(CargoVisibilitySubscriptionConfig config, Environment env, Injector injector) {
        final ListenerManager listenerManager = injector.getInstance(ListenerManager.class);
        env.lifecycle().manage(listenerManager);
    }
}
