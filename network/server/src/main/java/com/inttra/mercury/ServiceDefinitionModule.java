package com.inttra.mercury;

import com.google.inject.AbstractModule;
import com.google.inject.name.Names;
import com.inttra.mercury.config.ServiceDefinition;
import com.inttra.mercury.networkparticipant.model.company.CompanyCreationConfig;
import com.inttra.mercury.rps.service.RestrictedPartyScreeningService;
import io.dropwizard.core.setup.Environment;

public class ServiceDefinitionModule extends AbstractModule {

    private final NetworkServicesConfig networkServicesConfig;
    private final Environment environment;

    public ServiceDefinitionModule(NetworkServicesConfig networkServicesConfig, Environment environment) {
        this.networkServicesConfig = networkServicesConfig;
        this.environment = environment;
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
            bind(RestrictedPartyScreeningService.class).toInstance(new RestrictedPartyScreeningService(networkServicesConfig.getRpsServiceDefinition(), environment, networkServicesConfig.getJerseyClientConfiguration()));
        }

        if(networkServicesConfig.getCompanyCreationConfig() != null) {
            bind(CompanyCreationConfig.class).toInstance(networkServicesConfig.getCompanyCreationConfig());
            bind(String.class).annotatedWith(Names.named("adminLegacyUserId")).toInstance(networkServicesConfig.getCompanyCreationConfig().getApproverUserId());
        }
    }
}
