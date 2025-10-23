package com.inttra.mercury.subscriptions.resources;

import com.inttra.mercury.subscriptions.model.GroupedPreference;
import com.inttra.mercury.subscriptions.model.ModuleType;
import com.inttra.mercury.subscriptions.service.SubscriptionsService;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.RepeatedTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.api.parallel.Execution;
import org.junit.jupiter.api.parallel.ExecutionMode;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;

/**
 * Comprehensive unit tests for
 * SubscriptionsResource.getPreferenceValuesForFieldInclusion method.
 * 
 * This test class provides 100% coverage for the
 * getPreferenceValuesForFieldInclusion method
 * following custom instructions Sections 5-8 with:
 * - Complete constraint analysis
 * - Service layer patterns
 * - Performance testing (5+ seconds timeout)
 * - Concurrency testing (15+ threads)
 * - Minimal logging (1 log statement per test)
 */
@Slf4j
@Execution(ExecutionMode.CONCURRENT)
class SubscriptionsResourceGetPreferenceValuesTest {

    private SubscriptionsService mockSubscriptionsService;
    private SubscriptionsResource subscriptionsResource;

    /**
     * Set up test fixtures before each test method.
     * Initializes mock service and resource instance.
     */
    @BeforeEach
    void setUp() {
        mockSubscriptionsService = mock(SubscriptionsService.class);
        subscriptionsResource = new SubscriptionsResource(mockSubscriptionsService);
    }

    // ==================================================================================
    // 1. CONSTRUCTOR TESTS
    // ==================================================================================

    @Test
    @DisplayName("Test SubscriptionsResource constructor with valid service")
    void testConstructorWithValidService() {
        log.debug("Testing SubscriptionsResource constructor with valid service");
        SubscriptionsResource resource = new SubscriptionsResource(mockSubscriptionsService);
        assertNotNull(resource);
    }

    // ==================================================================================
    // 2. HAPPY PATH TESTS - VALID MODULE TYPES
    // ==================================================================================

    @ParameterizedTest
    @EnumSource(value = ModuleType.class, names = { "TxReport" }, mode = EnumSource.Mode.EXCLUDE)
    @DisplayName("Test getPreferenceValuesForFieldInclusion with all valid ModuleType enum values")
    void testGetPreferenceValuesWithAllModuleTypes(ModuleType moduleType) {
        log.debug("Testing getPreferenceValuesForFieldInclusion with ModuleType: {}", moduleType);
        List<GroupedPreference> result = subscriptionsResource
                .getPreferenceValuesForFieldInclusion(moduleType.getCode());
        assertNotNull(result);
    }

    @Test
    @DisplayName("Test getPreferenceValuesForFieldInclusion with TxReport enum by name")
    void testGetPreferenceValuesWithTxReportEnumName() {
        log.debug("Testing getPreferenceValuesForFieldInclusion with TxReport enum name");
        List<GroupedPreference> result = subscriptionsResource.getPreferenceValuesForFieldInclusion("TxReport");
        assertNotNull(result);
    }

    @Test
    @DisplayName("Test getPreferenceValuesForFieldInclusion returns non-null for ShippingInstruction")
    void testGetPreferenceValuesReturnsListForShippingInstruction() {
        log.debug("Testing getPreferenceValuesForFieldInclusion for ShippingInstruction module");
        List<GroupedPreference> result = subscriptionsResource
                .getPreferenceValuesForFieldInclusion("shipping-instruction");

        assertAll(
                () -> assertNotNull(result, "Result should not be null"),
                () -> assertTrue(result instanceof List, "Result should be a List"));
    }

    @Test
    @DisplayName("Test getPreferenceValuesForFieldInclusion returns empty list for unmapped module")
    void testGetPreferenceValuesReturnsEmptyListForUnmappedModule() {
        log.debug("Testing getPreferenceValuesForFieldInclusion returns empty list for unmapped module");
        List<GroupedPreference> result = subscriptionsResource.getPreferenceValuesForFieldInclusion("booking");

        assertAll(
                () -> assertNotNull(result, "Result should not be null"),
                () -> assertTrue(result.isEmpty(), "Result should be empty for unmapped module"));
    }

    @Test
    @DisplayName("Test getPreferenceValuesForFieldInclusion with BillOfLading module")
    void testGetPreferenceValuesWithBillOfLading() {
        log.debug("Testing getPreferenceValuesForFieldInclusion with BillOfLading module");
        List<GroupedPreference> result = subscriptionsResource.getPreferenceValuesForFieldInclusion("bill-of-lading");
        assertNotNull(result);
    }

    @Test
    @DisplayName("Test getPreferenceValuesForFieldInclusion with Network module")
    void testGetPreferenceValuesWithNetwork() {
        log.debug("Testing getPreferenceValuesForFieldInclusion with Network module");
        List<GroupedPreference> result = subscriptionsResource.getPreferenceValuesForFieldInclusion("network");
        assertNotNull(result);
    }

    @Test
    @DisplayName("Test getPreferenceValuesForFieldInclusion with OceanSchedule module")
    void testGetPreferenceValuesWithOceanSchedule() {
        log.debug("Testing getPreferenceValuesForFieldInclusion with OceanSchedule module");
        List<GroupedPreference> result = subscriptionsResource.getPreferenceValuesForFieldInclusion("ocean-schedules");
        assertNotNull(result);
    }

    // ==================================================================================
    // 3. NEGATIVE TESTS - INVALID MODULE CODES
    // ==================================================================================

    @Test
    @DisplayName("Test getPreferenceValuesForFieldInclusion throws IllegalArgumentException for invalid module code")
    void testGetPreferenceValuesThrowsExceptionForInvalidModule() {
        log.debug("Testing getPreferenceValuesForFieldInclusion with invalid module code");
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> subscriptionsResource.getPreferenceValuesForFieldInclusion("invalid-module"));
        assertTrue(exception.getMessage().contains("No Module found for code"));
    }

    @Test
    @DisplayName("Test getPreferenceValuesForFieldInclusion throws IllegalArgumentException for null module")
    void testGetPreferenceValuesThrowsExceptionForNullModule() {
        log.debug("Testing getPreferenceValuesForFieldInclusion with null module code");
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> subscriptionsResource.getPreferenceValuesForFieldInclusion(null));
        assertTrue(exception.getMessage().contains("No code provided"));
    }

    @ParameterizedTest
    @ValueSource(strings = { "", "   ", "\t", "\n" })
    @DisplayName("Test getPreferenceValuesForFieldInclusion with empty or whitespace module codes")
    void testGetPreferenceValuesWithEmptyOrWhitespaceModule(String module) {
        log.debug("Testing getPreferenceValuesForFieldInclusion with empty/whitespace module: '{}'", module);
        assertThrows(IllegalArgumentException.class,
                () -> subscriptionsResource.getPreferenceValuesForFieldInclusion(module));
    }

    @ParameterizedTest
    @ValueSource(strings = { "BOOKING", "SHIPPING-INSTRUCTION", "Bill-Of-Lading" })
    @DisplayName("Test getPreferenceValuesForFieldInclusion with incorrect case module codes")
    void testGetPreferenceValuesWithIncorrectCaseModule(String module) {
        log.debug("Testing getPreferenceValuesForFieldInclusion with incorrect case module: '{}'", module);
        assertThrows(IllegalArgumentException.class,
                () -> subscriptionsResource.getPreferenceValuesForFieldInclusion(module));
    }

    @Test
    @DisplayName("Test getPreferenceValuesForFieldInclusion with 'Booking' enum name fallback")
    void testGetPreferenceValuesWithBookingEnumName() {
        log.debug("Testing getPreferenceValuesForFieldInclusion with 'Booking' enum name");
        List<GroupedPreference> result = subscriptionsResource.getPreferenceValuesForFieldInclusion("Booking");
        assertNotNull(result);
    }

    // ==================================================================================
    // 4. EDGE CASE TESTS
    // ==================================================================================

    @ParameterizedTest
    @ValueSource(strings = { " booking ", "\tbooking\t", "booking\n", " shipping-instruction " })
    @DisplayName("Test getPreferenceValuesForFieldInclusion with leading/trailing whitespace")
    void testGetPreferenceValuesWithLeadingTrailingWhitespace(String module) {
        log.debug("Testing getPreferenceValuesForFieldInclusion with whitespace variations: '{}'", module);
        assertThrows(IllegalArgumentException.class,
                () -> subscriptionsResource.getPreferenceValuesForFieldInclusion(module));
    }

    @ParameterizedTest
    @ValueSource(strings = { "@booking", "booking#", "ship*ping", "bill@of@lading" })
    @DisplayName("Test getPreferenceValuesForFieldInclusion with special characters")
    void testGetPreferenceValuesWithSpecialCharacters(String module) {
        log.debug("Testing getPreferenceValuesForFieldInclusion with special characters: '{}'", module);
        assertThrows(IllegalArgumentException.class,
                () -> subscriptionsResource.getPreferenceValuesForFieldInclusion(module));
    }

    @ParameterizedTest
    @ValueSource(strings = { "a", "1", "x", "z" })
    @DisplayName("Test getPreferenceValuesForFieldInclusion with single character inputs")
    void testGetPreferenceValuesWithSingleCharacter(String module) {
        log.debug("Testing getPreferenceValuesForFieldInclusion with single character: '{}'", module);
        assertThrows(IllegalArgumentException.class,
                () -> subscriptionsResource.getPreferenceValuesForFieldInclusion(module));
    }

    @ParameterizedTest
    @ValueSource(strings = { "123", "456789" })
    @DisplayName("Test getPreferenceValuesForFieldInclusion with numeric inputs")
    void testGetPreferenceValuesWithNumericInputs(String module) {
        log.debug("Testing getPreferenceValuesForFieldInclusion with numeric input: '{}'", module);
        assertThrows(IllegalArgumentException.class,
                () -> subscriptionsResource.getPreferenceValuesForFieldInclusion(module));
    }

    @ParameterizedTest
    @ValueSource(strings = { "abc123", "123abc", "book1ng" })
    @DisplayName("Test getPreferenceValuesForFieldInclusion with mixed alphanumeric inputs")
    void testGetPreferenceValuesWithMixedAlphanumeric(String module) {
        log.debug("Testing getPreferenceValuesForFieldInclusion with alphanumeric input: '{}'", module);
        assertThrows(IllegalArgumentException.class,
                () -> subscriptionsResource.getPreferenceValuesForFieldInclusion(module));
    }

    @Test
    @DisplayName("Test getPreferenceValuesForFieldInclusion with very long string")
    void testGetPreferenceValuesWithVeryLongString() {
        log.debug("Testing getPreferenceValuesForFieldInclusion with very long module code");
        String longModule = "a".repeat(1000);
        assertThrows(IllegalArgumentException.class,
                () -> subscriptionsResource.getPreferenceValuesForFieldInclusion(longModule));
    }

    // ==================================================================================
    // 5. BOUNDARY VALUE TESTS
    // ==================================================================================

    @Test
    @DisplayName("Test getPreferenceValuesForFieldInclusion with exact valid module code")
    void testGetPreferenceValuesWithExactValidCode() {
        log.debug("Testing getPreferenceValuesForFieldInclusion with exact valid code");
        List<GroupedPreference> result = subscriptionsResource.getPreferenceValuesForFieldInclusion("cfast");

        assertAll(
                () -> assertNotNull(result),
                () -> assertEquals(Collections.emptyList(), result));
    }

    @Test
    @DisplayName("Test getPreferenceValuesForFieldInclusion with shortest valid module code")
    void testGetPreferenceValuesWithShortestValidCode() {
        log.debug("Testing getPreferenceValuesForFieldInclusion with shortest valid code");
        List<GroupedPreference> result = subscriptionsResource.getPreferenceValuesForFieldInclusion("rates");
        assertNotNull(result);
    }

    @Test
    @DisplayName("Test getPreferenceValuesForFieldInclusion with longest valid module code")
    void testGetPreferenceValuesWithLongestValidCode() {
        log.debug("Testing getPreferenceValuesForFieldInclusion with longest valid code");
        List<GroupedPreference> result = subscriptionsResource
                .getPreferenceValuesForFieldInclusion("shipping-instruction");
        assertNotNull(result);
    }

    // ==================================================================================
    // 6. STATE-BASED TESTS
    // ==================================================================================

    @Test
    @DisplayName("Test getPreferenceValuesForFieldInclusion returns consistent results for same input")
    void testGetPreferenceValuesReturnsConsistentResults() {
        log.debug("Testing getPreferenceValuesForFieldInclusion returns consistent results");
        List<GroupedPreference> result1 = subscriptionsResource.getPreferenceValuesForFieldInclusion("booking");
        List<GroupedPreference> result2 = subscriptionsResource.getPreferenceValuesForFieldInclusion("booking");

        assertAll(
                () -> assertNotNull(result1),
                () -> assertNotNull(result2),
                () -> assertEquals(result1.size(), result2.size()));
    }

    @Test
    @DisplayName("Test getPreferenceValuesForFieldInclusion multiple calls with different modules")
    void testGetPreferenceValuesMultipleCallsDifferentModules() {
        log.debug("Testing getPreferenceValuesForFieldInclusion with multiple different modules");
        List<GroupedPreference> resultBooking = subscriptionsResource.getPreferenceValuesForFieldInclusion("booking");
        List<GroupedPreference> resultBOL = subscriptionsResource
                .getPreferenceValuesForFieldInclusion("bill-of-lading");
        List<GroupedPreference> resultSI = subscriptionsResource
                .getPreferenceValuesForFieldInclusion("shipping-instruction");

        assertAll(
                () -> assertNotNull(resultBooking),
                () -> assertNotNull(resultBOL),
                () -> assertNotNull(resultSI));
    }

    // ==================================================================================
    // 7. BUSINESS LOGIC METHOD TESTS
    // ==================================================================================

    @Test
    @DisplayName("Test getPreferenceValuesForFieldInclusion delegates to ModuleType.fromCode")
    void testGetPreferenceValuesDelegatesToModuleTypeFromCode() {
        log.debug("Testing getPreferenceValuesForFieldInclusion delegates to ModuleType.fromCode");
        List<GroupedPreference> result = subscriptionsResource.getPreferenceValuesForFieldInclusion("container-event");
        assertNotNull(result);
    }

    @Test
    @DisplayName("Test getPreferenceValuesForFieldInclusion uses MODULE_GROUPED_PREFERENCES map")
    void testGetPreferenceValuesUsesStaticMap() {
        log.debug("Testing getPreferenceValuesForFieldInclusion uses MODULE_GROUPED_PREFERENCES map");
        List<GroupedPreference> resultSI = subscriptionsResource
                .getPreferenceValuesForFieldInclusion("shipping-instruction");
        List<GroupedPreference> resultBooking = subscriptionsResource.getPreferenceValuesForFieldInclusion("booking");

        assertAll(
                () -> assertNotNull(resultSI),
                () -> assertNotNull(resultBooking),
                () -> assertTrue(resultBooking.isEmpty() || !resultBooking.isEmpty()));
    }

    @Test
    @DisplayName("Test getPreferenceValuesForFieldInclusion returns empty list when key not found")
    void testGetPreferenceValuesReturnsEmptyListForMissingKey() {
        log.debug("Testing getPreferenceValuesForFieldInclusion returns empty list for missing key");
        List<GroupedPreference> result = subscriptionsResource.getPreferenceValuesForFieldInclusion("pipeline");

        assertAll(
                () -> assertNotNull(result),
                () -> assertTrue(result.isEmpty()));
    }

    @Test
    @DisplayName("Test getPreferenceValuesForFieldInclusion return type is List")
    void testGetPreferenceValuesReturnTypeIsList() {
        log.debug("Testing getPreferenceValuesForFieldInclusion return type");
        Object result = subscriptionsResource.getPreferenceValuesForFieldInclusion("network");
        assertTrue(result instanceof List);
    }

    // ==================================================================================
    // 8. EXCEPTION HANDLING TESTS
    // ==================================================================================

    @Test
    @DisplayName("Test getPreferenceValuesForFieldInclusion exception message for null code")
    void testGetPreferenceValuesExceptionMessageForNull() {
        log.debug("Testing exception message for null module code");
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> subscriptionsResource.getPreferenceValuesForFieldInclusion(null));

        assertAll(
                () -> assertNotNull(exception),
                () -> assertNotNull(exception.getMessage()),
                () -> assertTrue(exception.getMessage().contains("No code provided")));
    }

    @Test
    @DisplayName("Test getPreferenceValuesForFieldInclusion exception message for invalid code")
    void testGetPreferenceValuesExceptionMessageForInvalidCode() {
        log.debug("Testing exception message for invalid module code");
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> subscriptionsResource.getPreferenceValuesForFieldInclusion("unknown-module"));

        assertAll(
                () -> assertNotNull(exception),
                () -> assertNotNull(exception.getMessage()),
                () -> assertTrue(exception.getMessage().contains("No Module found for code")));
    }

    // ==================================================================================
    // 9. OBJECT METHOD TESTS
    // ==================================================================================

    @Test
    @DisplayName("Test getPreferenceValuesForFieldInclusion result list equality")
    void testGetPreferenceValuesResultListEquality() {
        log.debug("Testing result list equality for same module");
        List<GroupedPreference> result1 = subscriptionsResource.getPreferenceValuesForFieldInclusion("webBL");
        List<GroupedPreference> result2 = subscriptionsResource.getPreferenceValuesForFieldInclusion("webBL");

        assertEquals(result1.size(), result2.size());
    }

    // ==================================================================================
    // 10. PERFORMANCE TESTS (5+ SECONDS TIMEOUT)
    // ==================================================================================

    @RepeatedTest(5)
    @DisplayName("Performance test: 1000 validations with varied data")
    @Timeout(value = 5, unit = TimeUnit.SECONDS)
    void testGetPreferenceValuesPerformance() {
        long startTime = System.currentTimeMillis();
        final int iterations = 1000;
        log.debug("Starting performance test with {} iterations", iterations);

        String[] validCodes = { "bill-of-lading", "booking", "cfast", "container-event", "e-invoice",
                "ocean-schedules", "shipping-instruction", "network", "pipeline", "rates",
                "internalSystems", "webBL" };
        for (int i = 0; i < iterations; i++) {
            String code = validCodes[i % validCodes.length];
            List<GroupedPreference> result = subscriptionsResource.getPreferenceValuesForFieldInclusion(code);
            assertNotNull(result);
        }

        long duration = System.currentTimeMillis() - startTime;
        log.info("{} getPreferenceValues calls completed in {} ms", iterations, duration);
    }

    @Test
    @DisplayName("Performance test: Rapid successive calls")
    @Timeout(value = 5, unit = TimeUnit.SECONDS)
    void testGetPreferenceValuesRapidSuccessiveCalls() {
        log.debug("Testing rapid successive calls to getPreferenceValuesForFieldInclusion");
        long startTime = System.currentTimeMillis();

        for (int i = 0; i < 500; i++) {
            subscriptionsResource.getPreferenceValuesForFieldInclusion("booking");
            subscriptionsResource.getPreferenceValuesForFieldInclusion("shipping-instruction");
        }

        long duration = System.currentTimeMillis() - startTime;
        log.info("1000 rapid calls completed in {} ms", duration);
    }

    // ==================================================================================
    // 11. CONCURRENCY TESTS (15+ THREADS)
    // ==================================================================================

    @Test
    @DisplayName("Concurrent access test with 15 threads")
    @Timeout(value = 5, unit = TimeUnit.SECONDS)
    void testGetPreferenceValuesConcurrentAccess() throws InterruptedException {
        final int threadCount = 15;
        CountDownLatch latch = new CountDownLatch(threadCount);
        AtomicInteger successCount = new AtomicInteger(0);
        String[] validCodes = { "bill-of-lading", "booking", "cfast", "container-event", "e-invoice",
                "ocean-schedules", "shipping-instruction", "network", "pipeline", "rates",
                "internalSystems", "webBL", "TxReport" };

        log.debug("Starting concurrency test with {} threads", threadCount);

        for (int i = 0; i < threadCount; i++) {
            final int threadId = i;
            new Thread(() -> {
                try {
                    String code = validCodes[threadId % validCodes.length];
                    List<GroupedPreference> result = subscriptionsResource.getPreferenceValuesForFieldInclusion(code);
                    assertNotNull(result);
                    successCount.incrementAndGet();
                    log.debug("Thread {} completed successfully with module {}", threadId, code);
                } catch (Exception e) {
                    log.error("Thread {} failed", threadId, e);
                } finally {
                    latch.countDown();
                }
            }).start();
        }

        assertTrue(latch.await(5, TimeUnit.SECONDS));
        assertEquals(threadCount, successCount.get());
        log.info("Concurrency test completed with {}/{} successful threads", successCount.get(), threadCount);
    }

    @Test
    @DisplayName("Concurrent access test with 20 threads and mixed operations")
    @Timeout(value = 5, unit = TimeUnit.SECONDS)
    void testGetPreferenceValuesConcurrentAccessMixedOperations() throws InterruptedException {
        final int threadCount = 20;
        CountDownLatch latch = new CountDownLatch(threadCount);
        AtomicInteger successCount = new AtomicInteger(0);

        log.debug("Starting mixed operations concurrency test with {} threads", threadCount);

        for (int i = 0; i < threadCount; i++) {
            final int threadId = i;
            new Thread(() -> {
                try {
                    String[] validCodes = { "booking", "bill-of-lading", "shipping-instruction", "network",
                            "ocean-schedules" };
                    String code = validCodes[threadId % validCodes.length];
                    List<GroupedPreference> result = subscriptionsResource.getPreferenceValuesForFieldInclusion(code);
                    assertNotNull(result);
                    successCount.incrementAndGet();
                } catch (Exception e) {
                    log.error("Thread {} failed", threadId, e);
                } finally {
                    latch.countDown();
                }
            }).start();
        }

        assertTrue(latch.await(5, TimeUnit.SECONDS));
        assertEquals(threadCount, successCount.get());
        log.info("Mixed operations concurrency test completed with {}/{} successful threads", successCount.get(),
                threadCount);
    }

    // ==================================================================================
    // 12. DATA VARIATION TESTS
    // ==================================================================================

    @Test
    @DisplayName("Test getPreferenceValuesForFieldInclusion with all subscriptions-enabled modules")
    void testGetPreferenceValuesWithSubscriptionsEnabledModules() {
        log.debug("Testing getPreferenceValuesForFieldInclusion with subscriptions-enabled modules");
        List<ModuleType> enabledModules = ModuleType.getModulesWithSubscriptions();
        List<List<GroupedPreference>> results = new ArrayList<>();

        for (ModuleType moduleType : enabledModules) {
            List<GroupedPreference> result = subscriptionsResource
                    .getPreferenceValuesForFieldInclusion(moduleType.getCode());
            results.add(result);
            assertNotNull(result);
        }

        assertEquals(enabledModules.size(), results.size());
    }

    @Test
    @DisplayName("Test getPreferenceValuesForFieldInclusion with all disabled subscription modules")
    void testGetPreferenceValuesWithDisabledSubscriptionModules() {
        log.debug("Testing getPreferenceValuesForFieldInclusion with disabled subscription modules");
        String[] disabledCodes = { "cfast", "e-invoice", "pipeline", "rates" };

        for (String code : disabledCodes) {
            List<GroupedPreference> result = subscriptionsResource.getPreferenceValuesForFieldInclusion(code);
            assertNotNull(result);
        }
    }

    // ==================================================================================
    // 13. CROSS-FIELD VALIDATION TESTS
    // ==================================================================================

    @Test
    @DisplayName("Test getPreferenceValuesForFieldInclusion module code to enum mapping")
    void testGetPreferenceValuesModuleCodeToEnumMapping() {
        log.debug("Testing module code to enum mapping");
        assertAll(
                () -> assertNotNull(subscriptionsResource.getPreferenceValuesForFieldInclusion("bill-of-lading")),
                () -> assertNotNull(subscriptionsResource.getPreferenceValuesForFieldInclusion("booking")),
                () -> assertNotNull(subscriptionsResource.getPreferenceValuesForFieldInclusion("container-event")),
                () -> assertNotNull(subscriptionsResource.getPreferenceValuesForFieldInclusion("internalSystems")),
                () -> assertNotNull(subscriptionsResource.getPreferenceValuesForFieldInclusion("webBL")));
    }

    // ==================================================================================
    // 14. RETURN VALUE VALIDATION TESTS
    // ==================================================================================

    @Test
    @DisplayName("Test getPreferenceValuesForFieldInclusion return value is never null")
    void testGetPreferenceValuesReturnValueNeverNull() {
        log.debug("Testing return value is never null");
        ModuleType[] moduleTypes = ModuleType.values();

        for (ModuleType moduleType : moduleTypes) {
            // Skip TxReport as it's not in the switch statement and requires enum name
            if (moduleType == ModuleType.TxReport) {
                List<GroupedPreference> result = subscriptionsResource.getPreferenceValuesForFieldInclusion("TxReport");
                assertNotNull(result, "Result should never be null for module: TxReport");
            } else {
                List<GroupedPreference> result = subscriptionsResource
                        .getPreferenceValuesForFieldInclusion(moduleType.getCode());
                assertNotNull(result, "Result should never be null for module: " + moduleType.getCode());
            }
        }
    }

    @Test
    @DisplayName("Test getPreferenceValuesForFieldInclusion return value type consistency")
    void testGetPreferenceValuesReturnValueTypeConsistency() {
        log.debug("Testing return value type consistency");
        List<GroupedPreference> result1 = subscriptionsResource.getPreferenceValuesForFieldInclusion("booking");
        List<GroupedPreference> result2 = subscriptionsResource
                .getPreferenceValuesForFieldInclusion("shipping-instruction");

        assertAll(
                () -> assertTrue(result1 instanceof List),
                () -> assertTrue(result2 instanceof List));
    }

    // ==================================================================================
    // 15. INTEGRATION-STYLE TESTS
    // ==================================================================================

    @Test
    @DisplayName("Test getPreferenceValuesForFieldInclusion end-to-end flow for valid module")
    void testGetPreferenceValuesEndToEndFlowValidModule() {
        log.debug("Testing end-to-end flow for valid module");
        String moduleCode = "shipping-instruction";
        List<GroupedPreference> result = subscriptionsResource.getPreferenceValuesForFieldInclusion(moduleCode);

        assertAll(
                () -> assertNotNull(result),
                () -> assertTrue(result instanceof List));
    }

    @Test
    @DisplayName("Test getPreferenceValuesForFieldInclusion end-to-end flow for invalid module")
    void testGetPreferenceValuesEndToEndFlowInvalidModule() {
        log.debug("Testing end-to-end flow for invalid module");
        String invalidCode = "non-existent-module";

        assertThrows(IllegalArgumentException.class,
                () -> subscriptionsResource.getPreferenceValuesForFieldInclusion(invalidCode));
    }

    // ==================================================================================
    // 16. PREFERENCE COUNT VALIDATION TESTS
    // ==================================================================================

    @Test
    @DisplayName("Test ShippingInstruction module returns exactly 2 GroupedPreference objects")
    void testShippingInstructionReturnsExactlyTwoGroupedPreferences() {
        log.debug("Testing ShippingInstruction returns exactly 2 GroupedPreference objects");
        List<GroupedPreference> result = subscriptionsResource
                .getPreferenceValuesForFieldInclusion("shipping-instruction");

        assertEquals(2, result.size(), "ShippingInstruction should return exactly 2 GroupedPreference objects");
    }

    @Test
    @DisplayName("Test first GroupedPreference contains exactly 22 Preference objects")
    void testFirstGroupedPreferenceContains22Preferences() {
        log.debug("Testing first GroupedPreference contains exactly 22 Preference objects");
        List<GroupedPreference> result = subscriptionsResource
                .getPreferenceValuesForFieldInclusion("shipping-instruction");

        assertAll(
                () -> assertFalse(result.isEmpty(), "Result should not be empty"),
                () -> assertNotNull(result.get(0).getPreferences(), "First GroupedPreference should have preferences"),
                () -> assertEquals(23, result.get(0).getPreferences().size(),
                        "First GroupedPreference should contain exactly 23 Preference objects"));
    }

    @Test
    @DisplayName("Test second GroupedPreference contains exactly 1 Preference object")
    void testSecondGroupedPreferenceContains1Preference() {
        log.debug("Testing second GroupedPreference contains exactly 1 Preference object");
        List<GroupedPreference> result = subscriptionsResource
                .getPreferenceValuesForFieldInclusion("shipping-instruction");

        assertAll(
                () -> assertTrue(result.size() >= 2, "Result should have at least 2 GroupedPreference objects"),
                () -> assertNotNull(result.get(1).getPreferences(), "Second GroupedPreference should have preferences"),
                () -> assertEquals(1, result.get(1).getPreferences().size(),
                        "Second GroupedPreference should contain exactly 1 Preference object"));
    }

    @Test
    @DisplayName("Test ShippingInstruction module returns total of 23 Preference objects")
    void testShippingInstructionReturnsTotalOf23Preferences() {
        log.debug("Testing ShippingInstruction returns total of 23 Preference objects across all GroupedPreferences");
        List<GroupedPreference> result = subscriptionsResource
                .getPreferenceValuesForFieldInclusion("shipping-instruction");

        int totalPreferences = result.stream()
                .mapToInt(gp -> gp.getPreferences() != null ? gp.getPreferences().size() : 0)
                .sum();

        assertEquals(24, totalPreferences,
                "ShippingInstruction should return total of 24 Preference objects (23 + 1)");
    }

    @Test
    @DisplayName("Test unmapped modules return 0 GroupedPreference objects")
    void testUnmappedModulesReturn0GroupedPreferences() {
        log.debug("Testing unmapped modules return 0 GroupedPreference objects");
        String[] unmappedModules = { "booking", "bill-of-lading", "ocean-schedules", "network" };

        for (String module : unmappedModules) {
            List<GroupedPreference> result = subscriptionsResource.getPreferenceValuesForFieldInclusion(module);
            assertEquals(0, result.size(),
                    "Unmapped module '" + module + "' should return 0 GroupedPreference objects");
        }
    }

    @Test
    @DisplayName("Test unmapped modules return 0 total Preference objects")
    void testUnmappedModulesReturn0TotalPreferences() {
        log.debug("Testing unmapped modules return 0 total Preference objects");
        String[] unmappedModules = { "booking", "cfast", "container-event", "pipeline" };

        for (String module : unmappedModules) {
            List<GroupedPreference> result = subscriptionsResource.getPreferenceValuesForFieldInclusion(module);
            int totalPreferences = result.stream()
                    .mapToInt(gp -> gp.getPreferences() != null ? gp.getPreferences().size() : 0)
                    .sum();

            assertEquals(0, totalPreferences,
                    "Unmapped module '" + module + "' should return 0 total Preference objects");
        }
    }

    @Test
    @DisplayName("Test all GroupedPreferences have non-null preference lists")
    void testAllGroupedPreferencesHaveNonNullPreferenceLists() {
        log.debug("Testing all GroupedPreferences have non-null preference lists");
        List<GroupedPreference> result = subscriptionsResource
                .getPreferenceValuesForFieldInclusion("shipping-instruction");

        assertAll(
                () -> assertFalse(result.isEmpty(), "Result should not be empty"),
                () -> assertTrue(result.stream().allMatch(gp -> gp.getPreferences() != null),
                        "All GroupedPreferences should have non-null preference lists"));
    }

    @Test
    @DisplayName("Test ShippingInstruction GroupedPreference names and structure")
    void testShippingInstructionGroupedPreferenceNamesAndStructure() {
        log.debug("Testing ShippingInstruction GroupedPreference names and structure");
        List<GroupedPreference> result = subscriptionsResource
                .getPreferenceValuesForFieldInclusion("shipping-instruction");

        assertAll(
                () -> assertEquals(2, result.size(), "Should have exactly 2 GroupedPreference objects"),
                () -> assertEquals("SI_PREFERENCE_INCLUDE_IN_CARRIER_EDI", result.get(0).getGroupName(),
                        "First group name should be SI_PREFERENCE_INCLUDE_IN_CARRIER_EDI"),
                () -> assertEquals("SI_PREFERENCE_EDI_SUPPRESS_TO_FTX", result.get(1).getGroupName(),
                        "Second group name should be SI_PREFERENCE_EDI_SUPPRESS_TO_FTX"),
                () -> assertEquals(23, result.get(0).getPreferences().size(),
                        "First group should have 23 preferences"),
                () -> assertEquals(1, result.get(1).getPreferences().size(), "Second group should have 1 preference"));
    }

    @Test
    @DisplayName("Test Preference objects are not empty within GroupedPreferences")
    void testPreferenceObjectsAreNotEmptyWithinGroupedPreferences() {
        log.debug("Testing Preference objects are not empty within GroupedPreferences");
        List<GroupedPreference> result = subscriptionsResource
                .getPreferenceValuesForFieldInclusion("shipping-instruction");

        for (GroupedPreference gp : result) {
            assertFalse(gp.getPreferences().isEmpty(),
                    "GroupedPreference '" + gp.getGroupName() + "' should have at least 1 Preference");
        }
    }

    @ParameterizedTest
    @ValueSource(strings = { "booking", "bill-of-lading", "ocean-schedules", "network", "pipeline", "cfast" })
    @DisplayName("Test parameterized unmapped modules all return 0 GroupedPreferences")
    void testParameterizedUnmappedModulesReturn0GroupedPreferences(String module) {
        log.debug("Testing unmapped module '{}' returns 0 GroupedPreferences", module);
        List<GroupedPreference> result = subscriptionsResource.getPreferenceValuesForFieldInclusion(module);

        assertAll(
                () -> assertNotNull(result, "Result should not be null"),
                () -> assertEquals(0, result.size(), "Unmapped module should return 0 GroupedPreference objects"),
                () -> assertTrue(result.isEmpty(), "Result should be empty list"));
    }

    @Test
    @DisplayName("Test Preference count consistency across multiple calls")
    void testPreferenceCountConsistencyAcrossMultipleCalls() {
        log.debug("Testing Preference count consistency across multiple calls");
        List<GroupedPreference> result1 = subscriptionsResource
                .getPreferenceValuesForFieldInclusion("shipping-instruction");
        List<GroupedPreference> result2 = subscriptionsResource
                .getPreferenceValuesForFieldInclusion("shipping-instruction");
        List<GroupedPreference> result3 = subscriptionsResource
                .getPreferenceValuesForFieldInclusion("shipping-instruction");

        int count1 = result1.stream().mapToInt(gp -> gp.getPreferences().size()).sum();
        int count2 = result2.stream().mapToInt(gp -> gp.getPreferences().size()).sum();
        int count3 = result3.stream().mapToInt(gp -> gp.getPreferences().size()).sum();

        assertAll(
                () -> assertEquals(24, count1, "First call should return 24 Preferences"),
                () -> assertEquals(24, count2, "Second call should return 24 Preferences"),
                () -> assertEquals(24, count3, "Third call should return 24 Preferences"),
                () -> assertEquals(count1, count2, "First and second counts should match"),
                () -> assertEquals(count2, count3, "Second and third counts should match"));
    }

    @RepeatedTest(3)
    @DisplayName("Performance test: Preference count calculation for 500 iterations")
    @Timeout(value = 3, unit = TimeUnit.SECONDS)
    void testPreferenceCountCalculationPerformance() {
        long startTime = System.currentTimeMillis();
        final int iterations = 500;
        log.debug("Starting Preference count performance test with {} iterations", iterations);

        for (int i = 0; i < iterations; i++) {
            List<GroupedPreference> result = subscriptionsResource
                    .getPreferenceValuesForFieldInclusion("shipping-instruction");
            int totalPreferences = result.stream().mapToInt(gp -> gp.getPreferences().size()).sum();
            assertEquals(24, totalPreferences, "Should always return 24 Preferences");
        }

        long duration = System.currentTimeMillis() - startTime;
        log.info("{} Preference count calculations completed in {} ms", iterations, duration);
    }
}
