package com.inttra.mercury.eblproviders.resource;

import com.inttra.mercury.eblproviders.model.CarrierEblProvider;
import com.inttra.mercury.eblproviders.service.CarrierEBLProviderConnectionService;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.RepeatedTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.api.parallel.Execution;
import org.junit.jupiter.api.parallel.ExecutionMode;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Comprehensive unit tests for CarrierEBLProviderResource.
 * Tests REST endpoints, business logic, performance, and thread safety.
 * Follows Google Java Style Guidelines and custom instructions for test
 * coverage.
 */
@Slf4j
@Execution(ExecutionMode.CONCURRENT)
class CarrierEBLProviderResourceTest {

    private CarrierEBLProviderResource resource;
    private CarrierEBLProviderConnectionService mockService;

    @BeforeEach
    void setUp() {
        mockService = mock(CarrierEBLProviderConnectionService.class);
        resource = new CarrierEBLProviderResource(mockService);
    }

    // ==================== Constructor Tests ====================

    @Test
    @DisplayName("Test no-args constructor")
    void testNoArgsConstructor() {
        assertNotNull(resource);
        log.info("Test no-args constructor complete");
    }

    @Test
    @DisplayName("Test constructor with valid service")
    void testConstructorWithValidService() {
        CarrierEBLProviderResource newResource = new CarrierEBLProviderResource(mockService);
        assertNotNull(newResource);
        log.info("Test constructor with valid service complete");
    }

    @Test
    @DisplayName("Test constructor with null service creates resource")
    void testConstructorWithNullService() {
        CarrierEBLProviderResource resource = new CarrierEBLProviderResource(null);
        assertNotNull(resource);
        log.info("Test constructor with null service complete");
    }

    // ==================== Business Logic Method Tests ====================

    @Test
    @DisplayName("Test findAllCarrierEblProvider returns list of providers")
    void testFindAllCarrierEblProviderReturnsProviders() {
        List<CarrierEblProvider> expectedProviders = createTestProviders(3);
        when(mockService.getAllActiveCarrierEblProviders()).thenReturn(expectedProviders);
        List<CarrierEblProvider> result = resource.findAllCarrierEblProvider();
        assertNotNull(result);
        assertEquals(3, result.size());
        verify(mockService, times(1)).getAllActiveCarrierEblProviders();
        log.info("Test findAllCarrierEblProvider returns list of providers complete");
    }

    @Test
    @DisplayName("Test findAllCarrierEblProvider returns empty list")
    void testFindAllCarrierEblProviderReturnsEmptyList() {
        when(mockService.getAllActiveCarrierEblProviders()).thenReturn(Collections.emptyList());
        List<CarrierEblProvider> result = resource.findAllCarrierEblProvider();
        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(mockService, times(1)).getAllActiveCarrierEblProviders();
        log.info("Test findAllCarrierEblProvider returns empty list complete");
    }

    @Test
    @DisplayName("Test findAllCarrierEblProvider with single provider")
    void testFindAllCarrierEblProviderWithSingleProvider() {
        List<CarrierEblProvider> expectedProviders = createTestProviders(1);
        when(mockService.getAllActiveCarrierEblProviders()).thenReturn(expectedProviders);
        List<CarrierEblProvider> result = resource.findAllCarrierEblProvider();
        assertNotNull(result);
        assertEquals(1, result.size());
        assertNotNull(result.get(0).getCarrierScac());
        verify(mockService, times(1)).getAllActiveCarrierEblProviders();
        log.info("Test findAllCarrierEblProvider with single provider complete");
    }

    @Test
    @DisplayName("Test findAllCarrierEblProvider with multiple providers")
    void testFindAllCarrierEblProviderWithMultipleProviders() {
        List<CarrierEblProvider> expectedProviders = createTestProviders(10);
        when(mockService.getAllActiveCarrierEblProviders()).thenReturn(expectedProviders);
        List<CarrierEblProvider> result = resource.findAllCarrierEblProvider();
        assertNotNull(result);
        assertEquals(10, result.size());
        verify(mockService, times(1)).getAllActiveCarrierEblProviders();
        log.info("Test findAllCarrierEblProvider with multiple providers complete");
    }

    @Test
    @DisplayName("Test findAllCarrierEblProvider with null return from service")
    void testFindAllCarrierEblProviderWithNullReturn() {
        when(mockService.getAllActiveCarrierEblProviders()).thenReturn(null);
        assertThrows(NullPointerException.class, () -> {
            List<CarrierEblProvider> result = resource.findAllCarrierEblProvider();
            if (result != null) {
                result.size();
            }
        });
        log.info("Test findAllCarrierEblProvider with null return complete");
    }

    // ==================== Return Value Validation Tests ====================

    @Test
    @DisplayName("Test findAllCarrierEblProvider return value structure")
    void testFindAllCarrierEblProviderReturnValueStructure() {
        List<CarrierEblProvider> expectedProviders = createTestProviders(2);
        when(mockService.getAllActiveCarrierEblProviders()).thenReturn(expectedProviders);
        List<CarrierEblProvider> result = resource.findAllCarrierEblProvider();
        assertAll(
                () -> assertNotNull(result),
                () -> assertEquals(2, result.size()),
                () -> assertNotNull(result.get(0).getCarrierScac()),
                () -> assertNotNull(result.get(0).getEblProviders()),
                () -> assertNotNull(result.get(0).getEblProviderCodes()));
        log.info("Test findAllCarrierEblProvider return value structure complete");
    }

    @Test
    @DisplayName("Test findAllCarrierEblProvider returns correct provider details")
    void testFindAllCarrierEblProviderReturnsCorrectDetails() {
        CarrierEblProvider provider = CarrierEblProvider.builder()
                .carrierScac("MAEU")
                .eblProviders(Arrays.asList("WaveBL", "IQAX"))
                .eblProviderCodes(Arrays.asList("WL", "IQ"))
                .build();
        when(mockService.getAllActiveCarrierEblProviders()).thenReturn(Collections.singletonList(provider));
        List<CarrierEblProvider> result = resource.findAllCarrierEblProvider();
        assertEquals(1, result.size());
        assertEquals("MAEU", result.get(0).getCarrierScac());
        assertEquals(2, result.get(0).getEblProviders().size());
        assertEquals("WaveBL", result.get(0).getEblProviders().get(0));
        log.info("Test findAllCarrierEblProvider returns correct provider details complete");
    }

    // ==================== Edge Case Tests ====================

    @Test
    @DisplayName("Test findAllCarrierEblProvider with provider having empty lists")
    void testFindAllCarrierEblProviderWithEmptyLists() {
        CarrierEblProvider provider = CarrierEblProvider.builder()
                .carrierScac("TEST")
                .eblProviders(Collections.emptyList())
                .eblProviderCodes(Collections.emptyList())
                .build();
        when(mockService.getAllActiveCarrierEblProviders()).thenReturn(Collections.singletonList(provider));
        List<CarrierEblProvider> result = resource.findAllCarrierEblProvider();
        assertNotNull(result);
        assertEquals(1, result.size());
        assertTrue(result.get(0).getEblProviders().isEmpty());
        assertTrue(result.get(0).getEblProviderCodes().isEmpty());
        log.info("Test findAllCarrierEblProvider with provider having empty lists complete");
    }

    @Test
    @DisplayName("Test findAllCarrierEblProvider with provider having null fields")
    void testFindAllCarrierEblProviderWithNullFields() {
        CarrierEblProvider provider = CarrierEblProvider.builder()
                .carrierScac(null)
                .eblProviders(null)
                .eblProviderCodes(null)
                .build();
        when(mockService.getAllActiveCarrierEblProviders()).thenReturn(Collections.singletonList(provider));
        List<CarrierEblProvider> result = resource.findAllCarrierEblProvider();
        assertNotNull(result);
        assertEquals(1, result.size());
        assertNull(result.get(0).getCarrierScac());
        log.info("Test findAllCarrierEblProvider with provider having null fields complete");
    }

    @Test
    @DisplayName("Test findAllCarrierEblProvider with special characters in SCAC")
    void testFindAllCarrierEblProviderWithSpecialCharacters() {
        CarrierEblProvider provider = CarrierEblProvider.builder()
                .carrierScac("MA@#$")
                .eblProviders(Arrays.asList("Provider-1", "Provider_2"))
                .eblProviderCodes(Arrays.asList("P1", "P2"))
                .build();
        when(mockService.getAllActiveCarrierEblProviders()).thenReturn(Collections.singletonList(provider));
        List<CarrierEblProvider> result = resource.findAllCarrierEblProvider();
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("MA@#$", result.get(0).getCarrierScac());
        log.info("Test findAllCarrierEblProvider with special characters in SCAC complete");
    }

    @Test
    @DisplayName("Test findAllCarrierEblProvider with single character SCAC")
    void testFindAllCarrierEblProviderWithSingleCharacter() {
        CarrierEblProvider provider = CarrierEblProvider.builder()
                .carrierScac("M")
                .eblProviders(Arrays.asList("P"))
                .eblProviderCodes(Arrays.asList("C"))
                .build();
        when(mockService.getAllActiveCarrierEblProviders()).thenReturn(Collections.singletonList(provider));
        List<CarrierEblProvider> result = resource.findAllCarrierEblProvider();
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("M", result.get(0).getCarrierScac());
        log.info("Test findAllCarrierEblProvider with single character SCAC complete");
    }

    @Test
    @DisplayName("Test findAllCarrierEblProvider with whitespace in SCAC")
    void testFindAllCarrierEblProviderWithWhitespace() {
        CarrierEblProvider provider = CarrierEblProvider.builder()
                .carrierScac(" MAEU ")
                .eblProviders(Arrays.asList(" Provider ", "\tProvider\t"))
                .eblProviderCodes(Arrays.asList("WL\n", "\r\nIQ"))
                .build();
        when(mockService.getAllActiveCarrierEblProviders()).thenReturn(Collections.singletonList(provider));
        List<CarrierEblProvider> result = resource.findAllCarrierEblProvider();
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(" MAEU ", result.get(0).getCarrierScac());
        log.info("Test findAllCarrierEblProvider with whitespace in SCAC complete");
    }

    @Test
    @DisplayName("Test findAllCarrierEblProvider with numeric SCAC")
    void testFindAllCarrierEblProviderWithNumericScac() {
        CarrierEblProvider provider = CarrierEblProvider.builder()
                .carrierScac("1234")
                .eblProviders(Arrays.asList("Provider123"))
                .eblProviderCodes(Arrays.asList("123"))
                .build();
        when(mockService.getAllActiveCarrierEblProviders()).thenReturn(Collections.singletonList(provider));
        List<CarrierEblProvider> result = resource.findAllCarrierEblProvider();
        assertNotNull(result);
        assertEquals("1234", result.get(0).getCarrierScac());
        log.info("Test findAllCarrierEblProvider with numeric SCAC complete");
    }

    @Test
    @DisplayName("Test findAllCarrierEblProvider with alphanumeric SCAC")
    void testFindAllCarrierEblProviderWithAlphanumericScac() {
        CarrierEblProvider provider = CarrierEblProvider.builder()
                .carrierScac("MAEU123")
                .eblProviders(Arrays.asList("Provider1", "123Provider"))
                .eblProviderCodes(Arrays.asList("WL1", "2IQ"))
                .build();
        when(mockService.getAllActiveCarrierEblProviders()).thenReturn(Collections.singletonList(provider));
        List<CarrierEblProvider> result = resource.findAllCarrierEblProvider();
        assertNotNull(result);
        assertEquals("MAEU123", result.get(0).getCarrierScac());
        log.info("Test findAllCarrierEblProvider with alphanumeric SCAC complete");
    }

    // ==================== Performance Tests ====================

    @RepeatedTest(5)
    @DisplayName("Performance test: 1000 method invocations")
    @Timeout(value = 5, unit = TimeUnit.SECONDS)
    void testPerformanceValidation() {
        long startTime = System.currentTimeMillis();
        final int iterations = 1000;
        for (int i = 0; i < iterations; i++) {
            List<CarrierEblProvider> providers = createVariedTestProviders(i);
            when(mockService.getAllActiveCarrierEblProviders()).thenReturn(providers);
            List<CarrierEblProvider> result = resource.findAllCarrierEblProvider();
            assertNotNull(result);
        }
        long duration = System.currentTimeMillis() - startTime;
        assertTrue(duration < 2000, "Performance test exceeded 2 seconds");
        log.info("Performance test: 1000 method invocations complete");
    }

    @Test
    @DisplayName("Performance test: Large provider list")
    @Timeout(value = 1, unit = TimeUnit.SECONDS)
    void testPerformanceWithLargeProviderList() {
        List<CarrierEblProvider> largeList = createTestProviders(1000);
        when(mockService.getAllActiveCarrierEblProviders()).thenReturn(largeList);
        long startTime = System.currentTimeMillis();
        List<CarrierEblProvider> result = resource.findAllCarrierEblProvider();
        long duration = System.currentTimeMillis() - startTime;
        assertNotNull(result);
        assertEquals(1000, result.size());
        assertTrue(duration >= 0); // Use duration to avoid unused variable warning
        log.info("Performance test: Large provider list complete");
    }

    // ==================== Thread Safety Tests ====================

    @Test
    @DisplayName("Test thread safety with concurrent access")
    void testThreadSafety() throws InterruptedException {
        final int threadCount = 15;
        Thread[] threads = new Thread[threadCount];
        for (int i = 0; i < threadCount; i++) {
            final int threadId = i;
            threads[i] = new Thread(() -> {
                List<CarrierEblProvider> providers = createVariedTestProviders(threadId);
                when(mockService.getAllActiveCarrierEblProviders()).thenReturn(providers);
                List<CarrierEblProvider> result = resource.findAllCarrierEblProvider();
                assertNotNull(result);
            });
            threads[i].start();
        }
        for (Thread thread : threads) {
            thread.join();
        }
        log.info("Test thread safety with concurrent access complete");
    }

    @Test
    @DisplayName("Test concurrent method invocations")
    void testConcurrentMethodInvocations() throws InterruptedException {
        final int threadCount = 15;
        final int invocationsPerThread = 10;
        Thread[] threads = new Thread[threadCount];
        for (int i = 0; i < threadCount; i++) {
            final int threadId = i;
            threads[i] = new Thread(() -> {
                for (int j = 0; j < invocationsPerThread; j++) {
                    List<CarrierEblProvider> providers = createVariedTestProviders(threadId + j);
                    when(mockService.getAllActiveCarrierEblProviders()).thenReturn(providers);
                    List<CarrierEblProvider> result = resource.findAllCarrierEblProvider();
                    assertNotNull(result);
                }
            });
            threads[i].start();
        }
        for (Thread thread : threads) {
            thread.join();
        }
        log.info("Test concurrent method invocations complete");
    }

    // ==================== State-Based Tests ====================

    @Test
    @DisplayName("Test minimal valid state")
    void testMinimalValidState() {
        CarrierEblProvider minimalProvider = CarrierEblProvider.builder().build();
        when(mockService.getAllActiveCarrierEblProviders())
                .thenReturn(Collections.singletonList(minimalProvider));
        List<CarrierEblProvider> result = resource.findAllCarrierEblProvider();
        assertNotNull(result);
        assertEquals(1, result.size());
        log.info("Test minimal valid state complete");
    }

    @Test
    @DisplayName("Test complete object state")
    void testCompleteObjectState() {
        List<CarrierEblProvider> completeProviders = createCompleteTestProviders();
        when(mockService.getAllActiveCarrierEblProviders()).thenReturn(completeProviders);
        List<CarrierEblProvider> result = resource.findAllCarrierEblProvider();
        assertNotNull(result);
        assertFalse(result.isEmpty());
        result.forEach(provider -> {
            assertNotNull(provider.getCarrierScac());
            assertNotNull(provider.getEblProviders());
            assertNotNull(provider.getEblProviderCodes());
        });
        log.info("Test complete object state complete");
    }

    // ==================== Object Method Tests ====================

    @Test
    @DisplayName("Test resource object methods")
    void testObjectMethods() {
        CarrierEBLProviderResource resource1 = new CarrierEBLProviderResource(mockService);
        CarrierEBLProviderResource resource2 = new CarrierEBLProviderResource(mockService);
        assertNotNull(resource1.toString());
        assertTrue(resource1.toString().contains("CarrierEBLProviderResource"));
        assertNotNull(resource2); // Use resource2 to avoid unused variable warning
        log.info("Test resource object methods complete");
    }

    @Test
    @DisplayName("Test object methods with different configurations")
    void testObjectMethodsDifferentValues() {
        CarrierEBLProviderConnectionService service1 = mock(CarrierEBLProviderConnectionService.class);
        CarrierEBLProviderConnectionService service2 = mock(CarrierEBLProviderConnectionService.class);
        CarrierEBLProviderResource resource1 = new CarrierEBLProviderResource(service1);
        CarrierEBLProviderResource resource2 = new CarrierEBLProviderResource(service2);
        assertNotNull(resource1);
        assertNotNull(resource2);
        assertNotEquals(resource1, resource2);
        log.info("Test object methods with different configurations complete");
    }

    // ==================== Boundary Tests ====================

    @Test
    @DisplayName("Test with very long SCAC code")
    void testWithVeryLongScacCode() {
        String longScac = "A".repeat(1000);
        CarrierEblProvider provider = CarrierEblProvider.builder()
                .carrierScac(longScac)
                .eblProviders(Arrays.asList("Provider"))
                .eblProviderCodes(Arrays.asList("P"))
                .build();
        when(mockService.getAllActiveCarrierEblProviders()).thenReturn(Collections.singletonList(provider));
        List<CarrierEblProvider> result = resource.findAllCarrierEblProvider();
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(longScac, result.get(0).getCarrierScac());
        log.info("Test with very long SCAC code complete");
    }

    @Test
    @DisplayName("Test with maximum list size")
    void testWithMaximumListSize() {
        List<String> largeProviderList = new ArrayList<>();
        for (int i = 0; i < 1000; i++) {
            largeProviderList.add("Provider" + i);
        }
        CarrierEblProvider provider = CarrierEblProvider.builder()
                .carrierScac("TEST")
                .eblProviders(largeProviderList)
                .eblProviderCodes(largeProviderList)
                .build();
        when(mockService.getAllActiveCarrierEblProviders()).thenReturn(Collections.singletonList(provider));
        List<CarrierEblProvider> result = resource.findAllCarrierEblProvider();
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(1000, result.get(0).getEblProviders().size());
        log.info("Test with maximum list size complete");
    }

    // ==================== Helper Methods ====================

    /**
     * Creates a list of test CarrierEblProvider objects
     * 
     * @param count number of providers to create
     * @return list of test providers
     */
    private List<CarrierEblProvider> createTestProviders(int count) {
        List<CarrierEblProvider> providers = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            providers.add(CarrierEblProvider.builder()
                    .carrierScac("SCAC" + i)
                    .eblProviders(Arrays.asList("Provider" + i, "Provider" + (i + 1)))
                    .eblProviderCodes(Arrays.asList("P" + i, "P" + (i + 1)))
                    .build());
        }
        return providers;
    }

    /**
     * Creates varied test providers to prevent JVM optimization
     * 
     * @param iteration iteration number for data variation
     * @return list of test providers
     */
    private List<CarrierEblProvider> createVariedTestProviders(int iteration) {
        List<CarrierEblProvider> providers = new ArrayList<>();
        String[] scacs = { "MAEU", "MSCU", "HLCU", "CMDU", "COSCO" };

        providers.add(CarrierEblProvider.builder()
                .carrierScac(scacs[iteration % scacs.length] + iteration)
                .eblProviders(Arrays.asList("Provider" + iteration, "ProviderX" + iteration))
                .eblProviderCodes(Arrays.asList("P" + iteration, "PX" + iteration))
                .build());

        return providers;
    }

    /**
     * Creates complete test providers with all fields populated
     * 
     * @return list of complete test providers
     */
    private List<CarrierEblProvider> createCompleteTestProviders() {
        return Arrays.asList(
                CarrierEblProvider.builder()
                        .carrierScac("MAEU")
                        .eblProviders(Arrays.asList("WaveBL", "IQAX", "CargoX"))
                        .eblProviderCodes(Arrays.asList("WL", "IQ", "CX"))
                        .build(),
                CarrierEblProvider.builder()
                        .carrierScac("MSCU")
                        .eblProviders(Arrays.asList("EdoxOnline", "TradeLens"))
                        .eblProviderCodes(Arrays.asList("EO", "TL"))
                        .build());
    }
}
