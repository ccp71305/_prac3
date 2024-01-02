package com.inttra.mercury;

import com.google.inject.AbstractModule;
import com.google.inject.Injector;
import com.google.inject.name.Names;
import com.inttra.mercury.connections.listener.ConnectionsNotificationListener;
import com.inttra.mercury.connections.model.ConnectionNotificationServiceConfig;
import com.inttra.mercury.connections.service.CarrierConnectionReadService;
import com.inttra.mercury.connections.service.CarrierConnectionService;
import com.inttra.mercury.connections.service.ConnectionRulesReadService;
import com.inttra.mercury.connections.service.ConnectionRulesService;
import com.inttra.mercury.listener.FixedDelayListenerManager;
import io.dropwizard.core.setup.Environment;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

public class CarrierConnectionsModule extends AbstractModule {

    private final DateTimeFormatter _dateTimeFormatter = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");
    private final NetworkServicesConfig networkServicesConfig;
    private final Environment environment;

    public CarrierConnectionsModule(NetworkServicesConfig networkServicesConfig, Environment environment) {
        this.networkServicesConfig = networkServicesConfig;
        this.environment = environment;
    }

    /**
     * Configures a {@link Binder} via the exposed methods.
     */
    @Override
    protected void configure() {
        final String uniqueInstanceId = LocalDateTime.now().format(_dateTimeFormatter) + "|" + UUID.randomUUID().toString();
        bindConstant().annotatedWith(Names.named("UniqueInstanceId")).to(uniqueInstanceId);
        bind(ConnectionRulesReadService.class).to(ConnectionRulesService.class);
        bind(CarrierConnectionReadService.class).to(CarrierConnectionService.class);
        bind(ConnectionNotificationServiceConfig.class).toInstance(networkServicesConfig.getConnectionNotificationServiceConfig());
    }

    public static void startConnectionNotificationServiceListener(NetworkServicesConfig networkServicesConfig, Environment environment, Injector injector) {
        final FixedDelayListenerManager listenerManager =
                new FixedDelayListenerManager(injector.getInstance(ConnectionsNotificationListener.class), networkServicesConfig.getConnectionNotificationServiceConfig().getInvokeNotificationTimeIntervalInHours(), TimeUnit.HOURS);
        environment.lifecycle().manage(listenerManager);
    }
}
