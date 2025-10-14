package com.inttra.mercury.eblproviders.resource;

import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.eblproviders.model.CarrierEblProviderConnection;
import com.inttra.mercury.eblproviders.model.CarrierEblProviderConnectionRequest;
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

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;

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
        log.debug("Setting up test environment");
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
        log.debug("Constructor test passed with valid service");
    }

    @Test
    @DisplayName("Test constructor with null service creates resource")
    void testConstructorWithNullService() {
        // Guice @Inject allows null, resource will fail at runtime when methods are
        // called
        CarrierEBLProviderConnectionResource resource = new CarrierEBLProviderConnectionResource(null);
        assertNotNull(resource);
        log.debug("Constructor accepts null service (Guice dependency injection behavior)");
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
        log.debug("GET connection test passed for ID: {}", connectionId);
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
        log.debug("GET connection test passed for ID: {}", connectionId);
    }

    @Test
    @DisplayName("Test getConnection with null ID")
    void testGetConnectionWithNullId() {
        // Note: @NotNull validation is typically handled by JAX-RS framework
        // This test verifies behavior when null is passed directly
        assertDoesNotThrow(() -> resource.getConnection(null));
        log.debug("GET connection handles null ID");
    }

    // ==================== CREATE Connection Tests ====================

    @Test
    @DisplayName("Test createConnection with valid request")
    void testCreateConnectionWithValidRequest() {
        // Arrange
        CarrierEblProviderConnectionRequest request = createTestRequest(1L, 2L);
        CarrierEblProviderConnection expectedConnection = createTestConnection(1L);
        when(mockService.createConnection(any(InttraPrincipal.class), anyLong(), anyLong()))
                .thenReturn(expectedConnection);

        // Act
        CarrierEblProviderConnection result = resource.createConnection(mockSecurityContext, request);

        // Assert
        assertNotNull(result);
        assertEquals(1L, result.getId());
        verify(mockService, times(1)).createConnection(
                any(InttraPrincipal.class),
                eq(1L),
                eq(2L));
        log.debug("CREATE connection test passed");
    }

    @ParameterizedTest
    @ValueSource(longs = { 1L, 100L, 999999L })
    @DisplayName("Test createConnection with various carrier IDs")
    void testCreateConnectionWithVariousCarrierIds(Long carrierId) {
        // Arrange
        CarrierEblProviderConnectionRequest request = createTestRequest(carrierId, 2L);
        CarrierEblProviderConnection expectedConnection = createTestConnection(1L);
        when(mockService.createConnection(any(InttraPrincipal.class), anyLong(), anyLong()))
                .thenReturn(expectedConnection);

        // Act
        CarrierEblProviderConnection result = resource.createConnection(mockSecurityContext, request);

        // Assert
        assertNotNull(result);
        verify(mockService, times(1)).createConnection(
                any(InttraPrincipal.class),
                eq(carrierId),
                anyLong());
        log.debug("CREATE connection test passed for carrier ID: {}", carrierId);
    }

    @ParameterizedTest
    @ValueSource(longs = { 1L, 50L, 100L })
    @DisplayName("Test createConnection with various provider IDs")
    void testCreateConnectionWithVariousProviderIds(Long providerId) {
        // Arrange
        CarrierEblProviderConnectionRequest request = createTestRequest(1L, providerId);
        CarrierEblProviderConnection expectedConnection = createTestConnection(1L);
        when(mockService.createConnection(any(InttraPrincipal.class), anyLong(), anyLong()))
                .thenReturn(expectedConnection);

        // Act
        CarrierEblProviderConnection result = resource.createConnection(mockSecurityContext, request);

        // Assert
        assertNotNull(result);
        verify(mockService, times(1)).createConnection(
                any(InttraPrincipal.class),
                anyLong(),
                eq(providerId));
        log.debug("CREATE connection test passed for provider ID: {}", providerId);
    }

    @Test
    @DisplayName("Test createConnection with null request throws NullPointerException")
    void testCreateConnectionWithNullRequest() {
        // Null request causes NPE when accessing request fields
        assertThrows(NullPointerException.class, () -> {
            resource.createConnection(mockSecurityContext, null);
        });
        log.debug("CREATE connection correctly rejects null request");
    }

    @Test
    @DisplayName("Test createConnection with null SecurityContext")
    void testCreateConnectionWithNullSecurityContext() {
        CarrierEblProviderConnectionRequest request = createTestRequest(1L, 2L);
        assertThrows(NullPointerException.class, () -> {
            resource.createConnection(null, request);
        });
        log.debug("CREATE connection correctly rejects null SecurityContext");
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
        log.debug("UPDATE connection test passed for ID: {}", connectionId);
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
        log.debug("UPDATE connection correctly overrides ID with path parameter");
    }

    @Test
    @DisplayName("Test updateConnection with null connection throws NullPointerException")
    void testUpdateConnectionWithNullConnection() {
        // Null connection causes NPE when setting ID
        assertThrows(NullPointerException.class, () -> {
            resource.updateConnection(mockSecurityContext, 1L, null);
        });
        log.debug("UPDATE connection correctly rejects null connection");
    }

    @Test
    @DisplayName("Test updateConnection with null SecurityContext")
    void testUpdateConnectionWithNullSecurityContext() {
        CarrierEblProviderConnection connection = createTestConnection(1L);
        assertThrows(NullPointerException.class, () -> {
            resource.updateConnection(null, 1L, connection);
        });
        log.debug("UPDATE connection correctly rejects null SecurityContext");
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
        log.debug("DELETE connection test passed for ID: {}", connectionId);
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
        log.debug("DELETE connection test passed for ID: {}", connectionId);
    }

    @Test
    @DisplayName("Test deleteConnection with null ID")
    void testDeleteConnectionWithNullId() {
        assertDoesNotThrow(() -> resource.deleteConnection(mockSecurityContext, null));
        log.debug("DELETE connection handles null ID");
    }

    @Test
    @DisplayName("Test deleteConnection with null SecurityContext")
    void testDeleteConnectionWithNullSecurityContext() {
        assertThrows(NullPointerException.class, () -> {
            resource.deleteConnection(null, 1L);
        });
        log.debug("DELETE connection correctly rejects null SecurityContext");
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
        log.debug("ACTIVATE connection test passed for ID: {}", connectionId);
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
        log.debug("ACTIVATE connection test passed for ID: {}", connectionId);
    }

    @Test
    @DisplayName("Test activateConnection with null ID")
    void testActivateConnectionWithNullId() {
        assertDoesNotThrow(() -> resource.activateConnection(mockSecurityContext, null));
        log.debug("ACTIVATE connection handles null ID");
    }

    @Test
    @DisplayName("Test activateConnection with null SecurityContext")
    void testActivateConnectionWithNullSecurityContext() {
        assertThrows(NullPointerException.class, () -> {
            resource.activateConnection(null, 1L);
        });
        log.debug("ACTIVATE connection correctly rejects null SecurityContext");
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
        log.debug("DEACTIVATE connection test passed for ID: {}", connectionId);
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
        log.debug("DEACTIVATE connection test passed for ID: {}", connectionId);
    }

    @Test
    @DisplayName("Test deactivateConnection with null ID")
    void testDeactivateConnectionWithNullId() {
        assertDoesNotThrow(() -> resource.deactivateConnection(mockSecurityContext, null));
        log.debug("DEACTIVATE connection handles null ID");
    }

    @Test
    @DisplayName("Test deactivateConnection with null SecurityContext")
    void testDeactivateConnectionWithNullSecurityContext() {
        assertThrows(NullPointerException.class, () -> {
            resource.deactivateConnection(null, 1L);
        });
        log.debug("DEACTIVATE connection correctly rejects null SecurityContext");
    }

    // ==================== Thread Safety Tests ====================

    @Test
    @DisplayName("Test concurrent access to resource methods")
    void testThreadSafety() throws InterruptedException {
        final int threadCount = 15;
        Thread[] threads = new Thread[threadCount];

        log.debug("Starting thread safety test with {} threads", threadCount);

        for (int i = 0; i < threadCount; i++) {
            final int threadId = i;
            final Long connectionId = (long) (threadId + 1);

            threads[i] = new Thread(() -> {
                CarrierEblProviderConnection testConnection = createTestConnection(connectionId);
                when(mockService.getConnection(connectionId)).thenReturn(testConnection);

                CarrierEblProviderConnection result = resource.getConnection(connectionId);
                assertNotNull(result);
                assertEquals(connectionId, result.getId());

                log.debug("Thread {} completed successfully", threadId);
            });
            threads[i].start();
        }

        for (Thread thread : threads) {
            thread.join();
        }

        log.debug("Thread safety test completed with {} threads", threadCount);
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
        log.debug("Boundary test passed for Long.MAX_VALUE");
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
        log.debug("Boundary test passed for minimum valid ID: 1L");
    }

    @Test
    @DisplayName("Test createConnection with SecurityContext returning null principal")
    void testCreateConnectionWithNullPrincipal() {
        when(mockSecurityContext.getUserPrincipal()).thenReturn(null);
        CarrierEblProviderConnectionRequest request = createTestRequest(1L, 2L);

        assertThrows(NullPointerException.class, () -> {
            resource.createConnection(mockSecurityContext, request);
        });
        log.debug("CREATE connection correctly handles null principal");
    }

    // ==================== Object Method Tests ====================

    @Test
    @DisplayName("Test resource object methods")
    void testResourceObjectMethods() {
        CarrierEBLProviderConnectionResource resource1 = new CarrierEBLProviderConnectionResource(mockService);
        CarrierEBLProviderConnectionResource resource2 = new CarrierEBLProviderConnectionResource(mockService);

        assertNotNull(resource1.toString());
        assertTrue(resource1.toString().contains("CarrierEBLProviderConnectionResource"));
        log.debug("Object methods test passed");
    }

    // ==================== Helper Methods ====================

    /**
     * Creates a test CarrierEblProviderConnection with varying data
     * 
     * @param id the connection ID
     * @return test connection object
     */
    private CarrierEblProviderConnection createTestConnection(Long id) {
        return CarrierEblProviderConnection.builder()
                .id(id)
                .carrierNetworkParticipantId(100L + id)
                .eblProviderId(200L + id)
                .active(true)
                .created(new Date())
                .lastModified(new Date())
                .build();
    }

    /**
     * Creates a test CarrierEblProviderConnectionRequest with varying data
     * 
     * @param carrierId  the carrier network participant ID
     * @param providerId the eBL provider ID
     * @return test request object
     */
    private CarrierEblProviderConnectionRequest createTestRequest(Long carrierId, Long providerId) {
        return CarrierEblProviderConnectionRequest.builder()
                .carrierNetworkParticipantId(carrierId)
                .eblProviderId(providerId)
                .build();
    }
}
