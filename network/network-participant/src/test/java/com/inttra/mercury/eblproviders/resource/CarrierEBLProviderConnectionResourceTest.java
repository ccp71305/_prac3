package com.inttra.mercury.eblproviders.resource;

import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.eblproviders.model.CarrierEblProviderConnection;
import com.inttra.mercury.eblproviders.service.CarrierEBLProviderConnectionService;
import jakarta.ws.rs.core.SecurityContext;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.parallel.Execution;
import org.junit.jupiter.api.parallel.ExecutionMode;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.Date;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;


/**
 * Comprehensive unit tests for CarrierEBLProviderConnectionResource.
 * Tests all REST endpoints, input validation, business logic, and error
 * handling.
 * Follows Google Java Style Guidelines and custom instructions for test
 * coverage.
 */
@Slf4j
@Execution(ExecutionMode.CONCURRENT)
class CarrierEBLProviderConnectionResourceTest {

    private CarrierEBLProviderConnectionResource resource;
    private CarrierEBLProviderConnectionService mockService;
    private SecurityContext mockSecurityContext;
    private InttraPrincipal mockPrincipal;

    @BeforeEach
    void setUp() {
        mockService = mock(CarrierEBLProviderConnectionService.class);
        mockSecurityContext = mock(SecurityContext.class);
        mockPrincipal = mock(InttraPrincipal.class);
        when(mockSecurityContext.getUserPrincipal()).thenReturn(mockPrincipal);
        when(mockPrincipal.getId()).thenReturn("1");
        when(mockPrincipal.getName()).thenReturn("Test User");
        resource = new CarrierEBLProviderConnectionResource(mockService);
    }

    // ==================== Constructor Tests ====================

    @Test
    @DisplayName("Test constructor with valid service")
    void testConstructorWithValidService() {
        assertNotNull(resource);
        // No log
    }

    @Test
    @DisplayName("Test constructor with null service creates resource")
    void testConstructorWithNullService() {
        // Guice @Inject allows null, resource will fail at runtime when methods are
        // called
        CarrierEBLProviderConnectionResource resource = new CarrierEBLProviderConnectionResource(null);
        assertNotNull(resource);
        // No log
    }

    // ==================== GET Connection Tests ====================

    @Test
    @DisplayName("Test getConnection with valid ID returns connection")
    void testGetConnectionWithValidId() {
        // Arrange
        Long connectionId = 1L;
        CarrierEblProviderConnection expectedConnection = createTestConnection(connectionId);
        when(mockService.getConnection(connectionId)).thenReturn(expectedConnection);

        // Act
        CarrierEblProviderConnection result = resource.getConnection(connectionId);

        // Assert
        assertNotNull(result);
        assertEquals(connectionId, result.getId());
        verify(mockService, times(1)).getConnection(connectionId);
        // No log
    }

    @ParameterizedTest
    @ValueSource(longs = { 1L, 100L, 999999L, Long.MAX_VALUE })
    @DisplayName("Test getConnection with various valid IDs")
    void testGetConnectionWithVariousValidIds(Long connectionId) {
        // Arrange
        CarrierEblProviderConnection expectedConnection = createTestConnection(connectionId);
        when(mockService.getConnection(connectionId)).thenReturn(expectedConnection);

        // Act
        CarrierEblProviderConnection result = resource.getConnection(connectionId);

        // Assert
        assertNotNull(result);
        assertEquals(connectionId, result.getId());
        verify(mockService, times(1)).getConnection(connectionId);
        // No log
    }

    @Test
    @DisplayName("Test getConnection with null ID")
    void testGetConnectionWithNullId() {
        // Note: @NotNull validation is typically handled by JAX-RS framework
        // This test verifies behavior when null is passed directly
        assertDoesNotThrow(() -> resource.getConnection(null));
        // No log
    }

    // ==================== CREATE Connection Tests ====================

    @Test
    @DisplayName("Test createConnection with valid request")
        void testCreateConnectionWithValidRequest() {
        // Arrange
        CarrierEblProviderConnection request = createTestConnection(null);
        CarrierEblProviderConnection expectedConnection = createTestConnection(1L);
        when(mockService.createConnection(any(InttraPrincipal.class), any(CarrierEblProviderConnection.class)))
            .thenReturn(expectedConnection);

        // Act
        CarrierEblProviderConnection result = resource.createConnection(mockSecurityContext, request);

        // Assert
        assertNotNull(result);
        verify(mockService, times(1)).createConnection(
            any(InttraPrincipal.class),
            eq(request));
        // No log
        }

    @ParameterizedTest
    @ValueSource(longs = { 1L, 100L, 999999L })
    @DisplayName("Test createConnection with various carrier IDs")
        void testCreateConnectionWithVariousCarrierIds(Long carrierId) {
        // Arrange
        CarrierEblProviderConnection request = createTestConnection(null).toBuilder().carrierNetworkParticipantId(carrierId).build();
        CarrierEblProviderConnection expectedConnection = createTestConnection(1L);
        when(mockService.createConnection(any(InttraPrincipal.class), any(CarrierEblProviderConnection.class)))
            .thenReturn(expectedConnection);

        // Act
        CarrierEblProviderConnection result = resource.createConnection(mockSecurityContext, request);

        // Assert
        assertNotNull(result);
        verify(mockService, times(1)).createConnection(
            any(InttraPrincipal.class),
            eq(request));
        // No log
        }

    @ParameterizedTest
    @ValueSource(longs = { 1L, 50L, 100L })
    @DisplayName("Test createConnection with various provider IDs")
        void testCreateConnectionWithVariousProviderIds(Long providerId) {
        // Arrange
        CarrierEblProviderConnection request = createTestConnection(null).toBuilder().eblProviderId(providerId).build();
        CarrierEblProviderConnection expectedConnection = createTestConnection(1L);
        when(mockService.createConnection(any(InttraPrincipal.class), any(CarrierEblProviderConnection.class)))
            .thenReturn(expectedConnection);

        // Act
        CarrierEblProviderConnection result = resource.createConnection(mockSecurityContext, request);

        // Assert
        assertNotNull(result);
        verify(mockService, times(1)).createConnection(
            any(InttraPrincipal.class),
            eq(request));
        // No log
        }

    @Test
    @DisplayName("Test createConnection with null request throws NullPointerException")
    void testCreateConnectionWithNullRequest() {
        assertThrows(NullPointerException.class, () -> {
            resource.createConnection(mockSecurityContext, null);
        });
        // No log
    }

    @Test
    @DisplayName("Test createConnection with null SecurityContext")
    void testCreateConnectionWithNullSecurityContext() {
        CarrierEblProviderConnection request = createTestConnection(null);
        assertThrows(NullPointerException.class, () -> {
            resource.createConnection(null, request);
        });
        // No log
    }

    // ==================== UPDATE Connection Tests ====================

    @Test
    @DisplayName("Test updateConnection with valid connection")
    void testUpdateConnectionWithValidConnection() {
        // Arrange
        Long connectionId = 1L;
        CarrierEblProviderConnection connection = createTestConnection(connectionId);
        CarrierEblProviderConnection updatedConnection = createTestConnection(connectionId);
        updatedConnection.setActive(false);

        when(mockService.updateConnection(any(InttraPrincipal.class), any(CarrierEblProviderConnection.class)))
                .thenReturn(updatedConnection);

        // Act
        CarrierEblProviderConnection result = resource.updateConnection(
                mockSecurityContext, connectionId, connection);

        // Assert
        assertNotNull(result);
        assertEquals(connectionId, result.getId());
        verify(mockService, times(1)).updateConnection(
                any(InttraPrincipal.class),
                any(CarrierEblProviderConnection.class));
        // No log
    }

    @Test
    @DisplayName("Test updateConnection sets ID from path parameter")
    void testUpdateConnectionSetsIdFromPath() {
        // Arrange
        Long pathId = 10L;
        CarrierEblProviderConnection connection = createTestConnection(5L); // Different ID
        CarrierEblProviderConnection updatedConnection = createTestConnection(pathId);

        when(mockService.updateConnection(any(InttraPrincipal.class), any(CarrierEblProviderConnection.class)))
                .thenReturn(updatedConnection);

        // Act
        resource.updateConnection(mockSecurityContext, pathId, connection);

        // Assert
        assertEquals(pathId, connection.getId());
        // No log
    }

    @Test
    @DisplayName("Test updateConnection with null connection throws NullPointerException")
    void testUpdateConnectionWithNullConnection() {
        // Null connection causes NPE when setting ID
        assertThrows(NullPointerException.class, () -> {
            resource.updateConnection(mockSecurityContext, 1L, null);
        });
        // No log
    }

    @Test
    @DisplayName("Test updateConnection with null SecurityContext")
    void testUpdateConnectionWithNullSecurityContext() {
        CarrierEblProviderConnection connection = createTestConnection(1L);
        assertThrows(NullPointerException.class, () -> {
            resource.updateConnection(null, 1L, connection);
        });
        // No log
    }

    // ==================== DELETE Connection Tests ====================

    @Test
    @DisplayName("Test deleteConnection with valid ID")
    void testDeleteConnectionWithValidId() {
        // Arrange
        Long connectionId = 1L;
        doNothing().when(mockService).deleteConnection(any(InttraPrincipal.class), anyLong());

        // Act & Assert
        assertDoesNotThrow(() -> resource.deleteConnection(mockSecurityContext, connectionId));
        verify(mockService, times(1)).deleteConnection(any(InttraPrincipal.class), eq(connectionId));
        // No log
    }

    @ParameterizedTest
    @ValueSource(longs = { 1L, 100L, 999999L })
    @DisplayName("Test deleteConnection with various valid IDs")
    void testDeleteConnectionWithVariousIds(Long connectionId) {
        // Arrange
        doNothing().when(mockService).deleteConnection(any(InttraPrincipal.class), anyLong());

        // Act & Assert
        assertDoesNotThrow(() -> resource.deleteConnection(mockSecurityContext, connectionId));
        verify(mockService, times(1)).deleteConnection(any(InttraPrincipal.class), eq(connectionId));
        // No log
    }

    @Test
    @DisplayName("Test deleteConnection with null ID")
    void testDeleteConnectionWithNullId() {
        assertDoesNotThrow(() -> resource.deleteConnection(mockSecurityContext, null));
        // No log
    }

    @Test
    @DisplayName("Test deleteConnection with null SecurityContext")
    void testDeleteConnectionWithNullSecurityContext() {
        assertThrows(NullPointerException.class, () -> {
            resource.deleteConnection(null, 1L);
        });
        // No log
    }

    // ==================== ACTIVATE Connection Tests ====================

    @Test
    @DisplayName("Test activateConnection with valid ID")
    void testActivateConnectionWithValidId() {
        // Arrange
        Long connectionId = 1L;
        CarrierEblProviderConnection activatedConnection = createTestConnection(connectionId);
        activatedConnection.setActive(true);

        when(mockService.activateConnection(any(InttraPrincipal.class), anyLong()))
                .thenReturn(activatedConnection);

        // Act
        CarrierEblProviderConnection result = resource.activateConnection(mockSecurityContext, connectionId);

        // Assert
        assertNotNull(result);
        assertEquals(connectionId, result.getId());
        assertTrue(result.getActive());
        verify(mockService, times(1)).activateConnection(any(InttraPrincipal.class), eq(connectionId));
        // No log
    }

    @ParameterizedTest
    @ValueSource(longs = { 1L, 50L, 100L, 999999L })
    @DisplayName("Test activateConnection with various valid IDs")
    void testActivateConnectionWithVariousIds(Long connectionId) {
        // Arrange
        CarrierEblProviderConnection activatedConnection = createTestConnection(connectionId);
        activatedConnection.setActive(true);

        when(mockService.activateConnection(any(InttraPrincipal.class), anyLong()))
                .thenReturn(activatedConnection);

        // Act
        CarrierEblProviderConnection result = resource.activateConnection(mockSecurityContext, connectionId);

        // Assert
        assertNotNull(result);
        assertEquals(connectionId, result.getId());
        verify(mockService, times(1)).activateConnection(any(InttraPrincipal.class), eq(connectionId));
        // No log
    }

    @Test
    @DisplayName("Test activateConnection with null ID")
    void testActivateConnectionWithNullId() {
        assertDoesNotThrow(() -> resource.activateConnection(mockSecurityContext, null));
        // No log
    }

    @Test
    @DisplayName("Test activateConnection with null SecurityContext")
    void testActivateConnectionWithNullSecurityContext() {
        assertThrows(NullPointerException.class, () -> {
            resource.activateConnection(null, 1L);
        });
        // No log
    }

    // ==================== DEACTIVATE Connection Tests ====================

    @Test
    @DisplayName("Test deactivateConnection with valid ID")
    void testDeactivateConnectionWithValidId() {
        // Arrange
        Long connectionId = 1L;
        CarrierEblProviderConnection deactivatedConnection = createTestConnection(connectionId);
        deactivatedConnection.setActive(false);

        when(mockService.deactivateConnection(any(InttraPrincipal.class), anyLong()))
                .thenReturn(deactivatedConnection);

        // Act
        CarrierEblProviderConnection result = resource.deactivateConnection(mockSecurityContext, connectionId);

        // Assert
        assertNotNull(result);
        assertEquals(connectionId, result.getId());
        assertFalse(result.getActive());
        verify(mockService, times(1)).deactivateConnection(any(InttraPrincipal.class), eq(connectionId));
        // No log
    }

    @ParameterizedTest
    @ValueSource(longs = { 1L, 50L, 100L, 999999L })
    @DisplayName("Test deactivateConnection with various valid IDs")
    void testDeactivateConnectionWithVariousIds(Long connectionId) {
        // Arrange
        CarrierEblProviderConnection deactivatedConnection = createTestConnection(connectionId);
        deactivatedConnection.setActive(false);

        when(mockService.deactivateConnection(any(InttraPrincipal.class), anyLong()))
                .thenReturn(deactivatedConnection);

        // Act
        CarrierEblProviderConnection result = resource.deactivateConnection(mockSecurityContext, connectionId);

        // Assert
        assertNotNull(result);
        assertEquals(connectionId, result.getId());
        verify(mockService, times(1)).deactivateConnection(any(InttraPrincipal.class), eq(connectionId));
        // No log
    }

    @Test
    @DisplayName("Test deactivateConnection with null ID")
    void testDeactivateConnectionWithNullId() {
        assertDoesNotThrow(() -> resource.deactivateConnection(mockSecurityContext, null));
        // No log
    }

    @Test
    @DisplayName("Test deactivateConnection with null SecurityContext")
    void testDeactivateConnectionWithNullSecurityContext() {
        assertThrows(NullPointerException.class, () -> {
            resource.deactivateConnection(null, 1L);
        });
        // No log
    }

    // ==================== Thread Safety Tests ====================

    @Test
    @DisplayName("Test concurrent access to resource methods")
    void testThreadSafety() throws InterruptedException {
        final int threadCount = 15;
        Thread[] threads = new Thread[threadCount];

        log.info("Thread safety test started");

        for (int i = 0; i < threadCount; i++) {
            final int threadId = i;
            final Long connectionId = (long) (threadId + 1);

            threads[i] = new Thread(() -> {
                CarrierEblProviderConnection testConnection = createTestConnection(connectionId);
                when(mockService.getConnection(connectionId)).thenReturn(testConnection);

                CarrierEblProviderConnection result = resource.getConnection(connectionId);
                assertNotNull(result);
                assertEquals(connectionId, result.getId());

                // No log
            });
            threads[i].start();
        }

        for (Thread thread : threads) {
            thread.join();
        }

        log.info("Thread safety test completed");
    }

    // ==================== Edge Case Tests ====================

    @Test
    @DisplayName("Test with boundary value Long.MAX_VALUE")
    void testWithMaxLongValue() {
        Long maxId = Long.MAX_VALUE;
        CarrierEblProviderConnection connection = createTestConnection(maxId);
        when(mockService.getConnection(maxId)).thenReturn(connection);

        CarrierEblProviderConnection result = resource.getConnection(maxId);

        assertNotNull(result);
        assertEquals(maxId, result.getId());
        // No log
    }

    @Test
    @DisplayName("Test with boundary value 1L")
    void testWithMinValidLongValue() {
        Long minId = 1L;
        CarrierEblProviderConnection connection = createTestConnection(minId);
        when(mockService.getConnection(minId)).thenReturn(connection);

        CarrierEblProviderConnection result = resource.getConnection(minId);

        assertNotNull(result);
        assertEquals(minId, result.getId());
        // No log
    }

    @Test
    @DisplayName("Test createConnection with SecurityContext returning null principal")
    void testCreateConnectionWithNullPrincipal() {
        when(mockSecurityContext.getUserPrincipal()).thenReturn(null);
        CarrierEblProviderConnection request = createTestConnection(null);
        assertThrows(NullPointerException.class, () -> {
            resource.createConnection(mockSecurityContext, request);
        });
        // No log
    }

    // ==================== Object Method Tests ====================

    @Test
    @DisplayName("Test resource object methods")
    void testResourceObjectMethods() {
        CarrierEBLProviderConnectionResource resource1 = new CarrierEBLProviderConnectionResource(mockService);
        CarrierEBLProviderConnectionResource resource2 = new CarrierEBLProviderConnectionResource(mockService);

        assertNotNull(resource1.toString());
        assertTrue(resource1.toString().contains("CarrierEBLProviderConnectionResource"));
        // No log
    }

    // ==================== Helper Methods ====================

    /**
    /**
     * Creates a test CarrierEblProviderConnection with varying data
     *
     * @param id the connection ID
     * @return test connection object
     */
    private CarrierEblProviderConnection createTestConnection(Long id) {
        Long carrierId = (id == null) ? 100L : 100L + id;
        Long providerId = (id == null) ? 200L : 200L + id;
        return CarrierEblProviderConnection.builder()
                .id(id)
                .carrierNetworkParticipantId(carrierId)
                .eblProviderId(providerId)
                .active(true)
                .created(new Date())
                .lastModified(new Date())
                .build();
    }

    // No createTestRequest; use createTestConnection for all request objects
    // ==================== Update Preferred EBL Provider Code ID Tests ====================

    @Test
    @DisplayName("Test updatePreferredEBLProviderCodeId with valid input")
    void testUpdatePreferredEBLProviderCodeId_valid() {
    // Arrange
    Long connectionId = 1L;
    Long newPreferredCodeId = 555L;
    CarrierEblProviderConnection updatedConnection = createTestConnection(connectionId).toBuilder()
        .preferredEBLProviderCodeId(newPreferredCodeId)
        .build();
    when(mockService.updatePreferredEBLProviderCodeId(any(InttraPrincipal.class), eq(connectionId), eq(newPreferredCodeId)))
        .thenReturn(updatedConnection);

    // Act
    CarrierEblProviderConnection result = resource.updatePreferredEBLProviderCodeId(
        mockSecurityContext, connectionId, newPreferredCodeId);

    // Assert
    assertNotNull(result);
    assertEquals(newPreferredCodeId, result.getPreferredEBLProviderCodeId());
    verify(mockService, times(1)).updatePreferredEBLProviderCodeId(any(InttraPrincipal.class), eq(connectionId), eq(newPreferredCodeId));
    }

    @Test
    @DisplayName("Test updatePreferredEBLProviderCodeId with null SecurityContext throws exception")
    void testUpdatePreferredEBLProviderCodeId_nullSecurityContext() {
    Long connectionId = 1L;
    Long newPreferredCodeId = 555L;
    assertThrows(NullPointerException.class, () ->
        resource.updatePreferredEBLProviderCodeId(null, connectionId, newPreferredCodeId));
    }

    @Test
    @DisplayName("Test updatePreferredEBLProviderCodeId when service throws exception")
    void testUpdatePreferredEBLProviderCodeId_serviceThrows() {
    Long connectionId = 1L;
    Long newPreferredCodeId = 555L;
    when(mockService.updatePreferredEBLProviderCodeId(any(InttraPrincipal.class), eq(connectionId), eq(newPreferredCodeId)))
        .thenThrow(new RuntimeException("Service error"));
    assertThrows(RuntimeException.class, () ->
        resource.updatePreferredEBLProviderCodeId(mockSecurityContext, connectionId, newPreferredCodeId));
    }
}
