package com.inttra.mercury.eblproviders.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import jakarta.ws.rs.WebApplicationException;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.audittrail.model.AuditTrail;
import com.inttra.mercury.audittrail.service.AuditTrailService;
import com.inttra.mercury.eblproviders.model.CarrierEblProvider;
import com.inttra.mercury.eblproviders.model.CarrierEblProviderConnection;
import com.inttra.mercury.eblproviders.persistence.CarrierEBLProviderConnectionDao;
import com.inttra.mercury.networkparticipant.service.NetworkParticipantReadService;

/**
 * Unit tests for CarrierEBLProviderConnectionService
 */
@ExtendWith(MockitoExtension.class)
class CarrierEBLProviderConnectionServiceUnitTest {

    @Mock
    private CarrierEBLProviderConnectionDao carrierEBLProviderConnectionDao;

    @Mock
    private AuditTrailService auditTrailService;

    @Mock
    private EBLProviderService eblProviderService;

    @Mock
    private NetworkParticipantReadService networkParticipantReadService;

    @InjectMocks
    private CarrierEBLProviderConnectionService uut;

    private InttraPrincipal testPrincipal;
    private CarrierEblProviderConnection testConnection;

    @BeforeEach
    void setUp() {
        testPrincipal = new InttraPrincipal();
        testPrincipal.setId("100");
        testPrincipal.setCompanyId(1);

        testConnection = new CarrierEblProviderConnection();
        testConnection.setId(1L);
        testConnection.setCarrierNetworkParticipantId(10L);
        testConnection.setEblProviderId(20L);
        testConnection.setActive(true);
    }

    // ========== Tests for getConnection ==========

    @Test
    void getConnection_withValidId_returnsConnection() {
        // Given
        Long connectionId = 1L;
        when(carrierEBLProviderConnectionDao.findById(connectionId)).thenReturn(Optional.of(testConnection));

        // When
        CarrierEblProviderConnection result = uut.getConnection(connectionId);

        // Then
        assertNotNull(result);
        assertEquals(connectionId, result.getId());
        verify(carrierEBLProviderConnectionDao, times(1)).findById(connectionId);
    }

    @Test
    void getConnection_withNonExistentId_throwsNotFound() {
        // Given
        Long connectionId = 999L;
        when(carrierEBLProviderConnectionDao.findById(connectionId)).thenReturn(Optional.empty());

        // When & Then
        WebApplicationException exception = assertThrows(WebApplicationException.class,
                () -> uut.getConnection(connectionId));
        assertTrue(exception.getMessage().contains("not found"));
    }

    @ParameterizedTest
    @ValueSource(longs = {1L, 10L, 100L, 999L})
    void getConnection_withVariousIds_callsDao(Long connectionId) {
        // Given
        when(carrierEBLProviderConnectionDao.findById(connectionId)).thenReturn(Optional.of(testConnection));

        // When
        uut.getConnection(connectionId);

        // Then
        verify(carrierEBLProviderConnectionDao, times(1)).findById(connectionId);
    }

    // ========== Tests for createConnection ==========

    @Test
    void createConnection_withValidData_createsAndReturnsConnection() {
        // Given
        Long carrierId = 10L;
        Long providerId = 20L;

        CarrierEblProviderConnection created = new CarrierEblProviderConnection();
        created.setId(1L);
        created.setCarrierNetworkParticipantId(carrierId);
        created.setEblProviderId(providerId);
        created.setActive(true);

        doNothing().when(eblProviderService).validateEblProviderId(providerId);
        when(networkParticipantReadService.validateAndGetCarrierNetworkParticipant(carrierId)).thenReturn(Optional.empty());
        when(carrierEBLProviderConnectionDao.findByCarrierAndProvider(carrierId, providerId)).thenReturn(Optional.empty());
        when(carrierEBLProviderConnectionDao.insert(any())).thenAnswer(invocation -> {
            CarrierEblProviderConnection conn = invocation.getArgument(0);
            conn.setId(1L); // Simulate auto-generated ID
            return 1;
        });
        when(carrierEBLProviderConnectionDao.findById(1L)).thenReturn(Optional.of(created));
        doNothing().when(auditTrailService).addAuditTrails(anyList());

        // When
        CarrierEblProviderConnection result = uut.createConnection(testPrincipal, carrierId, providerId);

        // Then
        assertNotNull(result);
        verify(eblProviderService, times(1)).validateEblProviderId(providerId);
        verify(networkParticipantReadService, times(1)).validateAndGetCarrierNetworkParticipant(carrierId);
        verify(carrierEBLProviderConnectionDao, times(1)).insert(any());
    }

    @Test
    void createConnection_withDuplicateConnection_throwsConflict() {
        // Given
        Long carrierId = 10L;
        Long providerId = 20L;

        doNothing().when(eblProviderService).validateEblProviderId(providerId);
        when(networkParticipantReadService.validateAndGetCarrierNetworkParticipant(carrierId)).thenReturn(Optional.empty());
        when(carrierEBLProviderConnectionDao.findByCarrierAndProvider(carrierId, providerId)).thenReturn(Optional.of(testConnection));

        // When & Then
        WebApplicationException exception = assertThrows(WebApplicationException.class,
                () -> uut.createConnection(testPrincipal, carrierId, providerId));
        assertTrue(exception.getMessage().contains("already exists"));
    }

    @Test
    void createConnection_withInsertFailure_throwsInternalError() {
        // Given
        Long carrierId = 10L;
        Long providerId = 20L;

        doNothing().when(eblProviderService).validateEblProviderId(providerId);
        when(networkParticipantReadService.validateAndGetCarrierNetworkParticipant(carrierId)).thenReturn(Optional.empty());
        when(carrierEBLProviderConnectionDao.findByCarrierAndProvider(carrierId, providerId)).thenReturn(Optional.empty());
        when(carrierEBLProviderConnectionDao.insert(any())).thenReturn(0);

        // When & Then
        WebApplicationException exception = assertThrows(WebApplicationException.class,
                () -> uut.createConnection(testPrincipal, carrierId, providerId));
        assertTrue(exception.getMessage().contains("Failed to create"));
    }

    @Test
    void createConnection_withNullPrincipal_createsWithoutAudit() {
        // Given
        Long carrierId = 10L;
        Long providerId = 20L;

        CarrierEblProviderConnection created = new CarrierEblProviderConnection();
        created.setId(1L);
        created.setCarrierNetworkParticipantId(carrierId);
        created.setEblProviderId(providerId);
        created.setActive(true);

        doNothing().when(eblProviderService).validateEblProviderId(providerId);
        when(networkParticipantReadService.validateAndGetCarrierNetworkParticipant(carrierId)).thenReturn(Optional.empty());
        when(carrierEBLProviderConnectionDao.findByCarrierAndProvider(carrierId, providerId)).thenReturn(Optional.empty());
        when(carrierEBLProviderConnectionDao.insert(any())).thenAnswer(invocation -> {
            CarrierEblProviderConnection conn = invocation.getArgument(0);
            conn.setId(1L); // Simulate auto-generated ID
            return 1;
        });
        when(carrierEBLProviderConnectionDao.findById(1L)).thenReturn(Optional.of(created));

        // When
        CarrierEblProviderConnection result = uut.createConnection(null, carrierId, providerId);

        // Then
        assertNotNull(result);
        verify(auditTrailService, never()).addAuditTrails(anyList());
    }

    // ========== Tests for updateConnection ==========

    @Test
    void updateConnection_withValidData_updatesAndReturnsConnection() {
        // Given
        CarrierEblProviderConnection updated = new CarrierEblProviderConnection();
        updated.setId(1L);
        updated.setCarrierNetworkParticipantId(10L);
        updated.setEblProviderId(20L);
        updated.setActive(true);

        when(carrierEBLProviderConnectionDao.findById(1L)).thenReturn(Optional.of(testConnection));
        lenient().doNothing().when(eblProviderService).validateEblProviderId(anyLong());
        lenient().when(networkParticipantReadService.validateAndGetCarrierNetworkParticipant(anyLong())).thenReturn(Optional.empty());
        when(carrierEBLProviderConnectionDao.update(any())).thenReturn(1);
        lenient().doNothing().when(auditTrailService).addAuditTrails(anyList());

        // When
        CarrierEblProviderConnection result = uut.updateConnection(testPrincipal, updated);

        // Then
        assertNotNull(result);
        verify(carrierEBLProviderConnectionDao, times(1)).update(any());
    }

    @Test
    void updateConnection_withUpdateFailure_throwsInternalError() {
        // Given
        CarrierEblProviderConnection updated = new CarrierEblProviderConnection();
        updated.setId(1L);
        updated.setCarrierNetworkParticipantId(10L);
        updated.setEblProviderId(20L);

        when(carrierEBLProviderConnectionDao.findById(1L)).thenReturn(Optional.of(testConnection));
        lenient().doNothing().when(eblProviderService).validateEblProviderId(anyLong());
        lenient().when(networkParticipantReadService.validateAndGetCarrierNetworkParticipant(anyLong())).thenReturn(Optional.empty());
        when(carrierEBLProviderConnectionDao.update(any())).thenReturn(0);

        // When & Then
        WebApplicationException exception = assertThrows(WebApplicationException.class,
                () -> uut.updateConnection(testPrincipal, updated));
        assertTrue(exception.getMessage().contains("Failed to update"));
    }

    @Test
    void updateConnection_withNullId_throwsBadRequest() {
        // Given
        CarrierEblProviderConnection updated = new CarrierEblProviderConnection();
        updated.setCarrierNetworkParticipantId(10L);
        updated.setEblProviderId(20L);

        // When & Then
        WebApplicationException exception = assertThrows(WebApplicationException.class,
                () -> uut.updateConnection(testPrincipal, updated));
        assertTrue(exception.getMessage().contains("Connection ID is required"));
    }

    // ========== Tests for deleteConnection ==========

    @Test
    void deleteConnection_withValidId_deletesConnection() {
        // Given
        Long connectionId = 1L;
        when(carrierEBLProviderConnectionDao.findById(connectionId)).thenReturn(Optional.of(testConnection));
        when(carrierEBLProviderConnectionDao.deleteById(connectionId)).thenReturn(1);
        doNothing().when(auditTrailService).addAuditTrails(anyList());

        // When
        uut.deleteConnection(testPrincipal, connectionId);

        // Then
        verify(carrierEBLProviderConnectionDao, times(1)).deleteById(connectionId);
    }

    @Test
    void deleteConnection_withNonExistentId_throwsNotFound() {
        // Given
        Long connectionId = 999L;
        when(carrierEBLProviderConnectionDao.findById(connectionId)).thenReturn(Optional.empty());

        // When & Then
        WebApplicationException exception = assertThrows(WebApplicationException.class,
                () -> uut.deleteConnection(testPrincipal, connectionId));
        assertTrue(exception.getMessage().contains("not found"));
    }

    @Test
    void deleteConnection_withDeleteFailure_throwsInternalError() {
        // Given
        Long connectionId = 1L;
        when(carrierEBLProviderConnectionDao.findById(connectionId)).thenReturn(Optional.of(testConnection));
        when(carrierEBLProviderConnectionDao.deleteById(connectionId)).thenReturn(0);

        // When & Then
        WebApplicationException exception = assertThrows(WebApplicationException.class,
                () -> uut.deleteConnection(testPrincipal, connectionId));
        assertTrue(exception.getMessage().contains("Failed to delete"));
    }

    @Test
    void deleteConnection_withNullPrincipal_deletesWithoutAudit() {
        // Given
        Long connectionId = 1L;
        when(carrierEBLProviderConnectionDao.findById(connectionId)).thenReturn(Optional.of(testConnection));
        when(carrierEBLProviderConnectionDao.deleteById(connectionId)).thenReturn(1);

        // When
        uut.deleteConnection(null, connectionId);

        // Then
        verify(carrierEBLProviderConnectionDao, times(1)).deleteById(connectionId);
        verify(auditTrailService, never()).addAuditTrails(anyList());
    }

    // ========== Tests for activateConnection ==========

    @Test
    void activateConnection_withInactiveConnection_activatesAndReturns() {
        // Given
        Long connectionId = 1L;
        testConnection.setActive(false);
        CarrierEblProviderConnection activated = new CarrierEblProviderConnection();
        activated.setId(1L);
        activated.setActive(true);

        when(carrierEBLProviderConnectionDao.findById(connectionId))
                .thenReturn(Optional.of(testConnection))
                .thenReturn(Optional.of(activated));
        when(carrierEBLProviderConnectionDao.activate(connectionId)).thenReturn(1);
        doNothing().when(auditTrailService).addAuditTrails(anyList());

        // When
        CarrierEblProviderConnection result = uut.activateConnection(testPrincipal, connectionId);

        // Then
        assertNotNull(result);
        assertTrue(result.getActive());
        verify(carrierEBLProviderConnectionDao, times(1)).activate(connectionId);
    }

    @Test
    void activateConnection_withAlreadyActive_returnsExisting() {
        // Given
        Long connectionId = 1L;
        testConnection.setActive(true);

        when(carrierEBLProviderConnectionDao.findById(connectionId)).thenReturn(Optional.of(testConnection));

        // When
        CarrierEblProviderConnection result = uut.activateConnection(testPrincipal, connectionId);

        // Then
        assertNotNull(result);
        assertTrue(result.getActive());
        verify(carrierEBLProviderConnectionDao, never()).activate(connectionId);
    }

    @Test
    void activateConnection_withActivateFailure_throwsInternalError() {
        // Given
        Long connectionId = 1L;
        testConnection.setActive(false);

        when(carrierEBLProviderConnectionDao.findById(connectionId)).thenReturn(Optional.of(testConnection));
        when(carrierEBLProviderConnectionDao.activate(connectionId)).thenReturn(0);

        // When & Then
        WebApplicationException exception = assertThrows(WebApplicationException.class,
                () -> uut.activateConnection(testPrincipal, connectionId));
        assertTrue(exception.getMessage().contains("Failed to activate"));
    }

    @Test
    void activateConnection_withNonExistentId_throwsNotFound() {
        // Given
        Long connectionId = 999L;
        when(carrierEBLProviderConnectionDao.findById(connectionId)).thenReturn(Optional.empty());

        // When & Then
        WebApplicationException exception = assertThrows(WebApplicationException.class,
                () -> uut.activateConnection(testPrincipal, connectionId));
        assertTrue(exception.getMessage().contains("not found"));
    }

    // ========== Tests for deactivateConnection ==========

    @Test
    void deactivateConnection_withActiveConnection_deactivatesAndReturns() {
        // Given
        Long connectionId = 1L;
        testConnection.setActive(true);
        CarrierEblProviderConnection deactivated = new CarrierEblProviderConnection();
        deactivated.setId(1L);
        deactivated.setActive(false);

        when(carrierEBLProviderConnectionDao.findById(connectionId))
                .thenReturn(Optional.of(testConnection))
                .thenReturn(Optional.of(deactivated));
        when(carrierEBLProviderConnectionDao.deactivate(connectionId)).thenReturn(1);
        doNothing().when(auditTrailService).addAuditTrails(anyList());

        // When
        CarrierEblProviderConnection result = uut.deactivateConnection(testPrincipal, connectionId);

        // Then
        assertNotNull(result);
        assertFalse(result.getActive());
        verify(carrierEBLProviderConnectionDao, times(1)).deactivate(connectionId);
    }

    @Test
    void deactivateConnection_withAlreadyInactive_returnsExisting() {
        // Given
        Long connectionId = 1L;
        testConnection.setActive(false);

        when(carrierEBLProviderConnectionDao.findById(connectionId)).thenReturn(Optional.of(testConnection));

        // When
        CarrierEblProviderConnection result = uut.deactivateConnection(testPrincipal, connectionId);

        // Then
        assertNotNull(result);
        assertFalse(result.getActive());
        verify(carrierEBLProviderConnectionDao, never()).deactivate(connectionId);
    }

    @Test
    void deactivateConnection_withDeactivateFailure_throwsInternalError() {
        // Given
        Long connectionId = 1L;
        testConnection.setActive(true);

        when(carrierEBLProviderConnectionDao.findById(connectionId)).thenReturn(Optional.of(testConnection));
        when(carrierEBLProviderConnectionDao.deactivate(connectionId)).thenReturn(0);

        // When & Then
        WebApplicationException exception = assertThrows(WebApplicationException.class,
                () -> uut.deactivateConnection(testPrincipal, connectionId));
        assertTrue(exception.getMessage().contains("Failed to deactivate"));
    }

    @Test
    void deactivateConnection_withNonExistentId_throwsNotFound() {
        // Given
        Long connectionId = 999L;
        when(carrierEBLProviderConnectionDao.findById(connectionId)).thenReturn(Optional.empty());

        // When & Then
        WebApplicationException exception = assertThrows(WebApplicationException.class,
                () -> uut.deactivateConnection(testPrincipal, connectionId));
        assertTrue(exception.getMessage().contains("not found"));
    }

    // ========== Tests for getAllActiveCarrierEblProviders ==========

    @Test
    void getAllActiveCarrierEblProviders_withProviders_returnsList() {
        // Given
        CarrierEblProvider provider1 = CarrierEblProvider.builder()
                .carrierScac("SCAC1")
                .eblProviders(Arrays.asList("Provider1"))
                .eblProviderCodes(Arrays.asList("CODE1"))
                .build();

        List<CarrierEblProvider> expected = Arrays.asList(provider1);
        when(carrierEBLProviderConnectionDao.findAllActiveCarrierEblProviders()).thenReturn(expected);

        // When
        List<CarrierEblProvider> result = uut.getAllActiveCarrierEblProviders();

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        verify(carrierEBLProviderConnectionDao, times(1)).findAllActiveCarrierEblProviders();
    }

    @Test
    void getAllActiveCarrierEblProviders_withNoProviders_returnsEmptyList() {
        // Given
        when(carrierEBLProviderConnectionDao.findAllActiveCarrierEblProviders()).thenReturn(Collections.emptyList());

        // When
        List<CarrierEblProvider> result = uut.getAllActiveCarrierEblProviders();

        // Then
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    // ========== Audit Trail Tests ==========

    @Test
    void createConnection_withValidPrincipal_createsAuditTrail() {
        // Given
        Long carrierId = 10L;
        Long providerId = 20L;

        CarrierEblProviderConnection created = new CarrierEblProviderConnection();
        created.setId(1L);
        created.setCarrierNetworkParticipantId(carrierId);
        created.setEblProviderId(providerId);
        created.setActive(true);

        List<AuditTrail> auditTrails = Arrays.asList(new AuditTrail());

        doNothing().when(eblProviderService).validateEblProviderId(providerId);
        when(networkParticipantReadService.validateAndGetCarrierNetworkParticipant(carrierId)).thenReturn(Optional.empty());
        when(carrierEBLProviderConnectionDao.findByCarrierAndProvider(carrierId, providerId)).thenReturn(Optional.empty());
        when(carrierEBLProviderConnectionDao.insert(any())).thenAnswer(invocation -> {
            CarrierEblProviderConnection conn = invocation.getArgument(0);
            conn.setId(1L); // Simulate auto-generated ID
            return 1;
        });
        when(carrierEBLProviderConnectionDao.findById(1L)).thenReturn(Optional.of(created));
        doNothing().when(auditTrailService).addAuditTrails(anyList());

        // When
        uut.createConnection(testPrincipal, carrierId, providerId);

        // Then
        verify(auditTrailService, atLeastOnce()).addAuditTrails(anyList());
    }
}
