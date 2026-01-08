package com.inttra.mercury.eblproviders.resource;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Response;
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
import com.inttra.mercury.eblproviders.model.EBLProvider;
import com.inttra.mercury.eblproviders.service.EBLProviderService;

/**
 * Unit tests for EBLProviderResource
 */
@ExtendWith(MockitoExtension.class)
class EBLProviderResourceUnitTest {

    @Mock
    private EBLProviderService eblProviderService;

    @Mock
    private SecurityContext securityContext;

    @InjectMocks
    private EBLProviderResource uut;

    private InttraPrincipal testPrincipal;
    private EBLProvider testProvider;

    @BeforeEach
    void setUp() {
        testPrincipal = new InttraPrincipal();
        testPrincipal.setId("100");
        testPrincipal.setCompanyId(1);

        testProvider = new EBLProvider();
        testProvider.setId(1L);
        testProvider.setName("Test Provider");
        testProvider.setCode("TEST_CODE");
        testProvider.setActive(true);

        lenient().when(securityContext.getUserPrincipal()).thenReturn(testPrincipal);
    }

    // ========== Tests for getProvider ==========

    @Test
    void getProvider_withValidId_returnsProvider() {
        // Given
        Long providerId = 1L;
        when(eblProviderService.getProvider(providerId)).thenReturn(testProvider);

        // When
        EBLProvider result = uut.getProvider(providerId);

        // Then
        assertNotNull(result);
        assertEquals(testProvider.getId(), result.getId());
        verify(eblProviderService, times(1)).getProvider(providerId);
    }

    @Test
    void getProvider_withNullId_throwsBadRequest() {
        // When & Then
        WebApplicationException exception = assertThrows(WebApplicationException.class,
                () -> uut.getProvider(null));
        assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), exception.getResponse().getStatus());
    }

    @Test
    void getProvider_withZeroId_throwsBadRequest() {
        // When & Then
        WebApplicationException exception = assertThrows(WebApplicationException.class,
                () -> uut.getProvider(0L));
        assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), exception.getResponse().getStatus());
    }

    @Test
    void getProvider_withNegativeId_throwsBadRequest() {
        // When & Then
        WebApplicationException exception = assertThrows(WebApplicationException.class,
                () -> uut.getProvider(-1L));
        assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), exception.getResponse().getStatus());
    }

    @ParameterizedTest
    @ValueSource(longs = {1L, 10L, 100L, 999L})
    void getProvider_withVariousValidIds_callsService(Long providerId) {
        // Given
        when(eblProviderService.getProvider(providerId)).thenReturn(testProvider);

        // When
        uut.getProvider(providerId);

        // Then
        verify(eblProviderService, times(1)).getProvider(providerId);
    }

    // ========== Tests for createProvider ==========

    @Test
    void createProvider_withValidData_returnsCreated() {
        // Given
        EBLProvider newProvider = new EBLProvider();
        newProvider.setName("New Provider");
        newProvider.setCode("NEW_CODE");

        EBLProvider created = new EBLProvider();
        created.setId(1L);
        created.setName("New Provider");
        created.setCode("NEW_CODE");
        created.setActive(true);

        when(eblProviderService.createProvider(any(), anyString(), anyString())).thenReturn(created);

        // When
        Response response = uut.createProvider(securityContext, newProvider);

        // Then
        assertNotNull(response);
        assertEquals(Response.Status.CREATED.getStatusCode(), response.getStatus());
        EBLProvider entity = (EBLProvider) response.getEntity();
        assertNotNull(entity);
        assertEquals(1L, entity.getId());
        verify(eblProviderService, times(1)).createProvider(testPrincipal, "New Provider", "NEW_CODE");
    }

    @Test
    void createProvider_withNullProvider_throwsBadRequest() {
        // When & Then
        WebApplicationException exception = assertThrows(WebApplicationException.class,
                () -> uut.createProvider(securityContext, null));
        assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), exception.getResponse().getStatus());
        assertTrue(exception.getMessage().contains("cannot be null"));
    }

    @Test
    void createProvider_withNullName_throwsBadRequest() {
        // Given
        EBLProvider provider = new EBLProvider();
        provider.setCode("CODE");

        // When & Then
        WebApplicationException exception = assertThrows(WebApplicationException.class,
                () -> uut.createProvider(securityContext, provider));
        assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), exception.getResponse().getStatus());
        assertTrue(exception.getMessage().contains("name is required"));
    }

    @Test
    void createProvider_withEmptyName_throwsBadRequest() {
        // Given
        EBLProvider provider = new EBLProvider();
        provider.setName("");
        provider.setCode("CODE");

        // When & Then
        WebApplicationException exception = assertThrows(WebApplicationException.class,
                () -> uut.createProvider(securityContext, provider));
        assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), exception.getResponse().getStatus());
    }

    @Test
    void createProvider_withBlankName_throwsBadRequest() {
        // Given
        EBLProvider provider = new EBLProvider();
        provider.setName("   ");
        provider.setCode("CODE");

        // When & Then
        WebApplicationException exception = assertThrows(WebApplicationException.class,
                () -> uut.createProvider(securityContext, provider));
        assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), exception.getResponse().getStatus());
    }

    @Test
    void createProvider_withNullCode_throwsBadRequest() {
        // Given
        EBLProvider provider = new EBLProvider();
        provider.setName("Provider");

        // When & Then
        WebApplicationException exception = assertThrows(WebApplicationException.class,
                () -> uut.createProvider(securityContext, provider));
        assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), exception.getResponse().getStatus());
        assertTrue(exception.getMessage().contains("code is required"));
    }

    @Test
    void createProvider_withEmptyCode_throwsBadRequest() {
        // Given
        EBLProvider provider = new EBLProvider();
        provider.setName("Provider");
        provider.setCode("");

        // When & Then
        WebApplicationException exception = assertThrows(WebApplicationException.class,
                () -> uut.createProvider(securityContext, provider));
        assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), exception.getResponse().getStatus());
    }

    @Test
    void createProvider_withBlankCode_throwsBadRequest() {
        // Given
        EBLProvider provider = new EBLProvider();
        provider.setName("Provider");
        provider.setCode("   ");

        // When & Then
        WebApplicationException exception = assertThrows(WebApplicationException.class,
                () -> uut.createProvider(securityContext, provider));
        assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), exception.getResponse().getStatus());
    }

    // ========== Tests for updateProvider ==========

    @Test
    void updateProvider_withValidData_returnsUpdatedProvider() {
        // Given
        Long providerId = 1L;
        EBLProvider updateRequest = new EBLProvider();
        updateRequest.setName("Updated Provider");
        updateRequest.setCode("UPDATED_CODE");

        when(eblProviderService.updateProvider(any(), any())).thenReturn(testProvider);

        // When
        EBLProvider result = uut.updateProvider(securityContext, providerId, updateRequest);

        // Then
        assertNotNull(result);
        assertEquals(providerId, updateRequest.getId()); // Verify ID was set
        verify(eblProviderService, times(1)).updateProvider(eq(testPrincipal), any());
    }

    @Test
    void updateProvider_withNullProviderId_throwsBadRequest() {
        // Given
        EBLProvider provider = new EBLProvider();
        provider.setName("Provider");
        provider.setCode("CODE");

        // When & Then
        WebApplicationException exception = assertThrows(WebApplicationException.class,
                () -> uut.updateProvider(securityContext, null, provider));
        assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), exception.getResponse().getStatus());
    }

    @Test
    void updateProvider_withZeroProviderId_throwsBadRequest() {
        // Given
        EBLProvider provider = new EBLProvider();
        provider.setName("Provider");
        provider.setCode("CODE");

        // When & Then
        WebApplicationException exception = assertThrows(WebApplicationException.class,
                () -> uut.updateProvider(securityContext, 0L, provider));
        assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), exception.getResponse().getStatus());
    }

    @Test
    void updateProvider_withNegativeProviderId_throwsBadRequest() {
        // Given
        EBLProvider provider = new EBLProvider();
        provider.setName("Provider");
        provider.setCode("CODE");

        // When & Then
        WebApplicationException exception = assertThrows(WebApplicationException.class,
                () -> uut.updateProvider(securityContext, -1L, provider));
        assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), exception.getResponse().getStatus());
    }

    @Test
    void updateProvider_withNullProvider_throwsBadRequest() {
        // When & Then
        WebApplicationException exception = assertThrows(WebApplicationException.class,
                () -> uut.updateProvider(securityContext, 1L, null));
        assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), exception.getResponse().getStatus());
    }

    // ========== Tests for deleteProvider ==========

    @Test
    void deleteProvider_withValidId_returnsNoContent() {
        // Given
        Long providerId = 1L;
        doNothing().when(eblProviderService).deleteProvider(any(), anyLong());

        // When
        Response response = uut.deleteProvider(securityContext, providerId);

        // Then
        assertNotNull(response);
        assertEquals(Response.Status.NO_CONTENT.getStatusCode(), response.getStatus());
        verify(eblProviderService, times(1)).deleteProvider(testPrincipal, providerId);
    }

    @Test
    void deleteProvider_withNullId_throwsBadRequest() {
        // When & Then
        WebApplicationException exception = assertThrows(WebApplicationException.class,
                () -> uut.deleteProvider(securityContext, null));
        assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), exception.getResponse().getStatus());
    }

    @Test
    void deleteProvider_withZeroId_throwsBadRequest() {
        // When & Then
        WebApplicationException exception = assertThrows(WebApplicationException.class,
                () -> uut.deleteProvider(securityContext, 0L));
        assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), exception.getResponse().getStatus());
    }

    @Test
    void deleteProvider_withNegativeId_throwsBadRequest() {
        // When & Then
        WebApplicationException exception = assertThrows(WebApplicationException.class,
                () -> uut.deleteProvider(securityContext, -1L));
        assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), exception.getResponse().getStatus());
    }

    @ParameterizedTest
    @ValueSource(longs = {1L, 10L, 100L})
    void deleteProvider_withVariousValidIds_callsService(Long providerId) {
        // Given
        doNothing().when(eblProviderService).deleteProvider(any(), anyLong());

        // When
        uut.deleteProvider(securityContext, providerId);

        // Then
        verify(eblProviderService, times(1)).deleteProvider(testPrincipal, providerId);
    }

    // ========== Tests for getActiveProviders ==========

    @Test
    void getActiveProviders_withProviders_returnsList() {
        // Given
        List<EBLProvider> providers = Arrays.asList(testProvider);
        when(eblProviderService.getActiveProviders()).thenReturn(providers);

        // When
        List<EBLProvider> result = uut.getActiveProviders();

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        verify(eblProviderService, times(1)).getActiveProviders();
    }

    @Test
    void getActiveProviders_withNoProviders_returnsEmptyList() {
        // Given
        when(eblProviderService.getActiveProviders()).thenReturn(Collections.emptyList());

        // When
        List<EBLProvider> result = uut.getActiveProviders();

        // Then
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    // ========== Tests for getAllProviders ==========

    @Test
    void getAllProviders_withProviders_returnsList() {
        // Given
        List<EBLProvider> providers = Arrays.asList(testProvider);
        when(eblProviderService.getAllProviders()).thenReturn(providers);

        // When
        List<EBLProvider> result = uut.getAllProviders();

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        verify(eblProviderService, times(1)).getAllProviders();
    }

    @Test
    void getAllProviders_withNoProviders_returnsEmptyList() {
        // Given
        when(eblProviderService.getAllProviders()).thenReturn(Collections.emptyList());

        // When
        List<EBLProvider> result = uut.getAllProviders();

        // Then
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    // ========== Tests for activateProvider ==========

    @Test
    void activateProvider_withValidId_returnsActivatedProvider() {
        // Given
        Long providerId = 1L;
        when(eblProviderService.activateProvider(any(), anyLong())).thenReturn(testProvider);

        // When
        EBLProvider result = uut.activateProvider(securityContext, providerId);

        // Then
        assertNotNull(result);
        verify(eblProviderService, times(1)).activateProvider(testPrincipal, providerId);
    }

    @Test
    void activateProvider_withNullId_throwsBadRequest() {
        // When & Then
        WebApplicationException exception = assertThrows(WebApplicationException.class,
                () -> uut.activateProvider(securityContext, null));
        assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), exception.getResponse().getStatus());
    }

    @Test
    void activateProvider_withZeroId_throwsBadRequest() {
        // When & Then
        WebApplicationException exception = assertThrows(WebApplicationException.class,
                () -> uut.activateProvider(securityContext, 0L));
        assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), exception.getResponse().getStatus());
    }

    @Test
    void activateProvider_withNegativeId_throwsBadRequest() {
        // When & Then
        WebApplicationException exception = assertThrows(WebApplicationException.class,
                () -> uut.activateProvider(securityContext, -1L));
        assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), exception.getResponse().getStatus());
    }

    // ========== Tests for deactivateProvider ==========

    @Test
    void deactivateProvider_withValidId_returnsDeactivatedProvider() {
        // Given
        Long providerId = 1L;
        when(eblProviderService.deactivateProvider(any(), anyLong())).thenReturn(testProvider);

        // When
        EBLProvider result = uut.deactivateProvider(securityContext, providerId);

        // Then
        assertNotNull(result);
        verify(eblProviderService, times(1)).deactivateProvider(testPrincipal, providerId);
    }

    @Test
    void deactivateProvider_withNullId_throwsBadRequest() {
        // When & Then
        WebApplicationException exception = assertThrows(WebApplicationException.class,
                () -> uut.deactivateProvider(securityContext, null));
        assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), exception.getResponse().getStatus());
    }

    @Test
    void deactivateProvider_withZeroId_throwsBadRequest() {
        // When & Then
        WebApplicationException exception = assertThrows(WebApplicationException.class,
                () -> uut.deactivateProvider(securityContext, 0L));
        assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), exception.getResponse().getStatus());
    }

    @Test
    void deactivateProvider_withNegativeId_throwsBadRequest() {
        // When & Then
        WebApplicationException exception = assertThrows(WebApplicationException.class,
                () -> uut.deactivateProvider(securityContext, -1L));
        assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), exception.getResponse().getStatus());
    }

    // ========== Tests for getCarrierConnectedEBLProviders ==========

    @Test
    void getCarrierConnectedEBLProviders_withValidId_returnsList() {
        // Given
        Long carrierId = 1L;
        List<EBLProvider> providers = Arrays.asList(testProvider);
        when(eblProviderService.getCarrierConnectedEBLProviders(carrierId)).thenReturn(providers);

        // When
        List<EBLProvider> result = uut.getCarrierConnectedEBLProviders(carrierId);

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        verify(eblProviderService, times(1)).getCarrierConnectedEBLProviders(carrierId);
    }

    @Test
    void getCarrierConnectedEBLProviders_withNullId_throwsBadRequest() {
        // When & Then
        WebApplicationException exception = assertThrows(WebApplicationException.class,
                () -> uut.getCarrierConnectedEBLProviders(null));
        assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), exception.getResponse().getStatus());
    }

    @Test
    void getCarrierConnectedEBLProviders_withZeroId_throwsBadRequest() {
        // When & Then
        WebApplicationException exception = assertThrows(WebApplicationException.class,
                () -> uut.getCarrierConnectedEBLProviders(0L));
        assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), exception.getResponse().getStatus());
    }

    @Test
    void getCarrierConnectedEBLProviders_withNegativeId_throwsBadRequest() {
        // When & Then
        WebApplicationException exception = assertThrows(WebApplicationException.class,
                () -> uut.getCarrierConnectedEBLProviders(-1L));
        assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), exception.getResponse().getStatus());
    }

    @Test
    void getCarrierConnectedEBLProviders_withNoConnections_returnsEmptyList() {
        // Given
        Long carrierId = 1L;
        when(eblProviderService.getCarrierConnectedEBLProviders(carrierId)).thenReturn(Collections.emptyList());

        // When
        List<EBLProvider> result = uut.getCarrierConnectedEBLProviders(carrierId);

        // Then
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @ParameterizedTest
    @ValueSource(longs = {1L, 10L, 100L})
    void getCarrierConnectedEBLProviders_withVariousValidIds_callsService(Long carrierId) {
        // Given
        when(eblProviderService.getCarrierConnectedEBLProviders(carrierId)).thenReturn(Collections.emptyList());

        // When
        uut.getCarrierConnectedEBLProviders(carrierId);

        // Then
        verify(eblProviderService, times(1)).getCarrierConnectedEBLProviders(carrierId);
    }
}
