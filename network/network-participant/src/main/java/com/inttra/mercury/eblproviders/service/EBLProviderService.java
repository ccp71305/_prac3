package com.inttra.mercury.eblproviders.service;

import com.google.inject.Inject;
import com.inttra.mercury.audittrail.model.AuditTrail;
import com.inttra.mercury.audittrail.service.AuditTrailService;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.eblproviders.model.EBLProvider;
import com.inttra.mercury.eblproviders.persistence.EBLProviderDao;
import com.inttra.mercury.util.JsonSupport;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Response;
import lombok.extern.slf4j.Slf4j;
import org.mybatis.guice.transactional.Transactional;
import java.util.List;
import java.util.Objects;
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

    /**
     * Constructor for dependency injection using Google Guice
     * 
     * @param eblProviderDao DAO for database operations
     */
    @Inject
    public EBLProviderService(final EBLProviderDao eblProviderDao,
            final AuditTrailService auditTrailService) {
        this.eblProviderDao = eblProviderDao;
        this.auditTrailService = auditTrailService;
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
    public EBLProvider createProvider(InttraPrincipal inttraPrincipal, EBLProvider provider) {
        validateProviderInput(provider);

         // Normalize fields before duplicate checks
        provider.setName(provider.getName().trim());
        provider.setCode(provider.getCode().trim().toUpperCase());
        provider.setDcsaCode(provider.getDcsaCode().trim().toUpperCase());
        provider.setActive(true);

        // Check for duplicates by name/code
        Optional<EBLProvider> existingByNameCode = eblProviderDao.findByNameAndCode(provider.getName(), provider.getCode());
        if (existingByNameCode.isPresent()) {
            throw new IllegalArgumentException("eBL provider already exists with name: " + provider.getName() + " and code: " + provider.getCode());
        }
        Optional<EBLProvider> existingByNameDCSA = eblProviderDao.findByNameAndDCSACode(provider.getName(),
                provider.getDcsaCode());
        if (existingByNameDCSA.isPresent()) {
            throw new IllegalArgumentException("eBL provider already exists with name: " + provider.getName()
                    + " and DCSA code: " + provider.getDcsaCode());
        }

        // Set createdBy/updatedBy from principal if present
        if (inttraPrincipal != null) {
            provider.setCreatedBy(inttraPrincipal.getName());
            provider.setUpdatedBy(inttraPrincipal.getName());
        }

        int result = eblProviderDao.insert(provider);
        if (result == 0) {
            throw new WebApplicationException("Failed to create eBL provider", Response.Status.INTERNAL_SERVER_ERROR);
        }

        EBLProvider created = getProvider(provider.getId());
        addAuditTrails(inttraPrincipal, null, created);
        return created;
    }

    /**
     * Validates the EBLProvider input for null and constraint violations.
     * Throws WebApplicationException (400) if invalid.
     */
    private void validateProviderInput(EBLProvider provider) {
        Objects.requireNonNull(provider, () -> {
            throw new WebApplicationException("EBLProvider must not be null", Response.Status.BAD_REQUEST);
        });
        var violations = provider.validate();
        if (!violations.isEmpty()) {
            StringBuilder sb = new StringBuilder();
            violations.forEach(v -> sb.append(v.getPropertyPath()).append(": ").append(v.getMessage()).append("; "));
            throw new WebApplicationException("Invalid EBLProvider: " + sb, Response.Status.BAD_REQUEST);
        }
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
        validateProviderInput(provider);
        if (provider.getActive() == null) {
            provider.setActive(true); // Default to active if not specified
        }

        // Verify provider exists and capture previous state for audit
        EBLProvider previous = getProvider(provider.getId());


        // Normalize fields (validation ensures they are not null/empty)
        provider.setName(provider.getName().trim());
        provider.setCode(provider.getCode().trim().toUpperCase());
        provider.setDcsaCode(provider.getDcsaCode().trim().toUpperCase());


        if (inttraPrincipal != null) {
            provider.setUpdatedBy(inttraPrincipal.getName());
        }

        int result = eblProviderDao.update(provider);

        if (result == 0) {
            log.error("Failed to update eBL provider with ID: {}", provider.getId());
            throw new WebApplicationException("Failed to update eBL provider",
                    Response.Status.INTERNAL_SERVER_ERROR);
        }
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

        String updatedBy = inttraPrincipal != null ? inttraPrincipal.getName() : null;
        int result = eblProviderDao.activate(providerId, updatedBy);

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

        String updatedBy = inttraPrincipal.getName();
        int result = eblProviderDao.deactivate(providerId, updatedBy);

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

}
