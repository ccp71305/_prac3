package com.inttra.mercury.visibility.wm.config;

import com.google.inject.multibindings.Multibinder;
import com.inttra.mercury.visibility.common.config.EventLoggingConfig;
import com.inttra.mercury.visibility.common.config.VisibilityApplicationInjector;
import com.inttra.mercury.visibility.common.processor.StatusEventProcessor;
import com.inttra.mercury.visibility.wm.processor.WMEventProcessor;
import io.dropwizard.core.setup.Environment;

public class VisibilityWMEventApplicationInjector extends VisibilityApplicationInjector {
    private VisibilityWMEventApplicationConfig applicationConfig;
    private Environment environment;

    public VisibilityWMEventApplicationInjector(VisibilityWMEventApplicationConfig applicationConfig, Environment environment) {
        this.applicationConfig = applicationConfig;
        this.environment = environment;
    }

    public static VisibilityWMEventApplicationInjector generator(VisibilityWMEventApplicationConfig bc, Environment environment) {
        return new VisibilityWMEventApplicationInjector(bc, environment);
    }

    @Override
    public void configure() {
        super.configure();
        bindNetworkServices(applicationConfig.getServiceDefinitions());
        bind(EventLoggingConfig.class).toInstance(applicationConfig.getEventLoggingConfig());
        bind(WMEventProcessorConfig.class).toInstance(this.applicationConfig.getWmEventProcessorConfig());

        Multibinder<StatusEventProcessor> processorBinder = Multibinder.newSetBinder(binder(), StatusEventProcessor.class);
        processorBinder.addBinding().to(WMEventProcessor.class);

    }
}
