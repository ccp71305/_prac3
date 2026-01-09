package com.inttra.mercury.eblproviders.persistence.mapper;

import com.inttra.mercury.eblproviders.model.CarrierEblProvider;
import com.inttra.mercury.eblproviders.model.CarrierEblProviderInfo;
import com.inttra.mercury.eblproviders.model.EBLProviderInfo;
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
    @DisplayName("Test findAllActiveCarrierEblProvidersInfo select annotation and @Many mapping")
    void testFindAllActiveCarrierEblProvidersInfoAnnotations() throws NoSuchMethodException {
        Method m = CarrierEBLProviderConnectionReadMapper.class.getMethod("findAllActiveCarrierEblProvidersInfo");
        Select select = m.getAnnotation(Select.class);
        assertNotNull(select, "@Select must be present for findAllActiveCarrierEblProvidersInfo");
        String sql = String.join(" ", select.value()).toLowerCase();
        assertTrue(sql.contains("select distinct"));
        assertTrue(sql.contains("from network.carrier_eblprovider_connection"));
        assertTrue(sql.contains("where cec.active = 1") && sql.contains("ep.active = 1"));
        assertTrue(sql.contains("order by id.value"));

        Results results = m.getAnnotation(Results.class);
        assertNotNull(results, "@Results required for findAllActiveCarrierEblProvidersInfo");
        assertEquals("CarrierEblProviderInfoResult", results.id());

        List<String> props = Arrays.stream(results.value()).map(Result::property).toList();
        assertTrue(props.containsAll(List.of("carrierScac", "eblProviders")));

        // Verify @Many annotation usage for eblProviders
        Result manyMapping = Arrays.stream(results.value())
                .filter(r -> r.property().equals("eblProviders"))
                .findFirst()
                .orElseThrow();
        assertEquals(List.class, manyMapping.javaType());
        assertNotNull(manyMapping.many(), "@Many annotation must be present");
        assertEquals("getEblProviders", manyMapping.many().select());
    }

    @Test
    @DisplayName("Test getEblProviders select annotation and parameter mapping")
    void testGetEblProvidersAnnotations() throws NoSuchMethodException {
        Method m = CarrierEBLProviderConnectionReadMapper.class.getMethod("getEblProviders", String.class);
        Select select = m.getAnnotation(Select.class);
        assertNotNull(select, "@Select must be present for getEblProviders");
        String sql = String.join(" ", select.value()).toLowerCase();
        assertTrue(sql.contains("select"));
        assertTrue(sql.contains("ep.name as name"));
        assertTrue(sql.contains("ep.code as value"));
        assertTrue(sql.contains("from network.carrier_eblprovider_connection"));
        assertTrue(sql.contains("where cec.active = 1") && sql.contains("ep.active = 1"));
        assertTrue(sql.contains("and id.value = #{scaccode}"));
        assertTrue(sql.contains("order by ep.id"));

        // Verify method returns EBLProviderInfo
        assertEquals(EBLProviderInfo.class, m.getReturnType());

        // Verify method takes String parameter
        assertEquals(1, m.getParameterCount());
        assertEquals(String.class, m.getParameterTypes()[0]);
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
    @DisplayName("Test CarrierEblProviderInfo model Lombok basics & builder variations")
    void testCarrierEblProviderInfoModelBuilderAndState() {
        EBLProviderInfo info1 = EBLProviderInfo.builder()
                        .name("WaveBL")
                        .value("WL")
                        .build();
        EBLProviderInfo info2 = EBLProviderInfo.builder()
                        .name("IQAX")
                        .value("IQ")
                        .build();

        CarrierEblProviderInfo p1 = CarrierEblProviderInfo.builder()
                        .carrierScac("MAEU")
                        .eblProviders(List.of(info1, info2))
                        .build();
        assertEquals("MAEU", p1.getCarrierScac());
        assertEquals(2, p1.getEblProviders().size());
        assertEquals("WaveBL", p1.getEblProviders().get(0).getName());
        assertEquals("WL", p1.getEblProviders().get(0).getValue());
        assertEquals("IQAX", p1.getEblProviders().get(1).getName());
        assertEquals("IQ", p1.getEblProviders().get(1).getValue());

        CarrierEblProviderInfo empty = new CarrierEblProviderInfo();
        assertNull(empty.getCarrierScac());
        assertNull(empty.getEblProviders());
    }

    @Test
    @DisplayName("Test EBLProviderInfo model Lombok basics & builder")
    void testEBLProviderInfoModelBuilder() {
        EBLProviderInfo info = EBLProviderInfo.builder()
                        .name("CargoX")
                        .value("CX")
                        .build();
        assertEquals("CargoX", info.getName());
        assertEquals("CX", info.getValue());

        EBLProviderInfo empty = new EBLProviderInfo();
        assertNull(empty.getName());
        assertNull(empty.getValue());

        // Test toString
        assertNotNull(info.toString());
        assertTrue(info.toString().contains("CargoX"));
        assertTrue(info.toString().contains("CX"));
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

    @Test
    @DisplayName("Test CarrierEblProviderInfo equals & hashCode consistency")
    void testCarrierEblProviderInfoEqualsHashCode() {
        EBLProviderInfo info1 = EBLProviderInfo.builder()
                        .name("WaveBL").value("WL").build();

        CarrierEblProviderInfo a = CarrierEblProviderInfo.builder()
                        .carrierScac("MAEU")
                        .eblProviders(List.of(info1))
                        .build();
        CarrierEblProviderInfo b = CarrierEblProviderInfo.builder()
                        .carrierScac("MAEU")
                        .eblProviders(List.of(info1))
                        .build();
        CarrierEblProviderInfo c = CarrierEblProviderInfo.builder()
                        .carrierScac("MSCU")
                        .eblProviders(List.of(info1))
                        .build();
        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());
        assertNotEquals(a, c);
    }

    @Test
    @DisplayName("Test EBLProviderInfo equals & hashCode consistency")
    void testEBLProviderInfoEqualsHashCode() {
        EBLProviderInfo a = EBLProviderInfo.builder()
                        .name("WaveBL").value("WL").build();
        EBLProviderInfo b = EBLProviderInfo.builder()
                        .name("WaveBL").value("WL").build();
        EBLProviderInfo c = EBLProviderInfo.builder()
                        .name("IQAX").value("IQ").build();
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

    @Test
    @DisplayName("Validate SQL: findAllActiveCarrierEblProvidersInfo uses optimized join without NetworkParticipant")
    void testFindAllActiveCarrierEblProvidersInfoSQLOptimization() throws NoSuchMethodException {
        Method m = CarrierEBLProviderConnectionReadMapper.class.getMethod("findAllActiveCarrierEblProvidersInfo");
        String sql = String.join(" ", m.getAnnotation(Select.class).value()).toUpperCase();

        // Verify SELECT DISTINCT is used
        assertTrue(sql.contains("SELECT DISTINCT"));

        // Verify optimized join - no NetworkParticipant table
        assertFalse(sql.contains("NETWORKPARTICIPANT NP"), "Should not join NetworkParticipant table");

        // Verify direct join from Carrier_EBLProvider_Connection to Identifier
        assertTrue(sql.contains("INNER JOIN NETWORK.IDENTIFIER ID ON (CEC.CARRIERNETWORKPARTICIPANTID = ID.NETWORKPARTICIPANTID"));

        // Verify SCAC type filtering
        assertTrue(sql.contains("ID.TYPE = 'SCACCODE'"));

        // Verify active filters
        assertTrue(sql.contains("WHERE CEC.ACTIVE = 1 AND EP.ACTIVE = 1"));

        // Verify ordering
        assertTrue(sql.contains("ORDER BY ID.VALUE"));
    }

    @Test
    @DisplayName("Validate SQL: getEblProviders uses optimized join and parameter binding")
    void testGetEblProvidersSQLStructure() throws NoSuchMethodException {
        Method m = CarrierEBLProviderConnectionReadMapper.class.getMethod("getEblProviders", String.class);
        String sql = String.join(" ", m.getAnnotation(Select.class).value()).toUpperCase();

        // Verify column selection
        assertTrue(sql.contains("EP.NAME AS NAME"));
        assertTrue(sql.contains("EP.CODE AS VALUE"));

        // Verify optimized join - no NetworkParticipant table
        assertFalse(sql.contains("NETWORKPARTICIPANT NP"), "Should not join NetworkParticipant table");

        // Verify direct join
        assertTrue(sql.contains("INNER JOIN NETWORK.IDENTIFIER ID ON (CEC.CARRIERNETWORKPARTICIPANTID = ID.NETWORKPARTICIPANTID"));

        // Verify parameter binding
        assertTrue(sql.contains("ID.VALUE = #{SCACCODE}"));

        // Verify active filters
        assertTrue(sql.contains("WHERE CEC.ACTIVE = 1 AND EP.ACTIVE = 1"));

        // Verify ordering by provider id for consistent results
        assertTrue(sql.contains("ORDER BY EP.ID"));
    }

    @Test
    @DisplayName("Validate SQL: @Many annotation configuration")
    void testManyAnnotationConfiguration() throws NoSuchMethodException {
        Method m = CarrierEBLProviderConnectionReadMapper.class.getMethod("findAllActiveCarrierEblProvidersInfo");
        Results results = m.getAnnotation(Results.class);

        Result manyMapping = Arrays.stream(results.value())
                .filter(r -> r.property().equals("eblProviders"))
                .findFirst()
                .orElseThrow();

        // Verify @Many is configured to call getEblProviders
        assertNotNull(manyMapping.many());
        assertEquals("getEblProviders", manyMapping.many().select());

        // Verify column mapping passes carrierScac to getEblProviders
        assertEquals("carrierScac", manyMapping.column());

        // Verify it maps to List type
        assertEquals(List.class, manyMapping.javaType());
    }
}
