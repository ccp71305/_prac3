package com.inttra.mercury.auth.config;

import com.google.inject.AbstractModule;
import com.inttra.mercury.AuthServiceConfig;
import com.inttra.mercury.rps.service.RestrictedPartyScreeningService;
import io.dropwizard.core.setup.Environment;

public class RPSModule extends AbstractModule {

    private Environment environment;
    private AuthServiceConfig authServiceConfig;

    public RPSModule(AuthServiceConfig authServiceConfig, Environment environment) {
        this.authServiceConfig = authServiceConfig;
        this.environment = environment;
    }

    /**
     * Configures a {@link Binder} via the exposed methods.
     */
    @Override
    protected void configure() {

        // validatee OfacByValue
        if(OfacCheckType.fromString(authServiceConfig.getOfacCheckType()) == null) {
            throw new IllegalArgumentException("Invalid value for OFACByValue.");
        }

        if(authServiceConfig.getRpsServiceDefinition() != null) {
            bind(RestrictedPartyScreeningService.class).toInstance(new RestrictedPartyScreeningService(authServiceConfig.getRpsServiceDefinition()
                    , environment, authServiceConfig.getJerseyClientConfiguration()));
        }
    }
}
