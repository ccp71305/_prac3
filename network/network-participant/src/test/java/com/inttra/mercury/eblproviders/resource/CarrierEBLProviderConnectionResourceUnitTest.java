package com.inttra.mercury.eblproviders.resource;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import jakarta.ws.rs.core.SecurityContext;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.eblproviders.model.CarrierEblProviderConnection;
import com.inttra.mercury.eblproviders.model.CarrierEblProviderConnectionRequest;
import com.inttra.mercury.eblproviders.service.CarrierEBLProviderConnectionService;

/**
 * Unit tests for CarrierEBLProviderConnectionResource
 */
@ExtendWith(MockitoExtension.class)
class CarrierEBLProviderConnectionResourceUnitTest {

    @Mock
    private CarrierEBLProviderConnectionService carrierEBLProviderConnectionService;

    @Mock
    private SecurityContext securityContext;

    @InjectMocks
    private CarrierEBLProviderConnectionResource uut;

    private InttraPrincipal testPrincipal;
    private CarrierEblProviderConnection testConnection;
    private CarrierEblProviderConnectionRequest testRequest;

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

        testRequest = new CarrierEblProviderConnectionRequest();
        testRequest.setCarrierNetworkParticipantId(10L);
        testRequest.setEblProviderId(20L);

        lenient().when(securityContext.getUserPrincipal()).thenReturn(testPrincipal);
    }

    // ========== Tests for getConnection ==========

    @Test
    void getConnection_withValidId_returnsConnection() {
        // Given
        Long connectionId = 1L;
        when(carrierEBLProviderConnectionService.getConnection(connectionId)).thenReturn(testConnection);

        // When
        CarrierEblProviderConnection result = uut.getConnection(connectionId);

        // Then
        assertNotNull(result);
        assertEquals(connectionId, result.getId());
        verify(carrierEBLProviderConnectionService, times(1)).getConnection(connectionId);
    }

    @ParameterizedTest
    @ValueSource(longs = {1L, 10L, 100L, 999L})
    void getConnection_withVariousValidIds_callsService(Long connectionId) {
        // Given
        when(carrierEBLProviderConnectionService.getConnection(connectionId)).thenReturn(testConnection);

        // When
        uut.getConnection(connectionId);

        // Then
        verify(carrierEBLProviderConnectionService, times(1)).getConnection(connectionId);
    }

    // ========== Tests for createConnection ==========

    @Test
    void createConnection_withValidRequest_returnsCreatedConnection() {
        // Given
        CarrierEblProviderConnection created = new CarrierEblProviderConnection();
        created.setId(1L);
        created.setCarrierNetworkParticipantId(testRequest.getCarrierNetworkParticipantId());
        created.setEblProviderId(testRequest.getEblProviderId());
        created.setActive(true);

        when(carrierEBLProviderConnectionService.createConnection(any(), anyLong(), anyLong())).thenReturn(created);

        // When
        CarrierEblProviderConnection result = uut.createConnection(securityContext, testRequest);

        // Then
        assertNotNull(result);
        assertEquals(1L, result.getId());
        verify(carrierEBLProviderConnectionService, times(1)).createConnection(
                testPrincipal,
                testRequest.getCarrierNetworkParticipantId(),
                testRequest.getEblProviderId());
    }

    @Test
    void createConnection_withDifferentCarrierIds_callsServiceCorrectly() {
        // Given
        CarrierEblProviderConnectionRequest request1 = new CarrierEblProviderConnectionRequest();
        request1.setCarrierNetworkParticipantId(100L);
        request1.setEblProviderId(20L);

        when(carrierEBLProviderConnectionService.createConnection(any(), anyLong(), anyLong())).thenReturn(testConnection);

        // When
        uut.createConnection(securityContext, request1);

        // Then
        verify(carrierEBLProviderConnectionService, times(1)).createConnection(testPrincipal, 100L, 20L);
    }

    @Test
    void createConnection_withDifferentProviderIds_callsServiceCorrectly() {
        // Given
        CarrierEblProviderConnectionRequest request1 = new CarrierEblProviderConnectionRequest();
        request1.setCarrierNetworkParticipantId(10L);
        request1.setEblProviderId(200L);

        when(carrierEBLProviderConnectionService.createConnection(any(), anyLong(), anyLong())).thenReturn(testConnection);

        // When
        uut.createConnection(securityContext, request1);

        // Then
        verify(carrierEBLProviderConnectionService, times(1)).createConnection(testPrincipal, 10L, 200L);
    }

    // ========== Tests for updateConnection ==========

    @Test
    void updateConnection_withValidData_returnsUpdatedConnection() {
        // Given
        Long connectionId = 1L;
        CarrierEblProviderConnection updateRequest = new CarrierEblProviderConnection();
        updateRequest.setCarrierNetworkParticipantId(10L);
        updateRequest.setEblProviderId(20L);
        updateRequest.setActive(true);

        when(carrierEBLProviderConnectionService.updateConnection(any(), any())).thenReturn(testConnection);

        // When
        CarrierEblProviderConnection result = uut.updateConnection(securityContext, connectionId, updateRequest);

        // Then
        assertNotNull(result);
        assertEquals(connectionId, updateRequest.getId()); // Verify ID was set
        verify(carrierEBLProviderConnectionService, times(1)).updateConnection(eq(testPrincipal), any());
    }

    @ParameterizedTest
    @ValueSource(longs = {1L, 10L, 100L})
    void updateConnection_withVariousIds_setsIdCorrectly(Long connectionId) {
        // Given
        CarrierEblProviderConnection updateRequest = new CarrierEblProviderConnection();
        updateRequest.setCarrierNetworkParticipantId(10L);
        updateRequest.setEblProviderId(20L);

        when(carrierEBLProviderConnectionService.updateConnection(any(), any())).thenReturn(testConnection);

        // When
        uut.updateConnection(securityContext, connectionId, updateRequest);

        // Then
        assertEquals(connectionId, updateRequest.getId());
    }

    // ========== Tests for deleteConnection ==========

    @Test
    void deleteConnection_withValidId_callsService() {
        // Given
        Long connectionId = 1L;
        doNothing().when(carrierEBLProviderConnectionService).deleteConnection(any(), anyLong());

        // When
        uut.deleteConnection(securityContext, connectionId);

        // Then
        verify(carrierEBLProviderConnectionService, times(1)).deleteConnection(testPrincipal, connectionId);
    }

    @ParameterizedTest
    @ValueSource(longs = {1L, 10L, 100L, 999L})
    void deleteConnection_withVariousValidIds_callsService(Long connectionId) {
        // Given
        doNothing().when(carrierEBLProviderConnectionService).deleteConnection(any(), anyLong());

        // When
        uut.deleteConnection(securityContext, connectionId);

        // Then
        verify(carrierEBLProviderConnectionService, times(1)).deleteConnection(testPrincipal, connectionId);
    }

    // ========== Tests for activateConnection ==========

    @Test
    void activateConnection_withValidId_returnsActivatedConnection() {
        // Given
        Long connectionId = 1L;
        CarrierEblProviderConnection activated = new CarrierEblProviderConnection();
        activated.setId(connectionId);
        activated.setActive(true);

        when(carrierEBLProviderConnectionService.activateConnection(any(), anyLong())).thenReturn(activated);

        // When
        CarrierEblProviderConnection result = uut.activateConnection(securityContext, connectionId);

        // Then
        assertNotNull(result);
        assertTrue(result.getActive());
        verify(carrierEBLProviderConnectionService, times(1)).activateConnection(testPrincipal, connectionId);
    }

    @ParameterizedTest
    @ValueSource(longs = {1L, 10L, 100L})
    void activateConnection_withVariousValidIds_callsService(Long connectionId) {
        // Given
        when(carrierEBLProviderConnectionService.activateConnection(any(), anyLong())).thenReturn(testConnection);

        // When
        uut.activateConnection(securityContext, connectionId);

        // Then
        verify(carrierEBLProviderConnectionService, times(1)).activateConnection(testPrincipal, connectionId);
    }

    // ========== Tests for deactivateConnection ==========

    @Test
    void deactivateConnection_withValidId_returnsDeactivatedConnection() {
        // Given
        Long connectionId = 1L;
        CarrierEblProviderConnection deactivated = new CarrierEblProviderConnection();
        deactivated.setId(connectionId);
        deactivated.setActive(false);

        when(carrierEBLProviderConnectionService.deactivateConnection(any(), anyLong())).thenReturn(deactivated);

        // When
        CarrierEblProviderConnection result = uut.deactivateConnection(securityContext, connectionId);

        // Then
        assertNotNull(result);
        assertFalse(result.getActive());
        verify(carrierEBLProviderConnectionService, times(1)).deactivateConnection(testPrincipal, connectionId);
    }

    @ParameterizedTest
    @ValueSource(longs = {1L, 10L, 100L})
    void deactivateConnection_withVariousValidIds_callsService(Long connectionId) {
        // Given
        when(carrierEBLProviderConnectionService.deactivateConnection(any(), anyLong())).thenReturn(testConnection);

        // When
        uut.deactivateConnection(securityContext, connectionId);

        // Then
        verify(carrierEBLProviderConnectionService, times(1)).deactivateConnection(testPrincipal, connectionId);
    }

    // ========== Integration Tests ==========

    @Test
    void createAndActivate_workflow_worksCorrectly() {
        // Given
        CarrierEblProviderConnection created = new CarrierEblProviderConnection();
        created.setId(1L);
        created.setActive(false);

        CarrierEblProviderConnection activated = new CarrierEblProviderConnection();
        activated.setId(1L);
        activated.setActive(true);

        when(carrierEBLProviderConnectionService.createConnection(any(), anyLong(), anyLong())).thenReturn(created);
        when(carrierEBLProviderConnectionService.activateConnection(any(), anyLong())).thenReturn(activated);

        // When
        CarrierEblProviderConnection resultCreate = uut.createConnection(securityContext, testRequest);
        CarrierEblProviderConnection resultActivate = uut.activateConnection(securityContext, resultCreate.getId());

        // Then
        assertNotNull(resultCreate);
        assertNotNull(resultActivate);
        assertTrue(resultActivate.getActive());
    }

    @Test
    void createAndUpdate_workflow_worksCorrectly() {
        // Given
        CarrierEblProviderConnection created = new CarrierEblProviderConnection();
        created.setId(1L);
        created.setCarrierNetworkParticipantId(10L);
        created.setEblProviderId(20L);

        CarrierEblProviderConnection updated = new CarrierEblProviderConnection();
        updated.setId(1L);
        updated.setCarrierNetworkParticipantId(15L);
        updated.setEblProviderId(25L);

        when(carrierEBLProviderConnectionService.createConnection(any(), anyLong(), anyLong())).thenReturn(created);
        when(carrierEBLProviderConnectionService.updateConnection(any(), any())).thenReturn(updated);

        // When
        CarrierEblProviderConnection resultCreate = uut.createConnection(securityContext, testRequest);
        CarrierEblProviderConnection updateRequest = new CarrierEblProviderConnection();
        updateRequest.setCarrierNetworkParticipantId(15L);
        updateRequest.setEblProviderId(25L);
        CarrierEblProviderConnection resultUpdate = uut.updateConnection(securityContext, resultCreate.getId(), updateRequest);

        // Then
        assertNotNull(resultCreate);
        assertNotNull(resultUpdate);
        assertEquals(15L, resultUpdate.getCarrierNetworkParticipantId());
        assertEquals(25L, resultUpdate.getEblProviderId());
    }

    @Test
    void activateAndDeactivate_workflow_worksCorrectly() {
        // Given
        Long connectionId = 1L;
        CarrierEblProviderConnection activated = new CarrierEblProviderConnection();
        activated.setId(connectionId);
        activated.setActive(true);

        CarrierEblProviderConnection deactivated = new CarrierEblProviderConnection();
        deactivated.setId(connectionId);
        deactivated.setActive(false);

        when(carrierEBLProviderConnectionService.activateConnection(any(), anyLong())).thenReturn(activated);
        when(carrierEBLProviderConnectionService.deactivateConnection(any(), anyLong())).thenReturn(deactivated);

        // When
        CarrierEblProviderConnection resultActivate = uut.activateConnection(securityContext, connectionId);
        CarrierEblProviderConnection resultDeactivate = uut.deactivateConnection(securityContext, connectionId);

        // Then
        assertNotNull(resultActivate);
        assertNotNull(resultDeactivate);
        assertTrue(resultActivate.getActive());
        assertFalse(resultDeactivate.getActive());
    }
}
