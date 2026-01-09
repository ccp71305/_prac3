package com.inttra.mercury.eblproviders.service;

import com.inttra.mercury.audittrail.service.AuditTrailService;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.eblproviders.model.CarrierEblProvider;
import com.inttra.mercury.eblproviders.model.CarrierEblProviderConnection;
import com.inttra.mercury.eblproviders.model.CarrierEblProviderInfo;
import com.inttra.mercury.eblproviders.model.EBLProviderInfo;
import com.inttra.mercury.eblproviders.persistence.CarrierEBLProviderConnectionDao;
import com.inttra.mercury.networkparticipant.model.NetworkParticipant;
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
 * Comprehensive unit test class for CarrierEBLProviderConnectionService.
 * 
 * Tests cover:
 * - Constructor validation
 * - All CRUD operations (Create, Read, Update, Delete)
 * - Activation/Deactivation operations
 * - Validation logic for carrier network participants and EBL providers
 * - Edge cases and boundary conditions
 * - Error handling and exception scenarios
 * - Performance validation
 * - Thread safety and concurrent operations
 * - Audit trail integration
 */
@Slf4j
class CarrierEBLProviderConnectionServiceTest {

    private CarrierEBLProviderConnectionDao dao;
    private EBLProviderService providerService;
    private NetworkParticipantReadService networkService;
    private AuditTrailService auditService;
    private CarrierEBLProviderConnectionService service;

    @BeforeEach
    void setUp() {
        dao = mock(CarrierEBLProviderConnectionDao.class);
        providerService = mock(EBLProviderService.class);
        networkService = mock(NetworkParticipantReadService.class);
        auditService = mock(AuditTrailService.class);
        service = new CarrierEBLProviderConnectionService(dao, providerService, networkService, auditService);
    }

    /**
     * Helper method to build connection objects
     */
    private CarrierEblProviderConnection build(long id, long carrierId, long providerId, boolean active) {
        return CarrierEblProviderConnection.builder()
                .id(id)
                .carrierNetworkParticipantId(carrierId)
                .eblProviderId(providerId)
                .active(active)
                .build();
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
        CarrierEBLProviderConnectionService testService = new CarrierEBLProviderConnectionService(
                dao, providerService, networkService, auditService);
        assertNotNull(testService);
    }

    // ========== getConnection Tests ==========

    @Test
    @DisplayName("getConnection returns connection when found")
    void testGetConnectionSuccess() {
        CarrierEblProviderConnection connection = build(1L, 10L, 20L, true);
        when(dao.findById(1L)).thenReturn(Optional.of(connection));

        CarrierEblProviderConnection result = service.getConnection(1L);

        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals(10L, result.getCarrierNetworkParticipantId());
        assertEquals(20L, result.getEblProviderId());
        assertTrue(result.getActive());
        verify(dao).findById(1L);
    }

    @Test
    @DisplayName("getConnection throws WebApplicationException when not found")
    void testGetConnectionNotFound() {
        when(dao.findById(1L)).thenReturn(Optional.empty());

        WebApplicationException ex = assertThrows(WebApplicationException.class,
                () -> service.getConnection(1L));

        assertTrue(ex.getMessage().contains("not found"));
        assertEquals(404, ex.getResponse().getStatus());
        verify(dao).findById(1L);
    }

    @Test
    @DisplayName("getConnection handles null ID gracefully")
    void testGetConnectionWithNullId() {
        when(dao.findById(null)).thenReturn(Optional.empty());

        assertThrows(WebApplicationException.class, () -> service.getConnection(null));
    }

    // ========== createConnection Tests ==========

    @Test
    @DisplayName("createConnection creates connection successfully with valid inputs")
    void testCreateConnectionSuccess() {
        NetworkParticipant np = mock(NetworkParticipant.class);
        when(np.hasCarrierFunctions()).thenReturn(true);
        when(networkService.validateAndGetCarrierNetworkParticipant(10L)).thenReturn(Optional.of(np));
        doNothing().when(providerService).validateEblProviderId(20L);

        CarrierEblProviderConnection created = build(100L, 10L, 20L, true);
        when(dao.insert(any())).thenAnswer(inv -> {
            CarrierEblProviderConnection c = inv.getArgument(0);
            c.setId(100L);
            return 1;
        });
        when(dao.findById(100L)).thenReturn(Optional.of(created));

        InttraPrincipal principal = createPrincipal("1", "TestCompany");
        CarrierEblProviderConnection result = service.createConnection(principal, 10L, 20L);

        assertEquals(100L, result.getId());
        assertEquals(10L, result.getCarrierNetworkParticipantId());
        assertEquals(20L, result.getEblProviderId());
        assertTrue(result.getActive());
        verify(dao).insert(any());
        verify(auditService, atLeastOnce()).addAuditTrails(any());
    }

    @Test
    @DisplayName("createConnection throws when carrier network participant not found")
    void testCreateConnectionCarrierNotFound() {
        when(networkService.validateAndGetCarrierNetworkParticipant(99L))
                .thenThrow(new WebApplicationException("Network participant not found", 400));

        WebApplicationException ex = assertThrows(WebApplicationException.class,
                () -> service.createConnection(null, 99L, 1L));

        assertTrue(ex.getMessage().contains("not found") || ex.getMessage().contains("Network participant"));
        assertEquals(400, ex.getResponse().getStatus());
    }

    @Test
    @DisplayName("createConnection throws when carrier does not have carrier functions")
    void testCreateConnectionCarrierNoFunctions() {
        NetworkParticipant np = mock(NetworkParticipant.class);
        when(np.hasCarrierFunctions()).thenReturn(false);
        when(networkService.validateAndGetCarrierNetworkParticipant(10L))
                .thenThrow(new WebApplicationException("does not have carrier functions", 400));

        WebApplicationException ex = assertThrows(WebApplicationException.class,
                () -> service.createConnection(null, 10L, 1L));

        assertTrue(ex.getMessage().contains("does not have carrier functions"));
        assertEquals(400, ex.getResponse().getStatus());
    }

    @Test
    @DisplayName("createConnection throws when carrier ID is null")
    void testCreateConnectionNullCarrierId() {
        when(networkService.validateAndGetCarrierNetworkParticipant(null))
                .thenThrow(new WebApplicationException("Invalid carrier network participant ID: null", 400));

        WebApplicationException ex = assertThrows(WebApplicationException.class,
                () -> service.createConnection(null, null, 1L));

        assertTrue(ex.getMessage().contains("Invalid"));
        assertEquals(400, ex.getResponse().getStatus());
    }

    @Test
    @DisplayName("createConnection throws when carrier ID is zero")
    void testCreateConnectionZeroCarrierId() {
        when(networkService.validateAndGetCarrierNetworkParticipant(0L))
                .thenThrow(new WebApplicationException("Invalid carrier network participant ID: 0", 400));

        WebApplicationException ex = assertThrows(WebApplicationException.class,
                () -> service.createConnection(null, 0L, 1L));

        assertTrue(ex.getMessage().contains("Invalid"));
        assertEquals(400, ex.getResponse().getStatus());
    }

    @Test
    @DisplayName("createConnection throws when carrier ID is negative")
    void testCreateConnectionNegativeCarrierId() {
        when(networkService.validateAndGetCarrierNetworkParticipant(-1L))
                .thenThrow(new WebApplicationException("Invalid carrier network participant ID: -1", 400));

        WebApplicationException ex = assertThrows(WebApplicationException.class,
                () -> service.createConnection(null, -1L, 1L));

        assertTrue(ex.getMessage().contains("Invalid"));
        assertEquals(400, ex.getResponse().getStatus());
    }

    @Test
    @DisplayName("createConnection throws when EBL provider validation fails")
    void testCreateConnectionInvalidProvider() {
        NetworkParticipant np = mock(NetworkParticipant.class);
        when(np.hasCarrierFunctions()).thenReturn(true);
        when(networkService.validateAndGetCarrierNetworkParticipant(10L)).thenReturn(Optional.of(np));
        doThrow(new WebApplicationException("Invalid provider", 400))
                .when(providerService).validateEblProviderId(99L);

        WebApplicationException ex = assertThrows(WebApplicationException.class,
                () -> service.createConnection(null, 10L, 99L));

        assertTrue(ex.getMessage().contains("Invalid provider"));
    }

    @Test
    @DisplayName("createConnection throws when DAO insert fails")
    void testCreateConnectionInsertFails() {
        NetworkParticipant np = mock(NetworkParticipant.class);
        when(np.hasCarrierFunctions()).thenReturn(true);
        when(networkService.validateAndGetCarrierNetworkParticipant(10L)).thenReturn(Optional.of(np));
        doNothing().when(providerService).validateEblProviderId(20L);
        when(dao.insert(any())).thenReturn(0);

        WebApplicationException ex = assertThrows(WebApplicationException.class,
                () -> service.createConnection(null, 10L, 20L));

        assertTrue(ex.getMessage().contains("Failed to create"));
        assertEquals(500, ex.getResponse().getStatus());
    }

    @Test
    @DisplayName("createConnection throws Bad Request when duplicate connection exists")
    void testCreateConnectionDuplicateExists() {
        NetworkParticipant np = mock(NetworkParticipant.class);
        when(np.hasCarrierFunctions()).thenReturn(true);
        when(networkService.validateAndGetCarrierNetworkParticipant(10L)).thenReturn(Optional.of(np));
        doNothing().when(providerService).validateEblProviderId(20L);

        CarrierEblProviderConnection existing = build(1L, 10L, 20L, true);
        when(dao.findByCarrierAndProvider(10L, 20L)).thenReturn(Optional.of(existing));

        WebApplicationException ex = assertThrows(WebApplicationException.class,
                () -> service.createConnection(null, 10L, 20L));

        assertTrue(ex.getMessage().contains("already exists"));
        assertEquals(400, ex.getResponse().getStatus());
        verify(dao, never()).insert(any());
    }

    @Test
    @DisplayName("createConnection does not call audit service when principal is null")
    void testCreateConnectionNoPrincipalNoAudit() {
        NetworkParticipant np = mock(NetworkParticipant.class);
        when(np.hasCarrierFunctions()).thenReturn(true);
        when(networkService.validateAndGetCarrierNetworkParticipant(10L)).thenReturn(Optional.of(np));
        doNothing().when(providerService).validateEblProviderId(20L);

        CarrierEblProviderConnection created = build(100L, 10L, 20L, true);
        when(dao.insert(any())).thenAnswer(inv -> {
            CarrierEblProviderConnection c = inv.getArgument(0);
            c.setId(100L);
            return 1;
        });
        when(dao.findById(100L)).thenReturn(Optional.of(created));

        service.createConnection(null, 10L, 20L);

        verify(auditService, never()).addAuditTrails(any());
    }

    // ========== updateConnection Tests ==========

    @Test
    @DisplayName("updateConnection updates connection successfully")
    void testUpdateConnectionSuccess() {
        CarrierEblProviderConnection existing = build(1L, 10L, 20L, true);
        CarrierEblProviderConnection updated = build(1L, 10L, 30L, true);

        when(dao.findById(1L)).thenReturn(Optional.of(existing)).thenReturn(Optional.of(updated));
        when(dao.update(any())).thenReturn(1);

        InttraPrincipal principal = createPrincipal("1", "TestCompany");
        CarrierEblProviderConnection result = service.updateConnection(principal, updated);

        assertEquals(1L, result.getId());
        assertEquals(30L, result.getEblProviderId());
        verify(dao).update(any());
        verify(auditService, atLeastOnce()).addAuditTrails(any());
    }

    @Test
    @DisplayName("updateConnection throws when connection ID is null")
    void testUpdateConnectionNullId() {
        CarrierEblProviderConnection connection = CarrierEblProviderConnection.builder()
                .id(null)
                .carrierNetworkParticipantId(10L)
                .eblProviderId(20L)
                .active(true)
                .build();

        WebApplicationException ex = assertThrows(WebApplicationException.class,
                () -> service.updateConnection(null, connection));

        assertTrue(ex.getMessage().contains("ID is required"));
        assertEquals(400, ex.getResponse().getStatus());
    }

    @Test
    @DisplayName("updateConnection throws when connection not found")
    void testUpdateConnectionNotFound() {
        CarrierEblProviderConnection connection = build(999L, 10L, 20L, true);
        when(dao.findById(999L)).thenReturn(Optional.empty());

        assertThrows(WebApplicationException.class, () -> service.updateConnection(null, connection));
    }

    @Test
    @DisplayName("updateConnection throws when DAO update fails")
    void testUpdateConnectionUpdateFails() {
        CarrierEblProviderConnection existing = build(1L, 10L, 20L, true);
        CarrierEblProviderConnection updated = build(1L, 10L, 30L, true);

        when(dao.findById(1L)).thenReturn(Optional.of(existing));
        when(dao.update(any())).thenReturn(0);

        WebApplicationException ex = assertThrows(WebApplicationException.class,
                () -> service.updateConnection(null, updated));

        assertTrue(ex.getMessage().contains("Failed to update"));
        assertEquals(500, ex.getResponse().getStatus());
    }

    // ========== deleteConnection Tests ==========

    @Test
    @DisplayName("deleteConnection deletes connection successfully")
    void testDeleteConnectionSuccess() {
        CarrierEblProviderConnection existing = build(1L, 10L, 20L, true);
        when(dao.findById(1L)).thenReturn(Optional.of(existing));
        when(dao.deleteById(1L)).thenReturn(1);

        InttraPrincipal principal = createPrincipal("1", "TestCompany");
        assertDoesNotThrow(() -> service.deleteConnection(principal, 1L));

        verify(dao).deleteById(1L);
        verify(auditService, atLeastOnce()).addAuditTrails(any());
    }

    @Test
    @DisplayName("deleteConnection throws when connection not found")
    void testDeleteConnectionNotFound() {
        when(dao.findById(999L)).thenReturn(Optional.empty());

        assertThrows(WebApplicationException.class, () -> service.deleteConnection(null, 999L));
    }

    @Test
    @DisplayName("deleteConnection throws when DAO delete fails")
    void testDeleteConnectionDeleteFails() {
        CarrierEblProviderConnection existing = build(1L, 10L, 20L, true);
        when(dao.findById(1L)).thenReturn(Optional.of(existing));
        when(dao.deleteById(1L)).thenReturn(0);

        WebApplicationException ex = assertThrows(WebApplicationException.class,
                () -> service.deleteConnection(null, 1L));

        assertTrue(ex.getMessage().contains("Failed to delete"));
        assertEquals(500, ex.getResponse().getStatus());
    }

    // ========== activateConnection Tests ==========

    @Test
    @DisplayName("activateConnection activates inactive connection successfully")
    void testActivateConnectionSuccess() {
        CarrierEblProviderConnection inactive = build(1L, 10L, 20L, false);
        CarrierEblProviderConnection active = build(1L, 10L, 20L, true);

        when(dao.findById(1L)).thenReturn(Optional.of(inactive)).thenReturn(Optional.of(active));
        when(dao.activate(1L)).thenReturn(1);

        InttraPrincipal principal = createPrincipal("1", "TestCompany");
        CarrierEblProviderConnection result = service.activateConnection(principal, 1L);

        assertTrue(result.getActive());
        verify(dao).activate(1L);
        verify(auditService, atLeastOnce()).addAuditTrails(any());
    }

    @Test
    @DisplayName("activateConnection returns early when already active")
    void testActivateConnectionAlreadyActive() {
        CarrierEblProviderConnection active = build(5L, 1L, 2L, true);
        when(dao.findById(5L)).thenReturn(Optional.of(active));

        CarrierEblProviderConnection result = service.activateConnection(null, 5L);

        assertSame(active, result);
        verify(dao, never()).activate(anyLong());
    }

    @Test
    @DisplayName("activateConnection throws when connection not found")
    void testActivateConnectionNotFound() {
        when(dao.findById(999L)).thenReturn(Optional.empty());

        assertThrows(WebApplicationException.class, () -> service.activateConnection(null, 999L));
    }

    @Test
    @DisplayName("activateConnection throws when DAO activate fails")
    void testActivateConnectionActivateFails() {
        CarrierEblProviderConnection inactive = build(1L, 10L, 20L, false);
        when(dao.findById(1L)).thenReturn(Optional.of(inactive));
        when(dao.activate(1L)).thenReturn(0);

        WebApplicationException ex = assertThrows(WebApplicationException.class,
                () -> service.activateConnection(null, 1L));

        assertTrue(ex.getMessage().contains("Failed to activate"));
        assertEquals(500, ex.getResponse().getStatus());
    }

    // ========== deactivateConnection Tests ==========

    @Test
    @DisplayName("deactivateConnection deactivates active connection successfully")
    void testDeactivateConnectionSuccess() {
        CarrierEblProviderConnection active = build(1L, 10L, 20L, true);
        CarrierEblProviderConnection inactive = build(1L, 10L, 20L, false);

        when(dao.findById(1L)).thenReturn(Optional.of(active)).thenReturn(Optional.of(inactive));
        when(dao.deactivate(1L)).thenReturn(1);

        InttraPrincipal principal = createPrincipal("1", "TestCompany");
        CarrierEblProviderConnection result = service.deactivateConnection(principal, 1L);

        assertFalse(result.getActive());
        verify(dao).deactivate(1L);
        verify(auditService, atLeastOnce()).addAuditTrails(any());
    }

    @Test
    @DisplayName("deactivateConnection returns early when already inactive")
    void testDeactivateConnectionAlreadyInactive() {
        CarrierEblProviderConnection inactive = build(5L, 1L, 2L, false);
        when(dao.findById(5L)).thenReturn(Optional.of(inactive));

        CarrierEblProviderConnection result = service.deactivateConnection(null, 5L);

        assertSame(inactive, result);
        verify(dao, never()).deactivate(anyLong());
    }

    @Test
    @DisplayName("deactivateConnection throws when connection not found")
    void testDeactivateConnectionNotFound() {
        when(dao.findById(999L)).thenReturn(Optional.empty());

        assertThrows(WebApplicationException.class, () -> service.deactivateConnection(null, 999L));
    }

    @Test
    @DisplayName("deactivateConnection throws when DAO deactivate fails")
    void testDeactivateConnectionDeactivateFails() {
        CarrierEblProviderConnection active = build(1L, 10L, 20L, true);
        when(dao.findById(1L)).thenReturn(Optional.of(active));
        when(dao.deactivate(1L)).thenReturn(0);

        WebApplicationException ex = assertThrows(WebApplicationException.class,
                () -> service.deactivateConnection(null, 1L));

        assertTrue(ex.getMessage().contains("Failed to deactivate"));
        assertEquals(500, ex.getResponse().getStatus());
    }

    // ========== getAllActiveCarrierEblProviders Tests ==========

    @Test
    @DisplayName("getAllActiveCarrierEblProviders returns all active providers")
    void testGetAllActiveCarrierEblProvidersSuccess() {
        List<CarrierEblProvider> providers = Arrays.asList(
                CarrierEblProvider.builder()
                        .carrierScac("CARR1")
                        .eblProviders(Arrays.asList("Provider1"))
                        .eblProviderCodes(Arrays.asList("P1"))
                        .build(),
                CarrierEblProvider.builder()
                        .carrierScac("CARR2")
                        .eblProviders(Arrays.asList("Provider2"))
                        .eblProviderCodes(Arrays.asList("P2"))
                        .build());

        when(dao.findAllActiveCarrierEblProviders()).thenReturn(providers);

        List<CarrierEblProvider> result = service.getAllActiveCarrierEblProviders();

        assertNotNull(result);
        assertEquals(2, result.size());
        verify(dao).findAllActiveCarrierEblProviders();
    }

    @Test
    @DisplayName("getAllActiveCarrierEblProviders returns empty list when no providers")
    void testGetAllActiveCarrierEblProvidersEmpty() {
        when(dao.findAllActiveCarrierEblProviders()).thenReturn(Collections.emptyList());

        List<CarrierEblProvider> result = service.getAllActiveCarrierEblProviders();

        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    // ========== getAllActiveCarrierEblProvidersInfo Tests ==========

    @Test
    @DisplayName("getAllActiveCarrierEblProvidersInfo returns all active providers with info structure")
    void testGetAllActiveCarrierEblProvidersInfoSuccess() {
        List<CarrierEblProviderInfo> providers = Arrays.asList(
                CarrierEblProviderInfo.builder()
                        .carrierScac("MAEU")
                        .eblProviders(Arrays.asList(
                                EBLProviderInfo.builder().name("WaveBL").value("WL").build(),
                                EBLProviderInfo.builder().name("IQAX").value("IQ").build()))
                        .build(),
                CarrierEblProviderInfo.builder()
                        .carrierScac("MSCU")
                        .eblProviders(Arrays.asList(
                                EBLProviderInfo.builder().name("CargoX").value("CX").build()))
                        .build());

        when(dao.findAllActiveCarrierEblProvidersInfo()).thenReturn(providers);

        List<CarrierEblProviderInfo> result = service.getAllActiveCarrierEblProvidersInfo();

        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals("MAEU", result.get(0).getCarrierScac());
        assertEquals(2, result.get(0).getEblProviders().size());
        assertEquals("WaveBL", result.get(0).getEblProviders().get(0).getName());
        assertEquals("WL", result.get(0).getEblProviders().get(0).getValue());
        assertEquals("MSCU", result.get(1).getCarrierScac());
        assertEquals(1, result.get(1).getEblProviders().size());
        verify(dao).findAllActiveCarrierEblProvidersInfo();
    }

    @Test
    @DisplayName("getAllActiveCarrierEblProvidersInfo returns empty list when no providers")
    void testGetAllActiveCarrierEblProvidersInfoEmpty() {
        when(dao.findAllActiveCarrierEblProvidersInfo()).thenReturn(Collections.emptyList());

        List<CarrierEblProviderInfo> result = service.getAllActiveCarrierEblProvidersInfo();

        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(dao).findAllActiveCarrierEblProvidersInfo();
    }

    @Test
    @DisplayName("getAllActiveCarrierEblProvidersInfo with single provider having multiple ebl providers")
    void testGetAllActiveCarrierEblProvidersInfoSingleCarrierMultipleProviders() {
        List<CarrierEblProviderInfo> providers = Arrays.asList(
                CarrierEblProviderInfo.builder()
                        .carrierScac("CARR1")
                        .eblProviders(Arrays.asList(
                                EBLProviderInfo.builder().name("Provider1").value("P1").build(),
                                EBLProviderInfo.builder().name("Provider2").value("P2").build(),
                                EBLProviderInfo.builder().name("Provider3").value("P3").build()))
                        .build());

        when(dao.findAllActiveCarrierEblProvidersInfo()).thenReturn(providers);

        List<CarrierEblProviderInfo> result = service.getAllActiveCarrierEblProvidersInfo();

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("CARR1", result.get(0).getCarrierScac());
        assertEquals(3, result.get(0).getEblProviders().size());
        verify(dao).findAllActiveCarrierEblProvidersInfo();
    }

    @Test
    @DisplayName("getAllActiveCarrierEblProvidersInfo with multiple carriers")
    void testGetAllActiveCarrierEblProvidersInfoMultipleCarriers() {
        List<CarrierEblProviderInfo> providers = Arrays.asList(
                CarrierEblProviderInfo.builder()
                        .carrierScac("CARR1")
                        .eblProviders(Arrays.asList(
                                EBLProviderInfo.builder().name("ProviderA").value("PA").build()))
                        .build(),
                CarrierEblProviderInfo.builder()
                        .carrierScac("CARR2")
                        .eblProviders(Arrays.asList(
                                EBLProviderInfo.builder().name("ProviderB").value("PB").build()))
                        .build(),
                CarrierEblProviderInfo.builder()
                        .carrierScac("CARR3")
                        .eblProviders(Arrays.asList(
                                EBLProviderInfo.builder().name("ProviderC").value("PC").build()))
                        .build());

        when(dao.findAllActiveCarrierEblProvidersInfo()).thenReturn(providers);

        List<CarrierEblProviderInfo> result = service.getAllActiveCarrierEblProvidersInfo();

        assertNotNull(result);
        assertEquals(3, result.size());
        assertEquals("CARR1", result.get(0).getCarrierScac());
        assertEquals("CARR2", result.get(1).getCarrierScac());
        assertEquals("CARR3", result.get(2).getCarrierScac());
        verify(dao).findAllActiveCarrierEblProvidersInfo();
    }

    @Test
    @DisplayName("getAllActiveCarrierEblProvidersInfo with provider having empty ebl providers list")
    void testGetAllActiveCarrierEblProvidersInfoEmptyEblProvidersList() {
        List<CarrierEblProviderInfo> providers = Arrays.asList(
                CarrierEblProviderInfo.builder()
                        .carrierScac("CARR1")
                        .eblProviders(Collections.emptyList())
                        .build());

        when(dao.findAllActiveCarrierEblProvidersInfo()).thenReturn(providers);

        List<CarrierEblProviderInfo> result = service.getAllActiveCarrierEblProvidersInfo();

        assertNotNull(result);
        assertEquals(1, result.size());
        assertTrue(result.get(0).getEblProviders().isEmpty());
        verify(dao).findAllActiveCarrierEblProvidersInfo();
    }

    @Test
    @DisplayName("getAllActiveCarrierEblProvidersInfo verifies DAO delegation")
    void testGetAllActiveCarrierEblProvidersInfoDelegation() {
        List<CarrierEblProviderInfo> providers = Arrays.asList(
                CarrierEblProviderInfo.builder()
                        .carrierScac("TEST")
                        .eblProviders(Arrays.asList(
                                EBLProviderInfo.builder().name("Test").value("T").build()))
                        .build());

        when(dao.findAllActiveCarrierEblProvidersInfo()).thenReturn(providers);

        service.getAllActiveCarrierEblProvidersInfo();

        verify(dao, times(1)).findAllActiveCarrierEblProvidersInfo();
        verifyNoMoreInteractions(dao);
    }

    // ========== Performance Tests ==========

    @RepeatedTest(5)
    @DisplayName("Performance test: 1000 connection validations")
    @Timeout(value = 5, unit = TimeUnit.SECONDS)
    void testPerformanceValidation() {
        long startTime = System.currentTimeMillis();
        final int iterations = 1000;
        log.debug("Starting performance test with {} iterations", iterations);

        when(dao.findById(anyLong())).thenAnswer(inv -> {
            Long id = inv.getArgument(0);
            return Optional.of(build(id, 10L, 20L, true));
        });

        for (int i = 0; i < iterations; i++) {
            service.getConnection((long) (i + 1));
        }

        long duration = System.currentTimeMillis() - startTime;
        log.info("{} connection retrievals completed in {} ms", iterations, duration);
        assertTrue(duration < 2000);
    }

    @RepeatedTest(5)
    @DisplayName("Performance test: 1000 create operations")
    @Timeout(value = 5, unit = TimeUnit.SECONDS)
    void testPerformanceCreateOperations() {
        long startTime = System.currentTimeMillis();
        final int iterations = 1000;
        log.debug("Starting performance test with {} create operations", iterations);

        NetworkParticipant np = mock(NetworkParticipant.class);
        when(np.hasCarrierFunctions()).thenReturn(true);
        when(networkService.validateAndGetCarrierNetworkParticipant(anyLong())).thenReturn(Optional.of(np));
        doNothing().when(providerService).validateEblProviderId(anyLong());
        when(dao.insert(any())).thenAnswer(inv -> {
            CarrierEblProviderConnection c = inv.getArgument(0);
            c.setId((long) (iterations + 1));
            return 1;
        });
        when(dao.findById(anyLong())).thenAnswer(inv -> {
            Long id = inv.getArgument(0);
            return Optional.of(build(id, 10L, 20L, true));
        });

        for (int i = 0; i < iterations; i++) {
            service.createConnection(null, (long) ((i % 10) + 1), (long) ((i % 5) + 1));
        }

        long duration = System.currentTimeMillis() - startTime;
        log.info("{} create operations completed in {} ms", iterations, duration);
        assertTrue(duration < 2000);
    }

    // ========== Thread Safety Tests ==========

    @Test
    @DisplayName("Thread safety test: concurrent activate/deactivate operations with 15 threads")
    @Timeout(value = 5, unit = TimeUnit.SECONDS)
    void testThreadSafetyConcurrentActivateDeactivate() throws InterruptedException {
        final int threadCount = 15;
        Thread[] threads = new Thread[threadCount];
        CountDownLatch latch = new CountDownLatch(threadCount);
        AtomicInteger successes = new AtomicInteger();

        log.debug("Starting thread safety test with {} threads", threadCount);

        when(dao.findById(anyLong())).thenAnswer(inv -> {
            Long id = inv.getArgument(0);
            return Optional.of(build(id, 1L, 2L, id % 2 == 0));
        });
        when(dao.activate(anyLong())).thenReturn(1);
        when(dao.deactivate(anyLong())).thenReturn(1);

        for (int i = 0; i < threadCount; i++) {
            final long id = i + 1;
            threads[i] = new Thread(() -> {
                try {
                    if (id % 2 == 0) {
                        service.activateConnection(null, id);
                    } else {
                        service.deactivateConnection(null, id);
                    }
                    successes.incrementAndGet();
                    log.debug("Thread {} completed successfully", id);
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
        log.debug("Thread safety test completed with {} successful operations", successes.get());
    }

    @Test
    @DisplayName("Thread safety test: concurrent create operations with 15 threads")
    @Timeout(value = 5, unit = TimeUnit.SECONDS)
    void testThreadSafetyConcurrentCreateOperations() throws InterruptedException {
        final int threadCount = 15;
        Thread[] threads = new Thread[threadCount];
        CountDownLatch latch = new CountDownLatch(threadCount);
        AtomicInteger successes = new AtomicInteger();

        log.debug("Starting thread safety test for concurrent creates with {} threads", threadCount);

        NetworkParticipant np = mock(NetworkParticipant.class);
        when(np.hasCarrierFunctions()).thenReturn(true);
        when(networkService.validateAndGetCarrierNetworkParticipant(anyLong())).thenReturn(Optional.of(np));
        doNothing().when(providerService).validateEblProviderId(anyLong());
        when(dao.insert(any())).thenAnswer(inv -> {
            CarrierEblProviderConnection c = inv.getArgument(0);
            c.setId(System.currentTimeMillis());
            return 1;
        });
        when(dao.findById(anyLong())).thenAnswer(inv -> {
            Long id = inv.getArgument(0);
            return Optional.of(build(id, 10L, 20L, true));
        });

        for (int i = 0; i < threadCount; i++) {
            final int threadId = i;
            threads[i] = new Thread(() -> {
                try {
                    service.createConnection(null, (long) (threadId + 1), (long) ((threadId % 5) + 1));
                    successes.incrementAndGet();
                    log.debug("Create thread {} completed successfully", threadId);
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
        log.debug("Thread safety test for creates completed with {} successful operations", successes.get());
    }

    // ========== Edge Case Tests ==========

    @Test
    @DisplayName("Edge case: Multiple consecutive operations on same connection")
    void testEdgeCaseMultipleOperationsSameConnection() {
        CarrierEblProviderConnection connection = build(1L, 10L, 20L, false);

        when(dao.findById(1L)).thenReturn(Optional.of(connection));
        when(dao.activate(1L)).thenReturn(1);
        when(dao.deactivate(1L)).thenReturn(1);

        // Get connection
        CarrierEblProviderConnection retrieved = service.getConnection(1L);
        assertNotNull(retrieved);

        // Activate
        connection.setActive(true);
        service.activateConnection(null, 1L);

        // Deactivate
        connection.setActive(false);
        service.deactivateConnection(null, 1L);

        // Verify sequence
        verify(dao, times(3)).findById(1L);
    }

    @Test
    @DisplayName("Edge case: Create connection with boundary carrier IDs")
    void testEdgeCaseCreateWithBoundaryIds() {
        NetworkParticipant np = mock(NetworkParticipant.class);
        when(np.hasCarrierFunctions()).thenReturn(true);
        when(networkService.validateAndGetCarrierNetworkParticipant(anyLong())).thenReturn(Optional.of(np));
        doNothing().when(providerService).validateEblProviderId(anyLong());

        when(dao.insert(any())).thenAnswer(inv -> {
            CarrierEblProviderConnection c = inv.getArgument(0);
            c.setId(1L);
            return 1;
        });
        when(dao.findById(1L)).thenReturn(Optional.of(build(1L, 1L, 1L, true)));

        // Test with minimum valid ID (1)
        CarrierEblProviderConnection result1 = service.createConnection(null, 1L, 1L);
        assertEquals(1L, result1.getCarrierNetworkParticipantId());

        // Test with large ID
        when(dao.findById(2L)).thenReturn(Optional.of(build(2L, Long.MAX_VALUE, Long.MAX_VALUE, true)));
        CarrierEblProviderConnection result2 = service.createConnection(null, Long.MAX_VALUE, Long.MAX_VALUE);
        assertNotNull(result2);
    }
}
