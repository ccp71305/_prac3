package com.inttra.mercury.configurationservice.resources;

import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.inttra.mercury.configurationservice.service.UIConfigurationService;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import lombok.extern.slf4j.Slf4j;

import java.util.HashMap;
import java.util.Map;

@Path("/ui-configuration")
@Slf4j
public class UIConfigurationResource {

    private static final String CARRIER_CONNECTIONS_V2_ENABLED = "carrierConnectionsV2Enabled";

    private UIConfigurationService uiConfigurationService;

    @Inject
    public UIConfigurationResource(UIConfigurationService uiConfigurationService) {
        this.uiConfigurationService = uiConfigurationService;
    }

    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public Response get(@QueryParam("name") String name) {
        Map<String, String> configurations = !Strings.isNullOrEmpty(name) ?
                uiConfigurationService.getNamedConfiguration(name) : uiConfigurationService.getAllConfigurations();
        return Response.status(Response.Status.OK).entity(configurations).build();
    }

    @GET
    @Path("/chatbot-config")
    @Produces(MediaType.APPLICATION_JSON)
    public Response getChatbotConfig() {
        return Response.status(Response.Status.OK).entity(uiConfigurationService.getChatbotConfig()).build();
    }

    @GET
    @Path("/carrierconnections-v2-config")
    @Produces(MediaType.APPLICATION_JSON)
    public Response carrierConnectionsV2Config() {
        Map<String, String> configuration = uiConfigurationService.getNamedConfiguration(CARRIER_CONNECTIONS_V2_ENABLED);
        if(configuration == null || configuration.isEmpty()) {
            configuration = new HashMap<>();
            configuration.put(CARRIER_CONNECTIONS_V2_ENABLED, "false");
        }
        return Response.status(Response.Status.OK).entity(configuration).build();
    }


}
