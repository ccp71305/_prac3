package com.inttra.mercury.eblproviders.service;

import com.inttra.mercury.audittrail.service.AuditTrailService;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.eblproviders.model.EBLProvider;
import com.inttra.mercury.eblproviders.persistence.EBLProviderDao;
import com.inttra.mercury.networkparticipant.service.NetworkParticipantReadService;
import jakarta.ws.rs.WebApplicationException;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.RepeatedTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;

/**
 * Comprehensive unit test class for EBLProviderService.
 * 
 * Tests cover:
 * - Constructor validation
 * - All CRUD operations (Create, Read, Update, Delete)
 * - Activation/Deactivation operations
 * - Validation logic for provider name and code
 * - Edge cases and boundary conditions
 * - Error handling and exception scenarios
 * - Performance validation
 * - Thread safety and concurrent operations
 * - Audit trail integration
 */
@Slf4j
class EBLProviderServiceTest {

    private EBLProviderDao dao;
    private AuditTrailService auditService;
    private NetworkParticipantReadService networkParticipantReadService;
    private EBLProviderService service;

    @BeforeEach
    void setUp() {
        dao = mock(EBLProviderDao.class);
        auditService = mock(AuditTrailService.class);
        networkParticipantReadService = mock(NetworkParticipantReadService.class);
        service = new EBLProviderService(dao, auditService, networkParticipantReadService);
    }

    /**
     * Helper method to build provider objects
     */
    private EBLProvider provider(long id, String name, String code, boolean active) {
        return EBLProvider.builder().id(id).name(name).code(code).active(active).build();
    }

    /**
     * Helper method to create a valid InttraPrincipal
     */
    private InttraPrincipal createPrincipal(String id, String companyName) {
        InttraPrincipal principal = new InttraPrincipal();
        principal.setId(id);
        principal.setCompanyName(companyName);
        return principal;
    }

    // ========== Constructor Tests ==========

    @Test
    @DisplayName("Constructor creates service with all dependencies")
    void testConstructor() {
        log.debug("Testing constructor initialization");
        EBLProviderService testService = new EBLProviderService(dao, auditService, networkParticipantReadService);
        assertNotNull(testService);
    }

    // ========== getProvider Tests ==========

    @Test
    @DisplayName("getProvider returns provider when found")
    void testGetProviderSuccess() {
        EBLProvider provider = provider(1L, "TestProvider", "TP", true);
        when(dao.findById(1L)).thenReturn(Optional.of(provider));

        EBLProvider result = service.getProvider(1L);

        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals("TestProvider", result.getName());
        assertEquals("TP", result.getCode());
        assertTrue(result.getActive());
        verify(dao).findById(1L);
    }

    @Test
    @DisplayName("getProvider throws WebApplicationException when not found")
    void testGetProviderNotFound() {
        when(dao.findById(1L)).thenReturn(Optional.empty());

        WebApplicationException ex = assertThrows(WebApplicationException.class,
                () -> service.getProvider(1L));

        assertTrue(ex.getMessage().contains("not found"));
        assertEquals(404, ex.getResponse().getStatus());
        verify(dao).findById(1L);
    }

    @Test
    @DisplayName("getProvider handles null ID gracefully")
    void testGetProviderWithNullId() {
        when(dao.findById(null)).thenReturn(Optional.empty());

        assertThrows(WebApplicationException.class, () -> service.getProvider(null));
    }

    // ========== createProvider Tests ==========

    @Test
    @DisplayName("createProvider creates provider successfully with valid inputs")
    void testCreateProviderSuccess() {
        when(dao.findByNameAndCode("TestProvider", "TESTPROVIDER")).thenReturn(Optional.empty());
        when(dao.insert(any())).thenAnswer(inv -> {
            EBLProvider p = inv.getArgument(0);
            p.setId(55L);
            return 1;
        });
        when(dao.findById(55L)).thenReturn(Optional.of(provider(55L, "TestProvider", "TESTPROVIDER", true)));

        InttraPrincipal principal = createPrincipal("1", "TestCompany");
        EBLProvider created = service.createProvider(principal, "TestProvider", "testprovider");

        assertEquals(55L, created.getId());
        assertEquals("TestProvider", created.getName());
        assertEquals("TESTPROVIDER", created.getCode());
        assertTrue(created.getActive());
        verify(dao).insert(any());
        verify(auditService).addAuditTrails(any());
    }

    @Test
    @DisplayName("createProvider normalizes code to uppercase")
    void testCreateProviderCodeNormalization() {
        when(dao.findByNameAndCode("Test", "LOWERCASE")).thenReturn(Optional.empty());
        when(dao.insert(any())).thenAnswer(inv -> {
            EBLProvider p = inv.getArgument(0);
            assertEquals("LOWERCASE", p.getCode());
            p.setId(1L);
            return 1;
        });
        when(dao.findById(1L)).thenReturn(Optional.of(provider(1L, "Test", "LOWERCASE", true)));

        service.createProvider(null, "Test", "lowercase");
        verify(dao).insert(any());
    }

    @Test
    @DisplayName("createProvider trims whitespace from name and code")
    void testCreateProviderTrimsWhitespace() {
        when(dao.findByNameAndCode("Test", "CODE")).thenReturn(Optional.empty());
        when(dao.insert(any())).thenAnswer(inv -> {
            EBLProvider p = inv.getArgument(0);
            assertEquals("Test", p.getName());
            assertEquals("CODE", p.getCode());
            p.setId(1L);
            return 1;
        });
        when(dao.findById(1L)).thenReturn(Optional.of(provider(1L, "Test", "CODE", true)));

        service.createProvider(null, "  Test  ", "  code  ");
        verify(dao).insert(any());
    }

    @Test
    @DisplayName("createProvider throws when provider name is null")
    void testCreateProviderNullName() {
        WebApplicationException ex = assertThrows(WebApplicationException.class,
                () -> service.createProvider(null, null, "CODE"));

        assertTrue(ex.getMessage().contains("cannot be empty"));
        assertEquals(400, ex.getResponse().getStatus());
    }

    @Test
    @DisplayName("createProvider throws when provider name is empty")
    void testCreateProviderEmptyName() {
        WebApplicationException ex = assertThrows(WebApplicationException.class,
                () -> service.createProvider(null, "", "CODE"));

        assertTrue(ex.getMessage().contains("cannot be empty"));
        assertEquals(400, ex.getResponse().getStatus());
    }

    @Test
    @DisplayName("createProvider throws when provider name is only whitespace")
    void testCreateProviderWhitespaceName() {
        WebApplicationException ex = assertThrows(WebApplicationException.class,
                () -> service.createProvider(null, "   ", "CODE"));

        assertTrue(ex.getMessage().contains("cannot be empty"));
        assertEquals(400, ex.getResponse().getStatus());
    }

    @Test
    @DisplayName("createProvider throws when provider name exceeds 128 characters")
    void testCreateProviderNameTooLong() {
        String longName = String.join("", Collections.nCopies(130, "a"));

        WebApplicationException ex = assertThrows(WebApplicationException.class,
                () -> service.createProvider(null, longName, "CODE"));

        assertTrue(ex.getMessage().contains("cannot exceed 128 characters"));
        assertEquals(400, ex.getResponse().getStatus());
    }

    @Test
    @DisplayName("createProvider accepts provider name at boundary (128 characters)")
    void testCreateProviderNameBoundary() {
        String boundaryName = String.join("", Collections.nCopies(128, "a"));
        when(dao.findByNameAndCode(boundaryName, "CODE")).thenReturn(Optional.empty());
        when(dao.insert(any())).thenAnswer(inv -> {
            EBLProvider p = inv.getArgument(0);
            p.setId(1L);
            return 1;
        });
        when(dao.findById(1L)).thenReturn(Optional.of(provider(1L, boundaryName, "CODE", true)));

        EBLProvider result = service.createProvider(null, boundaryName, "CODE");
        assertNotNull(result);
    }

    @Test
    @DisplayName("createProvider throws when provider code is null")
    void testCreateProviderNullCode() {
        WebApplicationException ex = assertThrows(WebApplicationException.class,
                () -> service.createProvider(null, "Test", null));

        assertTrue(ex.getMessage().contains("cannot be empty"));
        assertEquals(400, ex.getResponse().getStatus());
    }

    @Test
    @DisplayName("createProvider throws when provider code is empty")
    void testCreateProviderEmptyCode() {
        WebApplicationException ex = assertThrows(WebApplicationException.class,
                () -> service.createProvider(null, "Test", ""));

        assertTrue(ex.getMessage().contains("cannot be empty"));
        assertEquals(400, ex.getResponse().getStatus());
    }

    @Test
    @DisplayName("createProvider throws when provider code is only whitespace")
    void testCreateProviderWhitespaceCode() {
        WebApplicationException ex = assertThrows(WebApplicationException.class,
                () -> service.createProvider(null, "Test", "   "));

        assertTrue(ex.getMessage().contains("cannot be empty"));
        assertEquals(400, ex.getResponse().getStatus());
    }

    @Test
    @DisplayName("createProvider throws when provider code exceeds 64 characters")
    void testCreateProviderCodeTooLong() {
        String longCode = String.join("", Collections.nCopies(65, "a"));

        WebApplicationException ex = assertThrows(WebApplicationException.class,
                () -> service.createProvider(null, "Test", longCode));

        assertTrue(ex.getMessage().contains("cannot exceed 64 characters"));
        assertEquals(400, ex.getResponse().getStatus());
    }

    @Test
    @DisplayName("createProvider accepts provider code at boundary (64 characters)")
    void testCreateProviderCodeBoundary() {
        String boundaryCode = String.join("", Collections.nCopies(64, "a"));
        when(dao.findByNameAndCode("Test", boundaryCode.toUpperCase())).thenReturn(Optional.empty());
        when(dao.insert(any())).thenAnswer(inv -> {
            EBLProvider p = inv.getArgument(0);
            p.setId(1L);
            return 1;
        });
        when(dao.findById(1L)).thenReturn(Optional.of(provider(1L, "Test", boundaryCode.toUpperCase(), true)));

        EBLProvider result = service.createProvider(null, "Test", boundaryCode);
        assertNotNull(result);
    }

    @Test
    @DisplayName("createProvider throws when code contains special characters")
    void testCreateProviderCodeInvalidCharacters() {
        WebApplicationException ex = assertThrows(WebApplicationException.class,
                () -> service.createProvider(null, "Test", "CODE@123"));

        assertTrue(ex.getMessage().contains("can only contain"));
        assertEquals(400, ex.getResponse().getStatus());
    }

    @Test
    @DisplayName("createProvider accepts code with alphanumeric and underscore")
    void testCreateProviderCodeValidCharacters() {
        when(dao.findByNameAndCode("Test", "CODE_123")).thenReturn(Optional.empty());
        when(dao.insert(any())).thenAnswer(inv -> {
            EBLProvider p = inv.getArgument(0);
            p.setId(1L);
            return 1;
        });
        when(dao.findById(1L)).thenReturn(Optional.of(provider(1L, "Test", "CODE_123", true)));

        EBLProvider result = service.createProvider(null, "Test", "code_123");
        assertNotNull(result);
        assertEquals("CODE_123", result.getCode());
    }

    @Test
    @DisplayName("createProvider throws when duplicate provider exists")
    void testCreateProviderDuplicate() {
        when(dao.findByNameAndCode("Test", "CODE")).thenReturn(Optional.of(provider(1L, "Test", "CODE", true)));

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> service.createProvider(null, "Test", "code"));

        assertTrue(ex.getMessage().contains("already exists"));
    }

    @Test
    @DisplayName("createProvider throws when DAO insert fails")
    void testCreateProviderInsertFails() {
        when(dao.findByNameAndCode("Test", "CODE")).thenReturn(Optional.empty());
        when(dao.insert(any())).thenReturn(0);

        WebApplicationException ex = assertThrows(WebApplicationException.class,
                () -> service.createProvider(null, "Test", "CODE"));

        assertTrue(ex.getMessage().contains("Failed to create"));
        assertEquals(500, ex.getResponse().getStatus());
    }

    @Test
    @DisplayName("createProvider does not call audit service when principal is null")
    void testCreateProviderNoPrincipalNoAudit() {
        when(dao.findByNameAndCode("Test", "CODE")).thenReturn(Optional.empty());
        when(dao.insert(any())).thenAnswer(inv -> {
            EBLProvider p = inv.getArgument(0);
            p.setId(1L);
            return 1;
        });
        when(dao.findById(1L)).thenReturn(Optional.of(provider(1L, "Test", "CODE", true)));

        service.createProvider(null, "Test", "CODE");

        verify(auditService, never()).addAuditTrails(any());
    }

    // ========== updateProvider Tests ==========

    @Test
    @DisplayName("updateProvider updates provider successfully")
    void testUpdateProviderSuccess() {
        EBLProvider existing = provider(1L, "OldName", "OLDCODE", true);
        EBLProvider updated = provider(1L, "NewName", "NEWCODE", true);

        when(dao.findById(1L)).thenReturn(Optional.of(existing)).thenReturn(Optional.of(updated));
        when(dao.update(any())).thenReturn(1);

        InttraPrincipal principal = createPrincipal("1", "TestCompany");
        EBLProvider result = service.updateProvider(principal, updated);

        assertEquals(1L, result.getId());
        assertEquals("NewName", result.getName());
        assertEquals("NEWCODE", result.getCode());
        verify(dao).update(any());
        verify(auditService, atLeastOnce()).addAuditTrails(any());
    }

    @Test
    @DisplayName("updateProvider throws when provider ID is null")
    void testUpdateProviderNullId() {
        EBLProvider provider = EBLProvider.builder()
                .id(null)
                .name("Test")
                .code("CODE")
                .active(true)
                .build();

        WebApplicationException ex = assertThrows(WebApplicationException.class,
                () -> service.updateProvider(null, provider));

        assertTrue(ex.getMessage().contains("ID is required"));
        assertEquals(400, ex.getResponse().getStatus());
    }

    @Test
    @DisplayName("updateProvider throws when provider not found")
    void testUpdateProviderNotFound() {
        EBLProvider provider = provider(999L, "Test", "CODE", true);
        when(dao.findById(999L)).thenReturn(Optional.empty());

        assertThrows(WebApplicationException.class, () -> service.updateProvider(null, provider));
    }

    @Test
    @DisplayName("updateProvider validates and normalizes name and code")
    void testUpdateProviderNormalization() {
        EBLProvider existing = provider(1L, "Old", "OLD", true);
        EBLProvider toUpdate = provider(1L, "  New  ", "  new  ", true);

        when(dao.findById(1L)).thenReturn(Optional.of(existing));
        when(dao.update(any())).thenAnswer(inv -> {
            EBLProvider p = inv.getArgument(0);
            assertEquals("New", p.getName());
            assertEquals("NEW", p.getCode());
            return 1;
        });
        when(dao.findById(1L)).thenReturn(Optional.of(provider(1L, "New", "NEW", true)));

        service.updateProvider(null, toUpdate);
        verify(dao).update(any());
    }

    @Test
    @DisplayName("updateProvider throws when DAO update fails")
    void testUpdateProviderUpdateFails() {
        EBLProvider existing = provider(1L, "Test", "CODE", true);
        EBLProvider updated = provider(1L, "New", "NEW", true);

        when(dao.findById(1L)).thenReturn(Optional.of(existing));
        when(dao.update(any())).thenReturn(0);

        WebApplicationException ex = assertThrows(WebApplicationException.class,
                () -> service.updateProvider(null, updated));

        assertTrue(ex.getMessage().contains("Failed to update"));
        assertEquals(500, ex.getResponse().getStatus());
    }

    // ========== deleteProvider Tests ==========

    @Test
    @DisplayName("deleteProvider deletes provider successfully")
    void testDeleteProviderSuccess() {
        EBLProvider existing = provider(1L, "Test", "CODE", true);
        when(dao.findById(1L)).thenReturn(Optional.of(existing));
        when(dao.deleteById(1L)).thenReturn(1);

        InttraPrincipal principal = createPrincipal("1", "TestCompany");
        assertDoesNotThrow(() -> service.deleteProvider(principal, 1L));

        verify(dao).deleteById(1L);
        verify(auditService, atLeastOnce()).addAuditTrails(any());
    }

    @Test
    @DisplayName("deleteProvider throws when provider not found")
    void testDeleteProviderNotFound() {
        when(dao.findById(999L)).thenReturn(Optional.empty());

        assertThrows(WebApplicationException.class, () -> service.deleteProvider(null, 999L));
    }

    @Test
    @DisplayName("deleteProvider throws when DAO delete fails")
    void testDeleteProviderDeleteFails() {
        EBLProvider existing = provider(1L, "Test", "CODE", true);
        when(dao.findById(1L)).thenReturn(Optional.of(existing));
        when(dao.deleteById(1L)).thenReturn(0);

        WebApplicationException ex = assertThrows(WebApplicationException.class,
                () -> service.deleteProvider(null, 1L));

        assertTrue(ex.getMessage().contains("Failed to delete"));
        assertEquals(500, ex.getResponse().getStatus());
    }

    // ========== activateProvider Tests ==========

    @Test
    @DisplayName("activateProvider activates inactive provider successfully")
    void testActivateProviderSuccess() {
        EBLProvider inactive = provider(1L, "Test", "CODE", false);
        EBLProvider active = provider(1L, "Test", "CODE", true);

        when(dao.findById(1L)).thenReturn(Optional.of(inactive)).thenReturn(Optional.of(active));
        when(dao.activate(1L)).thenReturn(1);

        InttraPrincipal principal = createPrincipal("1", "TestCompany");
        EBLProvider result = service.activateProvider(principal, 1L);

        assertTrue(result.getActive());
        verify(dao).activate(1L);
        verify(auditService, atLeastOnce()).addAuditTrails(any());
    }

    @Test
    @DisplayName("activateProvider returns early when already active")
    void testActivateProviderAlreadyActive() {
        EBLProvider active = provider(2L, "Test", "CODE", true);
        when(dao.findById(2L)).thenReturn(Optional.of(active));

        EBLProvider result = service.activateProvider(null, 2L);

        assertSame(active, result);
        verify(dao, never()).activate(anyLong());
    }

    @Test
    @DisplayName("activateProvider throws when provider not found")
    void testActivateProviderNotFound() {
        when(dao.findById(999L)).thenReturn(Optional.empty());

        assertThrows(WebApplicationException.class, () -> service.activateProvider(null, 999L));
    }

    @Test
    @DisplayName("activateProvider throws when DAO activate fails")
    void testActivateProviderActivateFails() {
        EBLProvider inactive = provider(1L, "Test", "CODE", false);
        when(dao.findById(1L)).thenReturn(Optional.of(inactive));
        when(dao.activate(1L)).thenReturn(0);

        WebApplicationException ex = assertThrows(WebApplicationException.class,
                () -> service.activateProvider(null, 1L));

        assertTrue(ex.getMessage().contains("Failed to activate"));
        assertEquals(500, ex.getResponse().getStatus());
    }

    // ========== deactivateProvider Tests ==========

    @Test
    @DisplayName("deactivateProvider deactivates active provider successfully")
    void testDeactivateProviderSuccess() {
        EBLProvider active = provider(1L, "Test", "CODE", true);
        EBLProvider inactive = provider(1L, "Test", "CODE", false);

        when(dao.findById(1L)).thenReturn(Optional.of(active)).thenReturn(Optional.of(inactive));
        when(dao.deactivate(1L)).thenReturn(1);

        InttraPrincipal principal = createPrincipal("1", "TestCompany");
        EBLProvider result = service.deactivateProvider(principal, 1L);

        assertFalse(result.getActive());
        verify(dao).deactivate(1L);
        verify(auditService, atLeastOnce()).addAuditTrails(any());
    }

    @Test
    @DisplayName("deactivateProvider returns early when already inactive")
    void testDeactivateProviderAlreadyInactive() {
        EBLProvider inactive = provider(2L, "Test", "CODE", false);
        when(dao.findById(2L)).thenReturn(Optional.of(inactive));

        EBLProvider result = service.deactivateProvider(null, 2L);

        assertSame(inactive, result);
        verify(dao, never()).deactivate(anyLong());
    }

    @Test
    @DisplayName("deactivateProvider throws when provider not found")
    void testDeactivateProviderNotFound() {
        when(dao.findById(999L)).thenReturn(Optional.empty());

        assertThrows(WebApplicationException.class, () -> service.deactivateProvider(null, 999L));
    }

    @Test
    @DisplayName("deactivateProvider throws when DAO deactivate fails")
    void testDeactivateProviderDeactivateFails() {
        EBLProvider active = provider(1L, "Test", "CODE", true);
        when(dao.findById(1L)).thenReturn(Optional.of(active));
        when(dao.deactivate(1L)).thenReturn(0);

        WebApplicationException ex = assertThrows(WebApplicationException.class,
                () -> service.deactivateProvider(null, 1L));

        assertTrue(ex.getMessage().contains("Failed to deactivate"));
        assertEquals(500, ex.getResponse().getStatus());
    }

    // ========== getActiveProviders Tests ==========

    // ========== getCarrierConnectedEBLProviders Tests ==========

    @Test
    @DisplayName("getCarrierConnectedEBLProviders returns providers for valid carrierNetworkParticipantId")
    void testGetCarrierConnectedEBLProvidersValid() {
        log.debug("Testing getCarrierConnectedEBLProviders with valid carrier ID");
        Long carrierId = 123L;
        List<EBLProvider> providers = Arrays.asList(
                provider(1L, "WaveBL", "WL", true),
                provider(2L, "IQAX", "IQ", true));
        when(networkParticipantReadService.validateAndGetCarrierNetworkParticipant(carrierId))
                .thenReturn(Optional.empty());
        when(dao.findCarrierConnectedEBLProviders(carrierId)).thenReturn(providers);

        List<EBLProvider> result = service.getCarrierConnectedEBLProviders(carrierId);

        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals("WaveBL", result.get(0).getName());
        assertEquals("IQAX", result.get(1).getName());
        verify(networkParticipantReadService, times(1)).validateAndGetCarrierNetworkParticipant(carrierId);
        verify(dao, times(1)).findCarrierConnectedEBLProviders(carrierId);
    }

    @Test
    @DisplayName("getCarrierConnectedEBLProviders throws exception when validation fails")
    void testGetCarrierConnectedEBLProvidersValidationFails() {
        log.debug("Testing getCarrierConnectedEBLProviders with validation failure");
        Long carrierId = 999L;
        doThrow(new WebApplicationException("Invalid carrier", 400))
                .when(networkParticipantReadService).validateAndGetCarrierNetworkParticipant(carrierId);

        WebApplicationException ex = assertThrows(WebApplicationException.class,
                () -> service.getCarrierConnectedEBLProviders(carrierId));

        assertEquals(400, ex.getResponse().getStatus());
        assertTrue(ex.getMessage().contains("Invalid carrier"));
        verify(dao, never()).findCarrierConnectedEBLProviders(anyLong());
    }

    @Test
    @DisplayName("getCarrierConnectedEBLProviders returns empty list if no providers found")
    void testGetCarrierConnectedEBLProvidersEmpty() {
        log.debug("Testing getCarrierConnectedEBLProviders with empty result");
        Long carrierId = 100L;
        when(networkParticipantReadService.validateAndGetCarrierNetworkParticipant(carrierId))
                .thenReturn(Optional.empty());
        when(dao.findCarrierConnectedEBLProviders(carrierId)).thenReturn(Collections.emptyList());

        List<EBLProvider> result = service.getCarrierConnectedEBLProviders(carrierId);

        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(networkParticipantReadService, times(1)).validateAndGetCarrierNetworkParticipant(carrierId);
        verify(dao, times(1)).findCarrierConnectedEBLProviders(carrierId);
    }

    @Test
    @DisplayName("getActiveProviders returns all active providers")
    void testGetActiveProvidersSuccess() {
        List<EBLProvider> providers = Arrays.asList(
                provider(1L, "Provider1", "P1", true),
                provider(2L, "Provider2", "P2", true));

        when(dao.findAllActive()).thenReturn(providers);

        List<EBLProvider> result = service.getActiveProviders();

        assertNotNull(result);
        assertEquals(2, result.size());
        verify(dao).findAllActive();
    }

    @Test
    @DisplayName("getActiveProviders returns empty list when no active providers")
    void testGetActiveProvidersEmpty() {
        when(dao.findAllActive()).thenReturn(Collections.emptyList());

        List<EBLProvider> result = service.getActiveProviders();

        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    // ========== getAllProviders Tests ==========

    @Test
    @DisplayName("getAllProviders returns all providers")
    void testGetAllProvidersSuccess() {
        List<EBLProvider> providers = Arrays.asList(
                provider(1L, "Provider1", "P1", true),
                provider(2L, "Provider2", "P2", false));

        when(dao.findAll()).thenReturn(providers);

        List<EBLProvider> result = service.getAllProviders();

        assertNotNull(result);
        assertEquals(2, result.size());
        verify(dao).findAll();
    }

    @Test
    @DisplayName("getAllProviders returns empty list when no providers")
    void testGetAllProvidersEmpty() {
        when(dao.findAll()).thenReturn(Collections.emptyList());

        List<EBLProvider> result = service.getAllProviders();

        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    // ========== isProviderActiveById Tests ==========

    @Test
    @DisplayName("isProviderActiveById returns true when provider exists and is active")
    void testIsProviderActiveByIdTrue() {
        when(dao.existsAndActive(1L)).thenReturn(true);

        boolean result = service.isProviderActiveById(1L);

        assertTrue(result);
        verify(dao).existsAndActive(1L);
    }

    @Test
    @DisplayName("isProviderActiveById returns false when provider does not exist")
    void testIsProviderActiveByIdFalse() {
        when(dao.existsAndActive(999L)).thenReturn(false);

        boolean result = service.isProviderActiveById(999L);

        assertFalse(result);
    }

    @Test
    @DisplayName("isProviderActiveById returns false when provider ID is null")
    void testIsProviderActiveByIdNull() {
        boolean result = service.isProviderActiveById(null);

        assertFalse(result);
        verify(dao, never()).existsAndActive(anyLong());
    }

    @Test
    @DisplayName("isProviderActiveById returns false when provider ID is zero")
    void testIsProviderActiveByIdZero() {
        boolean result = service.isProviderActiveById(0L);

        assertFalse(result);
        verify(dao, never()).existsAndActive(anyLong());
    }

    @Test
    @DisplayName("isProviderActiveById returns false when provider ID is negative")
    void testIsProviderActiveByIdNegative() {
        boolean result = service.isProviderActiveById(-1L);

        assertFalse(result);
        verify(dao, never()).existsAndActive(anyLong());
    }

    // ========== validateEblProviderId Tests ==========

    @Test
    @DisplayName("validateEblProviderId succeeds when provider is active")
    void testValidateEblProviderIdSuccess() {
        when(dao.existsAndActive(1L)).thenReturn(true);

        assertDoesNotThrow(() -> service.validateEblProviderId(1L));
        verify(dao).existsAndActive(1L);
    }

    @Test
    @DisplayName("validateEblProviderId throws when provider ID is null")
    void testValidateEblProviderIdNull() {
        WebApplicationException ex = assertThrows(WebApplicationException.class,
                () -> service.validateEblProviderId(null));

        assertTrue(ex.getMessage().contains("Invalid"));
        assertEquals(400, ex.getResponse().getStatus());
    }

    @Test
    @DisplayName("validateEblProviderId throws when provider ID is zero")
    void testValidateEblProviderIdZero() {
        WebApplicationException ex = assertThrows(WebApplicationException.class,
                () -> service.validateEblProviderId(0L));

        assertTrue(ex.getMessage().contains("Invalid"));
        assertEquals(400, ex.getResponse().getStatus());
    }

    @Test
    @DisplayName("validateEblProviderId throws when provider ID is negative")
    void testValidateEblProviderIdNegative() {
        WebApplicationException ex = assertThrows(WebApplicationException.class,
                () -> service.validateEblProviderId(-1L));

        assertTrue(ex.getMessage().contains("Invalid"));
        assertEquals(400, ex.getResponse().getStatus());
    }

    @Test
    @DisplayName("validateEblProviderId throws when provider not found or inactive")
    void testValidateEblProviderIdNotFound() {
        when(dao.existsAndActive(999L)).thenReturn(false);

        WebApplicationException ex = assertThrows(WebApplicationException.class,
                () -> service.validateEblProviderId(999L));

        assertTrue(ex.getMessage().contains("not found or inactive"));
        assertEquals(400, ex.getResponse().getStatus());
    }

    // ========== Performance Tests ==========

    @RepeatedTest(5)
    @DisplayName("Performance test: 1000 provider retrievals")
    @Timeout(value = 5, unit = TimeUnit.SECONDS)
    void testPerformanceGetProvider() {
        long startTime = System.currentTimeMillis();
        final int iterations = 1000;
        log.info("Starting performance test with {} iterations", iterations);

        when(dao.findById(anyLong())).thenAnswer(inv -> {
            Long id = inv.getArgument(0);
            return Optional.of(provider(id, "Provider" + id, "P" + id, true));
        });

        for (int i = 0; i < iterations; i++) {
            service.getProvider((long) (i + 1));
        }

        long duration = System.currentTimeMillis() - startTime;
        log.info("{} provider retrievals completed in {} ms", iterations, duration);
        assertTrue(duration < 5000);
    }

    @RepeatedTest(5)
    @DisplayName("Performance test: 1000 create operations")
    @Timeout(value = 5, unit = TimeUnit.SECONDS)
    void testPerformanceCreateOperations() {
        long startTime = System.currentTimeMillis();
        final int iterations = 1000;
        log.info("Starting performance test with {} create operations", iterations);

        when(dao.findByNameAndCode(anyString(), anyString())).thenReturn(Optional.empty());
        when(dao.insert(any())).thenAnswer(inv -> {
            EBLProvider p = inv.getArgument(0);
            p.setId((long) iterations);
            return 1;
        });
        when(dao.findById(anyLong())).thenAnswer(inv -> {
            Long id = inv.getArgument(0);
            return Optional.of(provider(id, "Provider" + id, "P" + id, true));
        });

        for (int i = 0; i < iterations; i++) {
            service.createProvider(null, "Provider" + i, "P" + i);
        }

        long duration = System.currentTimeMillis() - startTime;
        log.info("{} create operations completed in {} ms", iterations, duration);
        assertTrue(duration < 5000);
        verify(dao, times(iterations)).insert(any());
    }

    // ========== Thread Safety Tests ==========

    @Test
    @DisplayName("Thread safety test: concurrent validate/activate operations with 15 threads")
    @Timeout(value = 5, unit = TimeUnit.SECONDS)
    void testThreadSafetyConcurrentValidateActivate() throws InterruptedException {
        final int threadCount = 15;
        Thread[] threads = new Thread[threadCount];
        CountDownLatch latch = new CountDownLatch(threadCount);
        AtomicInteger successes = new AtomicInteger();

        log.info("Starting thread safety test with {} threads", threadCount);

        when(dao.findById(anyLong())).thenAnswer(inv -> {
            Long id = inv.getArgument(0);
            return Optional.of(provider(id, "Provider" + id, "P" + id, id % 2 == 0));
        });
        when(dao.existsAndActive(anyLong())).thenReturn(true);
        when(dao.activate(anyLong())).thenReturn(1);

        for (int i = 0; i < threadCount; i++) {
            final long id = i + 1;
            threads[i] = new Thread(() -> {
                try {
                    service.validateEblProviderId(id);
                    service.activateProvider(null, id);
                    successes.incrementAndGet();
                } catch (Exception e) {
                    log.error("Thread {} failed with error: {}", id, e.getMessage());
                } finally {
                    latch.countDown();
                }
            });
            threads[i].start();
        }

        for (Thread thread : threads) {
            thread.join();
        }

        assertTrue(latch.await(5, TimeUnit.SECONDS));
        assertEquals(threadCount, successes.get());
    }

    @Test
    @DisplayName("Thread safety test: concurrent create operations with 15 threads")
    @Timeout(value = 5, unit = TimeUnit.SECONDS)
    void testThreadSafetyConcurrentCreateOperations() throws InterruptedException {
        final int threadCount = 15;
        Thread[] threads = new Thread[threadCount];
        CountDownLatch latch = new CountDownLatch(threadCount);
        AtomicInteger successes = new AtomicInteger();

        log.info("Starting thread safety test for concurrent creates with {} threads", threadCount);

        when(dao.findByNameAndCode(anyString(), anyString())).thenReturn(Optional.empty());
        when(dao.insert(any())).thenAnswer(inv -> {
            EBLProvider p = inv.getArgument(0);
            p.setId(System.currentTimeMillis());
            return 1;
        });
        when(dao.findById(anyLong())).thenAnswer(inv -> {
            Long id = inv.getArgument(0);
            return Optional.of(provider(id, "Provider" + id, "P" + id, true));
        });

        for (int i = 0; i < threadCount; i++) {
            final int threadId = i;
            threads[i] = new Thread(() -> {
                try {
                    service.createProvider(null, "Provider" + threadId, "P" + threadId);
                    successes.incrementAndGet();
                } catch (Exception e) {
                    log.error("Create thread {} failed with error: {}", threadId, e.getMessage());
                } finally {
                    latch.countDown();
                }
            });
            threads[i].start();
        }

        for (Thread thread : threads) {
            thread.join();
        }

        assertTrue(latch.await(5, TimeUnit.SECONDS));
        assertEquals(threadCount, successes.get());
    }

    // ========== Edge Case Tests ==========

    @Test
    @DisplayName("Edge case: Single character provider name and code")
    void testEdgeCaseSingleCharacter() {
        when(dao.findByNameAndCode("A", "B")).thenReturn(Optional.empty());
        when(dao.insert(any())).thenAnswer(inv -> {
            EBLProvider p = inv.getArgument(0);
            p.setId(1L);
            return 1;
        });
        when(dao.findById(1L)).thenReturn(Optional.of(provider(1L, "A", "B", true)));

        EBLProvider result = service.createProvider(null, "A", "b");

        assertNotNull(result);
        assertEquals("A", result.getName());
        assertEquals("B", result.getCode());
    }

    @Test
    @DisplayName("Edge case: Provider code with mixed alphanumeric and underscore")
    void testEdgeCaseAlphanumericUnderscore() {
        when(dao.findByNameAndCode("Test", "CODE_123_ABC")).thenReturn(Optional.empty());
        when(dao.insert(any())).thenAnswer(inv -> {
            EBLProvider p = inv.getArgument(0);
            p.setId(1L);
            return 1;
        });
        when(dao.findById(1L)).thenReturn(Optional.of(provider(1L, "Test", "CODE_123_ABC", true)));

        EBLProvider result = service.createProvider(null, "Test", "code_123_abc");

        assertEquals("CODE_123_ABC", result.getCode());
    }

    @Test
    @DisplayName("Edge case: Multiple consecutive operations on same provider")
    void testEdgeCaseMultipleOperationsSameProvider() {
        EBLProvider provider = provider(1L, "Test", "CODE", false);

        when(dao.findById(1L)).thenReturn(Optional.of(provider));
        when(dao.activate(1L)).thenReturn(1);
        when(dao.deactivate(1L)).thenReturn(1);

        // Get provider
        EBLProvider retrieved = service.getProvider(1L);
        assertNotNull(retrieved);

        // Activate
        provider.setActive(true);
        service.activateProvider(null, 1L);

        // Deactivate
        provider.setActive(false);
        service.deactivateProvider(null, 1L);

        // Verify sequence
        verify(dao, times(3)).findById(1L);
    }

    @Test
    @DisplayName("Edge case: Create provider with numeric-only code")
    void testEdgeCaseNumericCode() {
        when(dao.findByNameAndCode("Test", "123456")).thenReturn(Optional.empty());
        when(dao.insert(any())).thenAnswer(inv -> {
            EBLProvider p = inv.getArgument(0);
            p.setId(1L);
            return 1;
        });
        when(dao.findById(1L)).thenReturn(Optional.of(provider(1L, "Test", "123456", true)));

        EBLProvider result = service.createProvider(null, "Test", "123456");

        assertEquals("123456", result.getCode());
    }
}
