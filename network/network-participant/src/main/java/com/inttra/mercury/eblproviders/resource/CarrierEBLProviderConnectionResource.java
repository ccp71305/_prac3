package com.inttra.mercury.eblproviders.resource;

import com.google.inject.Inject;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.eblproviders.model.CarrierEblProviderConnection;
import com.inttra.mercury.eblproviders.service.CarrierEBLProviderConnectionService;
import com.inttra.mercury.util.JsonSupport;
import jakarta.inject.Singleton;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.SecurityContext;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import lombok.extern.slf4j.Slf4j;

/**
 * REST resource for managing Carrier-eBL Provider Connections.
 * Provides HTTP endpoints for CRUD operations on carrier-eBL provider
 * relationships.
 */
@Singleton
@Path("/participants/carriereblconnection")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@Slf4j
public class CarrierEBLProviderConnectionResource {

    private final CarrierEBLProviderConnectionService carrierEBLProviderConnectionService;

    /**
     * Constructor for dependency injection using Google Guice
     * 
     * @param carrierEBLConnectionService Service for carrier-eBL connection
     *                                    operations
     */
    @Inject
    public CarrierEBLProviderConnectionResource(final CarrierEBLProviderConnectionService carrierEBLConnectionService) {
        this.carrierEBLProviderConnectionService = carrierEBLConnectionService;
    }

    /**
     * Get a carrier-eBL provider connection by ID
     * 
     * @param connectionId the connection ID
     * @return the connection
     */
    @GET
    @Path("/{connectionId}")
    public CarrierEblProviderConnection getConnection(@PathParam("connectionId") @NotNull Long connectionId) {
        log.info("GET request for connection ID: {}", connectionId);

        CarrierEblProviderConnection connection = carrierEBLProviderConnectionService.getConnection(connectionId);
        log.debug("Retrieved connection: {}", JsonSupport.toJson(connection));
        return connection;
    }

    /**
     * Create a new carrier-eBL provider connection
     * 
     * @param request the connection request containing carrier and provider IDs
     * @return the created connection
     */
    @POST
    public CarrierEblProviderConnection createConnection(@Context SecurityContext secContxt,
            @Valid @NotNull CarrierEblProviderConnection connection) {
        InttraPrincipal principal = (InttraPrincipal) secContxt.getUserPrincipal();
        CarrierEblProviderConnection created = carrierEBLProviderConnectionService
                .createConnection(principal, connection);
        log.info("Successfully created connection with ID: {}", created.getId());
        return created;
    }

    /**
     * Update an existing carrier-eBL provider connection
     * 
     * @param connectionId the connection ID
     * @param connection   the connection data to update
     * @return the updated connection
     */
    @PUT
    @Path("/{connectionId}")
    public CarrierEblProviderConnection updateConnection(@Context SecurityContext secContxt,
            @PathParam("connectionId") @Valid @NotNull Long connectionId,
            @Valid @NotNull CarrierEblProviderConnection connection) {
        log.info("PUT request to update connection ID: {}", connectionId);

        // Ensure the connection ID matches the path parameter
        connection.setId(connectionId);

        InttraPrincipal principal = (InttraPrincipal) secContxt.getUserPrincipal();

        CarrierEblProviderConnection updatedConnection = carrierEBLProviderConnectionService.updateConnection(principal,
                connection);
        log.info("Successfully updated connection ID: {}", connectionId);
        return updatedConnection;
    }

    /**
     * Delete a carrier-eBL provider connection by ID (hard delete)
     * 
     * @param connectionId the connection ID to delete
     */
    @DELETE
    @Path("/{connectionId}")
    public void deleteConnection(@Context SecurityContext secContxt,
            @PathParam("connectionId") @Valid @NotNull Long connectionId) {
        log.info("DELETE request for connection ID: {}", connectionId);

        InttraPrincipal principal = (InttraPrincipal) secContxt.getUserPrincipal();

        carrierEBLProviderConnectionService.deleteConnection(principal, connectionId);
        log.info("Successfully deleted connection ID: {}", connectionId);
    }

    /**
     * Activate a carrier-eBL provider connection (soft activation)
     * 
     * @param connectionId the connection ID to activate
     * @return the activated connection
     */
    @PUT
    @Path("/{connectionId}/activate")
    public CarrierEblProviderConnection activateConnection(@Context SecurityContext secContxt,
            @PathParam("connectionId") @Valid @NotNull Long connectionId) {
        log.info("PUT request to activate connection ID: {}", connectionId);

        InttraPrincipal principal = (InttraPrincipal) secContxt.getUserPrincipal();

        CarrierEblProviderConnection connection = carrierEBLProviderConnectionService.activateConnection(principal,
                connectionId);
        log.info("Successfully activated connection ID: {}", connectionId);
        return connection;
    }

    /**
     * Deactivate a carrier-eBL provider connection (soft deletion)
     * 
     * @param connectionId the connection ID to deactivate
     * @return the deactivated connection
     */
    @PUT
    @Path("/{connectionId}/deactivate")
    public CarrierEblProviderConnection deactivateConnection(@Context SecurityContext secContxt,
            @PathParam("connectionId") @Valid @NotNull Long connectionId) {
        log.info("PUT request to deactivate connection ID: {}", connectionId);

        InttraPrincipal principal = (InttraPrincipal) secContxt.getUserPrincipal();

        CarrierEblProviderConnection connection = carrierEBLProviderConnectionService.deactivateConnection(principal,
                connectionId);
        log.info("Successfully deactivated connection ID: {}", connectionId);
        return connection;
    }
    /**
     * Update only the preferredEBLProviderCodeId for a given connection.
     *
     * @param secContxt      the security context
     * @param connectionId   the connection ID
     * @param preferredCodeId the new preferred EBL Provider Code ID
     * @return the updated CarrierEblProviderConnection
     */
    @PUT
    @Path("/{connectionId}/preferred-code/{preferredCodeId}")
    public CarrierEblProviderConnection updatePreferredEBLProviderCodeId(
            @Context SecurityContext secContxt,
            @PathParam("connectionId") @Valid @NotNull Long connectionId,
            @PathParam("preferredCodeId") @Valid @NotNull Long preferredCodeId) {
                InttraPrincipal principal = (InttraPrincipal) secContxt.getUserPrincipal();
                CarrierEblProviderConnection updated = carrierEBLProviderConnectionService.updatePreferredEBLProviderCodeId(principal, connectionId, preferredCodeId);
                log.info("Successfully updated preferredEBLProviderCodeId for connection ID: {}", connectionId);
                return updated;
    }
}
