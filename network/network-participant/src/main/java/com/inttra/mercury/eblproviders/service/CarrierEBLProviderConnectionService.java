package com.inttra.mercury.eblproviders.service;

import com.google.inject.Inject;
import com.inttra.mercury.audittrail.service.AuditTrailService;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.eblproviders.model.CarrierEblProvider;
import com.inttra.mercury.eblproviders.model.CarrierEblProviderConnection;
import com.inttra.mercury.eblproviders.persistence.CarrierEBLProviderConnectionDao;
import com.inttra.mercury.networkparticipant.model.NetworkParticipant;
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
 * Service class for managing Carrier-eBL Provider Connections.
 * Provides business logic and transaction management for carrier-eBL provider
 * relationships.
 */
@Slf4j
public class CarrierEBLProviderConnectionService {

    private final CarrierEBLProviderConnectionDao carrierEBLProviderConnectionDao;
    private final EBLProviderService eblProviderService;
    private final NetworkParticipantReadService networkParticipantReadService;
    private final AuditTrailService auditTrailService;

    /**
     * Constructor for dependency injection using Google Guice
     * 
     * @param carrierEBLConnectionDao DAO for database operations
     * @param eblProviderService      Service for eBL provider operations
     */
    @Inject
    public CarrierEBLProviderConnectionService(final CarrierEBLProviderConnectionDao carrierEBLConnectionDao,
            final EBLProviderService eblProviderService,
            final NetworkParticipantReadService networkParticipantReadService,
            final AuditTrailService auditTrailService) {
        this.carrierEBLProviderConnectionDao = carrierEBLConnectionDao;
        this.eblProviderService = eblProviderService;
        this.networkParticipantReadService = networkParticipantReadService;
        this.auditTrailService = auditTrailService;
    }

    /**
     * Retrieve a carrier-eBL provider connection by ID
     * 
     * @param connectionId the connection ID
     * @return the connection if found
     * @throws WebApplicationException if connection not found
     */
    public CarrierEblProviderConnection getConnection(@NotNull Long connectionId) {
        log.debug("Retrieving connection by ID: {}", connectionId);

        Optional<CarrierEblProviderConnection> connection = carrierEBLProviderConnectionDao.findById(connectionId);

        if (connection.isEmpty()) {
            log.warn("Connection not found with ID: {}", connectionId);
            throw new WebApplicationException("Connection not found with ID: " + connectionId,
                    Response.Status.NOT_FOUND);
        }

        return connection.get();
    }

    @Transactional
    public CarrierEblProviderConnection createConnection(InttraPrincipal inttraPrincipal,
            @NotNull Long carrierNetworkParticipantId,
            @NotNull Long eblProviderId) {
        log.info("Creating connection between carrier ID: {} and eBL provider ID: {}",
                carrierNetworkParticipantId, eblProviderId);

        // Validate input parameters
        validateCarrierNetworkParticipantId(carrierNetworkParticipantId);
        validateEblProviderId(eblProviderId);

        CarrierEblProviderConnection connection = CarrierEblProviderConnection.builder()
                .carrierNetworkParticipantId(carrierNetworkParticipantId)
                .eblProviderId(eblProviderId)
                .active(true)
                .build();

        int result = carrierEBLProviderConnectionDao.insert(connection);

        if (result == 0) {
            log.error("Failed to create connection between carrier ID: {} and eBL provider ID: {}",
                    carrierNetworkParticipantId, eblProviderId);
            throw new WebApplicationException("Failed to create connection",
                    Response.Status.INTERNAL_SERVER_ERROR);
        }

        log.info("Successfully created connection with ID: {}", connection.getId());

        addAuditTrails(inttraPrincipal, null, connection);

        return getConnection(connection.getId());
    }

    @Transactional
    public CarrierEblProviderConnection updateConnection(InttraPrincipal inttraPrincipal,
            @NotNull CarrierEblProviderConnection connection) {
        log.info("Updating connection: {}", JsonSupport.toJson(connection));

        // Ensure the connection exists
        if (connection.getId() == null) {
            throw new WebApplicationException("Connection ID is required for update",
                    Response.Status.BAD_REQUEST);
        }

        // Verify connection exists and capture previous
        CarrierEblProviderConnection previous = getConnection(connection.getId());

        int result = carrierEBLProviderConnectionDao.update(connection);

        if (result == 0) {
            log.error("Failed to update connection with ID: {}", connection.getId());
            throw new WebApplicationException("Failed to update connection",
                    Response.Status.INTERNAL_SERVER_ERROR);
        }

        log.info("Successfully updated connection with ID: {}", connection.getId());

        CarrierEblProviderConnection updated = getConnection(connection.getId());
        addAuditTrails(inttraPrincipal, previous, updated);

        return updated;
    }

    @Transactional
    public void deleteConnection(InttraPrincipal inttraPrincipal, @NotNull Long connectionId) {
        log.info("Deleting connection with ID: {}", connectionId);

        // Verify connection exists and capture previous
        CarrierEblProviderConnection previous = getConnection(connectionId);

        int result = carrierEBLProviderConnectionDao.deleteById(connectionId);

        if (result == 0) {
            log.error("Failed to delete connection with ID: {}", connectionId);
            throw new WebApplicationException("Failed to delete connection",
                    Response.Status.INTERNAL_SERVER_ERROR);
        }

        log.info("Successfully deleted connection with ID: {}", connectionId);

        addAuditTrails(inttraPrincipal, previous, null);
    }

    @Transactional
    public CarrierEblProviderConnection activateConnection(InttraPrincipal inttraPrincipal,
            @NotNull Long connectionId) {
        log.info("Activating connection with ID: {}", connectionId);

        // Verify connection exists
        CarrierEblProviderConnection previous = getConnection(connectionId);

        if (Boolean.TRUE.equals(previous.getActive())) {
            log.debug("Connection with ID: {} is already active", connectionId);
            return previous;
        }

        int result = carrierEBLProviderConnectionDao.activate(connectionId);

        if (result == 0) {
            log.error("Failed to activate connection with ID: {}", connectionId);
            throw new WebApplicationException("Failed to activate connection",
                    Response.Status.INTERNAL_SERVER_ERROR);
        }

        CarrierEblProviderConnection updated = getConnection(connectionId);
        log.info("Successfully activated connection with ID: {}", connectionId);

        addAuditTrails(inttraPrincipal, previous, updated);

        return updated;
    }

    @Transactional
    public CarrierEblProviderConnection deactivateConnection(InttraPrincipal inttraPrincipal,
            @NotNull Long connectionId) {
        log.info("Deactivating connection with ID: {}", connectionId);

        // Verify connection exists
        CarrierEblProviderConnection previous = getConnection(connectionId);

        if (Boolean.FALSE.equals(previous.getActive())) {
            log.debug("Connection with ID: {} is already inactive", connectionId);
            return previous;
        }

        int result = carrierEBLProviderConnectionDao.deactivate(connectionId);

        if (result == 0) {
            log.error("Failed to deactivate connection with ID: {}", connectionId);
            throw new WebApplicationException("Failed to deactivate connection",
                    Response.Status.INTERNAL_SERVER_ERROR);
        }

        CarrierEblProviderConnection updated = getConnection(connectionId);
        log.info("Successfully deactivated connection with ID: {}", connectionId);

        addAuditTrails(inttraPrincipal, previous, updated);

        return updated;
    }

    /**
     * Validate carrier network participant ID using network participant read
     * service
     * 
     * @param carrierNetworkParticipantId the ID to validate
     */
    private void validateCarrierNetworkParticipantId(Long carrierNetworkParticipantId) {
        if (carrierNetworkParticipantId == null || carrierNetworkParticipantId <= 0) {
            throw new WebApplicationException("Invalid carrier network participant ID: " + carrierNetworkParticipantId,
                    Response.Status.BAD_REQUEST);
        }

        // Validate that the network participant exists
        Optional<NetworkParticipant> participant = networkParticipantReadService
                .getNetworkParticipantById(carrierNetworkParticipantId.intValue());

        if (participant.isEmpty()) {
            throw new WebApplicationException("Network participant not found with ID: " + carrierNetworkParticipantId,
                    Response.Status.BAD_REQUEST);
        } else if (!participant.get().hasCarrierFunctions()) {
            throw new WebApplicationException("Network participant with ID: " + carrierNetworkParticipantId +
                    " does not have carrier functions", Response.Status.BAD_REQUEST);
        }
    }

    /**
     * Get all active carrier eBL providers with their provider names and codes
     * 
     * @return list of active carrier eBL providers
     */
    public List<CarrierEblProvider> getAllActiveCarrierEblProviders() {
        log.info("Retrieving all active carrier eBL providers");
        List<CarrierEblProvider> providers = carrierEBLProviderConnectionDao.findAllActiveCarrierEblProviders();
        log.debug("Retrieved {} active carrier eBL providers", providers.size());
        return providers;
    }

    /**
     * Validate eBL provider ID using the eBL provider service
     * 
     * @param eblProviderId the ID to validate
     */
    private void validateEblProviderId(Long eblProviderId) {
        eblProviderService.validateEblProviderId(eblProviderId);
    }

    private void addAuditTrails(InttraPrincipal inttraPrincipal, CarrierEblProviderConnection before,
            CarrierEblProviderConnection after) {
        if (inttraPrincipal == null) {
            return;
        }

        List<com.inttra.mercury.audittrail.model.AuditTrail> auditTrailList = null;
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
