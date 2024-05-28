package com.inttra.mercury.visibility.matcher.config;

import com.google.inject.multibindings.Multibinder;
import com.inttra.mercury.visibility.common.config.EventLoggingConfig;
import com.inttra.mercury.visibility.common.config.VisibilityApplicationInjector;
import com.inttra.mercury.visibility.common.processor.StatusEventProcessor;
import com.inttra.mercury.visibility.matcher.processor.MatchingProcessor;
import io.dropwizard.core.setup.Environment;

public class VisibilityMatcherApplicationInjector extends VisibilityApplicationInjector {
    private VisibilityMatcherApplicationConfig applicationConfig;
    private Environment environment;

    public VisibilityMatcherApplicationInjector(VisibilityMatcherApplicationConfig applicationConfig, Environment environment) {
        this.applicationConfig = applicationConfig;
        this.environment = environment;
    }

    public static VisibilityMatcherApplicationInjector generator(VisibilityMatcherApplicationConfig bc, Environment environment) {
        return new VisibilityMatcherApplicationInjector(bc, environment);
    }

    @Override
    public void configure() {
        super.configure();
        bindNetworkServices(applicationConfig.getServiceDefinitions());
        bindJestClient(applicationConfig.getEsConfiguration());
        bind(EventLoggingConfig.class).toInstance(applicationConfig.getEventLoggingConfig());
        bind(MatcherProcessorConfig.class).toInstance(applicationConfig.getMatcherProcessorConfig());
        Multibinder<StatusEventProcessor> processorBinder = Multibinder.newSetBinder(binder(), StatusEventProcessor.class);
        processorBinder.addBinding().to(MatchingProcessor.class);

    }

}
