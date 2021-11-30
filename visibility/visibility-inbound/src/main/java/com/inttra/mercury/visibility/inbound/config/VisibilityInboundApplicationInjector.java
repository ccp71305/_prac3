package com.inttra.mercury.visibility.inbound.config;

import com.amazonaws.services.simpleemail.AmazonSimpleEmailService;
import com.amazonaws.services.simpleemail.AmazonSimpleEmailServiceClientBuilder;
import com.google.inject.multibindings.MapBinder;
import com.google.inject.multibindings.Multibinder;
import com.inttra.mercury.visibility.common.config.EventLoggingConfig;
import com.inttra.mercury.visibility.common.config.VisibilityApplicationInjector;
import com.inttra.mercury.visibility.common.processor.StatusEventProcessor;
import com.inttra.mercury.visibility.inbound.processor.ErrorEmailProcessor;
import com.inttra.mercury.visibility.inbound.processor.InboundEdiProcessor;
import com.inttra.mercury.visibility.inbound.processor.customTransformer.EVGCarrierTransformer;
import com.inttra.mercury.visibility.inbound.processor.customTransformer.InboundTransformer;
import com.inttra.mercury.visibility.inbound.processor.customTransformer.USAIDGrossWeightTransformer;
import com.inttra.mercury.visibility.inbound.processor.customTransformer.WHLCStatusTransformer;
import com.inttra.mercury.visibility.inbound.processor.customTransformer.WWACarrierTransformer;
import com.inttra.mercury.visibility.inbound.processor.mapper.IFTSTAMapper;
import com.inttra.mercury.visibility.inbound.processor.mapper.InboundToSubmissionMapper;
import com.inttra.mercury.visibility.inbound.processor.mapper.T315Mapper;
import io.dropwizard.setup.Environment;

public class VisibilityInboundApplicationInjector extends VisibilityApplicationInjector {
    private VisibilityInboundApplicationConfig applicationConfig;
    private Environment environment;

    public VisibilityInboundApplicationInjector(VisibilityInboundApplicationConfig applicationConfig, Environment environment) {
        this.applicationConfig = applicationConfig;
        this.environment = environment;
    }

    public static VisibilityInboundApplicationInjector generator(VisibilityInboundApplicationConfig bc, Environment environment) {
        return new VisibilityInboundApplicationInjector(bc, environment);
    }

    @Override
    public void configure() {
        super.configure();
        bindNetworkServices(applicationConfig.getServiceDefinitions());
        bindJestClient(applicationConfig.getEsConfiguration());
        bind(EventLoggingConfig.class).toInstance(applicationConfig.getEventLoggingConfig());

        Multibinder<InboundToSubmissionMapper> inboundEdiBinder = Multibinder.newSetBinder(binder(), InboundToSubmissionMapper.class);
        inboundEdiBinder.addBinding().to(IFTSTAMapper.class);
        inboundEdiBinder.addBinding().to(T315Mapper.class);

        bind(InboundProcessorConfig.class).toInstance(this.applicationConfig.getInboundProcessorConfig());
        bind(ErrorEmailProcessorConfig.class).toInstance(this.applicationConfig.getErrorEmailProcessorConfig());

        Multibinder<StatusEventProcessor> processorBinder = Multibinder.newSetBinder(binder(), StatusEventProcessor.class);
        processorBinder.addBinding().to(InboundEdiProcessor.class);
        processorBinder.addBinding().to(ErrorEmailProcessor.class);

        MapBinder<String, InboundTransformer> inboundTransformerBinder = MapBinder.newMapBinder(binder(), String.class, InboundTransformer.class);
        inboundTransformerBinder.addBinding(USAIDGrossWeightTransformer.class.getSimpleName()).to(USAIDGrossWeightTransformer.class);
        inboundTransformerBinder.addBinding(WWACarrierTransformer.class.getSimpleName()).to(WWACarrierTransformer.class);
        inboundTransformerBinder.addBinding(WHLCStatusTransformer.class.getSimpleName()).to(WHLCStatusTransformer.class);
        inboundTransformerBinder.addBinding(EVGCarrierTransformer.class.getSimpleName()).to(EVGCarrierTransformer.class);

        AmazonSimpleEmailService amazonSimpleEmailService = AmazonSimpleEmailServiceClientBuilder.defaultClient();
        bind(AmazonSimpleEmailService.class).toInstance(amazonSimpleEmailService);
    }
}
