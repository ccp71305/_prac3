package com.inttra.mercury.vas.config;

import com.google.inject.AbstractModule;
import com.google.inject.Inject;
import com.google.inject.multibindings.Multibinder;
import com.google.inject.name.Names;
import com.inttra.mercury.config.ServiceDefinition;
import com.inttra.mercury.vas.client.EXternalVesselVisibilityClient;
import com.inttra.mercury.vas.client.ExternalValueAddedServiceClient;
import com.inttra.mercury.vas.client.cma.CmaValueAddedServiceClient;
import com.inttra.mercury.vas.client.hapaglloyd.HapagLloydContractClient;
import com.inttra.mercury.vas.client.hapaglloyd.HapaglloydValueAddedServiceClient;
import com.inttra.mercury.vas.client.hapaglloyd.HapaglloydVesselVisibilityServiceClient;
import io.dropwizard.setup.Environment;

import javax.ws.rs.core.MultivaluedMap;

public class ValueAddedServiceModule extends AbstractModule {
    private final ValueAddedServiceConfig vasConfig;
    private final Environment environment;

    @Inject
    public ValueAddedServiceModule(ValueAddedServiceConfig vasConfig, Environment environment) {
        this.vasConfig = vasConfig;
        this.environment = environment;
    }

    @Override
    protected void configure() {
        bind(ValueAddedServiceConfig.class).toInstance(vasConfig);
        if (vasConfig.getServiceDefinitions() != null) {
            this.vasConfig.getServiceDefinitions().
                    forEach(serviceDefinition -> {
                        bind(ServiceDefinition.class)
                                .annotatedWith(Names.named(serviceDefinition.getName()))
                                .toInstance(serviceDefinition);
                    });
        }

        if (vasConfig.getExternalVasServices() != null) {
            this.vasConfig.getExternalVasServices().
                    forEach(externalVasDefintion -> {
                        bind(ExternalServiceDefinition.class)
                                .annotatedWith(Names.named(externalVasDefintion.getName()))
                                .toInstance(externalVasDefintion);
                    });
        }

        Multibinder<ExternalValueAddedServiceClient> multibinder = Multibinder.newSetBinder(binder(), ExternalValueAddedServiceClient.class);
        multibinder.addBinding().to(CmaValueAddedServiceClient.class);
        multibinder.addBinding().to(HapaglloydValueAddedServiceClient.class);

        Multibinder<EXternalVesselVisibilityClient> multibinder1 = Multibinder.newSetBinder(binder(), EXternalVesselVisibilityClient.class);
        multibinder1.addBinding().to(HapaglloydVesselVisibilityServiceClient.class);
        multibinder1.addBinding().to(HapagLloydContractClient.class);
    }
}
