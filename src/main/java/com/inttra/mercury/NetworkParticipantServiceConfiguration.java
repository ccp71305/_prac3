package com.inttra.mercury;

import com.fasterxml.jackson.annotation.JsonProperty;

import javax.validation.Valid;
import javax.validation.constraints.NotNull;

/**
 * NetworkParticipantServiceConfiguration
 */
public class NetworkParticipantServiceConfiguration extends io.dropwizard.Configuration {

    @Valid
    @NotNull
    @JsonProperty
    private ApplicationConfiguration applicationConfiguration = new ApplicationConfiguration();

    public ApplicationConfiguration getApplicationConfiguration() {
        return applicationConfiguration;
    }

}
