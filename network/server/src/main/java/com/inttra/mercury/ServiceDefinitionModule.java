package com.inttra.mercury;

import com.google.inject.AbstractModule;
import com.google.inject.name.Names;
import com.inttra.mercury.config.ServiceDefinition;
import com.inttra.mercury.networkparticipant.model.company.CompanyCreationConfig;
import com.inttra.mercury.rps.service.RestrictedPartyScreeningService;

public class ServiceDefinitionModule extends AbstractModule {

    private final NetworkServicesConfig networkServicesConfig;

    public ServiceDefinitionModule(NetworkServicesConfig networkServicesConfig) {
        this.networkServicesConfig = networkServicesConfig;
    }

    @Override
    protected void configure() {
        if (networkServicesConfig.getServiceDefinitions() != null) {
            networkServicesConfig.getServiceDefinitions()
                    .forEach(sd -> bind(ServiceDefinition.class)
                            .annotatedWith(Names.named(sd.getName()))
                            .toInstance(sd));
        }

        if(networkServicesConfig.getRpsServiceDefinition() != null) {
            bind(RestrictedPartyScreeningService.class).toInstance(new RestrictedPartyScreeningService(networkServicesConfig.getRpsServiceDefinition()));
        }

        if(networkServicesConfig.getCompanyCreationConfig() != null) {
            bind(CompanyCreationConfig.class).toInstance(networkServicesConfig.getCompanyCreationConfig());
        }
    }
}
