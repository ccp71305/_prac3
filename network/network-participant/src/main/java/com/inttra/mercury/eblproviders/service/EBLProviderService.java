package com.inttra.mercury.eblproviders.service;

import com.google.inject.Inject;
import com.inttra.mercury.audittrail.model.AuditTrail;
import com.inttra.mercury.audittrail.service.AuditTrailService;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.eblproviders.model.EBLProvider;
import com.inttra.mercury.eblproviders.persistence.EBLProviderDao;
import com.inttra.mercury.networkparticipant.service.NetworkParticipantReadService;
import com.inttra.mercury.util.JsonSupport;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Response;
import lombok.extern.slf4j.Slf4j;
import org.mybatis.guice.transactional.Transactional;
import java.util.List;
import java.util.Optional;

/**
 * Service class for managing eBL Providers.
 * Provides business logic and transaction management for eBL provider
 * operations.
 */
@Slf4j
public class EBLProviderService {

    private final EBLProviderDao eblProviderDao;
    private final AuditTrailService auditTrailService;
    private final NetworkParticipantReadService networkParticipantReadService;

    /**
     * Constructor for dependency injection using Google Guice
     * 
     * @param eblProviderDao DAO for database operations
     */
    @Inject
    public EBLProviderService(final EBLProviderDao eblProviderDao,
            final AuditTrailService auditTrailService,
            final NetworkParticipantReadService networkParticipantReadService) {
        this.eblProviderDao = eblProviderDao;
        this.auditTrailService = auditTrailService;
        this.networkParticipantReadService = networkParticipantReadService;
    }

    /**
     * Retrieve an eBL provider by ID
     * 
     * @param providerId the provider ID
     * @return the provider if found
     * @throws WebApplicationException if provider not found
     */
    public EBLProvider getProvider(@NotNull Long providerId) {
        log.debug("Retrieving eBL provider by ID: {}", providerId);

        Optional<EBLProvider> provider = eblProviderDao.findById(providerId);

        if (provider.isEmpty()) {
            log.warn("eBL provider not found with ID: {}", providerId);
            throw new WebApplicationException("eBL provider not found with ID: " + providerId,
                    Response.Status.NOT_FOUND);
        }

        return provider.get();
    }

    /**
     * Create a new eBL provider
     * 
     * @param name the provider name
     * @param code the provider code
     * @return the created provider
     */

    @Transactional
    public EBLProvider createProvider(InttraPrincipal inttraPrincipal, @NotNull String name, @NotNull String code) {
        log.info("Creating eBL provider with name: {} and code: {}", name, code);

        // Validate input parameters
        validateProviderName(name);
        validateProviderCode(code);

        EBLProvider provider = EBLProvider.builder()
                .name(name.trim())
                .code(code.trim().toUpperCase())
                .active(true)
                .build();

        // Check for existing provider with same name and code
        Optional<EBLProvider> existing = eblProviderDao.findByNameAndCode(provider.getName(), provider.getCode());
        if (existing.isPresent()) {
            log.warn("Attempt to create duplicate eBL provider with name='{}' and code='{}'", name, code);
            throw new IllegalArgumentException("eBL provider already exists with name: " + name + " and code: " + code);
        }

        int result = eblProviderDao.insert(provider);

        if (result == 0) {
            log.error("Failed to create eBL provider with name: {} and code: {}", name, code);
            throw new WebApplicationException("Failed to create eBL provider",
                    Response.Status.INTERNAL_SERVER_ERROR);
        }

        log.info("Successfully created eBL provider with ID: {}", provider.getId());

        EBLProvider created = getProvider(provider.getId());
        addAuditTrails(inttraPrincipal, null, created);

        return created;
    }

    /**
     * Update an existing eBL provider
     * 
     * @param provider the provider to update
     * @return the updated provider
     */

    @Transactional
    public EBLProvider updateProvider(InttraPrincipal inttraPrincipal, @NotNull EBLProvider provider) {
        log.info("Updating eBL provider: {}", JsonSupport.toJson(provider));

        // Ensure the provider exists
        if (provider.getId() == null) {
            throw new WebApplicationException("Provider ID is required for update",
                    Response.Status.BAD_REQUEST);
        }

        if (provider.getActive() == null) {
            provider.setActive(true); // Default to active if not specified
        }

        // Verify provider exists and capture previous state for audit
        EBLProvider previous = getProvider(provider.getId());

        // Validate updated fields (always validate regardless of null)
        validateProviderName(provider.getName());
        validateProviderCode(provider.getCode());

        // Normalize fields (validation ensures they are not null/empty)
        provider.setName(provider.getName().trim());
        provider.setCode(provider.getCode().trim().toUpperCase());

        int result = eblProviderDao.update(provider);

        if (result == 0) {
            log.error("Failed to update eBL provider with ID: {}", provider.getId());
            throw new WebApplicationException("Failed to update eBL provider",
                    Response.Status.INTERNAL_SERVER_ERROR);
        }

        log.info("Successfully updated eBL provider with ID: {}", provider.getId());

        EBLProvider updated = getProvider(provider.getId());

        addAuditTrails(inttraPrincipal, previous, updated);

        return updated;
    }

    /**
     * Delete an eBL provider by ID (hard delete)
     * 
     * @param providerId the provider ID to delete
     */

    @Transactional
    public void deleteProvider(InttraPrincipal inttraPrincipal, @NotNull Long providerId) {
        log.info("Deleting eBL provider with ID: {}", providerId);

        // Verify provider exists before deletion and capture previous state for audit
        EBLProvider previous = getProvider(providerId);

        int result = eblProviderDao.deleteById(providerId);

        if (result == 0) {
            log.error("Failed to delete eBL provider with ID: {}", providerId);
            throw new WebApplicationException("Failed to delete eBL provider",
                    Response.Status.INTERNAL_SERVER_ERROR);
        }

        log.info("Successfully deleted eBL provider with ID: {}", providerId);

        addAuditTrails(inttraPrincipal, previous, null);
    }

    /**
     * Get all active eBL providers
     * 
     * @return list of active providers
     */
    public List<EBLProvider> getActiveProviders() {
        log.debug("Retrieving all active eBL providers");
        return eblProviderDao.findAllActive();
    }

    /**
     * Get all eBL providers (active and inactive) - admin function
     * 
     * @return list of all providers
     */
    public List<EBLProvider> getAllProviders() {
        log.debug("Retrieving all eBL providers (admin function)");
        return eblProviderDao.findAll();
    }

    /**
     * Activate an eBL provider (soft activation)
     * 
     * @param providerId the provider ID to activate
     * @return the activated provider
     */

    @Transactional
    public EBLProvider activateProvider(InttraPrincipal inttraPrincipal, @NotNull Long providerId) {
        log.info("Activating eBL provider with ID: {}", providerId);

        // Verify provider exists
        EBLProvider previous = getProvider(providerId);

        if (Boolean.TRUE.equals(previous.getActive())) {
            log.debug("eBL provider with ID: {} is already active", providerId);
            return previous;
        }

        int result = eblProviderDao.activate(providerId);

        if (result == 0) {
            log.error("Failed to activate eBL provider with ID: {}", providerId);
            throw new WebApplicationException("Failed to activate eBL provider",
                    Response.Status.INTERNAL_SERVER_ERROR);
        }

        EBLProvider updated = getProvider(providerId);
        log.info("Successfully activated eBL provider with ID: {}", providerId);

        addAuditTrails(inttraPrincipal, previous, updated);

        return updated;
    }

    /**
     * Deactivate an eBL provider (soft deletion)
     * 
     * @param providerId the provider ID to deactivate
     * @return the deactivated provider
     */

    @Transactional
    public EBLProvider deactivateProvider(InttraPrincipal inttraPrincipal, @NotNull Long providerId) {
        log.info("Deactivating eBL provider with ID: {}", providerId);

        // Verify provider exists
        EBLProvider previous = getProvider(providerId);

        if (Boolean.FALSE.equals(previous.getActive())) {
            log.debug("eBL provider with ID: {} is already inactive", providerId);
            return previous;
        }

        int result = eblProviderDao.deactivate(providerId);

        if (result == 0) {
            log.error("Failed to deactivate eBL provider with ID: {}", providerId);
            throw new WebApplicationException("Failed to deactivate eBL provider",
                    Response.Status.INTERNAL_SERVER_ERROR);
        }

        EBLProvider updated = getProvider(providerId);
        log.info("Successfully deactivated eBL provider with ID: {}", providerId);

        addAuditTrails(inttraPrincipal, previous, updated);

        return updated;
    }

    /**
     * Check if eBL provider exists and is active
     * 
     * @param eblProviderId the provider ID to check
     * @return true if provider exists and is active, false otherwise
     */
    public boolean isProviderActiveById(@NotNull Long eblProviderId) {
        log.debug("Checking if eBL provider exists and is active: {}", eblProviderId);

        if (eblProviderId == null || eblProviderId <= 0) {
            return false;
        }

        return eblProviderDao.existsAndActive(eblProviderId);
    }

    /**
     * Validate eBL provider ID - checks if provider exists and is active
     * 
     * @param eblProviderId the ID to validate
     * @throws WebApplicationException if provider ID is invalid, not found, or
     *                                 inactive
     */
    public void validateEblProviderId(Long eblProviderId) {
        if (eblProviderId == null || eblProviderId <= 0) {
            throw new WebApplicationException("Invalid eBL provider ID: " + eblProviderId,
                    Response.Status.BAD_REQUEST);
        }

        if (!isProviderActiveById(eblProviderId)) {
            throw new WebApplicationException("eBL provider not found or inactive with ID: " + eblProviderId,
                    Response.Status.BAD_REQUEST);
        }
    }

    private void addAuditTrails(InttraPrincipal inttraPrincipal, EBLProvider before, EBLProvider after) {
        if (inttraPrincipal == null) {
            return; // no principal available - skip audit
        }

        List<AuditTrail> auditTrailList = null;
        if (before == null && after != null) {
            auditTrailList = after.getAuditTrailsOnCreation(inttraPrincipal);
        } else if (before != null && after == null) {
            auditTrailList = before.getAuditTrailsOnDeletion(inttraPrincipal);
        } else if (before != null) {
            auditTrailList = before.getAuditTrailsOnUpdate(inttraPrincipal, after);
        }

        if (auditTrailList != null && !auditTrailList.isEmpty()) {
            auditTrailService.addAuditTrails(auditTrailList);
        }
    }

    /**
     * Validate provider name
     * 
     * @param name the name to validate
     */
    private void validateProviderName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new WebApplicationException("Provider name cannot be empty",
                    Response.Status.BAD_REQUEST);
        }
        if (name.trim().length() > 128) {
            throw new WebApplicationException("Provider name cannot exceed 128 characters",
                    Response.Status.BAD_REQUEST);
        }
    }

    /**
     * Validate provider code
     * 
     * @param code the code to validate
     */
    private void validateProviderCode(String code) {
        if (code == null || code.trim().isEmpty()) {
            throw new WebApplicationException("Provider code cannot be empty",
                    Response.Status.BAD_REQUEST);
        }
        if (code.trim().length() > 64) {
            throw new WebApplicationException("Provider code cannot exceed 64 characters",
                    Response.Status.BAD_REQUEST);
        }
        // Validate code format - only alphanumeric characters and underscore
        if (!code.trim().matches("^[A-Za-z0-9_]+$")) {
            throw new WebApplicationException("Provider code can only contain letters, numbers, and underscores",
                    Response.Status.BAD_REQUEST);
        }
    }

    /**
     * Get all active eBL providers connected to a carrier by
     * carrierNetworkParticipantId.
     * 
     * @param carrierNetworkParticipantId the carrier network participant ID
     * @return list of connected active eBL providers
     */
    public List<EBLProvider> getCarrierConnectedEBLProviders(@NotNull Long carrierNetworkParticipantId) {
        log.debug("Retrieving carrier-connected eBL providers for carrierNetworkParticipantId: {}",
                carrierNetworkParticipantId);
        networkParticipantReadService.validateAndGetCarrierNetworkParticipant(carrierNetworkParticipantId);
        return eblProviderDao.findCarrierConnectedEBLProviders(carrierNetworkParticipantId);
    }

}
