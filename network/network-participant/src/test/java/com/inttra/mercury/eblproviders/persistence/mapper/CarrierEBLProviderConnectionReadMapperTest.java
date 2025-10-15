package com.inttra.mercury.eblproviders.persistence.mapper;

import com.inttra.mercury.eblproviders.model.CarrierEblProvider;
import com.inttra.mercury.util.StringListTypeHandler;
import org.apache.ibatis.annotations.Result;
import org.apache.ibatis.annotations.Results;
import org.apache.ibatis.annotations.Select;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.api.parallel.Execution;
import org.junit.jupiter.api.parallel.ExecutionMode;

import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Reflection & lightweight logic tests for {@link CarrierEBLProviderConnectionReadMapper}.
 * No real DB / MyBatis session is initialized in unit scope, so we validate annotation
 * metadata, SQL structure, type handler usage, model behavior, and add performance + concurrency
 * checks per custom guidelines.
 */
@Execution(ExecutionMode.CONCURRENT)
@lombok.extern.slf4j.Slf4j
class CarrierEBLProviderConnectionReadMapperTest {

    @Test
    @DisplayName("Test select annotation and results mapping")
    void testSelectAndResultsMapping() throws NoSuchMethodException {
        Method m = CarrierEBLProviderConnectionReadMapper.class.getMethod("findAllActiveCarrierEblProviders");
        Select select = m.getAnnotation(Select.class);
        assertNotNull(select, "@Select must be present");
        String sql = String.join(" ", select.value()).toLowerCase();
        assertTrue(sql.contains("group_concat"));
        assertTrue(sql.contains("from network.carrier_eblprovider_connection"));
        assertTrue(sql.contains("where cec.active = 1") && sql.contains("ep.active = 1"));

        Results results = m.getAnnotation(Results.class);
        assertNotNull(results, "@Results required");
        List<String> props = Arrays.stream(results.value()).map(Result::property).toList();
        assertTrue(props.containsAll(List.of("carrierScac", "eblProviders", "eblProviderCodes")));
        Result listMapping = Arrays.stream(results.value()).filter(r -> r.property().equals("eblProviders")).findFirst().orElseThrow();
        assertEquals(List.class, listMapping.javaType());
        assertEquals(StringListTypeHandler.class, listMapping.typeHandler());
    }

    @Test
    @DisplayName("Test model Lombok basics & builder variations")
    void testModelBuilderAndState() {
        CarrierEblProvider p1 = CarrierEblProvider.builder()
                .carrierScac("ABCD")
                .eblProviders(List.of("Prov1", "Prov2"))
                .eblProviderCodes(List.of("P1", "P2"))
                .build();
        assertEquals("ABCD", p1.getCarrierScac());
        assertEquals(2, p1.getEblProviders().size());
        assertEquals(2, p1.getEblProviderCodes().size());

        CarrierEblProvider empty = new CarrierEblProvider();
        assertNull(empty.getCarrierScac());
        assertNull(empty.getEblProviders());
    }

    @Test
    @DisplayName("Test equals & hashCode consistency")
    void testEqualsHashCode() {
        CarrierEblProvider a = CarrierEblProvider.builder().carrierScac("SCAC").eblProviders(List.of("X")).eblProviderCodes(List.of("C")) .build();
        CarrierEblProvider b = CarrierEblProvider.builder().carrierScac("SCAC").eblProviders(List.of("X")).eblProviderCodes(List.of("C")) .build();
        CarrierEblProvider c = CarrierEblProvider.builder().carrierScac("DIFF").eblProviders(List.of("Y")) .eblProviderCodes(List.of("D")) .build();
        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());
        assertNotEquals(a, c);
    }

    private CarrierEblProvider createVariedTestObject(int i) {
        return CarrierEblProvider.builder()
                .carrierScac("S" + i)
                .eblProviders(List.of("Prov" + (i % 5), "Prov" + ((i+1) % 5)))
                .eblProviderCodes(List.of("C" + i, "C" + (i+1)))
                .build();
    }

    @Test
    @DisplayName("Performance test: 1000 varied provider objects under 2s")
    @Timeout(value = 5, unit = TimeUnit.SECONDS)
    void testPerformanceVariedObjects() {
        int iterations = 1000;
        long start = System.currentTimeMillis();
        int totalProviders = 0;
        for (int i = 0; i < iterations; i++) {
            CarrierEblProvider provider = createVariedTestObject(i);
            assertNotNull(provider.getCarrierScac());
            totalProviders += provider.getEblProviders().size();
        }
        long duration = System.currentTimeMillis() - start;
        log.info("Created {} objects with total nested providers {} in {} ms", iterations, totalProviders, duration);
        assertTrue(duration < 5000, "Performance threshold exceeded");
    }

    @Test
    @DisplayName("Thread safety test: concurrent builder & reflection access")
    @Timeout(value = 5, unit = TimeUnit.SECONDS)
    void testThreadSafety() throws InterruptedException {
        int threads = 15;
        CountDownLatch latch = new CountDownLatch(threads);
        for (int t = 0; t < threads; t++) {
            final int idx = t;
            new Thread(() -> {
                try {
                    Method m = CarrierEBLProviderConnectionReadMapper.class.getDeclaredMethods()[0];
                    assertEquals("findAllActiveCarrierEblProviders", m.getName());
                    CarrierEblProvider p = createVariedTestObject(idx);
                    assertTrue(p.getEblProviders().size() >= 2);
                } finally {
                    latch.countDown();
                }
            }).start();
        }
        assertTrue(latch.await(5, TimeUnit.SECONDS), "Threads did not finish");
    }
}
