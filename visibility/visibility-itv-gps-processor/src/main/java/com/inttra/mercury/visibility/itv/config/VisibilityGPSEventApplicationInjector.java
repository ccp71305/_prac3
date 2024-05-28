package com.inttra.mercury.visibility.itv.config;

import com.google.inject.multibindings.Multibinder;
import com.inttra.mercury.visibility.common.config.EventLoggingConfig;
import com.inttra.mercury.visibility.common.config.VisibilityApplicationInjector;
import com.inttra.mercury.visibility.common.processor.StatusEventProcessor;
import com.inttra.mercury.visibility.itv.processor.GPSEventProcessor;
import io.dropwizard.core.setup.Environment;

public class VisibilityGPSEventApplicationInjector extends VisibilityApplicationInjector {
    private VisibilityGPSEventApplicationConfig applicationConfig;
    private Environment environment;

    public VisibilityGPSEventApplicationInjector(VisibilityGPSEventApplicationConfig applicationConfig, Environment environment) {
        this.applicationConfig = applicationConfig;
        this.environment = environment;
    }

    public static VisibilityGPSEventApplicationInjector generator(VisibilityGPSEventApplicationConfig bc, Environment environment) {
        return new VisibilityGPSEventApplicationInjector(bc, environment);
    }

    @Override
    public void configure() {
        super.configure();
        bindNetworkServices(applicationConfig.getServiceDefinitions());
        bind(EventLoggingConfig.class).toInstance(applicationConfig.getEventLoggingConfig());
        bind(GPSEventProcessorConfig.class).toInstance(this.applicationConfig.getGpsEventProcessorConfig());

        Multibinder<StatusEventProcessor> processorBinder = Multibinder.newSetBinder(binder(), StatusEventProcessor.class);
        processorBinder.addBinding().to(GPSEventProcessor.class);

    }
}
