package com.inttra.mercury.eblproviders.service;

import com.inttra.mercury.audittrail.model.AuditTrail;
import com.inttra.mercury.audittrail.service.AuditTrailService;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.eblproviders.model.EBLProvider;
import com.inttra.mercury.eblproviders.persistence.EBLProviderDao;
import com.inttra.mercury.networkparticipant.service.NetworkParticipantReadService;
import jakarta.ws.rs.WebApplicationException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EBLProviderServiceUnitTest {

    @Mock
    private EBLProviderDao eblProviderDao;

    @Mock
    private AuditTrailService auditTrailService;

    @Mock
    private NetworkParticipantReadService networkParticipantReadService;

    @InjectMocks
    private EBLProviderService uut;

    private EBLProvider testProvider;
    private InttraPrincipal testPrincipal;

    @BeforeEach
    void setUp() {
        testProvider = EBLProvider.builder()
                .id(1L)
                .name("Test Provider")
                .code("TEST_CODE")
                .active(true)
                .build();

        testPrincipal = new InttraPrincipal();
        testPrincipal.setId("100");
        testPrincipal.setCompanyId(1000);
    }

    @Test
    void toString_doesNotThrow() {
        assertDoesNotThrow(() -> String.valueOf(uut));
    }

    @Test
    void constructor_withAllDependencies_createsInstance() {
        assertDoesNotThrow(() -> {
            EBLProviderService service = new EBLProviderService(eblProviderDao, auditTrailService, networkParticipantReadService);
            assertNotNull(service);
        });
    }

    // ========== Tests for getProvider ==========

    @Test
    void getProvider_withValidId_returnsProvider() {
        // Given
        Long providerId = 1L;
        when(eblProviderDao.findById(providerId)).thenReturn(Optional.of(testProvider));

        // When
        EBLProvider result = uut.getProvider(providerId);

        // Then
        assertNotNull(result);
        assertEquals(testProvider, result);
        verify(eblProviderDao, times(1)).findById(providerId);
    }

    @Test
    void getProvider_withNonExistentId_throwsWebApplicationException() {
        // Given
        Long providerId = 999L;
        when(eblProviderDao.findById(providerId)).thenReturn(Optional.empty());

        // When/Then
        WebApplicationException exception = assertThrows(
                WebApplicationException.class,
                () -> uut.getProvider(providerId)
        );
        
        assertTrue(exception.getMessage().contains("not found"));
        assertEquals(404, exception.getResponse().getStatus());
        verify(eblProviderDao, times(1)).findById(providerId);
    }

    @ParameterizedTest
    @ValueSource(longs = {1L, 10L, 100L, 999L})
    void getProvider_withVariousIds_callsDao(Long providerId) {
        // Given
        when(eblProviderDao.findById(providerId)).thenReturn(Optional.of(testProvider));

        // When
        EBLProvider result = uut.getProvider(providerId);

        // Then
        assertNotNull(result);
        verify(eblProviderDao, times(1)).findById(providerId);
    }

    // ========== Tests for createProvider ==========

    @Test
    void createProvider_withValidInputs_returnsCreatedProvider() {
        // Given
        String name = "New Provider";
        String code = "NEW_CODE";
        when(eblProviderDao.findByNameAndCode(name, "NEW_CODE")).thenReturn(Optional.empty());
        when(eblProviderDao.insert(any())).thenReturn(1);
        when(eblProviderDao.findById(any())).thenReturn(Optional.of(testProvider));
        lenient().doNothing().when(auditTrailService).addAuditTrails(any());

        // When
        EBLProvider result = uut.createProvider(testPrincipal, name, code);

        // Then
        assertNotNull(result);
        verify(eblProviderDao, times(1)).insert(any());
    }

    @Test
    void createProvider_normalizesNameAndCode() {
        // Given
        String name = "  New Provider  ";
        String code = "  new_code  ";
        ArgumentCaptor<EBLProvider> providerCaptor = ArgumentCaptor.forClass(EBLProvider.class);
        when(eblProviderDao.findByNameAndCode("New Provider", "NEW_CODE")).thenReturn(Optional.empty());
        when(eblProviderDao.insert(providerCaptor.capture())).thenReturn(1);
        when(eblProviderDao.findById(any())).thenReturn(Optional.of(testProvider));
        lenient().doNothing().when(auditTrailService).addAuditTrails(any());

        // When
        uut.createProvider(testPrincipal, name, code);

        // Then
        EBLProvider captured = providerCaptor.getValue();
        assertEquals("New Provider", captured.getName());
        assertEquals("NEW_CODE", captured.getCode());
        assertTrue(captured.getActive());
    }

    @Test
    void createProvider_withDuplicateNameAndCode_throwsIllegalArgumentException() {
        // Given
        String name = "Existing Provider";
        String code = "EXISTING";
        when(eblProviderDao.findByNameAndCode(name, code)).thenReturn(Optional.of(testProvider));

        // When/Then
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> uut.createProvider(testPrincipal, name, code)
        );
        
        assertTrue(exception.getMessage().contains("already exists"));
        verify(eblProviderDao, never()).insert(any());
    }

    @Test
    void createProvider_withEmptyName_throwsWebApplicationException() {
        // Given
        String name = "";
        String code = "CODE";

        // When/Then
        WebApplicationException exception = assertThrows(
                WebApplicationException.class,
                () -> uut.createProvider(testPrincipal, name, code)
        );
        
        assertTrue(exception.getMessage().contains("name cannot be empty"));
        verify(eblProviderDao, never()).insert(any());
    }

    @Test
    void createProvider_withNullName_throwsWebApplicationException() {
        // Given
        String code = "CODE";

        // When/Then
        WebApplicationException exception = assertThrows(
                WebApplicationException.class,
                () -> uut.createProvider(testPrincipal, null, code)
        );
        
        assertTrue(exception.getMessage().contains("name cannot be empty"));
    }

    @Test
    void createProvider_withEmptyCode_throwsWebApplicationException() {
        // Given
        String name = "Provider";
        String code = "";

        // When/Then
        WebApplicationException exception = assertThrows(
                WebApplicationException.class,
                () -> uut.createProvider(testPrincipal, name, code)
        );
        
        assertTrue(exception.getMessage().contains("code cannot be empty"));
    }

    @Test
    void createProvider_withTooLongName_throwsWebApplicationException() {
        // Given
        String name = "A".repeat(129);
        String code = "CODE";

        // When/Then
        WebApplicationException exception = assertThrows(
                WebApplicationException.class,
                () -> uut.createProvider(testPrincipal, name, code)
        );
        
        assertTrue(exception.getMessage().contains("cannot exceed 128 characters"));
    }

    @Test
    void createProvider_withTooLongCode_throwsWebApplicationException() {
        // Given
        String name = "Provider";
        String code = "A".repeat(65);

        // When/Then
        WebApplicationException exception = assertThrows(
                WebApplicationException.class,
                () -> uut.createProvider(testPrincipal, name, code)
        );
        
        assertTrue(exception.getMessage().contains("cannot exceed 64 characters"));
    }

    @Test
    void createProvider_withInvalidCodeFormat_throwsWebApplicationException() {
        // Given
        String name = "Provider";
        String code = "INVALID-CODE!";

        // When/Then
        WebApplicationException exception = assertThrows(
                WebApplicationException.class,
                () -> uut.createProvider(testPrincipal, name, code)
        );
        
        assertTrue(exception.getMessage().contains("can only contain"));
    }

    @Test
    void createProvider_whenInsertFails_throwsWebApplicationException() {
        // Given
        String name = "Provider";
        String code = "CODE";
        when(eblProviderDao.findByNameAndCode(name, code)).thenReturn(Optional.empty());
        when(eblProviderDao.insert(any())).thenReturn(0);

        // When/Then
        WebApplicationException exception = assertThrows(
                WebApplicationException.class,
                () -> uut.createProvider(testPrincipal, name, code)
        );
        
        assertTrue(exception.getMessage().contains("Failed to create"));
        assertEquals(500, exception.getResponse().getStatus());
    }

    // ========== Tests for updateProvider ==========

    @Test
    void updateProvider_withValidProvider_returnsUpdated() {
        // Given
        testProvider.setName("Updated Name");
        when(eblProviderDao.findById(testProvider.getId())).thenReturn(Optional.of(testProvider));
        when(eblProviderDao.update(any())).thenReturn(1);
        lenient().doNothing().when(auditTrailService).addAuditTrails(any());

        // When
        EBLProvider result = uut.updateProvider(testPrincipal, testProvider);

        // Then
        assertNotNull(result);
        verify(eblProviderDao, times(1)).update(any());
    }

    @Test
    void updateProvider_withNullId_throwsWebApplicationException() {
        // Given
        testProvider.setId(null);

        // When/Then
        WebApplicationException exception = assertThrows(
                WebApplicationException.class,
                () -> uut.updateProvider(testPrincipal, testProvider)
        );
        
        assertTrue(exception.getMessage().contains("ID is required"));
        assertEquals(400, exception.getResponse().getStatus());
    }

    @Test
    void updateProvider_setsActiveToTrueIfNull() {
        // Given
        testProvider.setActive(null);
        when(eblProviderDao.findById(testProvider.getId())).thenReturn(Optional.of(testProvider));
        when(eblProviderDao.update(any())).thenReturn(1);
        lenient().doNothing().when(auditTrailService).addAuditTrails(any());

        // When
        uut.updateProvider(testPrincipal, testProvider);

        // Then
        assertTrue(testProvider.getActive());
    }

    @Test
    void updateProvider_normalizesFields() {
        // Given
        testProvider.setName("  Updated  ");
        testProvider.setCode("  updated_code  ");
        ArgumentCaptor<EBLProvider> providerCaptor = ArgumentCaptor.forClass(EBLProvider.class);
        when(eblProviderDao.findById(testProvider.getId())).thenReturn(Optional.of(testProvider));
        when(eblProviderDao.update(providerCaptor.capture())).thenReturn(1);
        lenient().doNothing().when(auditTrailService).addAuditTrails(any());

        // When
        uut.updateProvider(testPrincipal, testProvider);

        // Then
        EBLProvider captured = providerCaptor.getValue();
        assertEquals("Updated", captured.getName());
        assertEquals("UPDATED_CODE", captured.getCode());
    }

    @Test
    void updateProvider_whenUpdateFails_throwsWebApplicationException() {
        // Given
        when(eblProviderDao.findById(testProvider.getId())).thenReturn(Optional.of(testProvider));
        when(eblProviderDao.update(any())).thenReturn(0);

        // When/Then
        WebApplicationException exception = assertThrows(
                WebApplicationException.class,
                () -> uut.updateProvider(testPrincipal, testProvider)
        );
        
        assertTrue(exception.getMessage().contains("Failed to update"));
        assertEquals(500, exception.getResponse().getStatus());
    }

    // ========== Tests for deleteProvider ==========

    @Test
    void deleteProvider_withValidId_deletesSuccessfully() {
        // Given
        Long providerId = 1L;
        when(eblProviderDao.findById(providerId)).thenReturn(Optional.of(testProvider));
        when(eblProviderDao.deleteById(providerId)).thenReturn(1);
        lenient().doNothing().when(auditTrailService).addAuditTrails(any());

        // When
        assertDoesNotThrow(() -> uut.deleteProvider(testPrincipal, providerId));

        // Then
        verify(eblProviderDao, times(1)).deleteById(providerId);
    }

    @Test
    void deleteProvider_withNonExistentId_throwsWebApplicationException() {
        // Given
        Long providerId = 999L;
        when(eblProviderDao.findById(providerId)).thenReturn(Optional.empty());

        // When/Then
        WebApplicationException exception = assertThrows(
                WebApplicationException.class,
                () -> uut.deleteProvider(testPrincipal, providerId)
        );
        
        assertTrue(exception.getMessage().contains("not found"));
        verify(eblProviderDao, never()).deleteById(providerId);
    }

    @Test
    void deleteProvider_whenDeleteFails_throwsWebApplicationException() {
        // Given
        Long providerId = 1L;
        when(eblProviderDao.findById(providerId)).thenReturn(Optional.of(testProvider));
        when(eblProviderDao.deleteById(providerId)).thenReturn(0);

        // When/Then
        WebApplicationException exception = assertThrows(
                WebApplicationException.class,
                () -> uut.deleteProvider(testPrincipal, providerId)
        );
        
        assertTrue(exception.getMessage().contains("Failed to delete"));
        assertEquals(500, exception.getResponse().getStatus());
    }

    // ========== Tests for getActiveProviders ==========

    @Test
    void getActiveProviders_returnsActiveList() {
        // Given
        List<EBLProvider> expected = Arrays.asList(testProvider);
        when(eblProviderDao.findAllActive()).thenReturn(expected);

        // When
        List<EBLProvider> result = uut.getActiveProviders();

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        verify(eblProviderDao, times(1)).findAllActive();
    }

    @Test
    void getActiveProviders_withNoResults_returnsEmptyList() {
        // Given
        when(eblProviderDao.findAllActive()).thenReturn(Collections.emptyList());

        // When
        List<EBLProvider> result = uut.getActiveProviders();

        // Then
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    // ========== Tests for getAllProviders ==========

    @Test
    void getAllProviders_returnsAllProviders() {
        // Given
        List<EBLProvider> expected = Arrays.asList(testProvider);
        when(eblProviderDao.findAll()).thenReturn(expected);

        // When
        List<EBLProvider> result = uut.getAllProviders();

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        verify(eblProviderDao, times(1)).findAll();
    }

    // ========== Tests for activateProvider ==========

    @Test
    void activateProvider_withInactiveProvider_activatesSuccessfully() {
        // Given
        Long providerId = 1L;
        testProvider.setActive(false);
        EBLProvider activated = EBLProvider.builder().id(1L).active(true).build();
        when(eblProviderDao.findById(providerId)).thenReturn(Optional.of(testProvider)).thenReturn(Optional.of(activated));
        when(eblProviderDao.activate(providerId)).thenReturn(1);
        lenient().doNothing().when(auditTrailService).addAuditTrails(any());

        // When
        EBLProvider result = uut.activateProvider(testPrincipal, providerId);

        // Then
        assertNotNull(result);
        verify(eblProviderDao, times(1)).activate(providerId);
    }

    @Test
    void activateProvider_withAlreadyActiveProvider_returnsProvider() {
        // Given
        Long providerId = 1L;
        testProvider.setActive(true);
        when(eblProviderDao.findById(providerId)).thenReturn(Optional.of(testProvider));

        // When
        EBLProvider result = uut.activateProvider(testPrincipal, providerId);

        // Then
        assertNotNull(result);
        assertEquals(testProvider, result);
        verify(eblProviderDao, never()).activate(providerId);
    }

    @Test
    void activateProvider_whenActivateFails_throwsWebApplicationException() {
        // Given
        Long providerId = 1L;
        testProvider.setActive(false);
        when(eblProviderDao.findById(providerId)).thenReturn(Optional.of(testProvider));
        when(eblProviderDao.activate(providerId)).thenReturn(0);

        // When/Then
        WebApplicationException exception = assertThrows(
                WebApplicationException.class,
                () -> uut.activateProvider(testPrincipal, providerId)
        );
        
        assertTrue(exception.getMessage().contains("Failed to activate"));
        assertEquals(500, exception.getResponse().getStatus());
    }

    // ========== Tests for deactivateProvider ==========

    @Test
    void deactivateProvider_withActiveProvider_deactivatesSuccessfully() {
        // Given
        Long providerId = 1L;
        testProvider.setActive(true);
        EBLProvider deactivated = EBLProvider.builder().id(1L).active(false).build();
        when(eblProviderDao.findById(providerId)).thenReturn(Optional.of(testProvider)).thenReturn(Optional.of(deactivated));
        when(eblProviderDao.deactivate(providerId)).thenReturn(1);
        lenient().doNothing().when(auditTrailService).addAuditTrails(any());

        // When
        EBLProvider result = uut.deactivateProvider(testPrincipal, providerId);

        // Then
        assertNotNull(result);
        verify(eblProviderDao, times(1)).deactivate(providerId);
    }

    @Test
    void deactivateProvider_withAlreadyInactiveProvider_returnsProvider() {
        // Given
        Long providerId = 1L;
        testProvider.setActive(false);
        when(eblProviderDao.findById(providerId)).thenReturn(Optional.of(testProvider));

        // When
        EBLProvider result = uut.deactivateProvider(testPrincipal, providerId);

        // Then
        assertNotNull(result);
        assertEquals(testProvider, result);
        verify(eblProviderDao, never()).deactivate(providerId);
    }

    @Test
    void deactivateProvider_whenDeactivateFails_throwsWebApplicationException() {
        // Given
        Long providerId = 1L;
        testProvider.setActive(true);
        when(eblProviderDao.findById(providerId)).thenReturn(Optional.of(testProvider));
        when(eblProviderDao.deactivate(providerId)).thenReturn(0);

        // When/Then
        WebApplicationException exception = assertThrows(
                WebApplicationException.class,
                () -> uut.deactivateProvider(testPrincipal, providerId)
        );
        
        assertTrue(exception.getMessage().contains("Failed to deactivate"));
        assertEquals(500, exception.getResponse().getStatus());
    }

    // ========== Tests for isProviderActiveById ==========

    @Test
    void isProviderActiveById_withActiveProvider_returnsTrue() {
        // Given
        Long providerId = 1L;
        when(eblProviderDao.existsAndActive(providerId)).thenReturn(true);

        // When
        boolean result = uut.isProviderActiveById(providerId);

        // Then
        assertTrue(result);
    }

    @Test
    void isProviderActiveById_withInactiveProvider_returnsFalse() {
        // Given
        Long providerId = 1L;
        when(eblProviderDao.existsAndActive(providerId)).thenReturn(false);

        // When
        boolean result = uut.isProviderActiveById(providerId);

        // Then
        assertFalse(result);
    }

    @Test
    void isProviderActiveById_withNullId_returnsFalse() {
        // When
        boolean result = uut.isProviderActiveById(null);

        // Then
        assertFalse(result);
        verify(eblProviderDao, never()).existsAndActive(any());
    }

    @Test
    void isProviderActiveById_withZeroId_returnsFalse() {
        // When
        boolean result = uut.isProviderActiveById(0L);

        // Then
        assertFalse(result);
        verify(eblProviderDao, never()).existsAndActive(any());
    }

    @Test
    void isProviderActiveById_withNegativeId_returnsFalse() {
        // When
        boolean result = uut.isProviderActiveById(-1L);

        // Then
        assertFalse(result);
        verify(eblProviderDao, never()).existsAndActive(any());
    }

    // ========== Tests for validateEblProviderId ==========

    @Test
    void validateEblProviderId_withValidAndActiveProvider_doesNotThrow() {
        // Given
        Long providerId = 1L;
        when(eblProviderDao.existsAndActive(providerId)).thenReturn(true);

        // When/Then
        assertDoesNotThrow(() -> uut.validateEblProviderId(providerId));
    }

    @Test
    void validateEblProviderId_withNullId_throwsWebApplicationException() {
        // When/Then
        WebApplicationException exception = assertThrows(
                WebApplicationException.class,
                () -> uut.validateEblProviderId(null)
        );
        
        assertTrue(exception.getMessage().contains("Invalid"));
        assertEquals(400, exception.getResponse().getStatus());
    }

    @Test
    void validateEblProviderId_withZeroId_throwsWebApplicationException() {
        // When/Then
        WebApplicationException exception = assertThrows(
                WebApplicationException.class,
                () -> uut.validateEblProviderId(0L)
        );
        
        assertTrue(exception.getMessage().contains("Invalid"));
    }

    @Test
    void validateEblProviderId_withInactiveProvider_throwsWebApplicationException() {
        // Given
        Long providerId = 1L;
        when(eblProviderDao.existsAndActive(providerId)).thenReturn(false);

        // When/Then
        WebApplicationException exception = assertThrows(
                WebApplicationException.class,
                () -> uut.validateEblProviderId(providerId)
        );
        
        assertTrue(exception.getMessage().contains("not found or inactive"));
    }

    // ========== Tests for getCarrierConnectedEBLProviders ==========

    @Test
    void getCarrierConnectedEBLProviders_withValidCarrierId_returnsList() {
        // Given
        Long carrierId = 1L;
        List<EBLProvider> expected = Arrays.asList(testProvider);
        when(networkParticipantReadService.validateAndGetCarrierNetworkParticipant(carrierId)).thenReturn(Optional.empty());
        when(eblProviderDao.findCarrierConnectedEBLProviders(carrierId)).thenReturn(expected);

        // When
        List<EBLProvider> result = uut.getCarrierConnectedEBLProviders(carrierId);

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        verify(networkParticipantReadService, times(1)).validateAndGetCarrierNetworkParticipant(carrierId);
        verify(eblProviderDao, times(1)).findCarrierConnectedEBLProviders(carrierId);
    }

    @Test
    void getCarrierConnectedEBLProviders_withNoConnections_returnsEmptyList() {
        // Given
        Long carrierId = 1L;
        when(networkParticipantReadService.validateAndGetCarrierNetworkParticipant(carrierId)).thenReturn(Optional.empty());
        when(eblProviderDao.findCarrierConnectedEBLProviders(carrierId)).thenReturn(Collections.emptyList());

        // When
        List<EBLProvider> result = uut.getCarrierConnectedEBLProviders(carrierId);

        // Then
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @ParameterizedTest
    @ValueSource(longs = {1L, 10L, 100L})
    void getCarrierConnectedEBLProviders_withVariousIds_callsDependencies(Long carrierId) {
        // Given
        when(networkParticipantReadService.validateAndGetCarrierNetworkParticipant(carrierId)).thenReturn(Optional.empty());
        when(eblProviderDao.findCarrierConnectedEBLProviders(carrierId)).thenReturn(Collections.emptyList());

        // When
        List<EBLProvider> result = uut.getCarrierConnectedEBLProviders(carrierId);

        // Then
        assertNotNull(result);
        verify(networkParticipantReadService, times(1)).validateAndGetCarrierNetworkParticipant(carrierId);
    }
}
