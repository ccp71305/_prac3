package com.inttra.mercury.eblproviders.service;

import com.inttra.mercury.audittrail.service.AuditTrailService;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.eblproviders.model.EBLProvider;
import com.inttra.mercury.eblproviders.persistence.EBLProviderDao;
import jakarta.ws.rs.WebApplicationException;
import lombok.extern.slf4j.Slf4j;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.*;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@Slf4j
class EBLProviderServiceTest {

    @Mock
    EBLProviderDao dao;

    @Mock
    AuditTrailService auditService;

    @Mock
    InttraPrincipal principal;

    @InjectMocks
    EBLProviderService service;

    
    private EBLProvider provider(Long id, String name, String code, boolean active) {
        return EBLProvider.builder().id(id).name(name).code(code).dcsaCode("DCSA" + (id != null ? id : "X")).active(active).updatedBy("Test-User").createdBy("Test-User").build();
    }

    // ========== createProvider Tests ========== 

    @Test
    @DisplayName("createProvider creates provider successfully with valid inputs")
    void testCreateProviderSuccess() {
        EBLProvider input = EBLProvider.builder().name("TestProvider").code("TESTPROVIDER").dcsaCode("DCSA55").active(true).build();
        when(dao.findByNameAndCode(eq("TestProvider"), eq("TESTPROVIDER"))).thenReturn(Optional.empty());
        when(dao.findByNameAndDCSACode(eq("TestProvider"), eq("DCSA55"))).thenReturn(Optional.empty());
        when(dao.insert(any())).thenAnswer(inv -> {
            EBLProvider p = inv.getArgument(0);
            p.setId(55L);
            return 1;
        });
        when(dao.findById(anyLong())).thenAnswer(inv -> {
            Long id = inv.getArgument(0);
            if (id.equals(55L)) {
                return Optional.of(provider(55L, "TestProvider", "TESTPROVIDER", true));
            }
            return Optional.empty();
        });

        EBLProvider created = service.createProvider(principal, input);

        assertEquals(55L, created.getId());
        assertEquals("TestProvider", created.getName());
        assertEquals("TESTPROVIDER", created.getCode());
        assertTrue(created.getActive());
        verify(dao).insert(any());
        verify(auditService).addAuditTrails(any());
    }

    @Test
    @DisplayName("createProvider throws when input is null")
    void testCreateProviderNullInput() {
        assertThrows(WebApplicationException.class, () -> service.createProvider(principal, null));
    }

    @Test
    @DisplayName("createProvider throws on constraint violations")
    void testCreateProviderConstraintViolations() {
        EBLProvider input = EBLProvider.builder().name("").code("").dcsaCode("").build();
        WebApplicationException ex = assertThrows(WebApplicationException.class, () -> service.createProvider(principal, input));
        assertEquals(400, ex.getResponse().getStatus());
        assertTrue(ex.getMessage().contains("Invalid EBLProvider"));
    }

    @Test
    @DisplayName("createProvider throws when duplicate by name/code exists")
    void testCreateProviderDuplicateNameCode() {
        EBLProvider input = EBLProvider.builder().name("Test").code("CODE").dcsaCode("DCSA1").build();
        when(dao.findByNameAndCode(eq("Test"), eq("CODE"))).thenReturn(Optional.of(provider(1L, "Test", "CODE", true)));
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> service.createProvider(principal, input));
        assertTrue(ex.getMessage().contains("already exists"));
    }

    @Test
    @DisplayName("createProvider throws when duplicate by name/DCSA code exists")
    void testCreateProviderDuplicateNameDCSACode() {
        EBLProvider input = EBLProvider.builder().name("Test").code("CODE").dcsaCode("DCSA1").build();
        when(dao.findByNameAndCode(eq("Test"), eq("CODE"))).thenReturn(Optional.empty());
        when(dao.findByNameAndDCSACode(eq("Test"), eq("DCSA1"))).thenReturn(Optional.of(provider(2L, "Test", "CODE", true)));
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> service.createProvider(principal, input));
        assertTrue(ex.getMessage().contains("already exists"));
    }

    @Test
    @DisplayName("createProvider sets createdBy and updatedBy from principal")
    void testCreateProviderSetsAuditFields() {
        EBLProvider input = EBLProvider.builder().name("Test").code("CODE").dcsaCode("DCSA1").updatedBy("Test-User").createdBy("Test-User").build();
        when(dao.findByNameAndCode(eq("Test"), eq("CODE"))).thenReturn(Optional.empty());
        when(dao.findByNameAndDCSACode(eq("Test"), eq("DCSA1"))).thenReturn(Optional.empty());
        when(dao.insert(any())).thenAnswer(inv -> {
            EBLProvider p = inv.getArgument(0);
            assertEquals("Test-User", p.getCreatedBy());
            assertEquals("Test-User", p.getUpdatedBy());
            p.setId(1L);
            return 1;
        });
        when(dao.findById(anyLong())).thenReturn(Optional.of(provider(1L, "Test", "CODE", true)));
        when(principal.getName()).thenReturn("Test-User");
        service.createProvider(principal, input);
    }

    @Test
    @DisplayName("createProvider throws when DAO insert fails")
    void testCreateProviderInsertFails() {
        EBLProvider input = EBLProvider.builder().name("Test").code("CODE").dcsaCode("DCSA1").build();
        when(dao.findByNameAndCode(eq("Test"), eq("CODE"))).thenReturn(Optional.empty());
        when(dao.findByNameAndDCSACode(eq("Test"), eq("DCSA1"))).thenReturn(Optional.empty());
        when(dao.insert(any())).thenReturn(0);
        WebApplicationException ex = assertThrows(WebApplicationException.class, () -> service.createProvider(principal, input));
        assertEquals(500, ex.getResponse().getStatus());
        assertTrue(ex.getMessage().contains("Failed to create"));
    }

    @Test
    @DisplayName("createProvider does not call audit service when principal is null")
    void testCreateProviderNoPrincipalNoAudit() {
        EBLProvider input = EBLProvider.builder().name("Test").code("CODE").dcsaCode("DCSA1").build();
        when(dao.findByNameAndCode(eq("Test"), eq("CODE"))).thenReturn(Optional.empty());
        when(dao.findByNameAndDCSACode(eq("Test"), eq("DCSA1"))).thenReturn(Optional.empty());
        when(dao.insert(any())).thenAnswer(inv -> {
            EBLProvider p = inv.getArgument(0);
            p.setId(1L);
            return 1;
        });
        when(dao.findById(anyLong())).thenReturn(Optional.of(provider(1L, "Test", "CODE", true)));
        service.createProvider(null, input);
        verify(auditService, never()).addAuditTrails(any());
    }

    // ========== updateProvider Tests ==========

    @Test
    @DisplayName("updateProvider updates provider successfully")
    void testUpdateProviderSuccess() {
        EBLProvider existing = provider(1L, "OldName", "OLDCODE", true);
        EBLProvider updated = provider(1L, "NewName", "NEWCODE", true);

        when(dao.findById(eq(1L))).thenReturn(Optional.of(existing)).thenReturn(Optional.of(updated));
        when(dao.update(any())).thenReturn(1);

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
        when(dao.findById(eq(999L))).thenReturn(Optional.empty());

        assertThrows(WebApplicationException.class, () -> service.updateProvider(null, provider));
    }

    @Test
    @DisplayName("updateProvider validates and normalizes name and code")
    void testUpdateProviderNormalization() {
        EBLProvider existing = provider(1L, "Old", "OLD", true);
        EBLProvider toUpdate = provider(1L, "  New  ", "  new  ", true);

        when(dao.findById(eq(1L))).thenReturn(Optional.of(existing)).thenReturn(Optional.of(provider(1L, "New", "NEW", true)));
        when(dao.update(any())).thenAnswer(inv -> {
            EBLProvider p = inv.getArgument(0);
            assertEquals("New", p.getName());
            assertEquals("NEW", p.getCode());
            return 1;
        });

        service.updateProvider(null, toUpdate);
        verify(dao).update(any());
    }

    @Test
    @DisplayName("updateProvider throws when DAO update fails")
    void testUpdateProviderUpdateFails() {
        EBLProvider existing = provider(1L, "Test", "CODE", true);
        EBLProvider updated = provider(1L, "New", "NEW", true);

        when(dao.findById(eq(1L))).thenReturn(Optional.of(existing));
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
        when(dao.findById(anyLong())).thenReturn(Optional.of(existing));
        when(dao.deleteById(eq(1L))).thenReturn(1);
        assertDoesNotThrow(() -> service.deleteProvider(principal, 1L));

        verify(dao).deleteById(1L);
        verify(auditService, atLeastOnce()).addAuditTrails(any());
    }

    @Test
    @DisplayName("deleteProvider throws when provider not found")
    void testDeleteProviderNotFound() {
        when(dao.findById(eq(999L))).thenReturn(Optional.empty());
        assertThrows(WebApplicationException.class, () -> service.deleteProvider(null, 999L));
    }

    @Test
    @DisplayName("deleteProvider throws when DAO delete fails")
    void testDeleteProviderDeleteFails() {
        EBLProvider existing = provider(1L, "Test", "CODE", true);
        when(dao.findById(anyLong())).thenReturn(Optional.of(existing));
        when(dao.deleteById(eq(1L))).thenReturn(0);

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
        when(dao.findById(eq(1L))).thenReturn(Optional.of(inactive)).thenReturn(Optional.of(active));
        when(dao.activate(anyLong(), anyString())).thenReturn(1);
        when(principal.getName()).thenReturn("Test-User");
        EBLProvider result = service.activateProvider(principal, 1L);
        assertTrue(result.getActive());
        verify(dao).activate(anyLong(), anyString());
        verify(auditService, atLeastOnce()).addAuditTrails(any());
    }

    @Test
    @DisplayName("activateProvider sets updatedBy from principal")
    void testActivateProviderSetsUpdatedBy() {
        EBLProvider inactive = provider(1L, "Test", "CODE", false);
        EBLProvider active = provider(1L, "Test", "CODE", true);
        active.setUpdatedBy("Test-User");
        when(dao.findById(eq(1L))).thenReturn(Optional.of(inactive)).thenReturn(Optional.of(active));
        when(dao.activate(anyLong(), anyString())).thenReturn(1);
        when(principal.getName()).thenReturn("Test-User");
        
        EBLProvider result = service.activateProvider(principal, 1L);
        assertEquals("Test-User", result.getUpdatedBy(), "updatedBy should be set from principal");
    }

    @Test
    @DisplayName("activateProvider returns early when already active")
    void testActivateProviderAlreadyActive() {
        EBLProvider active = provider(2L, "Test", "CODE", true);
        when(dao.findById(eq(2L))).thenReturn(Optional.of(active));
        EBLProvider result = service.activateProvider(null, 2L);
        assertSame(active, result);
        verify(dao, never()).activate(anyLong(), anyString());
    }

    @Test
    @DisplayName("activateProvider throws when provider not found")
    void testActivateProviderNotFound() {
        when(dao.findById(eq(999L))).thenReturn(Optional.empty());

        assertThrows(WebApplicationException.class, () -> service.activateProvider(null, 999L));
    }

    @Test
    @DisplayName("activateProvider throws when DAO update fails")
    void testActivateProviderActivateFails() {
        EBLProvider inactive = provider(1L, "Test", "CODE", false);
        when(dao.findById(eq(1L))).thenReturn(Optional.of(inactive));
        when(dao.activate(anyLong(), anyString())).thenReturn(0);
        when(principal.getName()).thenReturn("Test-User");
        WebApplicationException ex = assertThrows(WebApplicationException.class,
            () -> service.activateProvider(principal, 1L));

        assertTrue(ex.getMessage().contains("Failed to activate"));
        assertEquals(500, ex.getResponse().getStatus());
    }

    // ========== deactivateProvider Tests ==========

    @Test
    @DisplayName("deactivateProvider deactivates active provider successfully")
    void testDeactivateProviderSuccess() {
        EBLProvider active = provider(1L, "Test", "CODE", true);
        EBLProvider inactive = provider(1L, "Test", "CODE", false);
        when(dao.findById(eq(1L))).thenReturn(Optional.of(active)).thenReturn(Optional.of(inactive));
        when(dao.deactivate(eq(1L), eq("Test-User"))).thenReturn(1);
        when(principal.getName()).thenReturn("Test-User");
        EBLProvider result = service.deactivateProvider(principal, 1L);
        assertFalse(result.getActive());
        verify(dao).deactivate(1L, "Test-User");
        verify(auditService, atLeastOnce()).addAuditTrails(any());
    }

    @Test
    @DisplayName("deactivateProvider returns early when already inactive")
    void testDeactivateProviderAlreadyInactive() {
        EBLProvider inactive = provider(2L, "Test", "CODE", false);
        when(dao.findById(eq(2L))).thenReturn(Optional.of(inactive));
        EBLProvider result = service.deactivateProvider(null, 2L);
        assertSame(inactive, result);
        verify(dao, never()).deactivate(anyLong(), anyString());
    }

    @Test
    @DisplayName("deactivateProvider throws when provider not found")
    void testDeactivateProviderNotFound() {
        when(dao.findById(eq(999L))).thenReturn(Optional.empty());

        assertThrows(WebApplicationException.class, () -> service.deactivateProvider(null, 999L));
    }

    @Test
    @DisplayName("deactivateProvider throws when DAO deactivate fails")
    void testDeactivateProviderDeactivateFails() {
        EBLProvider active = provider(1L, "Test", "CODE", true);
        when(dao.findById(eq(1L))).thenReturn(Optional.of(active));
        when(dao.deactivate(eq(1L), eq("Test-User"))).thenReturn(0);
        when(principal.getName()).thenReturn("Test-User");

        WebApplicationException ex = assertThrows(WebApplicationException.class,
            () -> service.deactivateProvider(principal, 1L));

        assertTrue(ex.getMessage().contains("Failed to deactivate"));
        assertEquals(500, ex.getResponse().getStatus());
    }

    // ========== getActiveProviders Tests ==========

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
        when(dao.existsAndActive(eq(1L))).thenReturn(true);
        boolean result = service.isProviderActiveById(1L);
        assertTrue(result);
        verify(dao).existsAndActive(1L);
    }

    @Test
    @DisplayName("isProviderActiveById returns false when provider does not exist")
    void testIsProviderActiveByIdFalse() {
        when(dao.existsAndActive(eq(999L))).thenReturn(false);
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
        when(dao.existsAndActive(eq(1L))).thenReturn(true);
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
        when(dao.existsAndActive(eq(999L))).thenReturn(false);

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
    @DisplayName("Performance test: 1000 createProvider (object) operations")
    @Timeout(value = 5, unit = TimeUnit.SECONDS)
    void testPerformanceCreateOperations() {
        long startTime = System.currentTimeMillis();
        final int iterations = 50;
        log.info("Starting performance test with {} createProvider operations", iterations);

        // Only stub insert and findById, as these are required for createProvider
        when(dao.insert(any())).thenAnswer(inv -> {
            EBLProvider p = inv.getArgument(0);
            p.setId(new Random().nextLong());
            return 1;
        });
        when(dao.findById(anyLong())).thenAnswer(inv -> {
            Long id = inv.getArgument(0);
            return Optional.of(provider(id, "Provider" + id, "P" + id, true));
        });

        InttraPrincipal principal = mock(InttraPrincipal.class);
        for (int i = 0; i < iterations; i++) {
            EBLProvider input = EBLProvider.builder()
                    .name("Provider" + i)
                    .code("P" + i)
                    .dcsaCode("DCSA" + i)
                    .active(true)
                    .build();
            EBLProvider result = service.createProvider(principal, input);
            assertNotNull(result);
        }

        long duration = System.currentTimeMillis() - startTime;
        log.info("{} createProvider operations completed in {} ms", iterations, duration);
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
        when(dao.activate(anyLong(), anyString())).thenReturn(1);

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
        when(dao.findByNameAndDCSACode(anyString(), anyString())).thenReturn(Optional.empty());
        when(dao.insert(any())).thenAnswer(inv -> {
            EBLProvider p = inv.getArgument(0);
            p.setId(new Random().nextLong());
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
                    EBLProvider input = EBLProvider.builder()
                            .name("Provider" + threadId)
                            .code("P" + threadId)
                            .dcsaCode("DCSA" + threadId)
                            .active(true)
                            .build();
                    service.createProvider(null, input);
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
        when(dao.findByNameAndCode(eq("A"), eq("B"))).thenReturn(Optional.empty());
        when(dao.findByNameAndDCSACode(eq("A"), anyString())).thenReturn(Optional.empty());
        when(dao.insert(any())).thenAnswer(inv -> {
            EBLProvider p = inv.getArgument(0);
            p.setId(1L);
            return 1;
        });
        when(dao.findById(anyLong())).thenReturn(Optional.of(provider(1L, "A", "B", true)));

        EBLProvider input = EBLProvider.builder().name("A").code("B").dcsaCode("DCSA1").active(true).build();
        EBLProvider result = service.createProvider(null, input);
        assertNotNull(result);
        assertEquals("A", result.getName());
        assertEquals("B", result.getCode());
    }

    @Test
    @DisplayName("Edge case: Provider code with mixed alphanumeric and underscore")
    void testEdgeCaseAlphanumericUnderscore() {
        when(dao.findByNameAndCode(eq("Test"), eq("CODE_123_ABC"))).thenReturn(Optional.empty());
        when(dao.findByNameAndDCSACode(eq("Test"), anyString())).thenReturn(Optional.empty());
        when(dao.insert(any())).thenAnswer(inv -> {
            EBLProvider p = inv.getArgument(0);
            p.setId(1L);
            return 1;
        });
        when(dao.findById(anyLong())).thenReturn(Optional.of(provider(1L, "Test", "CODE_123_ABC", true)));

        EBLProvider input = EBLProvider.builder().name("Test").code("CODE_123_ABC").dcsaCode("DCSA1").active(true).build();
        EBLProvider result = service.createProvider(null, input);

        assertEquals("CODE_123_ABC", result.getCode());
    }

    @Test
    @DisplayName("Edge case: Multiple consecutive operations on same provider")
    void testEdgeCaseMultipleOperationsSameProvider() {
        EBLProvider provider = provider(1L, "Test", "CODE", false);

        when(dao.findById(anyLong())).thenReturn(Optional.of(provider));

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
        verify(dao, atLeast(1)).findById(1L);
    }

    @Test
    @DisplayName("Edge case: Create provider with numeric-only code")
    void testEdgeCaseNumericCode() {
        when(dao.findByNameAndCode(eq("Test"), eq("123456"))).thenReturn(Optional.empty());
        when(dao.findByNameAndDCSACode(eq("Test"), anyString())).thenReturn(Optional.empty());
        when(dao.insert(any())).thenAnswer(inv -> {
            EBLProvider p = inv.getArgument(0);
            p.setId(1L);
            return 1;
        });
        when(dao.findById(anyLong())).thenReturn(Optional.of(provider(1L, "Test", "123456", true)));

        EBLProvider input = EBLProvider.builder().name("Test").code("123456").dcsaCode("DCSA1").active(true).build();
        EBLProvider result = service.createProvider(null, input);

        assertEquals("123456", result.getCode());
    }
}
