package com.inttra.mercury.eblproviders.persistence;

import com.google.inject.Inject;
import com.inttra.mercury.eblproviders.model.CarrierEblProvider;
import com.inttra.mercury.eblproviders.model.CarrierEblProviderConnection;
import com.inttra.mercury.eblproviders.model.CarrierEblProviderInfo;
import com.inttra.mercury.eblproviders.persistence.mapper.CarrierEBLProviderConnectionMapper;
import com.inttra.mercury.eblproviders.persistence.mapper.CarrierEBLProviderConnectionReadMapper;
import com.inttra.mercury.util.JsonSupport;


import java.util.Objects;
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
    public CarrierEBLProviderConnectionDao(final CarrierEBLProviderConnectionMapper carrierEBLProviderConnectionMapper,
            final CarrierEBLProviderConnectionReadMapper carrierEBLProviderConnectionReadMapper) {
        this.carrierEBLProviderConnectionMapper = carrierEBLProviderConnectionMapper;
        this.carrierEBLProviderConnectionReadMapper = carrierEBLProviderConnectionReadMapper;
    }
    /**
     * Check if the preferred EBL provider code exists by its ID.
     * @param id the code type id
     * @return true if found, false otherwise
     */
    public boolean existsPreferredCodeById(Long id) {
        return carrierEBLProviderConnectionMapper.findPreferredCodeById(id) != null;
    }

    /**
     * Find a carrier-eBL provider connection by ID
     * 
     * @param id the connection ID
     * @return Optional containing the connection if found
     */
    public Optional<CarrierEblProviderConnection> findById(Long id) {
        log.debug("Finding carrier-eBL provider connection by ID: {}", id);
        return carrierEBLProviderConnectionMapper.findById(id);
    }

    /**
     * Insert a new carrier-eBL provider connection, including preferredEBLProviderCodeId if present.
     * 
     * @param connection the connection to insert (preferredEBLProviderCodeId may be null)
     * @return the number of affected rows
     */
    public int insert(CarrierEblProviderConnection connection) {
        log.info("Inserting new carrier-eBL provider connection: {}", JsonSupport.toJson(connection));
        int result = carrierEBLProviderConnectionMapper.insert(connection);
        log.debug("Inserted connection with ID: {}", connection.getId());
        return result;
    }

    /**
     * Update an existing carrier-eBL provider connection, including preferredEBLProviderCodeId if present.
     * 
     * @param connection the connection to update (preferredEBLProviderCodeId may be null)
     * @return the number of affected rows
     */
    public int update(CarrierEblProviderConnection connection) {
        Objects.requireNonNull(connection, "CarrierEblProviderConnection must not be null");
        log.info("Updating carrier-eBL provider connection: {}", JsonSupport.toJson(connection));
        return carrierEBLProviderConnectionMapper.update(connection);
    }

    /**
     * Delete a carrier-eBL provider connection by ID (hard delete)
     * 
     * @param id the connection ID to delete
     * @return the number of affected rows
     */
    public int deleteById(Long id) {
        log.info("Deleting carrier-eBL provider connection by ID: {}", id);
        return carrierEBLProviderConnectionMapper.deleteById(id);
    }

    /**
     * Activate a connection (soft activation)
     * 
     * @param id the connection ID to activate
     * @return the number of affected rows
     */
    public int activate(Long id) {
        log.info("Activating carrier-eBL provider connection ID: {}", id);
        return carrierEBLProviderConnectionMapper.activate(id);
    }

    /**
     * Update only the preferredEBLProviderCodeId for a given connection.
     *
     * @param connectionId the connection ID
     * @param preferredCodeId the new preferred EBL Provider Code ID
     * @return the number of affected rows
     */
    public int updatePreferredEBLProviderCodeId(Long connectionId, Long preferredCodeId) {
        log.info("Updating preferredEBLProviderCodeId for connection ID: {} to {}", connectionId, preferredCodeId);
        return carrierEBLProviderConnectionMapper.updatePreferredEBLProviderCodeId(connectionId, preferredCodeId);
    }

    /**
     * Deactivate a connection (soft deletion)
     * 
     * @param id the connection ID to deactivate
     * @return the number of affected rows
     */
    public int deactivate(Long id) {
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
     * Find all active carrier eBL providers with info structure (name-value pairs) for specific network participant.
     *
     * @return list of active carrier eBL providers with EBLProviderInfo objects
     */
    public List<CarrierEblProviderInfo> findCarrierEblProvidersInfo(Long networkParticipantId) {
        return carrierEBLProviderConnectionReadMapper.findCarrierEblProvidersInfo(networkParticipantId);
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
