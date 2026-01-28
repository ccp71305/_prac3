package com.inttra.mercury.eblproviders.service;

import com.inttra.mercury.eblproviders.persistence.CarrierEBLProviderConnectionDao;
import com.inttra.mercury.eblproviders.model.CarrierEblProviderConnection;
import com.inttra.mercury.eblproviders.model.CarrierEblProvider;
import com.inttra.mercury.eblproviders.model.CarrierEblProviderInfo;
import com.inttra.mercury.networkparticipant.service.NetworkParticipantReadService;
import com.inttra.mercury.audittrail.service.AuditTrailService;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.util.JsonSupport;
import org.mybatis.guice.transactional.Transactional;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Response;
import lombok.extern.slf4j.Slf4j;
import jakarta.inject.Inject;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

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
     * @param connectionId the connection ID
     * @return the connection if found
     * @throws WebApplicationException if connection not found
     */
    public CarrierEblProviderConnection getConnection(@NotNull Long connectionId) {
        log.debug("Retrieving connection by ID: {}", connectionId);
        Objects.requireNonNull(connectionId, () -> { throw new IllegalArgumentException("Connection ID must not be null"); });

        Optional<CarrierEblProviderConnection> connection = carrierEBLProviderConnectionDao.findById(connectionId);

        if (connection.isEmpty()) {
            log.warn("Connection not found with ID: {}", connectionId);
            throw new WebApplicationException("Connection not found with ID: " + connectionId,
                    Response.Status.NOT_FOUND);
        }

        return connection.get();
    }

    /**
     * Create a new carrier-eBL provider connection
     *
     * @param inttraPrincipal the principal
     * @param connection the connection object
     * @return created connection
     */
    @Transactional
    public CarrierEblProviderConnection createConnection(InttraPrincipal inttraPrincipal,
        CarrierEblProviderConnection connection) {
        validateCreateConnectionInput(connection);
        if (connection.getActive() == null) {
            connection.setActive(true);
        }

        int result = carrierEBLProviderConnectionDao.insert(connection);
        if (result == 0) {
            log.error("Failed to create connection between carrier ID: {} and eBL provider ID: {}",
                connection.getCarrierNetworkParticipantId(), connection.getEblProviderId());
            throw new WebApplicationException("Failed to create connection",
                Response.Status.INTERNAL_SERVER_ERROR);
        }
        addAuditTrails(inttraPrincipal, null, connection);
        return getConnection(connection.getId());
    }

    @Transactional
    public CarrierEblProviderConnection updateConnection(InttraPrincipal inttraPrincipal,
            CarrierEblProviderConnection connection) {
        log.info("Updating connection: {}", JsonSupport.toJson(connection));
        validateUpdateConnectionInput(connection);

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
    /**
     * Validates input for createConnection. Throws WebApplicationException (400) if invalid.
     */
    private void validateCreateConnectionInput(CarrierEblProviderConnection connection) {
        validateConnectionModel(connection);
        networkParticipantReadService.validateAndGetCarrierNetworkParticipant(connection.getCarrierNetworkParticipantId());
        validateEblProviderId(connection.getEblProviderId());
        Optional<CarrierEblProviderConnection> existing = carrierEBLProviderConnectionDao.findByCarrierAndProvider(
            connection.getCarrierNetworkParticipantId(), connection.getEblProviderId());
        if (existing.isPresent()) {
            log.warn("Attempt to create duplicate connection for carrier {} and provider {}",
                connection.getCarrierNetworkParticipantId(), connection.getEblProviderId());
            throw new WebApplicationException("Connection already exists for carrier and provider",
                Response.Status.BAD_REQUEST);
        }
        
        if (!carrierEBLProviderConnectionDao.existsPreferredCodeById(connection.getPreferredEBLProviderCodeId())) {
            log.warn("Invalid preferred EBL provider code ID: {}", connection.getPreferredEBLProviderCodeId());
            throw new WebApplicationException("Invalid preferred EBL provider code ID",
                    Response.Status.BAD_REQUEST);
        }
    }

    /**
     * Validates input for updateConnection. Throws WebApplicationException (400) if invalid.
     */
    private void validateUpdateConnectionInput(CarrierEblProviderConnection connection) {
        if (connection.getId() == null) {
            throw new WebApplicationException("Connection ID is required for update",
                    Response.Status.BAD_REQUEST);
        }
        if (connection.getActive() == null) {
            connection.setActive(true); // Default to active if not specified
        }
        // Reuse create validation logic as it covers most checks
        validateCreateConnectionInput(connection);
    }

    /**
     * Validates the CarrierEblProviderConnection model using Bean Validation. Throws WebApplicationException (400) if invalid.
     */
    private void validateConnectionModel(CarrierEblProviderConnection connection) {
        Objects.requireNonNull(connection, "CarrierEblProviderConnection must not be null");
        var violations = connection.validate();
        if (violations != null && !violations.isEmpty()) {
            String message = "Validation failed: " + violations;
            log.warn("Validation failed for CarrierEblProviderConnection: {}", message);
            throw new WebApplicationException(message, Response.Status.BAD_REQUEST);
        }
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
     * Find all active carrier eBL providers with info structure (name-value pairs) for specific network participant.
     * 
     * @return list of active carrier eBL providers with info structure
     */
    public List<CarrierEblProviderInfo> findCarrierEblProvidersInfo(Long networkParticipantId) {
        return carrierEBLProviderConnectionDao.findCarrierEblProvidersInfo(networkParticipantId);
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

    /**
     * Update only the preferredEBLProviderCodeId for a given connection and record
     * audit trail.
     *
     * @param inttraPrincipal the principal
     * @param connectionId    the connection ID
     * @param preferredCodeId the new preferred EBL Provider Code ID
     * @return the updated CarrierEblProviderConnection
     */
    @Transactional
    public CarrierEblProviderConnection updatePreferredEBLProviderCodeId(InttraPrincipal inttraPrincipal,
            Long connectionId, Long preferredCodeId) {
        CarrierEblProviderConnection before = getConnection(connectionId);
        if(!carrierEBLProviderConnectionDao.existsPreferredCodeById(preferredCodeId)) {
            log.warn("Invalid preferred EBL provider code ID: {}", preferredCodeId);
            throw new WebApplicationException("Invalid preferred EBL provider code ID",
                    Response.Status.BAD_REQUEST);
        }
        int result = carrierEBLProviderConnectionDao.updatePreferredEBLProviderCodeId(connectionId, preferredCodeId);
        if (result == 0) {
            log.error("Failed to update preferredEBLProviderCodeId for connection with ID: {}", connectionId);
            throw new WebApplicationException("Failed to update preferredEBLProviderCodeId",
                    Response.Status.INTERNAL_SERVER_ERROR);
        }
        CarrierEblProviderConnection after = getConnection(connectionId);
        addAuditTrails(inttraPrincipal, before, after);
        return after;
    }
}
