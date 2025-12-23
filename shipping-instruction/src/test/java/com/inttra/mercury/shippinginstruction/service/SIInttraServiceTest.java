
package com.inttra.mercury.shippinginstruction.service;

import com.inttra.mercury.shippinginstruction.model.PackageType;
import com.inttra.mercury.shippinginstruction.model.product.billOfLading.Location;
import com.inttra.mercury.shippinginstruction.model.product.billOfLading.Reference;
import com.inttra.mercury.shippinginstruction.model.product.billOfLading.SIDetailForBillOfLading;
import com.inttra.mercury.shippinginstruction.persistence.SIInttraRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.RepeatedTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class SIInttraServiceTest {

    private SIInttraService siInttraService;
    @Mock
    private SIInttraRepository siInttraRepository;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.initMocks(this);
        siInttraService = new SIInttraService(siInttraRepository);
    }

    @Test
    @DisplayName("getPackageTypesByCodes returns map with expected codes")
    void getPackageTypesByCodes() {
        PackageType packageType1 = PackageType.builder().packageTypeId(1234).ansiCode("ANS").description("Description").edifactCode("ED").build();
        PackageType packageType2 = PackageType.builder().packageTypeId(5678).ansiCode("ED").description("Desc2").edifactCode("ED2").build();
        when(siInttraRepository.getPackageTypesByCodes(any())).thenReturn(Arrays.asList(packageType1, packageType2));
        Set<String> packageTypeCodes = new HashSet<>();
        packageTypeCodes.add("ANS");
        packageTypeCodes.add("ED");
        Map<String, PackageType> packageTypeMap = siInttraService.getPackageTypesByCodes(packageTypeCodes);
        
        // Service adds both ansiCode and edifactCode from each PackageType to the map
        // packageType1 adds: "ANS" and "ED"
        // packageType2 adds: "ED" (overwrites packageType1) and "ED2"
        // Result: 3 entries (ANS, ED, ED2)
        assertEquals(3, packageTypeMap.size());
        assertTrue(packageTypeMap.containsKey("ANS"));
        assertTrue(packageTypeMap.containsKey("ED"));
        assertTrue(packageTypeMap.containsKey("ED2"));
        
        // Verify "ED" maps to packageType2 (last one to set it)
        assertEquals(5678, packageTypeMap.get("ED").getPackageTypeId());
    }

    @Test
    @DisplayName("getPackageType returns correct PackageType for code")
    void getPackageTypeByCodes() {
        PackageType packageType = PackageType.builder().packageTypeId(1234).ansiCode("ANS").description("Description").edifactCode("ED").build();
        when(siInttraRepository.getPackageType(any())).thenReturn(packageType);
        PackageType packageTypeResponse = siInttraService.getPackageType("ANS");
        assertEquals("ANS", packageTypeResponse.getAnsiCode());
    }

    @Test
    @DisplayName("findSIDetailForBillOfLading returns expected detail")
    void testFindSIDetailForBillOfLading() {
        SIDetailForBillOfLading expectedDetail = SIDetailForBillOfLading.builder()
                .searchId(1L)
                .originalSiId("originalSiId")
                .siId("siId")
                .shipmentId("shipmentId")
                .references(Arrays.asList(
                        Reference.builder().referenceType("BookingReferenceNumber").referenceValue("JHKJAS1212").build(),
                        Reference.builder().referenceType("ShipperReferenceNumber").referenceValue("JHKJAS1313").build()))
                .locations(Arrays.asList(
                        Location.builder()
                                .locationType("PlaceOfReceipt")
                                .city("Bangalore")
                                .identifierType("UNLOC")
                                .identifierValue("INBLR")
                                .subdivision("Karnataka")
                                .countryCodeType("ISOAlpha2")
                                .countryCodeValue("IN")
                                .countryName("INDIA").build()))
                .build();
        when(siInttraRepository.findSIDetailForBillOfLading(eq(802435), eq("BL12345"))).thenReturn(expectedDetail);
        SIDetailForBillOfLading actualDetail = siInttraService.findSIDetailForBillOfLading(802435, "BL12345");
        assertEquals(expectedDetail, actualDetail);
    }

    @Test
    @DisplayName("getPackageTypesByCodes returns empty map for null/empty input")
    void testGetPackageTypesByCodesNullAndEmpty() {
        Map<String, PackageType> resultNull = siInttraService.getPackageTypesByCodes(null);
        assertTrue(resultNull.isEmpty());
        Map<String, PackageType> resultEmpty = siInttraService.getPackageTypesByCodes(new HashSet<>());
        assertTrue(resultEmpty.isEmpty());
    }

    @ParameterizedTest
    @ValueSource(strings = { "ANS", "ED", "XYZ" })
    @DisplayName("Test getPackageType for various codes")
    void testGetPackageTypeParameterized(String code) {
        SIInttraRepository repo = mock(SIInttraRepository.class);
        SIInttraService service = new SIInttraService(repo);
        PackageType packageType = PackageType.builder().packageTypeId(1234).ansiCode(code).description("Description").edifactCode(code).build();
        when(repo.getPackageType(code)).thenReturn(packageType);
        PackageType response = service.getPackageType(code);
        assertEquals(code, response.getAnsiCode());
    }

    @Test
    @DisplayName("PackageType equals/hashCode/toString work as expected")
    void testPackageTypeObjectMethods() {
        PackageType obj1 = PackageType.builder().packageTypeId(1).ansiCode("A").build();
        PackageType obj2 = PackageType.builder().packageTypeId(1).ansiCode("A").build();
        PackageType obj3 = PackageType.builder().packageTypeId(2).ansiCode("B").build();
        assertEquals(obj1, obj2);
        assertFalse(obj1.equals(obj3));
        assertEquals(obj1.hashCode(), obj2.hashCode());
        assertTrue(obj1.toString().contains("A"));
    }

    @RepeatedTest(5)
    @Timeout(value = 2, unit = TimeUnit.SECONDS)
    @DisplayName("Performance test: 1000 getPackageType calls")
    void testPerformanceBulkGetPackageType() {
        SIInttraRepository repo = mock(SIInttraRepository.class);
        SIInttraService service = new SIInttraService(repo);
        long startTime = System.currentTimeMillis();
        final int iterations = 1000;
        for (int i = 0; i < iterations; i++) {
            String code = "CODE" + i;
            PackageType packageType = PackageType.builder().packageTypeId(i).ansiCode(code).build();
            when(repo.getPackageType(code)).thenReturn(packageType);
            PackageType response = service.getPackageType(code);
            assertEquals(code, response.getAnsiCode());
        }
        long duration = System.currentTimeMillis() - startTime;
        assertTrue(duration < 2000);
    }

    @Test
    @DisplayName("Concurrency: getPackageType with 15 threads succeeds")
    void testConcurrencyGetPackageType() throws InterruptedException {
        final int threadCount = 15;
        final Thread[] threads = new Thread[threadCount];
        final AtomicInteger successCount = new AtomicInteger(0);
        for (int i = 0; i < threadCount; i++) {
            final int idx = i;
            threads[idx] = new Thread(() -> {
                SIInttraRepository repo = mock(SIInttraRepository.class);
                SIInttraService service = new SIInttraService(repo);
                final String code = "CODE" + idx;
                PackageType packageType = PackageType.builder().packageTypeId(idx).ansiCode(code).build();
                when(repo.getPackageType(code)).thenReturn(packageType);
                PackageType response = service.getPackageType(code);
                if (response != null)
                    successCount.incrementAndGet();
            });
            threads[idx].start();
        }
        for (Thread thread : threads) {
            thread.join();
        }
        assertEquals(threadCount, successCount.get());
    }
}
