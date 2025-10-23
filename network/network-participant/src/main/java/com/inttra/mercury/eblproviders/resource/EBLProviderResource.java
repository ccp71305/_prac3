package com.inttra.mercury.eblproviders.resource;

import com.codahale.metrics.annotation.Timed;
import com.google.inject.Inject;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.eblproviders.model.EBLProvider;
import com.inttra.mercury.eblproviders.service.EBLProviderService;
import com.inttra.mercury.util.JsonSupport;
import jakarta.inject.Singleton;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.SecurityContext;
import lombok.extern.slf4j.Slf4j;

import java.util.List;

/**
 * REST resource for managing Electronic Bill of Lading (eBL) Providers.
 * Provides HTTP endpoints for CRUD operations on eBL providers including
 * creation, retrieval, update, deletion, activation, and deactivation.
 */
@Singleton
@Path("/participants/eblprovider")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@Slf4j
public class EBLProviderResource {

    private final EBLProviderService eblProviderService;

    /**
     * Constructor for dependency injection using Google Guice
     * 
     * @param eblProviderService Service for eBL provider operations
     */
    @Inject
    public EBLProviderResource(final EBLProviderService eblProviderService) {
        this.eblProviderService = eblProviderService;
    }

    /**
     * Get an eBL provider by ID
     * 
     * @param providerId the provider ID
     * @return the eBL provider
     */
    @GET
    @Timed
    @Path("/{providerId}")
    public EBLProvider getProvider(@PathParam("providerId") @NotNull Long providerId) {
        log.info("REST request to get eBL provider with ID: {}", providerId);

        if (providerId == null || providerId <= 0) {
            log.warn("Invalid provider ID: {}", providerId);
            throw new WebApplicationException("Invalid provider ID", Response.Status.BAD_REQUEST);
        }

        EBLProvider provider = eblProviderService.getProvider(providerId);
        log.debug("Retrieved eBL provider: {}", JsonSupport.toJson(provider));
        return provider;
    }

    /**
     * Create a new eBL provider
     * 
     * @param provider the eBL provider to create (uses EBLProvider as request)
     * @return the created eBL provider with generated ID
     */
    @POST
    @Timed
    public Response createProvider(@Context SecurityContext secContxt, @Valid @NotNull EBLProvider provider) {
        log.info("REST request to create eBL provider: {}", JsonSupport.toJson(provider));

        if (provider == null) {
            throw new WebApplicationException("Provider request cannot be null", Response.Status.BAD_REQUEST);
        }

        if (provider.getName() == null || provider.getName().trim().isEmpty()) {
            throw new WebApplicationException("Provider name is required", Response.Status.BAD_REQUEST);
        }

        if (provider.getCode() == null || provider.getCode().trim().isEmpty()) {
            throw new WebApplicationException("Provider code is required", Response.Status.BAD_REQUEST);
        }

        InttraPrincipal principal = (InttraPrincipal) secContxt.getUserPrincipal();
        EBLProvider createdProvider = eblProviderService.createProvider(principal,
                provider.getName(),
                provider.getCode());

        log.info("Successfully created eBL provider with ID: {}", createdProvider.getId());
        return Response.status(Response.Status.CREATED).entity(createdProvider).build();
    }

    /**
     * Update an existing eBL provider
     * 
     * @param providerId the provider ID to update
     * @param provider   the updated eBL provider data
     * @return the updated eBL provider
     */
    @PUT
    @Timed
    @Path("/{providerId}")
    public EBLProvider updateProvider(
            @Context SecurityContext secContxt,
            @PathParam("providerId") @NotNull Long providerId,
            @Valid @NotNull EBLProvider provider) {
        log.info("REST request to update eBL provider with ID: {} - Data: {}",
                providerId, JsonSupport.toJson(provider));

        if (providerId == null || providerId <= 0) {
            throw new WebApplicationException("Invalid provider ID", Response.Status.BAD_REQUEST);
        }

        if (provider == null) {
            throw new WebApplicationException("Provider data cannot be null", Response.Status.BAD_REQUEST);
        }

        // Ensure the ID in the path matches the provider object
        provider.setId(providerId);

        InttraPrincipal principal = (InttraPrincipal) secContxt.getUserPrincipal();
        EBLProvider updatedProvider = eblProviderService.updateProvider(principal, provider);
        log.info("Successfully updated eBL provider with ID: {}", providerId);
        return updatedProvider;
    }

    /**
     * Delete an eBL provider by ID (hard delete)
     * 
     * @param providerId the provider ID to delete
     * @return no content response
     */
    @DELETE
    @Timed
    @Path("/{providerId}")
    public Response deleteProvider(@Context SecurityContext secContxt,
            @PathParam("providerId") @NotNull Long providerId) {
        log.info("REST request to delete eBL provider with ID: {}", providerId);

        if (providerId == null || providerId <= 0) {
            throw new WebApplicationException("Invalid provider ID", Response.Status.BAD_REQUEST);
        }

        InttraPrincipal principal = (InttraPrincipal) secContxt.getUserPrincipal();
        eblProviderService.deleteProvider(principal, providerId);
        log.info("Successfully deleted eBL provider with ID: {}", providerId);
        return Response.noContent().build();
    }

    /**
     * Get all active eBL providers
     * 
     * @return list of active eBL providers
     */
    @GET
    @Timed
    @Path("/active")
    public List<EBLProvider> getActiveProviders() {
        log.info("REST request to get all active eBL providers");
        List<EBLProvider> providers = eblProviderService.getActiveProviders();
        log.debug("Retrieved {} active eBL providers", providers.size());
        return providers;
    }

    /**
     * Get all eBL providers (active and inactive) - admin function
     * 
     * @return list of all eBL providers
     */
    @GET
    @Timed
    public List<EBLProvider> getAllProviders() {
        log.info("REST request to get all eBL providers (admin function)");
        List<EBLProvider> providers = eblProviderService.getAllProviders();
        log.debug("Retrieved {} eBL providers", providers.size());
        return providers;
    }

    /**
     * Activate an eBL provider (soft activation)
     * 
     * @param providerId the provider ID to activate
     * @return the activated eBL provider
     */
    @PUT
    @Timed
    @Path("/{providerId}/activate")
    public EBLProvider activateProvider(@Context SecurityContext secContxt,
            @PathParam("providerId") @NotNull Long providerId) {
        log.info("REST request to activate eBL provider with ID: {}", providerId);

        if (providerId == null || providerId <= 0) {
            throw new WebApplicationException("Invalid provider ID", Response.Status.BAD_REQUEST);
        }

        InttraPrincipal principal = (InttraPrincipal) secContxt.getUserPrincipal();
        EBLProvider activatedProvider = eblProviderService.activateProvider(principal, providerId);
        log.info("Successfully activated eBL provider with ID: {}", providerId);
        return activatedProvider;
    }

    /**
     * Deactivate an eBL provider (soft deletion)
     * 
     * @param providerId the provider ID to deactivate
     * @return the deactivated eBL provider
     */
    @PUT
    @Timed
    @Path("/{providerId}/deactivate")
    public EBLProvider deactivateProvider(@Context SecurityContext secContxt,
            @PathParam("providerId") @NotNull Long providerId) {
        log.info("REST request to deactivate eBL provider with ID: {}", providerId);

        if (providerId == null || providerId <= 0) {
            throw new WebApplicationException("Invalid provider ID", Response.Status.BAD_REQUEST);
        }

        InttraPrincipal principal = (InttraPrincipal) secContxt.getUserPrincipal();
        EBLProvider deactivatedProvider = eblProviderService.deactivateProvider(principal, providerId);
        log.info("Successfully deactivated eBL provider with ID: {}", providerId);
        return deactivatedProvider;
    }

    /**
     * Get all active eBL providers connected to a carrier by
     * carrierNetworkParticipantId.
     * 
     * @param carrierNetworkParticipantId the carrier network participant ID
     * @return list of connected active eBL providers
     */
    @GET
    @Timed
    @Path("/carrier/{carrierNetworkParticipantId}/connected")
    public List<EBLProvider> getCarrierConnectedEBLProviders(
            @PathParam("carrierNetworkParticipantId") @NotNull Long carrierNetworkParticipantId) {
        log.info("REST request to get carrier-connected eBL providers for carrierNetworkParticipantId: {}",
                carrierNetworkParticipantId);
        if (carrierNetworkParticipantId == null || carrierNetworkParticipantId <= 0) {
            throw new WebApplicationException("Invalid carrierNetworkParticipantId", Response.Status.BAD_REQUEST);
        }
        List<EBLProvider> providers = eblProviderService.getCarrierConnectedEBLProviders(carrierNetworkParticipantId);
        log.debug("Retrieved {} carrier-connected eBL providers", providers.size());
        return providers;
    }

}