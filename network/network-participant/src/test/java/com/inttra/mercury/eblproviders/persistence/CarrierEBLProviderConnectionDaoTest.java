package com.inttra.mercury.eblproviders.persistence;

import com.inttra.mercury.eblproviders.model.CarrierEblProvider;
import com.inttra.mercury.eblproviders.model.CarrierEblProviderConnection;
import com.inttra.mercury.eblproviders.model.CarrierEblProviderInfo;
import com.inttra.mercury.eblproviders.model.EBLProviderInfo;
import com.inttra.mercury.eblproviders.persistence.mapper.CarrierEBLProviderConnectionMapper;
import com.inttra.mercury.eblproviders.persistence.mapper.CarrierEBLProviderConnectionReadMapper;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.parallel.Execution;
import org.junit.jupiter.api.parallel.ExecutionMode;
import org.mockito.Mockito;

import java.util.List;
import java.util.Optional;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Tests for {@link CarrierEBLProviderConnectionDao} ensuring delegation to
 * underlying mappers.
 * Includes performance and concurrency patterns per custom guidelines.
 */
@Execution(ExecutionMode.CONCURRENT)
@DisplayName("CarrierEBLProviderConnectionDao Tests")
@lombok.extern.slf4j.Slf4j
class CarrierEBLProviderConnectionDaoTest {

    private CarrierEBLProviderConnectionMapper writeMapper;
    private CarrierEBLProviderConnectionReadMapper readMapper;
    private CarrierEBLProviderConnectionDao dao;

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

    @Test
    @DisplayName("findAllActiveCarrierEblProvidersInfo delegates to read mapper")
    void testFindAllActiveCarrierEblProvidersInfo() {
        List<CarrierEblProviderInfo> list = List.of(CarrierEblProviderInfo.builder()
                        .carrierScac("SCAC1")
                        .eblProviders(List.of(EBLProviderInfo.builder()
                                        .name("WaveBL")
                                        .value("WL")
                                        .build()))
                        .build());
        when(readMapper.findAllActiveCarrierEblProvidersInfo()).thenReturn(list);
        List<CarrierEblProviderInfo> result = dao.findAllActiveCarrierEblProvidersInfo();
        assertEquals(1, result.size());
        verify(readMapper).findAllActiveCarrierEblProvidersInfo();
    }

    @Test
    @DisplayName("findAllActiveCarrierEblProvidersInfo with empty list")
    void testFindAllActiveCarrierEblProvidersInfoEmpty() {
        when(readMapper.findAllActiveCarrierEblProvidersInfo()).thenReturn(List.of());
        List<CarrierEblProviderInfo> result = dao.findAllActiveCarrierEblProvidersInfo();
        assertTrue(result.isEmpty());
        verify(readMapper).findAllActiveCarrierEblProvidersInfo();
    }

    @Test
    @DisplayName("findAllActiveCarrierEblProvidersInfo with multiple providers")
    void testFindAllActiveCarrierEblProvidersInfoMultiple() {
        List<CarrierEblProviderInfo> list = List.of(CarrierEblProviderInfo.builder()
                        .carrierScac("MAEU")
                        .eblProviders(List.of(EBLProviderInfo.builder()
                                        .name("WaveBL")
                                        .value("WL")
                                        .build(),
                                EBLProviderInfo.builder()
                                        .name("IQAX")
                                        .value("IQ")
                                        .build()))
                        .build(),
                CarrierEblProviderInfo.builder()
                        .carrierScac("MSCU")
                        .eblProviders(List.of(
                                EBLProviderInfo.builder()
                                        .name("CargoX")
                                        .value("CX")
                                        .build()))
                        .build());
        when(readMapper.findAllActiveCarrierEblProvidersInfo()).thenReturn(list);
        List<CarrierEblProviderInfo> result = dao.findAllActiveCarrierEblProvidersInfo();
        assertEquals(2, result.size());
        assertEquals("MAEU", result.get(0).getCarrierScac());
        assertEquals(2, result.get(0).getEblProviders().size());
        assertEquals("MSCU", result.get(1).getCarrierScac());
        assertEquals(1, result.get(1).getEblProviders().size());
        verify(readMapper).findAllActiveCarrierEblProvidersInfo();
    }

    @Test
    @DisplayName("findAllActiveCarrierEblProvidersInfo verifies delegation only")
    void testFindAllActiveCarrierEblProvidersInfoDelegation() {
        List<CarrierEblProviderInfo> list = List.of(CarrierEblProviderInfo.builder()
                        .carrierScac("TEST")
                        .eblProviders(List.of(
                                EBLProviderInfo.builder()
                                        .name("Provider1")
                                        .value("P1")
                                        .build()))
                        .build());
        when(readMapper.findAllActiveCarrierEblProvidersInfo()).thenReturn(list);
        dao.findAllActiveCarrierEblProvidersInfo();
        verify(readMapper, times(1)).findAllActiveCarrierEblProvidersInfo();
        verifyNoMoreInteractions(readMapper);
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
        assertTrue(duration < 2000, "Performance threshold exceeded");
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
}
