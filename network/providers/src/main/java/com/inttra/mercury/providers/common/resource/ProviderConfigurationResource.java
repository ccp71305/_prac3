package com.inttra.mercury.providers.common.resource;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.providers.common.model.ProviderType;
import com.inttra.mercury.providers.common.service.ProviderConfigurationService;
import lombok.extern.slf4j.Slf4j;

import javax.validation.Valid;
import javax.validation.constraints.NotNull;
import javax.ws.rs.Consumes;
import javax.ws.rs.GET;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.QueryParam;
import javax.ws.rs.core.MediaType;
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
