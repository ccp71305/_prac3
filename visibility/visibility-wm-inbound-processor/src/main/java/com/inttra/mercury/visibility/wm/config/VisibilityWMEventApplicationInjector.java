package com.inttra.mercury.visibility.wm.config;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.MapperFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.json.JsonMapper;
import com.fasterxml.jackson.databind.module.SimpleModule;
import com.fasterxml.jackson.datatype.joda.JodaModule;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.google.inject.Provides;
import com.google.inject.Singleton;
import com.google.inject.multibindings.Multibinder;
import com.inttra.mercury.visibility.common.config.EventLoggingConfig;
import com.inttra.mercury.visibility.common.config.VisibilityApplicationInjector;
import com.inttra.mercury.visibility.common.networkservices.participant.ParticipantService;
import com.inttra.mercury.visibility.common.persistence.ContainerEventDao;
import com.inttra.mercury.visibility.common.processor.StatusEventProcessor;
import com.inttra.mercury.visibility.common.service.SNSMapper;
import com.inttra.mercury.visibility.inbound.processor.validator.ContainerEventValidator;
import com.inttra.mercury.visibility.wm.dao.CargoVisibilitySubscriptionDao;
import com.inttra.mercury.visibility.wm.processor.CargoVisibilityEventProcessor;
import com.inttra.mercury.visibility.wm.processor.CargoVisibilitySubscriptionProcessor;
import com.inttra.mercury.visibility.wm.processor.MessageTypeProcessor;
import com.inttra.mercury.visibility.wm.processor.ShippeoContainerEventProcessor;
import com.inttra.mercury.visibility.wm.processor.WMEventProcessor;
import io.dropwizard.core.setup.Environment;

import java.util.Date;
import java.util.HashSet;
import java.util.Set;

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
        bind(VisibilityWMEventApplicationConfig.class).toInstance(this.applicationConfig);

        // Bind status event processors
        Multibinder<StatusEventProcessor> processorBinder = Multibinder.newSetBinder(binder(), StatusEventProcessor.class);
        processorBinder.addBinding().to(WMEventProcessor.class);
    }

    /**
     * Provides a configured ObjectMapper with JavaTimeModule registered
     * to handle Java 8 date/time types (ZonedDateTime, LocalDateTime).
     */
    @Provides
    @Singleton
    public ObjectMapper provideObjectMapper() {
        ObjectMapper objectMapper = new ObjectMapper();
        objectMapper.configure(MapperFeature.ACCEPT_CASE_INSENSITIVE_PROPERTIES, true);
        objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
        SimpleModule module = new SimpleModule();
        module.addDeserializer(Date.class, new SNSMapper.LongDateDeserializer());
        objectMapper.registerModule(module);
        JodaModule jodaModule = new JodaModule();
        objectMapper.registerModule(jodaModule);
        JavaTimeModule javaTimeModule = new JavaTimeModule();
        objectMapper.registerModule(javaTimeModule);
        return objectMapper;
    }

    /**
     * Provides a Set of MessageTypeProcessor implementations
     */
    @Provides
    @Singleton
    public Set<MessageTypeProcessor> provideMessageTypeProcessors(
            ObjectMapper objectMapper,
            ContainerEventValidator containerEventValidator,
            ContainerEventDao containerEventDao,
            ParticipantService participantService,
            VisibilityWMEventApplicationConfig visibilityConfig,
            CargoVisibilitySubscriptionDao subscriptionDao) {

        Set<MessageTypeProcessor> processors = new HashSet<>();

        // Manually create each processor with its dependencies
        processors.add(new ShippeoContainerEventProcessor(
                containerEventValidator,
                containerEventDao,
                objectMapper,
                participantService,
                visibilityConfig
        ));

        processors.add(new CargoVisibilitySubscriptionProcessor(
                objectMapper,
                subscriptionDao
        ));

        processors.add(new CargoVisibilityEventProcessor(
                objectMapper,
                containerEventValidator,
                containerEventDao,
                subscriptionDao
        ));

        return processors;
    }
}
