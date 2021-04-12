package com.inttra.mercury.visibility.matcher.config;

import com.google.inject.multibindings.Multibinder;
import com.inttra.mercury.visibility.common.config.VisibilityApplicationInjector;
import com.inttra.mercury.visibility.common.networkservices.geography.GeographyService;
import com.inttra.mercury.visibility.common.networkservices.geography.GeographyServiceImpl;
import com.inttra.mercury.visibility.common.networkservices.integrationprofile.IntegrationProfileService;
import com.inttra.mercury.visibility.common.networkservices.integrationprofile.IntegrationProfileServiceImpl;
import com.inttra.mercury.visibility.common.networkservices.integrationprofileformat.IntegrationProfileFormatService;
import com.inttra.mercury.visibility.common.networkservices.integrationprofileformat.IntegrationProfileFormatServiceImpl;
import com.inttra.mercury.visibility.common.networkservices.participant.NetworkParticipantService;
import com.inttra.mercury.visibility.common.networkservices.participant.NetworkParticipantServiceImpl;
import com.inttra.mercury.visibility.common.networkservices.referencedata.ReferenceDataService;
import com.inttra.mercury.visibility.common.networkservices.referencedata.ReferenceDataServiceImpl;
import com.inttra.mercury.visibility.common.networkservices.subscription.SubscriptionService;
import com.inttra.mercury.visibility.common.networkservices.subscription.SubscriptionServiceImpl;
import com.inttra.mercury.visibility.common.processor.StatusEventProcessor;
import com.inttra.mercury.visibility.matcher.processor.MatchingProcessor;
import io.dropwizard.setup.Environment;

public class VisibilityMatcherApplicationInjector extends VisibilityApplicationInjector {

    public VisibilityMatcherApplicationInjector(VisibilityMatcherApplicationConfig applicationConfig, Environment environment) {
        super(applicationConfig, environment);
    }

    public static VisibilityMatcherApplicationInjector generator(VisibilityMatcherApplicationConfig bc, Environment environment) {
        return new VisibilityMatcherApplicationInjector(bc, environment);
    }

    @Override
    public void configure() {
        super.configure();
        bind(MatcherProcessorConfig.class).toInstance(((VisibilityMatcherApplicationConfig)applicationConfig).getMatcherProcessorConfig());
        Multibinder<StatusEventProcessor> processorBinder = Multibinder.newSetBinder(binder(), StatusEventProcessor.class);
        processorBinder.addBinding().to(MatchingProcessor.class);

    }

    @Override
    protected void bindNetworkServices() {
        bind(GeographyService.class).to(GeographyServiceImpl.class);
        bind(ReferenceDataService.class).to(ReferenceDataServiceImpl.class);
        bind(NetworkParticipantService.class).to(NetworkParticipantServiceImpl.class);
        bind(SubscriptionService.class).to(SubscriptionServiceImpl.class);
        bind(IntegrationProfileService.class).to(IntegrationProfileServiceImpl.class);
        bind(IntegrationProfileFormatService.class).to(IntegrationProfileFormatServiceImpl.class);
    }

}
