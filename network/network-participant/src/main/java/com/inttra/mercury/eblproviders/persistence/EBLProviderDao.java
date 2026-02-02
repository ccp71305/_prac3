package com.inttra.mercury.eblproviders.persistence;

import com.google.inject.Inject;
import com.inttra.mercury.eblproviders.model.EBLProvider;
import com.inttra.mercury.eblproviders.persistence.mapper.EBLProviderMapper;
import com.inttra.mercury.util.JsonSupport;
import jakarta.validation.constraints.NotNull;
import lombok.extern.slf4j.Slf4j;

import java.util.List;
import java.util.Optional;

/**
 * Data Access Object for EBLProvider operations.
 * Provides business logic layer methods for managing eBL providers.
 */
@Slf4j
public class EBLProviderDao {

    private final EBLProviderMapper eblProviderMapper;

    /**
     * Constructor for dependency injection using Google Guice
     * 
     * @param eblProviderMapper MyBatis mapper for database operations
     */
    @Inject
    public EBLProviderDao(final EBLProviderMapper eblProviderMapper) {
        this.eblProviderMapper = eblProviderMapper;
    }

    /**
     * Find an eBL provider by ID
     * 
     * @param id the provider ID
     * @return Optional containing the provider if found
     */
    public Optional<EBLProvider> findById(@NotNull Long id) {
        log.debug("Finding eBL provider by ID: {}", id);
        return eblProviderMapper.findById(id);
    }

    /**
     * Find an eBL provider by name and code
     *
     * @param name provider name
     * @param code provider code
     * @return Optional containing the provider if found
     */
    public Optional<EBLProvider> findByNameAndCode(@NotNull String name, @NotNull String code) {
        log.debug("Finding eBL provider by name='{}' and code='{}'", name, code);
        return eblProviderMapper.findByNameAndCode(name, code);
    }

    /**
     * Find an eBL provider by name and DCSA code
     *
     * @param name     provider name
     * @param dcsaCode DCSA code
     * @return Optional containing the provider if found
     */
    public Optional<EBLProvider> findByNameAndDCSACode(@NotNull String name, @NotNull String dcsaCode) {
        log.debug("Finding eBL provider by name='{}' and dcsaCode='{}'", name, dcsaCode);
        return eblProviderMapper.findByNameAndDCSACode(name, dcsaCode);
    }
    

    /**
     * Insert a new eBL provider
     * 
     * @param provider the provider to insert
     * @return the number of affected rows
     */
    public int insert(@NotNull EBLProvider provider) {
        log.info("Inserting new eBL provider: {}", JsonSupport.toJson(provider));
        int result = eblProviderMapper.insert(provider);
        log.debug("Inserted provider with ID: {}", provider.getId());
        return result;
    }

    /**
     * Update an existing eBL provider
     * 
     * @param provider the provider to update
     * @return the number of affected rows
     */
    public int update(@NotNull EBLProvider provider) {
        log.info("Updating eBL provider: {}", JsonSupport.toJson(provider));
        return eblProviderMapper.update(provider);
    }

    /**
     * Delete an eBL provider by ID (hard delete)
     * 
     * @param id the provider ID to delete
     * @return the number of affected rows
     */
    public int deleteById(@NotNull Long id) {
        log.info("Deleting eBL provider by ID: {}", id);
        return eblProviderMapper.deleteById(id);
    }

    /**
     * Find all active eBL providers
     * 
     * @return list of active providers
     */
    public List<EBLProvider> findAllActive() {
        log.debug("Finding all active eBL providers");
        return eblProviderMapper.findAllActive();
    }

    /**
     * Find all eBL providers (active and inactive)
     * 
     * @return list of all providers ordered by name
     */
    public List<EBLProvider> findAll() {
        log.debug("Finding all eBL providers");
        return eblProviderMapper.findAll();
    }

    /**
     * Activate an eBL provider (soft activation)
     * 
     * @param id the provider ID to activate
     * @return the number of affected rows
     */
    public int activate(@NotNull Long id, String updatedBy) {
        log.info("Activating eBL provider ID: {} by {}", id, updatedBy);
        return eblProviderMapper.activate(id, updatedBy);
    }

    /**
     * Deactivate an eBL provider (soft deletion)
     * 
     * @param id the provider ID to deactivate
     * @return the number of affected rows
     */
    public int deactivate(@NotNull Long id, String updatedBy) {
        log.info("Deactivating eBL provider ID: {} by {}", id, updatedBy);
        return eblProviderMapper.deactivate(id, updatedBy);
    }

    /**
     * Check if eBL provider exists and is active
     * 
     * @param id the provider ID to check
     * @return true if provider exists and is active, false otherwise
     */
    public boolean existsAndActive(@NotNull Long id) {
        log.debug("Checking if eBL provider exists and is active: {}", id);
        return eblProviderMapper.existsAndActive(id);
    }

}
