package com.inttra.mercury.eblproviders.resource;

import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.eblproviders.model.EBLProvider;
import com.inttra.mercury.eblproviders.service.EBLProviderService;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.SecurityContext;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.RepeatedTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.api.parallel.Execution;
import org.junit.jupiter.api.parallel.ExecutionMode;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

/**
 * Comprehensive unit tests for EBLProviderResource.
 * Tests all REST endpoints, input validation, business logic, edge cases,
 * performance, and thread safety.
 * Follows Google Java Style Guidelines and custom instructions for test
 * coverage.
 */
@Slf4j
@Execution(ExecutionMode.CONCURRENT)
class EBLProviderResourceTest {

    private EBLProviderResource resource;
    private EBLProviderService mockService;
    private SecurityContext mockSecurityContext;
    private InttraPrincipal mockPrincipal;

    @BeforeEach
    void setUp() {
        log.debug("Setting up test environment");
        mockService = mock(EBLProviderService.class);
        mockSecurityContext = mock(SecurityContext.class);
        mockPrincipal = mock(InttraPrincipal.class);

        when(mockSecurityContext.getUserPrincipal()).thenReturn(mockPrincipal);
        when(mockPrincipal.getId()).thenReturn("1");
        when(mockPrincipal.getName()).thenReturn("Test User");

        resource = new EBLProviderResource(mockService);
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
        EBLProviderResource resource = new EBLProviderResource(null);
        assertNotNull(resource);
        log.debug("Constructor accepts null service (Guice dependency injection behavior)");
    }

    // ==================== GET Provider Tests ====================

    @Test
    @DisplayName("Test getProvider with valid ID returns provider")
    void testGetProviderWithValidId() {
        // Arrange
        Long providerId = 1L;
        EBLProvider expectedProvider = createTestProvider(providerId, "WaveBL", "WL");
        when(mockService.getProvider(providerId)).thenReturn(expectedProvider);

        // Act
        EBLProvider result = resource.getProvider(providerId);

        // Assert
        assertNotNull(result);
        assertEquals(providerId, result.getId());
        assertEquals("WaveBL", result.getName());
        verify(mockService, times(1)).getProvider(providerId);
        log.debug("GET provider test passed for ID: {}", providerId);
    }

    @ParameterizedTest
    @ValueSource(longs = { 1L, 100L, 999999L, Long.MAX_VALUE })
    @DisplayName("Test getProvider with various valid IDs")
    void testGetProviderWithVariousValidIds(Long providerId) {
        // Arrange
        EBLProvider expectedProvider = createTestProvider(providerId, "Provider", "PR");
        when(mockService.getProvider(providerId)).thenReturn(expectedProvider);

        // Act
        EBLProvider result = resource.getProvider(providerId);

        // Assert
        assertNotNull(result);
        assertEquals(providerId, result.getId());
        verify(mockService, times(1)).getProvider(providerId);
        log.debug("GET provider test passed for ID: {}", providerId);
    }

    @Test
    @DisplayName("Test getProvider with null ID throws WebApplicationException")
    void testGetProviderWithNullId() {
        // Act & Assert
        WebApplicationException exception = assertThrows(WebApplicationException.class, () -> {
            resource.getProvider(null);
        });

        assertEquals(Response.Status.BAD_REQUEST.getStatusCode(),
                exception.getResponse().getStatus());
        log.debug("GET provider correctly rejects null ID");
    }

    @Test
    @DisplayName("Test getProvider with zero ID throws WebApplicationException")
    void testGetProviderWithZeroId() {
        // Act & Assert
        WebApplicationException exception = assertThrows(WebApplicationException.class, () -> {
            resource.getProvider(0L);
        });

        assertEquals(Response.Status.BAD_REQUEST.getStatusCode(),
                exception.getResponse().getStatus());
        log.debug("GET provider correctly rejects zero ID");
    }

    @Test
    @DisplayName("Test getProvider with negative ID throws WebApplicationException")
    void testGetProviderWithNegativeId() {
        // Act & Assert
        WebApplicationException exception = assertThrows(WebApplicationException.class, () -> {
            resource.getProvider(-1L);
        });

        assertEquals(Response.Status.BAD_REQUEST.getStatusCode(),
                exception.getResponse().getStatus());
        log.debug("GET provider correctly rejects negative ID");
    }

    // ==================== CREATE Provider Tests ====================

    @Test
    @DisplayName("Test createProvider with valid provider")
    void testCreateProviderWithValidProvider() {
        // Arrange
        EBLProvider provider = createTestProvider(null, "WaveBL", "WL");
        EBLProvider createdProvider = createTestProvider(1L, "WaveBL", "WL");
        when(mockService.createProvider(any(InttraPrincipal.class), anyString(), anyString()))
                .thenReturn(createdProvider);

        // Act
        Response response = resource.createProvider(mockSecurityContext, provider);

        // Assert
        assertNotNull(response);
        assertEquals(Response.Status.CREATED.getStatusCode(), response.getStatus());
        EBLProvider result = (EBLProvider) response.getEntity();
        assertNotNull(result);
        assertEquals(1L, result.getId());
        verify(mockService, times(1)).createProvider(
                any(InttraPrincipal.class),
                eq("WaveBL"),
                eq("WL"));
        log.debug("CREATE provider test passed");
    }

    @ParameterizedTest
    @ValueSource(strings = { "WaveBL", "IQAX", "CargoX", "EdoxOnline", "TradeLens" })
    @DisplayName("Test createProvider with various valid names")
    void testCreateProviderWithVariousNames(String providerName) {
        // Arrange
        EBLProvider provider = createTestProvider(null, providerName, "CODE");
        EBLProvider createdProvider = createTestProvider(1L, providerName, "CODE");
        when(mockService.createProvider(any(InttraPrincipal.class), anyString(), anyString()))
                .thenReturn(createdProvider);

        // Act
        Response response = resource.createProvider(mockSecurityContext, provider);

        // Assert
        assertNotNull(response);
        assertEquals(Response.Status.CREATED.getStatusCode(), response.getStatus());
        verify(mockService, times(1)).createProvider(
                any(InttraPrincipal.class),
                eq(providerName),
                anyString());
        log.debug("CREATE provider test passed for name: {}", providerName);
    }

    @ParameterizedTest
    @ValueSource(strings = { "WL", "IQ", "CX", "EO", "TL" })
    @DisplayName("Test createProvider with various valid codes")
    void testCreateProviderWithVariousCodes(String providerCode) {
        // Arrange
        EBLProvider provider = createTestProvider(null, "Provider", providerCode);
        EBLProvider createdProvider = createTestProvider(1L, "Provider", providerCode);
        when(mockService.createProvider(any(InttraPrincipal.class), anyString(), anyString()))
                .thenReturn(createdProvider);

        // Act
        Response response = resource.createProvider(mockSecurityContext, provider);

        // Assert
        assertNotNull(response);
        assertEquals(Response.Status.CREATED.getStatusCode(), response.getStatus());
        verify(mockService, times(1)).createProvider(
                any(InttraPrincipal.class),
                anyString(),
                eq(providerCode));
        log.debug("CREATE provider test passed for code: {}", providerCode);
    }

    @Test
    @DisplayName("Test createProvider with null provider throws WebApplicationException")
    void testCreateProviderWithNullProvider() {
        // Act & Assert
        WebApplicationException exception = assertThrows(WebApplicationException.class, () -> {
            resource.createProvider(mockSecurityContext, null);
        });

        assertEquals(Response.Status.BAD_REQUEST.getStatusCode(),
                exception.getResponse().getStatus());
        log.debug("CREATE provider correctly rejects null provider");
    }

    @Test
    @DisplayName("Test createProvider with null name throws WebApplicationException")
    void testCreateProviderWithNullName() {
        // Arrange
        EBLProvider provider = createTestProvider(null, null, "WL");

        // Act & Assert
        WebApplicationException exception = assertThrows(WebApplicationException.class, () -> {
            resource.createProvider(mockSecurityContext, provider);
        });

        assertEquals(Response.Status.BAD_REQUEST.getStatusCode(),
                exception.getResponse().getStatus());
        log.debug("CREATE provider correctly rejects null name");
    }

    @Test
    @DisplayName("Test createProvider with empty name throws WebApplicationException")
    void testCreateProviderWithEmptyName() {
        // Arrange
        EBLProvider provider = createTestProvider(null, "", "WL");

        // Act & Assert
        WebApplicationException exception = assertThrows(WebApplicationException.class, () -> {
            resource.createProvider(mockSecurityContext, provider);
        });

        assertEquals(Response.Status.BAD_REQUEST.getStatusCode(),
                exception.getResponse().getStatus());
        log.debug("CREATE provider correctly rejects empty name");
    }

    @Test
    @DisplayName("Test createProvider with blank name throws WebApplicationException")
    void testCreateProviderWithBlankName() {
        // Arrange
        EBLProvider provider = createTestProvider(null, "   ", "WL");

        // Act & Assert
        WebApplicationException exception = assertThrows(WebApplicationException.class, () -> {
            resource.createProvider(mockSecurityContext, provider);
        });

        assertEquals(Response.Status.BAD_REQUEST.getStatusCode(),
                exception.getResponse().getStatus());
        log.debug("CREATE provider correctly rejects blank name");
    }

    @Test
    @DisplayName("Test createProvider with null code throws WebApplicationException")
    void testCreateProviderWithNullCode() {
        // Arrange
        EBLProvider provider = createTestProvider(null, "WaveBL", null);

        // Act & Assert
        WebApplicationException exception = assertThrows(WebApplicationException.class, () -> {
            resource.createProvider(mockSecurityContext, provider);
        });

        assertEquals(Response.Status.BAD_REQUEST.getStatusCode(),
                exception.getResponse().getStatus());
        log.debug("CREATE provider correctly rejects null code");
    }

    @Test
    @DisplayName("Test createProvider with empty code throws WebApplicationException")
    void testCreateProviderWithEmptyCode() {
        // Arrange
        EBLProvider provider = createTestProvider(null, "WaveBL", "");

        // Act & Assert
        WebApplicationException exception = assertThrows(WebApplicationException.class, () -> {
            resource.createProvider(mockSecurityContext, provider);
        });

        assertEquals(Response.Status.BAD_REQUEST.getStatusCode(),
                exception.getResponse().getStatus());
        log.debug("CREATE provider correctly rejects empty code");
    }

    @Test
    @DisplayName("Test createProvider with blank code throws WebApplicationException")
    void testCreateProviderWithBlankCode() {
        // Arrange
        EBLProvider provider = createTestProvider(null, "WaveBL", "   ");

        // Act & Assert
        WebApplicationException exception = assertThrows(WebApplicationException.class, () -> {
            resource.createProvider(mockSecurityContext, provider);
        });

        assertEquals(Response.Status.BAD_REQUEST.getStatusCode(),
                exception.getResponse().getStatus());
        log.debug("CREATE provider correctly rejects blank code");
    }

    @Test
    @DisplayName("Test createProvider with null SecurityContext")
    void testCreateProviderWithNullSecurityContext() {
        EBLProvider provider = createTestProvider(null, "WaveBL", "WL");
        assertThrows(NullPointerException.class, () -> {
            resource.createProvider(null, provider);
        });
        log.debug("CREATE provider correctly rejects null SecurityContext");
    }

    // ==================== UPDATE Provider Tests ====================

    @Test
    @DisplayName("Test updateProvider with valid provider")
    void testUpdateProviderWithValidProvider() {
        // Arrange
        Long providerId = 1L;
        EBLProvider provider = createTestProvider(providerId, "WaveBL Updated", "WL");
        EBLProvider updatedProvider = createTestProvider(providerId, "WaveBL Updated", "WL");

        when(mockService.updateProvider(any(InttraPrincipal.class), any(EBLProvider.class)))
                .thenReturn(updatedProvider);

        // Act
        EBLProvider result = resource.updateProvider(mockSecurityContext, providerId, provider);

        // Assert
        assertNotNull(result);
        assertEquals(providerId, result.getId());
        assertEquals("WaveBL Updated", result.getName());
        verify(mockService, times(1)).updateProvider(
                any(InttraPrincipal.class),
                any(EBLProvider.class));
        log.debug("UPDATE provider test passed for ID: {}", providerId);
    }

    @Test
    @DisplayName("Test updateProvider sets ID from path parameter")
    void testUpdateProviderSetsIdFromPath() {
        // Arrange
        Long pathId = 10L;
        EBLProvider provider = createTestProvider(5L, "Provider", "PR"); // Different ID
        EBLProvider updatedProvider = createTestProvider(pathId, "Provider", "PR");

        when(mockService.updateProvider(any(InttraPrincipal.class), any(EBLProvider.class)))
                .thenReturn(updatedProvider);

        // Act
        resource.updateProvider(mockSecurityContext, pathId, provider);

        // Assert
        assertEquals(pathId, provider.getId());
        log.debug("UPDATE provider correctly overrides ID with path parameter");
    }

    @Test
    @DisplayName("Test updateProvider with null ID throws WebApplicationException")
    void testUpdateProviderWithNullId() {
        // Arrange
        EBLProvider provider = createTestProvider(1L, "Provider", "PR");

        // Act & Assert
        WebApplicationException exception = assertThrows(WebApplicationException.class, () -> {
            resource.updateProvider(mockSecurityContext, null, provider);
        });

        assertEquals(Response.Status.BAD_REQUEST.getStatusCode(),
                exception.getResponse().getStatus());
        log.debug("UPDATE provider correctly rejects null ID");
    }

    @Test
    @DisplayName("Test updateProvider with zero ID throws WebApplicationException")
    void testUpdateProviderWithZeroId() {
        // Arrange
        EBLProvider provider = createTestProvider(1L, "Provider", "PR");

        // Act & Assert
        WebApplicationException exception = assertThrows(WebApplicationException.class, () -> {
            resource.updateProvider(mockSecurityContext, 0L, provider);
        });

        assertEquals(Response.Status.BAD_REQUEST.getStatusCode(),
                exception.getResponse().getStatus());
        log.debug("UPDATE provider correctly rejects zero ID");
    }

    @Test
    @DisplayName("Test updateProvider with negative ID throws WebApplicationException")
    void testUpdateProviderWithNegativeId() {
        // Arrange
        EBLProvider provider = createTestProvider(1L, "Provider", "PR");

        // Act & Assert
        WebApplicationException exception = assertThrows(WebApplicationException.class, () -> {
            resource.updateProvider(mockSecurityContext, -1L, provider);
        });

        assertEquals(Response.Status.BAD_REQUEST.getStatusCode(),
                exception.getResponse().getStatus());
        log.debug("UPDATE provider correctly rejects negative ID");
    }

    @Test
    @DisplayName("Test updateProvider with null provider throws WebApplicationException")
    void testUpdateProviderWithNullProvider() {
        // Act & Assert
        WebApplicationException exception = assertThrows(WebApplicationException.class, () -> {
            resource.updateProvider(mockSecurityContext, 1L, null);
        });

        assertEquals(Response.Status.BAD_REQUEST.getStatusCode(),
                exception.getResponse().getStatus());
        log.debug("UPDATE provider correctly rejects null provider");
    }

    @Test
    @DisplayName("Test updateProvider with null SecurityContext")
    void testUpdateProviderWithNullSecurityContext() {
        EBLProvider provider = createTestProvider(1L, "Provider", "PR");
        assertThrows(NullPointerException.class, () -> {
            resource.updateProvider(null, 1L, provider);
        });
        log.debug("UPDATE provider correctly rejects null SecurityContext");
    }

    // ==================== DELETE Provider Tests ====================

    @Test
    @DisplayName("Test deleteProvider with valid ID")
    void testDeleteProviderWithValidId() {
        // Arrange
        Long providerId = 1L;
        doNothing().when(mockService).deleteProvider(any(InttraPrincipal.class), anyLong());

        // Act
        Response response = resource.deleteProvider(mockSecurityContext, providerId);

        // Assert
        assertNotNull(response);
        assertEquals(Response.Status.NO_CONTENT.getStatusCode(), response.getStatus());
        verify(mockService, times(1)).deleteProvider(any(InttraPrincipal.class), eq(providerId));
        log.debug("DELETE provider test passed for ID: {}", providerId);
    }

    @ParameterizedTest
    @ValueSource(longs = { 1L, 100L, 999999L })
    @DisplayName("Test deleteProvider with various valid IDs")
    void testDeleteProviderWithVariousIds(Long providerId) {
        // Arrange
        doNothing().when(mockService).deleteProvider(any(InttraPrincipal.class), anyLong());

        // Act
        Response response = resource.deleteProvider(mockSecurityContext, providerId);

        // Assert
        assertNotNull(response);
        assertEquals(Response.Status.NO_CONTENT.getStatusCode(), response.getStatus());
        verify(mockService, times(1)).deleteProvider(any(InttraPrincipal.class), eq(providerId));
        log.debug("DELETE provider test passed for ID: {}", providerId);
    }

    @Test
    @DisplayName("Test deleteProvider with null ID throws WebApplicationException")
    void testDeleteProviderWithNullId() {
        // Act & Assert
        WebApplicationException exception = assertThrows(WebApplicationException.class, () -> {
            resource.deleteProvider(mockSecurityContext, null);
        });

        assertEquals(Response.Status.BAD_REQUEST.getStatusCode(),
                exception.getResponse().getStatus());
        log.debug("DELETE provider correctly rejects null ID");
    }

    @Test
    @DisplayName("Test deleteProvider with zero ID throws WebApplicationException")
    void testDeleteProviderWithZeroId() {
        // Act & Assert
        WebApplicationException exception = assertThrows(WebApplicationException.class, () -> {
            resource.deleteProvider(mockSecurityContext, 0L);
        });

        assertEquals(Response.Status.BAD_REQUEST.getStatusCode(),
                exception.getResponse().getStatus());
        log.debug("DELETE provider correctly rejects zero ID");
    }

    @Test
    @DisplayName("Test deleteProvider with negative ID throws WebApplicationException")
    void testDeleteProviderWithNegativeId() {
        // Act & Assert
        WebApplicationException exception = assertThrows(WebApplicationException.class, () -> {
            resource.deleteProvider(mockSecurityContext, -1L);
        });

        assertEquals(Response.Status.BAD_REQUEST.getStatusCode(),
                exception.getResponse().getStatus());
        log.debug("DELETE provider correctly rejects negative ID");
    }

    @Test
    @DisplayName("Test deleteProvider with null SecurityContext")
    void testDeleteProviderWithNullSecurityContext() {
        assertThrows(NullPointerException.class, () -> {
            resource.deleteProvider(null, 1L);
        });
        log.debug("DELETE provider correctly rejects null SecurityContext");
    }

    // ==================== GET Active Providers Tests ====================

    @Test
    @DisplayName("Test getActiveProviders returns list of active providers")
    void testGetActiveProvidersReturnsList() {
        // Arrange
        List<EBLProvider> expectedProviders = createTestProviders(3, true);
        when(mockService.getActiveProviders()).thenReturn(expectedProviders);

        // Act
        List<EBLProvider> result = resource.getActiveProviders();

        // Assert
        assertNotNull(result);
        assertEquals(3, result.size());
        result.forEach(provider -> assertTrue(provider.getActive()));
        verify(mockService, times(1)).getActiveProviders();
        log.debug("GET active providers test passed with {} providers", result.size());
    }

    @Test
    @DisplayName("Test getActiveProviders returns empty list")
    void testGetActiveProvidersReturnsEmptyList() {
        // Arrange
        when(mockService.getActiveProviders()).thenReturn(Collections.emptyList());

        // Act
        List<EBLProvider> result = resource.getActiveProviders();

        // Assert
        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(mockService, times(1)).getActiveProviders();
        log.debug("GET active providers correctly handles empty list");
    }

    // ==================== GET All Providers Tests ====================

    @Test
    @DisplayName("Test getAllProviders returns list of all providers")
    void testGetAllProvidersReturnsList() {
        // Arrange
        List<EBLProvider> expectedProviders = new ArrayList<>();
        expectedProviders.addAll(createTestProviders(2, true));
        expectedProviders.addAll(createTestProviders(2, false));
        when(mockService.getAllProviders()).thenReturn(expectedProviders);

        // Act
        List<EBLProvider> result = resource.getAllProviders();

        // Assert
        assertNotNull(result);
        assertEquals(4, result.size());
        verify(mockService, times(1)).getAllProviders();
        log.debug("GET all providers test passed with {} providers", result.size());
    }

    @Test
    @DisplayName("Test getAllProviders returns empty list")
    void testGetAllProvidersReturnsEmptyList() {
        // Arrange
        when(mockService.getAllProviders()).thenReturn(Collections.emptyList());

        // Act
        List<EBLProvider> result = resource.getAllProviders();

        // Assert
        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(mockService, times(1)).getAllProviders();
        log.debug("GET all providers correctly handles empty list");
    }

    // ==================== ACTIVATE Provider Tests ====================

    @Test
    @DisplayName("Test activateProvider with valid ID")
    void testActivateProviderWithValidId() {
        // Arrange
        Long providerId = 1L;
        EBLProvider activatedProvider = createTestProvider(providerId, "WaveBL", "WL");
        activatedProvider.setActive(true);

        when(mockService.activateProvider(any(InttraPrincipal.class), anyLong()))
                .thenReturn(activatedProvider);

        // Act
        EBLProvider result = resource.activateProvider(mockSecurityContext, providerId);

        // Assert
        assertNotNull(result);
        assertEquals(providerId, result.getId());
        assertTrue(result.getActive());
        verify(mockService, times(1)).activateProvider(any(InttraPrincipal.class), eq(providerId));
        log.debug("ACTIVATE provider test passed for ID: {}", providerId);
    }

    @ParameterizedTest
    @ValueSource(longs = { 1L, 50L, 100L, 999999L })
    @DisplayName("Test activateProvider with various valid IDs")
    void testActivateProviderWithVariousIds(Long providerId) {
        // Arrange
        EBLProvider activatedProvider = createTestProvider(providerId, "Provider", "PR");
        activatedProvider.setActive(true);

        when(mockService.activateProvider(any(InttraPrincipal.class), anyLong()))
                .thenReturn(activatedProvider);

        // Act
        EBLProvider result = resource.activateProvider(mockSecurityContext, providerId);

        // Assert
        assertNotNull(result);
        assertEquals(providerId, result.getId());
        verify(mockService, times(1)).activateProvider(any(InttraPrincipal.class), eq(providerId));
        log.debug("ACTIVATE provider test passed for ID: {}", providerId);
    }

    @Test
    @DisplayName("Test activateProvider with null ID throws WebApplicationException")
    void testActivateProviderWithNullId() {
        // Act & Assert
        WebApplicationException exception = assertThrows(WebApplicationException.class, () -> {
            resource.activateProvider(mockSecurityContext, null);
        });

        assertEquals(Response.Status.BAD_REQUEST.getStatusCode(),
                exception.getResponse().getStatus());
        log.debug("ACTIVATE provider correctly rejects null ID");
    }

    @Test
    @DisplayName("Test activateProvider with zero ID throws WebApplicationException")
    void testActivateProviderWithZeroId() {
        // Act & Assert
        WebApplicationException exception = assertThrows(WebApplicationException.class, () -> {
            resource.activateProvider(mockSecurityContext, 0L);
        });

        assertEquals(Response.Status.BAD_REQUEST.getStatusCode(),
                exception.getResponse().getStatus());
        log.debug("ACTIVATE provider correctly rejects zero ID");
    }

    @Test
    @DisplayName("Test activateProvider with negative ID throws WebApplicationException")
    void testActivateProviderWithNegativeId() {
        // Act & Assert
        WebApplicationException exception = assertThrows(WebApplicationException.class, () -> {
            resource.activateProvider(mockSecurityContext, -1L);
        });

        assertEquals(Response.Status.BAD_REQUEST.getStatusCode(),
                exception.getResponse().getStatus());
        log.debug("ACTIVATE provider correctly rejects negative ID");
    }

    @Test
    @DisplayName("Test activateProvider with null SecurityContext")
    void testActivateProviderWithNullSecurityContext() {
        assertThrows(NullPointerException.class, () -> {
            resource.activateProvider(null, 1L);
        });
        log.debug("ACTIVATE provider correctly rejects null SecurityContext");
    }

    // ==================== DEACTIVATE Provider Tests ====================

    @Test
    @DisplayName("Test deactivateProvider with valid ID")
    void testDeactivateProviderWithValidId() {
        // Arrange
        Long providerId = 1L;
        EBLProvider deactivatedProvider = createTestProvider(providerId, "WaveBL", "WL");
        deactivatedProvider.setActive(false);

        when(mockService.deactivateProvider(any(InttraPrincipal.class), anyLong()))
                .thenReturn(deactivatedProvider);

        // Act
        EBLProvider result = resource.deactivateProvider(mockSecurityContext, providerId);

        // Assert
        assertNotNull(result);
        assertEquals(providerId, result.getId());
        assertFalse(result.getActive());
        verify(mockService, times(1)).deactivateProvider(any(InttraPrincipal.class), eq(providerId));
        log.debug("DEACTIVATE provider test passed for ID: {}", providerId);
    }

    @ParameterizedTest
    @ValueSource(longs = { 1L, 50L, 100L, 999999L })
    @DisplayName("Test deactivateProvider with various valid IDs")
    void testDeactivateProviderWithVariousIds(Long providerId) {
        // Arrange
        EBLProvider deactivatedProvider = createTestProvider(providerId, "Provider", "PR");
        deactivatedProvider.setActive(false);

        when(mockService.deactivateProvider(any(InttraPrincipal.class), anyLong()))
                .thenReturn(deactivatedProvider);

        // Act
        EBLProvider result = resource.deactivateProvider(mockSecurityContext, providerId);

        // Assert
        assertNotNull(result);
        assertEquals(providerId, result.getId());
        verify(mockService, times(1)).deactivateProvider(any(InttraPrincipal.class), eq(providerId));
        log.debug("DEACTIVATE provider test passed for ID: {}", providerId);
    }

    @Test
    @DisplayName("Test deactivateProvider with null ID throws WebApplicationException")
    void testDeactivateProviderWithNullId() {
        // Act & Assert
        WebApplicationException exception = assertThrows(WebApplicationException.class, () -> {
            resource.deactivateProvider(mockSecurityContext, null);
        });

        assertEquals(Response.Status.BAD_REQUEST.getStatusCode(),
                exception.getResponse().getStatus());
        log.debug("DEACTIVATE provider correctly rejects null ID");
    }

    @Test
    @DisplayName("Test deactivateProvider with zero ID throws WebApplicationException")
    void testDeactivateProviderWithZeroId() {
        // Act & Assert
        WebApplicationException exception = assertThrows(WebApplicationException.class, () -> {
            resource.deactivateProvider(mockSecurityContext, 0L);
        });

        assertEquals(Response.Status.BAD_REQUEST.getStatusCode(),
                exception.getResponse().getStatus());
        log.debug("DEACTIVATE provider correctly rejects zero ID");
    }

    @Test
    @DisplayName("Test deactivateProvider with negative ID throws WebApplicationException")
    void testDeactivateProviderWithNegativeId() {
        // Act & Assert
        WebApplicationException exception = assertThrows(WebApplicationException.class, () -> {
            resource.deactivateProvider(mockSecurityContext, -1L);
        });

        assertEquals(Response.Status.BAD_REQUEST.getStatusCode(),
                exception.getResponse().getStatus());
        log.debug("DEACTIVATE provider correctly rejects negative ID");
    }

    @Test
    @DisplayName("Test deactivateProvider with null SecurityContext")
    void testDeactivateProviderWithNullSecurityContext() {
        assertThrows(NullPointerException.class, () -> {
            resource.deactivateProvider(null, 1L);
        });
        log.debug("DEACTIVATE provider correctly rejects null SecurityContext");
    }

    // ==================== Edge Case Tests ====================

    @Test
    @DisplayName("Test with boundary value Long.MAX_VALUE")
    void testWithMaxLongValue() {
        Long maxId = Long.MAX_VALUE;
        EBLProvider provider = createTestProvider(maxId, "Provider", "PR");
        when(mockService.getProvider(maxId)).thenReturn(provider);

        EBLProvider result = resource.getProvider(maxId);

        assertNotNull(result);
        assertEquals(maxId, result.getId());
        log.debug("Boundary test passed for Long.MAX_VALUE");
    }

    @Test
    @DisplayName("Test with boundary value 1L")
    void testWithMinValidLongValue() {
        Long minId = 1L;
        EBLProvider provider = createTestProvider(minId, "Provider", "PR");
        when(mockService.getProvider(minId)).thenReturn(provider);

        EBLProvider result = resource.getProvider(minId);

        assertNotNull(result);
        assertEquals(minId, result.getId());
        log.debug("Boundary test passed for minimum valid ID: 1L");
    }

    @ParameterizedTest
    @ValueSource(strings = { "A", "1", "@", "#", "$", "%", "^", "&", "*" })
    @DisplayName("Test createProvider with single character names")
    void testCreateProviderWithSingleCharacterName(String singleChar) {
        // Arrange
        EBLProvider provider = createTestProvider(null, singleChar, "CD");
        EBLProvider createdProvider = createTestProvider(1L, singleChar, "CD");
        when(mockService.createProvider(any(InttraPrincipal.class), anyString(), anyString()))
                .thenReturn(createdProvider);

        // Act
        Response response = resource.createProvider(mockSecurityContext, provider);

        // Assert
        assertEquals(Response.Status.CREATED.getStatusCode(), response.getStatus());
        log.debug("Single character name test passed: {}", singleChar);
    }

    @ParameterizedTest
    @ValueSource(strings = { "ABC123", "123ABC", "Test123", "123Test" })
    @DisplayName("Test createProvider with alphanumeric names")
    void testCreateProviderWithAlphanumericName(String alphanumeric) {
        // Arrange
        EBLProvider provider = createTestProvider(null, alphanumeric, "CD");
        EBLProvider createdProvider = createTestProvider(1L, alphanumeric, "CD");
        when(mockService.createProvider(any(InttraPrincipal.class), anyString(), anyString()))
                .thenReturn(createdProvider);

        // Act
        Response response = resource.createProvider(mockSecurityContext, provider);

        // Assert
        assertEquals(Response.Status.CREATED.getStatusCode(), response.getStatus());
        log.debug("Alphanumeric name test passed: {}", alphanumeric);
    }

    @ParameterizedTest
    @ValueSource(strings = { " Test ", "\tTest\t", "Test\n", "\r\nTest\r\n" })
    @DisplayName("Test createProvider with whitespace variations")
    void testCreateProviderWithWhitespaceVariations(String whitespaceValue) {
        // Arrange
        EBLProvider provider = createTestProvider(null, whitespaceValue, "CD");

        // Act & Assert - should be rejected as blank after trim
        if (whitespaceValue.trim().isEmpty()) {
            assertThrows(WebApplicationException.class, () -> {
                resource.createProvider(mockSecurityContext, provider);
            });
            log.debug("Whitespace variation correctly rejected: {}", whitespaceValue);
        } else {
            EBLProvider createdProvider = createTestProvider(1L, whitespaceValue, "CD");
            when(mockService.createProvider(any(InttraPrincipal.class), anyString(), anyString()))
                    .thenReturn(createdProvider);

            Response response = resource.createProvider(mockSecurityContext, provider);
            assertEquals(Response.Status.CREATED.getStatusCode(), response.getStatus());
            log.debug("Whitespace variation test passed: {}", whitespaceValue);
        }
    }

    @Test
    @DisplayName("Test createProvider with very long name")
    void testCreateProviderWithVeryLongName() {
        // Arrange
        String longName = "A".repeat(1000);
        EBLProvider provider = createTestProvider(null, longName, "CD");
        EBLProvider createdProvider = createTestProvider(1L, longName, "CD");
        when(mockService.createProvider(any(InttraPrincipal.class), anyString(), anyString()))
                .thenReturn(createdProvider);

        // Act
        Response response = resource.createProvider(mockSecurityContext, provider);

        // Assert
        assertEquals(Response.Status.CREATED.getStatusCode(), response.getStatus());
        log.debug("Very long name test passed");
    }

    @Test
    @DisplayName("Test createProvider with SecurityContext returning null principal")
    void testCreateProviderWithNullPrincipal() {
        when(mockSecurityContext.getUserPrincipal()).thenReturn(null);
        EBLProvider provider = createTestProvider(null, "WaveBL", "WL");

        assertThrows(NullPointerException.class, () -> {
            resource.createProvider(mockSecurityContext, provider);
        });
        log.debug("CREATE provider correctly handles null principal");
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
            final Long providerId = (long) (threadId + 1);

            threads[i] = new Thread(() -> {
                EBLProvider testProvider = createTestProvider(providerId, "Provider" + threadId, "P" + threadId);
                when(mockService.getProvider(providerId)).thenReturn(testProvider);

                EBLProvider result = resource.getProvider(providerId);
                assertNotNull(result);
                assertEquals(providerId, result.getId());

                log.debug("Thread {} completed successfully", threadId);
            });
            threads[i].start();
        }

        for (Thread thread : threads) {
            thread.join();
        }

        log.debug("Thread safety test completed with {} threads", threadCount);
    }

    // ==================== Performance Tests ====================

    @RepeatedTest(5)
    @DisplayName("Performance test: 1000 method invocations")
    @Timeout(value = 5, unit = TimeUnit.SECONDS)
    void testPerformanceValidation() {
        long startTime = System.currentTimeMillis();
        final int iterations = 1000;
        log.debug("Starting performance test with {} iterations", iterations);

        for (int i = 0; i < iterations; i++) {
            Long providerId = (long) (i + 1);
            EBLProvider testProvider = createVariedTestProvider(i);
            when(mockService.getProvider(providerId)).thenReturn(testProvider);

            EBLProvider result = resource.getProvider(providerId);
            assertNotNull(result);
        }

        long duration = System.currentTimeMillis() - startTime;
        log.info("{} method invocations completed in {} ms", iterations, duration);
        assertTrue(duration < 2000, "Performance test exceeded 2 seconds");
    }

    // ==================== Object Method Tests ====================

    @Test
    @DisplayName("Test resource object methods")
    void testResourceObjectMethods() {
        EBLProviderResource resource1 = new EBLProviderResource(mockService);
        EBLProviderResource resource2 = new EBLProviderResource(mockService);

        assertNotNull(resource1.toString());
        assertTrue(resource1.toString().contains("EBLProviderResource"));
        log.debug("Object methods test passed");
    }

    // ==================== Helper Methods ====================

    /**
     * Creates a test EBLProvider with specified attributes
     * 
     * @param id   the provider ID
     * @param name the provider name
     * @param code the provider code
     * @return test provider object
     */
    private EBLProvider createTestProvider(Long id, String name, String code) {
        return EBLProvider.builder()
                .id(id)
                .name(name)
                .code(code)
                .active(true)
                .created(new Date())
                .lastModified(new Date())
                .build();
    }

    /**
     * Creates a list of test EBLProvider objects
     * 
     * @param count  number of providers to create
     * @param active whether providers should be active
     * @return list of test providers
     */
    private List<EBLProvider> createTestProviders(int count, boolean active) {
        List<EBLProvider> providers = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            EBLProvider provider = createTestProvider((long) (i + 1), "Provider" + i, "P" + i);
            provider.setActive(active);
            providers.add(provider);
        }
        return providers;
    }

    /**
     * Creates varied test provider to prevent JVM optimization
     * 
     * @param iteration iteration number for data variation
     * @return test provider object
     */
    private EBLProvider createVariedTestProvider(int iteration) {
        String[] names = { "WaveBL", "IQAX", "CargoX", "EdoxOnline", "TradeLens" };
        String[] codes = { "WL", "IQ", "CX", "EO", "TL" };

        return EBLProvider.builder()
                .id((long) (iteration + 1))
                .name(names[iteration % names.length] + iteration)
                .code(codes[iteration % codes.length] + iteration)
                .active(iteration % 2 == 0)
                .created(new Date())
                .lastModified(new Date())
                .build();
    }
}
