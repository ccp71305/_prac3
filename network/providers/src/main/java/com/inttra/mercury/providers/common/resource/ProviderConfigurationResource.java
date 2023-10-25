package com.inttra.mercury.providers.common.resource;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.providers.common.model.ProviderType;
import com.inttra.mercury.providers.common.service.ProviderConfigurationService;
import lombok.extern.slf4j.Slf4j;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;
import java.util.List;
import java.util.Map;

@Singleton
@Path("/provider/configuration")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@Slf4j
public class ProviderConfigurationResource {

    private ProviderConfigurationService providerConfigurationService;

    @Inject
    public ProviderConfigurationResource(ProviderConfigurationService providerConfigurationService) {
        this.providerConfigurationService = providerConfigurationService;
    }

    @GET
    @Path("/")
    public List<Map<String, Object>> getProviderConfiguration(@NotNull @Valid @QueryParam("providertype") ProviderType providerType) {
        return providerConfigurationService.getProviderConfigurations(providerType);
    }
}
