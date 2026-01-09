package com.inttra.mercury.configurationservice.resources;

import com.codahale.metrics.annotation.Timed;
import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.inttra.mercury.configurationservice.model.UIConfigurationEntry;
import com.inttra.mercury.configurationservice.service.ConfigurationService;
import jakarta.annotation.security.RolesAllowed;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.PUT;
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

    /**
     * Updates an existing UI configuration entry.
     * This endpoint allows SUPER_ADMIN users to update configuration values in the database.
     * The configuration name must already exist; this endpoint does not create new configurations.
     * Request body cannot be null (@NotNull)
     * Configuration name cannot be blank (@NotBlank)
     * Configuration value cannot be blank (@NotBlank)
     * Configuration name must exist in database (service layer validation)
     *
     * @return 200 OK if update successful, 404 NOT_FOUND if config doesn't exist, 500 on server errors
     */
    @PUT
    @Timed
    @Path("/update/ui-config")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    @RolesAllowed({"SUPER_ADMIN"})
    public Response updateConfiguration(
            @NotNull(message = "Configuration entry is required") @Valid UIConfigurationEntry configEntry) {
        try {
            // Delegate to service layer for business logic and validation
            configurationService.updateConfiguration(configEntry);

            // Return success response with updated configuration details
            return Response.status(Response.Status.OK)
                    .entity(Map.of("message", "Configuration updated successfully",
                                   "name", configEntry.getName(),
                                   "value", configEntry.getValue()))
                    .build();

        } catch (NotFoundException e) {
            // Handle case where configuration name doesn't exist - returns HTTP 404
            String errorMessage = "Configuration with name '" + configEntry.getName() + "' does not exist";
            log.error("Configuration not found: {}", errorMessage);
            return Response.status(Response.Status.NOT_FOUND)
                    .entity(Map.of("error", errorMessage))
                    .build();
        } catch (Exception e) {
            // Handle unexpected errors (e.g., database failures)
            log.error("Error updating configuration", e);
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity(Map.of("error", "Failed to update configuration"))
                    .build();
        }
    }

}
