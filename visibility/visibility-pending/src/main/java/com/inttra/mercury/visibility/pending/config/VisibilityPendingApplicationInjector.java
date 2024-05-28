package com.inttra.mercury.visibility.pending.config;

import com.google.inject.multibindings.Multibinder;
import com.inttra.mercury.visibility.common.config.EventLoggingConfig;
import com.inttra.mercury.visibility.common.config.VisibilityApplicationInjector;
import com.inttra.mercury.visibility.common.processor.StatusEventProcessor;
import com.inttra.mercury.visibility.pending.processor.PendingSqsProcessor;
import io.dropwizard.core.setup.Environment;

public class VisibilityPendingApplicationInjector extends VisibilityApplicationInjector {
    private VisibilityPendingApplicationConfig applicationConfig;
    private Environment environment;

    public VisibilityPendingApplicationInjector(VisibilityPendingApplicationConfig applicationConfig, Environment environment) {
        this.applicationConfig = applicationConfig;
        this.environment = environment;
    }

    public static VisibilityPendingApplicationInjector generator(VisibilityPendingApplicationConfig bc, Environment environment) {
        return new VisibilityPendingApplicationInjector(bc, environment);
    }

    @Override
    public void configure() {
        super.configure();
        bindNetworkServices(applicationConfig.getServiceDefinitions());
        bindJestClient(applicationConfig.getEsConfiguration());

        bind(EventLoggingConfig.class).toInstance(applicationConfig.getEventLoggingConfig());
        bind(PendingProcessorConfig.class).toInstance(applicationConfig.getPendingProcessorConfig());

        Multibinder<StatusEventProcessor> processorBinder = Multibinder.newSetBinder(binder(), StatusEventProcessor.class);
        processorBinder.addBinding().to(PendingSqsProcessor.class);
    }
}
