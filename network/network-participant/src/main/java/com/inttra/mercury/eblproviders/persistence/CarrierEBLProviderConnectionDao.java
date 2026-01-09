package com.inttra.mercury.eblproviders.persistence;

import com.google.inject.Inject;
import com.inttra.mercury.eblproviders.model.CarrierEblProvider;
import com.inttra.mercury.eblproviders.model.CarrierEblProviderConnection;
import com.inttra.mercury.eblproviders.model.CarrierEblProviderInfo;
import com.inttra.mercury.eblproviders.persistence.mapper.CarrierEBLProviderConnectionMapper;
import com.inttra.mercury.eblproviders.persistence.mapper.CarrierEBLProviderConnectionReadMapper;
import com.inttra.mercury.util.JsonSupport;
import jakarta.validation.constraints.NotNull;
import lombok.extern.slf4j.Slf4j;

import java.util.List;
import java.util.Optional;

/**
 * Data Access Object for CarrierEblProviderConnection operations.
 * Provides business logic layer methods for managing carrier-eBL provider
 * relationships.
 */
@Slf4j
public class CarrierEBLProviderConnectionDao {

    private final CarrierEBLProviderConnectionMapper carrierEBLProviderConnectionMapper;
    private final CarrierEBLProviderConnectionReadMapper carrierEBLProviderConnectionReadMapper;

    /**
     * Constructor for dependency injection using Google Guice
     * 
     * @param carrierEBLConnectionMapper MyBatis mapper for database operations
     */
    @Inject
    public CarrierEBLProviderConnectionDao(final CarrierEBLProviderConnectionMapper carrierEBLConnectionMapper,
            final CarrierEBLProviderConnectionReadMapper carrierEBLProviderConnectionReadMapper) {
        this.carrierEBLProviderConnectionMapper = carrierEBLConnectionMapper;
        this.carrierEBLProviderConnectionReadMapper = carrierEBLProviderConnectionReadMapper;
    }

    /**
     * Find a carrier-eBL provider connection by ID
     * 
     * @param id the connection ID
     * @return Optional containing the connection if found
     */
    public Optional<CarrierEblProviderConnection> findById(@NotNull Long id) {
        log.debug("Finding carrier-eBL provider connection by ID: {}", id);
        return carrierEBLProviderConnectionMapper.findById(id);
    }

    /**
     * Insert a new carrier-eBL provider connection
     * 
     * @param connection the connection to insert
     * @return the number of affected rows
     */
    public int insert(@NotNull CarrierEblProviderConnection connection) {
        log.info("Inserting new carrier-eBL provider connection: {}", JsonSupport.toJson(connection));
        int result = carrierEBLProviderConnectionMapper.insert(connection);
        log.debug("Inserted connection with ID: {}", connection.getId());
        return result;
    }

    /**
     * Update an existing carrier-eBL provider connection
     * 
     * @param connection the connection to update
     * @return the number of affected rows
     */
    public int update(@NotNull CarrierEblProviderConnection connection) {
        log.info("Updating carrier-eBL provider connection: {}", JsonSupport.toJson(connection));
        return carrierEBLProviderConnectionMapper.update(connection);
    }

    /**
     * Delete a carrier-eBL provider connection by ID (hard delete)
     * 
     * @param id the connection ID to delete
     * @return the number of affected rows
     */
    public int deleteById(@NotNull Long id) {
        log.info("Deleting carrier-eBL provider connection by ID: {}", id);
        return carrierEBLProviderConnectionMapper.deleteById(id);
    }

    /**
     * Activate a connection (soft activation)
     * 
     * @param id the connection ID to activate
     * @return the number of affected rows
     */
    public int activate(@NotNull Long id) {
        log.info("Activating carrier-eBL provider connection ID: {}", id);
        return carrierEBLProviderConnectionMapper.activate(id);
    }

    /**
     * Deactivate a connection (soft deletion)
     * 
     * @param id the connection ID to deactivate
     * @return the number of affected rows
     */
    public int deactivate(@NotNull Long id) {
        log.info("Deactivating carrier-eBL provider connection ID: {}", id);
        return carrierEBLProviderConnectionMapper.deactivate(id);
    }

    /**
     * Find all active carrier eBL providers with their provider names and codes
     * 
     * @return list of active carrier eBL providers
     */
    public List<CarrierEblProvider> findAllActiveCarrierEblProviders() {
        log.debug("Finding all active carrier eBL providers");
        return carrierEBLProviderConnectionReadMapper.findAllActiveCarrierEblProviders();
    }

    /**
     * Find all active carrier eBL providers with info structure (name-value pairs).
     * Uses @Many annotation pattern like subdivision mapper - no manual grouping needed.
     * MyBatis automatically calls getEblProviders for each carrier.
     *
     * @return list of active carrier eBL providers with EBLProviderInfo objects
     */
    public List<CarrierEblProviderInfo> findAllActiveCarrierEblProvidersInfo() {
        log.debug("Finding all active carrier eBL providers with info structure");
        return carrierEBLProviderConnectionReadMapper.findAllActiveCarrierEblProvidersInfo();
    }

    /**
     * Find a connection by carrier and provider ids
     *
     * @param carrierNetworkParticipantId carrier id
     * @param eblProviderId               ebl provider id
     * @return Optional of connection if exists
     */
    public Optional<CarrierEblProviderConnection> findByCarrierAndProvider(Long carrierNetworkParticipantId,
            Long eblProviderId) {
        log.debug("Finding connection for carrier {} and provider {}", carrierNetworkParticipantId, eblProviderId);
        return carrierEBLProviderConnectionMapper.findByCarrierAndProvider(carrierNetworkParticipantId, eblProviderId);
    }

}
