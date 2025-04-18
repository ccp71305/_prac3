package com.inttra.mercury.configurationservice.resources;

import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.inttra.mercury.configurationservice.service.ConfigurationService;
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

    private ConfigurationService configurationService;

    @Inject
    public UIConfigurationResource(ConfigurationService configurationService) {
        this.configurationService = configurationService;
    }

    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public Response get(@QueryParam("name") String name) {
        Map<String, String> configurations = !Strings.isNullOrEmpty(name) ?
                configurationService.getNamedConfiguration(name) : configurationService.getAllConfigurations();
        return Response.status(Response.Status.OK).entity(configurations).build();
    }

    @GET
    @Path("/chatbot-config")
    @Produces(MediaType.APPLICATION_JSON)
    public Response getChatbotConfig() {
        return Response.status(Response.Status.OK).entity(configurationService.getChatbotConfig()).build();
    }

    @GET
    @Path("/carrierconnections-v2-config")
    @Produces(MediaType.APPLICATION_JSON)
    public Response carrierConnectionsV2Config() {
        Map<String, String> configuration = configurationService.getNamedConfiguration(CARRIER_CONNECTIONS_V2_ENABLED);
        if(configuration == null || configuration.isEmpty()) {
            configuration = new HashMap<>();
            configuration.put(CARRIER_CONNECTIONS_V2_ENABLED, "false");
        }
        return Response.status(Response.Status.OK).entity(configuration).build();
    }

    @GET
    @Path("/rum-config")
    @Produces(MediaType.APPLICATION_JSON)
    public Response getRumConfig() {
        return Response.status(Response.Status.OK).entity(configurationService.getRumConfig()).build();
    }


}
