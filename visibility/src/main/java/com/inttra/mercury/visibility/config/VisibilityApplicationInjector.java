package com.inttra.mercury.visibility.config;

import com.google.inject.AbstractModule;
import com.google.inject.matcher.Matchers;
import com.google.inject.name.Names;
import com.inttra.mercury.config.ServiceDefinition;
import com.inttra.mercury.visibility.externalwrapper.guice.ExternalCallAnnotationListener;
import com.inttra.mercury.visibility.networkservices.geography.GeographyService;
import com.inttra.mercury.visibility.networkservices.geography.GeographyServiceImpl;
import com.inttra.mercury.visibility.networkservices.referencedata.ReferenceDataService;
import com.inttra.mercury.visibility.networkservices.referencedata.ReferenceDataServiceImpl;
import io.dropwizard.setup.Environment;

public class VisibilityApplicationInjector extends AbstractModule {

    private VisibilityApplicationConfig applicationConfig;

    private Environment environment;

    public VisibilityApplicationInjector(VisibilityApplicationConfig applicationConfig, Environment environment) {
        this.applicationConfig = applicationConfig;
        this.environment = environment;
    }

    public static VisibilityApplicationInjector generator(VisibilityApplicationConfig bc, Environment environment) {
        return new VisibilityApplicationInjector(bc, environment);
    }

    @Override
    public void configure() {
        if (applicationConfig.getServiceDefinitions() != null) {
            applicationConfig.getServiceDefinitions()
                    .forEach(sd -> bind(ServiceDefinition.class)
                            .annotatedWith(Names.named(sd.getName()))
                            .toInstance(sd));
        }
        bindListener(Matchers.any(), new ExternalCallAnnotationListener());
        bind(GeographyService.class).to(GeographyServiceImpl.class);
        bind(ReferenceDataService.class).to(ReferenceDataServiceImpl.class);
    }

}
