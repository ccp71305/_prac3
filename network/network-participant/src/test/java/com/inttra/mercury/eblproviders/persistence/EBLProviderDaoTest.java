package com.inttra.mercury.eblproviders.persistence;

import com.inttra.mercury.eblproviders.model.EBLProvider;
import com.inttra.mercury.eblproviders.persistence.mapper.EBLProviderMapper;
import org.junit.jupiter.api.*;
import org.mockito.InOrder;
import org.mockito.Mockito;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for {@link EBLProviderDao} covering delegation, edge cases,
 * performance and concurrency.
 */
class EBLProviderDaoTest {

    
    private EBLProviderMapper mapper;
    private EBLProviderDao dao;

    @BeforeEach
    void setUp() {
        mapper = mock(EBLProviderMapper.class);
        dao = new EBLProviderDao(mapper);
    }

    private EBLProvider buildProvider(long id) {
        return EBLProvider.builder()
                .id(id)
                .name("Provider" + id)
                .code("P" + id)
                .active(Boolean.TRUE)
                .build();
    }

    @Test
    @DisplayName("Constructor stores mapper reference")
    void testConstructor() throws Exception {
        var field = EBLProviderDao.class.getDeclaredField("eblProviderMapper");
        field.setAccessible(true);
        assertSame(mapper, field.get(dao));
    }

    @Test
    @DisplayName("findById delegates and returns Optional present")
    void testFindByIdPresent() {
        EBLProvider provider = buildProvider(5L);
        when(mapper.findById(5L)).thenReturn(Optional.of(provider));
        Optional<EBLProvider> result = dao.findById(5L);
        assertTrue(result.isPresent());
        assertEquals("Provider5", result.get().getName());
        verify(mapper).findById(5L);
    }

    @Test
    @DisplayName("findById returns empty Optional")
    void testFindByIdEmpty() {
        when(mapper.findById(9L)).thenReturn(Optional.empty());
        assertTrue(dao.findById(9L).isEmpty());
        verify(mapper).findById(9L);
    }

    @Test
    @DisplayName("findByNameAndCode delegates")
    void testFindByNameAndCode() {
        when(mapper.findByNameAndCode("A", "B")).thenReturn(Optional.of(buildProvider(1L)));
        assertTrue(dao.findByNameAndCode("A", "B").isPresent());
        verify(mapper).findByNameAndCode("A", "B");
    }

    @Test
    @DisplayName("findByNameAndDCSACode delegates")
    void testFindByNameAndDCSACode() {
        EBLProvider provider = buildProvider(42L);
        when(mapper.findByNameAndDCSACode("ProviderX", "DCSA42")).thenReturn(Optional.of(provider));
        Optional<EBLProvider> result = dao.findByNameAndDCSACode("ProviderX", "DCSA42");
        assertTrue(result.isPresent());
        assertEquals("Provider42", result.get().getName());
        verify(mapper).findByNameAndDCSACode("ProviderX", "DCSA42");
    }

    @Test
    @DisplayName("insert delegates and returns affected rows")
    void testInsert() {
        EBLProvider provider = buildProvider(0L);
        when(mapper.insert(provider)).thenAnswer(inv -> {
            provider.setId(10L);
            return 1;
        });
        int rows = dao.insert(provider);
        assertEquals(1, rows);
        assertEquals(10L, provider.getId());
        verify(mapper).insert(provider);
    }

    @Test
    @DisplayName("update delegates")
    void testUpdate() {
        EBLProvider provider = buildProvider(11L);
        when(mapper.update(provider)).thenReturn(1);
        assertEquals(1, dao.update(provider));
        verify(mapper).update(provider);
    }

    @Test
    @DisplayName("deleteById delegates")
    void testDeleteById() {
        when(mapper.deleteById(3L)).thenReturn(1);
        assertEquals(1, dao.deleteById(3L));
        verify(mapper).deleteById(3L);
    }

    @Test
    @DisplayName("findAllActive delegates and returns list")
    void testFindAllActive() {
        when(mapper.findAllActive()).thenReturn(Arrays.asList(buildProvider(1L), buildProvider(2L)));
        List<EBLProvider> list = dao.findAllActive();
        assertEquals(2, list.size());
        verify(mapper).findAllActive();
    }

    @Test
    @DisplayName("findAll delegates and returns empty list")
    void testFindAllEmpty() {
        when(mapper.findAll()).thenReturn(Collections.emptyList());
        assertTrue(dao.findAll().isEmpty());
        verify(mapper).findAll();
    }

    @Test
    @DisplayName("activate delegates in order of call sequence")
    void testActivateOrder() {
        when(mapper.activate(anyLong(), anyString())).thenReturn(1);
        when(mapper.deactivate(anyLong(), anyString())).thenReturn(1);
        int a = dao.activate(7L, "Test-User");
        int d = dao.deactivate(7L, "Test-User");
        assertEquals(1, a);
        assertEquals(1, d);
        InOrder inOrder = Mockito.inOrder(mapper);
        inOrder.verify(mapper).activate(7L, "Test-User");
        inOrder.verify(mapper).deactivate(7L, "Test-User");
    }

    @Test
    @DisplayName("existsAndActive delegates and returns true")
    void testExistsAndActive() {
        when(mapper.existsAndActive(15L)).thenReturn(true);
        assertTrue(dao.existsAndActive(15L));
        verify(mapper).existsAndActive(15L);
    }

    @Test
    @DisplayName("Performance: 1000 inserts under 5s")
    @Timeout(value = 5, unit = TimeUnit.SECONDS)
    void testPerformanceInserts() {
        when(mapper.insert(any())).thenReturn(1);
        for (int i = 0; i < 1000; i++) {
            dao.insert(buildProvider(i));
        }
        verify(mapper, times(1000)).insert(any());
    }

    @Test
    @DisplayName("Concurrency: activate/deactivate and exists checks")
    @Timeout(value = 3, unit = TimeUnit.SECONDS)
    void testConcurrencyActivateDeactivateExists() throws InterruptedException {
        when(mapper.activate(anyLong(), anyString())).thenReturn(1);
        when(mapper.deactivate(anyLong(), anyString())).thenReturn(1);
        when(mapper.existsAndActive(anyLong())).thenAnswer(inv -> ((Long) inv.getArgument(0)) % 2 == 0);
        int threads = 15;
        CountDownLatch latch = new CountDownLatch(threads);
        AtomicInteger activeChecks = new AtomicInteger();
        for (int t = 0; t < threads; t++) {
            final long id = t;
            new Thread(() -> {
                try {
                    if (id % 2 == 0) {
                        dao.activate(id, "Test-User");
                    } else {
                        dao.deactivate(id, "Test-User");
                    }
                    if (dao.existsAndActive(id)) {
                        activeChecks.incrementAndGet();
                    }
                } finally {
                    latch.countDown();
                }
            }).start();
        }
        assertTrue(latch.await(3, TimeUnit.SECONDS));
        verify(mapper, atLeast(7)).activate(anyLong(), anyString());
        verify(mapper, atLeast(7)).deactivate(anyLong(), anyString());
        verify(mapper, times(threads)).existsAndActive(anyLong());
        assertTrue(activeChecks.get() >= 7);
    }

    // ==========================================
    // EDGE CASE TESTS
    // ==========================================

    @Test
    @DisplayName("findByNameAndCode with empty strings returns empty")
    void testFindByNameAndCodeEmptyStrings() {
        when(mapper.findByNameAndCode("", "")).thenReturn(Optional.empty());
        assertTrue(dao.findByNameAndCode("", "").isEmpty());
        verify(mapper).findByNameAndCode("", "");
    }

    @Test
    @DisplayName("findByNameAndCode with special characters")
    void testFindByNameAndCodeSpecialCharacters() {
        String specialName = "Provider@#$%";
        String specialCode = "P@123";
        when(mapper.findByNameAndCode(specialName, specialCode)).thenReturn(Optional.of(buildProvider(99L)));
        assertTrue(dao.findByNameAndCode(specialName, specialCode).isPresent());
        verify(mapper).findByNameAndCode(specialName, specialCode);
    }

    @Test
    @DisplayName("findByNameAndCode with very long strings")
    void testFindByNameAndCodeLongStrings() {
        String longName = "A".repeat(1000);
        String longCode = "C".repeat(500);
        when(mapper.findByNameAndCode(longName, longCode)).thenReturn(Optional.empty());
        assertTrue(dao.findByNameAndCode(longName, longCode).isEmpty());
        verify(mapper).findByNameAndCode(longName, longCode);
    }

    @Test
    @DisplayName("insert with zero ID gets assigned new ID")
    void testInsertWithZeroId() {
        EBLProvider provider = buildProvider(0L);
        when(mapper.insert(any())).thenAnswer(inv -> {
            EBLProvider p = inv.getArgument(0);
            p.setId(100L);
            return 1;
        });
        int result = dao.insert(provider);
        assertEquals(1, result);
        assertEquals(100L, provider.getId());
        verify(mapper).insert(provider);
    }

    @Test
    @DisplayName("insert returns 0 when no rows affected")
    void testInsertNoRowsAffected() {
        EBLProvider provider = buildProvider(0L);
        when(mapper.insert(provider)).thenReturn(0);
        assertEquals(0, dao.insert(provider));
        verify(mapper).insert(provider);
    }

    @Test
    @DisplayName("update returns 0 when provider not found")
    void testUpdateNotFound() {
        EBLProvider provider = buildProvider(999L);
        when(mapper.update(provider)).thenReturn(0);
        assertEquals(0, dao.update(provider));
        verify(mapper).update(provider);
    }

    @Test
    @DisplayName("deleteById returns 0 when provider not found")
    void testDeleteByIdNotFound() {
        when(mapper.deleteById(888L)).thenReturn(0);
        assertEquals(0, dao.deleteById(888L));
        verify(mapper).deleteById(888L);
    }

    @Test
    @DisplayName("activate returns 0 when provider not found")
    void testActivateNotFound() {
        when(mapper.activate(777L, "Test-User")).thenReturn(0);
        assertEquals(0, dao.activate(777L, "Test-User"));
        verify(mapper).activate(777L, "Test-User");
    }

    @Test
    @DisplayName("deactivate returns 0 when provider not found")
    void testDeactivateNotFound() {
        when(mapper.deactivate(666L, "Test-User")).thenReturn(0);
        assertEquals(0, dao.deactivate(666L, "Test-User"));
        verify(mapper).deactivate(666L, "Test-User");
    }

    @Test
    @DisplayName("existsAndActive returns false for non-existent provider")
    void testExistsAndActiveFalse() {
        when(mapper.existsAndActive(555L)).thenReturn(false);
        assertFalse(dao.existsAndActive(555L));
        verify(mapper).existsAndActive(555L);
    }

    @Test
    @DisplayName("findAllActive returns non-empty list")
    void testFindAllActiveNonEmpty() {
        List<EBLProvider> providers = Arrays.asList(buildProvider(1L), buildProvider(2L), buildProvider(3L));
        when(mapper.findAllActive()).thenReturn(providers);
        List<EBLProvider> result = dao.findAllActive();
        assertEquals(3, result.size());
        assertEquals("Provider1", result.get(0).getName());
        verify(mapper).findAllActive();
    }

    @Test
    @DisplayName("findAll returns non-empty list")
    void testFindAllNonEmpty() {
        List<EBLProvider> providers = Arrays.asList(buildProvider(1L), buildProvider(2L));
        when(mapper.findAll()).thenReturn(providers);
        List<EBLProvider> result = dao.findAll();
        assertEquals(2, result.size());
        verify(mapper).findAll();
    }

    // ==========================================
    // EXCEPTION HANDLING TESTS
    // ==========================================

    @Test
    @DisplayName("findById throws exception when mapper fails")
    void testFindByIdMapperException() {
        when(mapper.findById(anyLong())).thenThrow(new RuntimeException("Database connection failed"));
        assertThrows(RuntimeException.class, () -> dao.findById(1L));
        verify(mapper).findById(1L);
    }

    @Test
    @DisplayName("insert throws exception when mapper fails")
    void testInsertMapperException() {
        EBLProvider provider = buildProvider(0L);
        when(mapper.insert(any())).thenThrow(new RuntimeException("Constraint violation"));
        assertThrows(RuntimeException.class, () -> dao.insert(provider));
        verify(mapper).insert(provider);
    }

    @Test
    @DisplayName("update throws exception when mapper fails")
    void testUpdateMapperException() {
        EBLProvider provider = buildProvider(1L);
        when(mapper.update(any())).thenThrow(new RuntimeException("Optimistic locking failure"));
        assertThrows(RuntimeException.class, () -> dao.update(provider));
        verify(mapper).update(provider);
    }

    @Test
    @DisplayName("deleteById throws exception when mapper fails")
    void testDeleteByIdMapperException() {
        when(mapper.deleteById(anyLong())).thenThrow(new RuntimeException("Foreign key constraint"));
        assertThrows(RuntimeException.class, () -> dao.deleteById(1L));
        verify(mapper).deleteById(1L);
    }

    // ==========================================
    // PERFORMANCE TEST WITH DATA VARIATION
    // ==========================================

    @Test
    @DisplayName("Performance: 1000 varied findById operations under 5s")
    @Timeout(value = 5, unit = TimeUnit.SECONDS)
    void testPerformanceFindByIdVaried() {
        // Setup varying responses
        for (long i = 0; i < 1000; i++) {
            when(mapper.findById(i)).thenReturn(i % 3 == 0 ? Optional.of(buildProvider(i)) : Optional.empty());
        }

        long startTime = System.currentTimeMillis();
        int foundCount = 0;

        for (long i = 0; i < 1000; i++) {
            Optional<EBLProvider> result = dao.findById(i);
            if (result.isPresent()) {
                foundCount++;
            }
        }

        long duration = System.currentTimeMillis() - startTime;
        System.out.println("testPerformanceFindByIdVaried duration: " + duration + " ms, found: " + foundCount);
        assertTrue(foundCount > 0, "Should have found some providers");
        assertTrue(duration < 5000, "Should complete within 5 seconds");
    }

    @Test
    @DisplayName("Performance: 1000 varied update operations under 5s")
    @Timeout(value = 5, unit = TimeUnit.SECONDS)
    void testPerformanceUpdateVaried() {
        when(mapper.update(any())).thenReturn(1);

        long startTime = System.currentTimeMillis();

        for (int i = 0; i < 1000; i++) {
            EBLProvider provider = buildProvider(i);
            provider.setActive(i % 2 == 0); // Vary active status
            dao.update(provider);
        }

        long duration = System.currentTimeMillis() - startTime;
        verify(mapper, times(1000)).update(any());
        assertTrue(duration < 2000);
    }

    // ==========================================
    // METHOD CALL VERIFICATION TESTS
    // ==========================================

    @Test
    @DisplayName("Verify exact parameters passed to mapper.findByNameAndCode")
    void testFindByNameAndCodeExactParameters() {
        String expectedName = "TestProvider";
        String expectedCode = "TP001";
        when(mapper.findByNameAndCode(expectedName, expectedCode)).thenReturn(Optional.of(buildProvider(1L)));

        dao.findByNameAndCode(expectedName, expectedCode);

        verify(mapper).findByNameAndCode(eq(expectedName), eq(expectedCode));
    }

    @Test
    @DisplayName("Multiple sequential operations maintain state correctly")
    void testSequentialOperationsStateMaintained() {
        EBLProvider provider = buildProvider(0L);

        // Insert
        when(mapper.insert(any())).thenAnswer(inv -> {
            EBLProvider p = inv.getArgument(0);
            p.setId(50L);
            return 1;
        });
        dao.insert(provider);
        assertEquals(50L, provider.getId());

        // Update
        when(mapper.update(any())).thenReturn(1);
        provider.setName("UpdatedName");
        dao.update(provider);
        assertEquals("UpdatedName", provider.getName());

        // Find
        when(mapper.findById(50L)).thenReturn(Optional.of(provider));
        Optional<EBLProvider> found = dao.findById(50L);
        assertTrue(found.isPresent());
        assertEquals("UpdatedName", found.get().getName());

        // Verify call order
        InOrder inOrder = Mockito.inOrder(mapper);
        inOrder.verify(mapper).insert(any());
        inOrder.verify(mapper).update(any());
        inOrder.verify(mapper).findById(50L);
    }

    @Test
    @DisplayName("Batch operations: insert multiple providers")
    void testBatchInserts() {
        when(mapper.insert(any())).thenAnswer(inv -> {
            EBLProvider p = inv.getArgument(0);
            p.setId(p.getId() + 1000L);
            return 1;
        });

        List<EBLProvider> providers = Arrays.asList(
                buildProvider(1L),
                buildProvider(2L),
                buildProvider(3L),
                buildProvider(4L),
                buildProvider(5L));

        int totalInserted = 0;
        for (EBLProvider p : providers) {
            totalInserted += dao.insert(p);
        }

        assertEquals(5, totalInserted);
        verify(mapper, times(5)).insert(any());
    }
}
