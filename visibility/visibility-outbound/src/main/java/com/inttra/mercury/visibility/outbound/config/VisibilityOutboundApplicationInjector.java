package com.inttra.mercury.visibility.outbound.config;

import com.google.inject.Provides;
import com.google.inject.multibindings.Multibinder;
import com.google.inject.name.Named;
import com.inttra.mercury.visibility.common.config.EventLoggingConfig;
import com.inttra.mercury.visibility.common.config.VisibilityApplicationInjector;
import com.inttra.mercury.visibility.common.networkservices.integrationprofileformat.IntegrationProfileFormatService;
import com.inttra.mercury.visibility.common.processor.StatusEventProcessor;
import com.inttra.mercury.visibility.outbound.networkservices.integrationprofileformat.IntegrationProfileFormatServiceForOutboundImpl;
import com.inttra.mercury.visibility.outbound.processor.OutboundSingleTransactionProcessor;
import com.inttra.mercury.visibility.outbound.processor.OutboundMultiTransactionProcessor;
import io.dropwizard.core.setup.Environment;

public class VisibilityOutboundApplicationInjector extends VisibilityApplicationInjector {
    private VisibilityOutboundApplicationConfig applicationConfig;
    private Environment environment;

    public VisibilityOutboundApplicationInjector(VisibilityOutboundApplicationConfig applicationConfig, Environment environment) {
        this.applicationConfig = applicationConfig;
        this.environment = environment;
    }

    public static VisibilityOutboundApplicationInjector generator(VisibilityOutboundApplicationConfig bc, Environment environment) {
        return new VisibilityOutboundApplicationInjector(bc, environment);
    }

    @Override
    public void configure() {
        super.configure();
        bindNetworkServices(applicationConfig.getServiceDefinitions());
        bindJestClient(applicationConfig.getEsConfiguration());

        bind(EventLoggingConfig.class).toInstance(applicationConfig.getEventLoggingConfig());
        bind(OutboundProcessorConfig.class).toInstance(applicationConfig.getOutboundProcessorConfig());

        Multibinder<StatusEventProcessor> processorBinder = Multibinder.newSetBinder(binder(), StatusEventProcessor.class);
        processorBinder.addBinding().to(OutboundMultiTransactionProcessor.class);
        processorBinder.addBinding().to(OutboundSingleTransactionProcessor.class);
    }

    @Provides
    @Named("IPFService")
    IntegrationProfileFormatService provideIntegrationProfileFormatService(
            IntegrationProfileFormatServiceForOutboundImpl ipfService) {
        return ipfService;
    }
}
