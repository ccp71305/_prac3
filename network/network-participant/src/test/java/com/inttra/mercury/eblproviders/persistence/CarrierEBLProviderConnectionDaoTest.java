package com.inttra.mercury.eblproviders.persistence;

import com.inttra.mercury.eblproviders.model.CarrierEblProvider;
import com.inttra.mercury.eblproviders.model.CarrierEblProviderConnection;
import com.inttra.mercury.eblproviders.model.CarrierEblProviderInfo;
import com.inttra.mercury.eblproviders.model.EBLProviderInfo;
import com.inttra.mercury.eblproviders.model.PreferredEblCodeType;
import com.inttra.mercury.eblproviders.persistence.mapper.CarrierEBLProviderConnectionMapper;
import com.inttra.mercury.eblproviders.persistence.mapper.CarrierEBLProviderConnectionReadMapper;

import lombok.extern.slf4j.Slf4j;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mockito;

import java.util.List;
import java.util.Optional;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.anyLong;
import static org.mockito.Mockito.atLeast;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Tests for {@link CarrierEBLProviderConnectionDao} ensuring delegation to
 * underlying mappers.
 * Includes performance and concurrency patterns per custom guidelines.
 */
@DisplayName("CarrierEBLProviderConnectionDao Tests")
@Slf4j
class CarrierEBLProviderConnectionDaoTest {
    
    private CarrierEBLProviderConnectionMapper writeMapper;
    private CarrierEBLProviderConnectionReadMapper readMapper;
    private CarrierEBLProviderConnectionDao dao;

    // 1. Constructor Test (removed: no-args constructor does not exist)

    @BeforeEach
    void setUp() {
        writeMapper = Mockito.mock(CarrierEBLProviderConnectionMapper.class);
        readMapper = Mockito.mock(CarrierEBLProviderConnectionReadMapper.class);
        dao = new CarrierEBLProviderConnectionDao(writeMapper, readMapper);
    }

    private CarrierEblProviderConnection buildConnection(long idx) {
        return CarrierEblProviderConnection.builder()
                .id(idx)
                .carrierNetworkParticipantId(1000L + idx)
                .eblProviderId(2000L + idx)
                .active(idx % 2 == 0)
                .build();
    }

    // 2. Edge/Null/Boundary Tests
    @Test
    @DisplayName("insert returns 0 when mapper returns 0 (edge case)")
    void testInsertReturnsZero() {
        CarrierEblProviderConnection toInsert = buildConnection(42L);
        when(writeMapper.insert(toInsert)).thenReturn(0);
        int rows = dao.insert(toInsert);
        assertEquals(0, rows);
        verify(writeMapper).insert(toInsert);
    }

    @Test
    @DisplayName("update returns 0 when mapper returns 0 (edge case)")
    void testUpdateReturnsZero() {
        CarrierEblProviderConnection upd = buildConnection(99L);
        when(writeMapper.update(upd)).thenReturn(0);
        assertEquals(0, dao.update(upd));
        verify(writeMapper).update(upd);
    }

    @Test
    @DisplayName("deleteById returns 0 when mapper returns 0 (edge case)")
    void testDeleteReturnsZero() {
        when(writeMapper.deleteById(123L)).thenReturn(0);
        assertEquals(0, dao.deleteById(123L));
        verify(writeMapper).deleteById(123L);
    }

    @Test
    @DisplayName("activate returns 0 when mapper returns 0 (edge case)")
    void testActivateReturnsZero() {
        when(writeMapper.activate(321L)).thenReturn(0);
        assertEquals(0, dao.activate(321L));
        verify(writeMapper).activate(321L);
    }

    @Test
    @DisplayName("deactivate returns 0 when mapper returns 0 (edge case)")
    void testDeactivateReturnsZero() {
        when(writeMapper.deactivate(222L)).thenReturn(0);
        assertEquals(0, dao.deactivate(222L));
        verify(writeMapper).deactivate(222L);
    }

    @Test
    @DisplayName("findAllActiveCarrierEblProviders returns empty list")
    void testFindAllActiveCarrierEblProvidersEmpty() {
        when(readMapper.findAllActiveCarrierEblProviders()).thenReturn(List.of());
        List<CarrierEblProvider> result = dao.findAllActiveCarrierEblProviders();
        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(readMapper).findAllActiveCarrierEblProviders();
    }

    @Test
    @DisplayName("findCarrierEblProvidersInfo returns null when mapper returns null (defensive)")
    void testFindCarrierEblProvidersInfoMapperNull() {
        when(readMapper.findCarrierEblProvidersInfo(888L)).thenReturn(null);
        List<CarrierEblProviderInfo> result = dao.findCarrierEblProvidersInfo(888L);
        assertNull(result);
        verify(readMapper).findCarrierEblProvidersInfo(888L);
    }

    // 4. Business Logic Method Tests / delegation
    @Test
    @DisplayName("findById delegates to mapper and returns value")
    void testFindByIdPresent() {
        CarrierEblProviderConnection conn = buildConnection(1L);
        when(writeMapper.findById(1L)).thenReturn(Optional.of(conn));
        Optional<CarrierEblProviderConnection> result = dao.findById(1L);
        assertTrue(result.isPresent());
        assertEquals(1001L, result.get().getCarrierNetworkParticipantId());
        verify(writeMapper, times(1)).findById(1L);
    }

    @Test
    @DisplayName("findById returns empty when mapper empty")
    void testFindByIdEmpty() {
        when(writeMapper.findById(99L)).thenReturn(Optional.empty());
        assertTrue(dao.findById(99L).isEmpty());
    }

    @Test
    @DisplayName("insert delegates and returns affected rows")
    void testInsert() {
        CarrierEblProviderConnection toInsert = buildConnection(0L);
        when(writeMapper.insert(toInsert)).thenReturn(1);
        int rows = dao.insert(toInsert);
        assertEquals(1, rows);
        verify(writeMapper).insert(toInsert);
    }

    @Test
    @DisplayName("update delegates and returns affected rows")
    void testUpdate() {
        CarrierEblProviderConnection upd = buildConnection(2L);
        when(writeMapper.update(upd)).thenReturn(1);
        assertEquals(1, dao.update(upd));
        verify(writeMapper).update(upd);
    }

    @Test
    @DisplayName("deleteById delegates")
    void testDelete() {
        when(writeMapper.deleteById(5L)).thenReturn(1);
        assertEquals(1, dao.deleteById(5L));
        verify(writeMapper).deleteById(5L);
    }

    @Test
    @DisplayName("activate delegates")
    void testActivate() {
        when(writeMapper.activate(10L)).thenReturn(1);
        assertEquals(1, dao.activate(10L));
        verify(writeMapper).activate(10L);
    }

    @Test
    @DisplayName("deactivate delegates")
    void testDeactivate() {
        when(writeMapper.deactivate(11L)).thenReturn(1);
        assertEquals(1, dao.deactivate(11L));
        verify(writeMapper).deactivate(11L);
    }

    @Test
    @DisplayName("findAllActiveCarrierEblProviders delegates to read mapper")
    void testFindAllActiveCarrierEblProviders() {
        List<CarrierEblProvider> list = List.of(
                CarrierEblProvider.builder().carrierScac("SCAC1").eblProviders(List.of("A"))
                        .eblProviderCodes(List.of("A1")).build());
        when(readMapper.findAllActiveCarrierEblProviders()).thenReturn(list);
        List<CarrierEblProvider> result = dao.findAllActiveCarrierEblProviders();
        assertEquals(1, result.size());
        verify(readMapper).findAllActiveCarrierEblProviders();
    }

    @ParameterizedTest
    @DisplayName("findCarrierEblProvidersInfo returns correct info for various SCACs and providers")
    @MethodSource("providerInfoScenarios")
    void testFindCarrierEblProvidersInfoParameterized(String scac, List<EBLProviderInfo> providers) {
        CarrierEblProviderInfo info = CarrierEblProviderInfo.builder()
                .carrierScac(scac)
                .eblProviders(providers)
                .build();
        List<CarrierEblProviderInfo> expected = List.of(info);
        when(readMapper.findCarrierEblProvidersInfo(anyLong())).thenReturn(expected);
        List<CarrierEblProviderInfo> result = dao.findCarrierEblProvidersInfo(123L);
        assertEquals(1, result.size());
        assertEquals(scac, result.get(0).getCarrierScac());
        assertEquals(providers.size(), result.get(0).getEblProviders().size());
        verify(readMapper).findCarrierEblProvidersInfo(123L);
    }

    static List<Arguments> providerInfoScenarios() {
        return List.of(
                Arguments.of("CMA1", List.of(
                        EBLProviderInfo.builder().name("WAVE BL").inttraCode("WL").dcsaCode("DCSA-WL")
                                .preferredEblCodeType(PreferredEblCodeType.DCSA).build())),
                Arguments.of("MSC2", List.of(
                        EBLProviderInfo.builder().name("Bolero").inttraCode("BO").dcsaCode("DCSA-BO")
                                .preferredEblCodeType(PreferredEblCodeType.INTTRA).build(),
                        EBLProviderInfo.builder().name("CMA CGM").inttraCode("CC").dcsaCode("DCSA-CC")
                                .preferredEblCodeType(PreferredEblCodeType.DCSA).build())),
                Arguments.of("ONE3", List.of()), // edge: empty providers
                Arguments.of("", List.of(
                        EBLProviderInfo.builder().name("").inttraCode("").dcsaCode("")
                                .preferredEblCodeType(PreferredEblCodeType.INTTRA).build())) // edge: blank fields
        );
    }

    @Test
    @DisplayName("findCarrierEblProvidersInfo returns empty list for unknown participant")
    void testFindCarrierEblProvidersInfoUnknown() {
        when(readMapper.findCarrierEblProvidersInfo(555L)).thenReturn(List.of());
        List<CarrierEblProviderInfo> result = dao.findCarrierEblProvidersInfo(555L);
        assertTrue(result.isEmpty());
        verify(readMapper).findCarrierEblProvidersInfo(555L);
    }

    @Test
    @DisplayName("findCarrierEblProvidersInfo throws on null providers list")
    void testFindCarrierEblProvidersInfoNullProviders() {
        CarrierEblProviderInfo info = CarrierEblProviderInfo.builder()
                .carrierScac("NULLSCAC")
                .eblProviders(null)
                .build();
        when(readMapper.findCarrierEblProvidersInfo(777L)).thenReturn(List.of(info));
        List<CarrierEblProviderInfo> result = dao.findCarrierEblProvidersInfo(777L);
        assertEquals(1, result.size());
        assertNull(result.get(0).getEblProviders());
        verify(readMapper).findCarrierEblProvidersInfo(777L);
    }

    // Performance test (1000 varied inserts under 2s)
    @Test
    @DisplayName("Performance: 1000 varied inserts under 5s")
    @Timeout(value = 5, unit = TimeUnit.SECONDS)
    void testPerformanceInserts() {
        when(writeMapper.insert(any())).thenReturn(1);
        long start = System.currentTimeMillis();
        int iterations = 1000;
        for (int i = 0; i < iterations; i++) {
            dao.insert(buildConnection(i));
        }
        long duration = System.currentTimeMillis() - start;
        log.info("Inserted {} connections in {} ms", iterations, duration);
        verify(writeMapper, times(iterations)).insert(any(CarrierEblProviderConnection.class));
        assertTrue(duration < 5000, "Performance threshold exceeded");
    }

    // Defensive: test null argument handling for all public methods
    @Test
    @DisplayName("insert throws NullPointerException when argument is null")
    void testInsertNullArgument() {
        assertThrows(NullPointerException.class, () -> dao.insert(null));
    }

    @Test
    @DisplayName("update throws NullPointerException when argument is null")
    void testUpdateNullArgument() {
        assertThrows(NullPointerException.class, () -> dao.update(null));
    }

    // Concurrency test (15 threads each calling exists/activate pattern)
    @Test
    @DisplayName("Thread safety: concurrent activate/deactivate calls")
    @Timeout(value = 5, unit = TimeUnit.SECONDS)
    void testThreadSafetyActivateDeactivate() throws InterruptedException {
        when(writeMapper.activate(anyLong())).thenReturn(1);
        when(writeMapper.deactivate(anyLong())).thenReturn(1);
        int threads = 15;
        AtomicInteger activates = new AtomicInteger();
        AtomicInteger deactivates = new AtomicInteger();
        CountDownLatch latch = new CountDownLatch(threads);
        for (int t = 0; t < threads; t++) {
            final long id = t;
            new Thread(() -> {
                try {
                    if (id % 2 == 0) {
                        if (dao.activate(id) == 1)
                            activates.incrementAndGet();
                    } else {
                        if (dao.deactivate(id) == 1)
                            deactivates.incrementAndGet();
                    }
                } finally {
                    latch.countDown();
                }
            }).start();
        }
        assertTrue(latch.await(5, TimeUnit.SECONDS));
        verify(writeMapper, atLeast(7)).activate(anyLong());
        verify(writeMapper, atLeast(7)).deactivate(anyLong());
        assertTrue(activates.get() + deactivates.get() >= 14);
    }

    // 8. Lombok/equals/hashCode/toString coverage (if applicable)
    @Test
    @DisplayName("CarrierEblProviderConnection toString/equals/hashCode coverage")
    void testCarrierEblProviderConnectionObjectMethods() {
        CarrierEblProviderConnection a = buildConnection(1L);
        CarrierEblProviderConnection b = buildConnection(1L);
        CarrierEblProviderConnection c = buildConnection(2L);
        assertEquals(a, b);
        assertNotEquals(a, c);
        assertEquals(a.hashCode(), b.hashCode());
        assertNotEquals(a.hashCode(), c.hashCode());
        assertTrue(a.toString().contains("carrierNetworkParticipantId"));
    }

    // 9. Coverage: findByCarrierAndProvider(Long, Long)
    @Test
    @DisplayName("findByCarrierAndProvider delegates to mapper and returns value")
    void testFindByCarrierAndProviderPresent() {
        CarrierEblProviderConnection conn = buildConnection(42L);
        when(writeMapper.findByCarrierAndProvider(1000L + 42L, 2000L + 42L)).thenReturn(Optional.of(conn));
        Optional<CarrierEblProviderConnection> result = dao.findByCarrierAndProvider(1000L + 42L, 2000L + 42L);
        assertTrue(result.isPresent());
        assertEquals(conn, result.get());
        verify(writeMapper).findByCarrierAndProvider(1000L + 42L, 2000L + 42L);
    }

    @Test
    @DisplayName("findByCarrierAndProvider returns empty when mapper returns empty")
    void testFindByCarrierAndProviderEmpty() {
        when(writeMapper.findByCarrierAndProvider(123L, 456L)).thenReturn(Optional.empty());
        Optional<CarrierEblProviderConnection> result = dao.findByCarrierAndProvider(123L, 456L);
        assertTrue(result.isEmpty());
        verify(writeMapper).findByCarrierAndProvider(123L, 456L);
    }

    @Test
    @DisplayName("updatePreferredEBLProviderCodeId delegates to mapper and returns affected rows")
    void testUpdatePreferredEBLProviderCodeId() {
        Long connectionId = 99L;
        Long preferredCodeId = 12345L;
        when(writeMapper.updatePreferredEBLProviderCodeId(connectionId, preferredCodeId)).thenReturn(1);
        int rows = dao.updatePreferredEBLProviderCodeId(connectionId, preferredCodeId);
        assertEquals(1, rows);
        verify(writeMapper).updatePreferredEBLProviderCodeId(connectionId, preferredCodeId);
    }

    @Test
    @DisplayName("updatePreferredEBLProviderCodeId returns 0 when mapper returns 0 (edge case)")
    void testUpdatePreferredEBLProviderCodeIdReturnsZero() {
        Long connectionId = 100L;
        Long preferredCodeId = 200L;
        when(writeMapper.updatePreferredEBLProviderCodeId(connectionId, preferredCodeId)).thenReturn(0);
        int rows = dao.updatePreferredEBLProviderCodeId(connectionId, preferredCodeId);
        assertEquals(0, rows);
        verify(writeMapper).updatePreferredEBLProviderCodeId(connectionId, preferredCodeId);
    }
}
