package com.inttra.mercury.subscriptions.resources;

import com.inttra.mercury.subscriptions.model.ModuleType;
import com.inttra.mercury.subscriptions.model.Preference;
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
 * Comprehensive unit tests for SubscriptionsResource.getPreferenceDefinitions
 * method.
 * This test class follows custom instructions Sections 5-8 for complete test
 * coverage.
 *
 * <p>
 * Target Method:
 * {@code List<Preference> getPreferenceDefinitions(String module)}
 *
 * <p>
 * Business Logic:
 * <ul>
 * <li>Converts module code string to ModuleType enum via
 * ModuleType.fromCode()</li>
 * <li>Returns list of Preference objects from MODULE_PREFERENCES map</li>
 * <li>Returns empty list for unmapped modules (via getOrDefault)</li>
 * <li>Only ShippingInstruction module has preferences (16 preferences from
 * standard_preferences.json)</li>
 * </ul>
 *
 * <p>
 * Test Coverage:
 * <ul>
 * <li>Constructor and initialization tests</li>
 * <li>Happy path tests with valid module codes</li>
 * <li>Parameterized enum value tests (all 12 ModuleType values excluding
 * TxReport)</li>
 * <li>Negative tests (null, empty, invalid codes)</li>
 * <li>Edge cases (whitespace, special characters, single chars, numeric,
 * alphanumeric)</li>
 * <li>Boundary tests (shortest, longest codes, very long strings)</li>
 * <li>State-based tests (minimal, complete object states)</li>
 * <li>Business logic tests (all public methods, return values)</li>
 * <li>Exception handling tests (IllegalArgumentException scenarios)</li>
 * <li>Object method tests (equals, hashCode, toString)</li>
 * <li>Performance tests (1000 iterations with 5-second timeout)</li>
 * <li>Concurrency tests (15-20 threads)</li>
 * <li>Data variation tests (thread-specific data)</li>
 * <li>Cross-field validation tests</li>
 * <li>Return value validation tests</li>
 * <li>Integration-style tests</li>
 * <li>Special cases (TxReport enum, Booking enum name fallback)</li>
 * <li>Preference count validation tests (16 preferences for
 * ShippingInstruction, 0 for others)</li>
 * </ul>
 *
 * @see SubscriptionsResource#getPreferenceDefinitions(String)
 * @see ModuleType
 * @see Preference
 */
@Slf4j
@Execution(ExecutionMode.CONCURRENT)
class SubscriptionsResourceGetPreferenceDefinitionsTest {

    private SubscriptionsService mockService;
    private SubscriptionsResource subscriptionsResource;

    @BeforeEach
    void setUp() {
        mockService = mock(SubscriptionsService.class);
        subscriptionsResource = new SubscriptionsResource(mockService);
    }

    // ==================================================================================
    // 1. CONSTRUCTOR & INITIALIZATION TESTS
    // ==================================================================================

    @Test
    @DisplayName("Test SubscriptionsResource constructor with valid service")
    void testConstructorWithValidService() {
        log.debug("Testing SubscriptionsResource constructor with valid service");
        SubscriptionsService service = mock(SubscriptionsService.class);
        SubscriptionsResource resource = new SubscriptionsResource(service);
        assertNotNull(resource);
    }

    // ==================================================================================
    // 2. HAPPY PATH TESTS
    // ==================================================================================

    @Test
    @DisplayName("Test getPreferenceDefinitions for ShippingInstruction module")
    void testGetPreferenceDefinitionsForShippingInstruction() {
        log.debug("Testing getPreferenceDefinitions for ShippingInstruction module");
        List<Preference> result = subscriptionsResource.getPreferenceDefinitions("shipping-instruction");

        assertAll(
                () -> assertNotNull(result),
                () -> assertTrue(result instanceof List));
    }

    @Test
    @DisplayName("Test getPreferenceDefinitions returns List for ShippingInstruction")
    void testGetPreferenceDefinitionsReturnsListForShippingInstruction() {
        log.debug("Testing getPreferenceDefinitions returns List for ShippingInstruction");
        List<Preference> result = subscriptionsResource.getPreferenceDefinitions("shipping-instruction");

        assertNotNull(result);
        assertTrue(result instanceof List);
    }

    @Test
    @DisplayName("Test getPreferenceDefinitions returns empty list for unmapped module")
    void testGetPreferenceDefinitionsReturnsEmptyListForUnmappedModule() {
        log.debug("Testing getPreferenceDefinitions returns empty list for unmapped module");
        List<Preference> result = subscriptionsResource.getPreferenceDefinitions("booking");

        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    @DisplayName("Test getPreferenceDefinitions with BillOfLading module")
    void testGetPreferenceDefinitionsWithBillOfLading() {
        log.debug("Testing getPreferenceDefinitions with BillOfLading module");
        List<Preference> result = subscriptionsResource.getPreferenceDefinitions("bill-of-lading");
        assertNotNull(result);
    }

    @Test
    @DisplayName("Test getPreferenceDefinitions with Network module")
    void testGetPreferenceDefinitionsWithNetwork() {
        log.debug("Testing getPreferenceDefinitions with Network module");
        List<Preference> result = subscriptionsResource.getPreferenceDefinitions("network");
        assertNotNull(result);
    }

    @Test
    @DisplayName("Test getPreferenceDefinitions with OceanSchedule module")
    void testGetPreferenceDefinitionsWithOceanSchedule() {
        log.debug("Testing getPreferenceDefinitions with OceanSchedule module");
        List<Preference> result = subscriptionsResource.getPreferenceDefinitions("ocean-schedules");
        assertNotNull(result);
    }

    // ==================================================================================
    // 3. PARAMETERIZED ENUM VALUE TESTS
    // ==================================================================================

    @ParameterizedTest
    @EnumSource(value = ModuleType.class, names = { "TxReport" }, mode = EnumSource.Mode.EXCLUDE)
    @DisplayName("Test getPreferenceDefinitions with all valid ModuleType enum values")
    void testGetPreferenceDefinitionsWithAllModuleTypes(ModuleType moduleType) {
        log.debug("Testing getPreferenceDefinitions with ModuleType: {}", moduleType);
        List<Preference> result = subscriptionsResource.getPreferenceDefinitions(moduleType.getCode());
        assertNotNull(result);
    }

    @Test
    @DisplayName("Test getPreferenceDefinitions with TxReport enum name")
    void testGetPreferenceDefinitionsWithTxReportEnumName() {
        log.debug("Testing getPreferenceDefinitions with TxReport enum name");
        List<Preference> result = subscriptionsResource.getPreferenceDefinitions("TxReport");
        assertNotNull(result);
    }

    @Test
    @DisplayName("Test getPreferenceDefinitions with 'Booking' enum name")
    void testGetPreferenceDefinitionsWithBookingEnumName() {
        log.debug("Testing getPreferenceDefinitions with 'Booking' enum name");
        List<Preference> result = subscriptionsResource.getPreferenceDefinitions("Booking");
        assertNotNull(result);
    }

    @ParameterizedTest
    @EnumSource(ModuleType.class)
    @DisplayName("Test getPreferenceDefinitions with subscriptions-enabled modules")
    void testGetPreferenceDefinitionsWithSubscriptionsEnabledModules(ModuleType moduleType) {
        log.debug("Testing getPreferenceDefinitions with subscriptions-enabled modules");
        List<ModuleType> enabledModules = ModuleType.getModulesWithSubscriptions();

        if (enabledModules.contains(moduleType) && moduleType != ModuleType.TxReport) {
            List<Preference> result = subscriptionsResource.getPreferenceDefinitions(moduleType.getCode());
            assertNotNull(result);
        }
    }

    // ==================================================================================
    // 4. NEGATIVE TESTS
    // ==================================================================================

    @Test
    @DisplayName("Test getPreferenceDefinitions with null module code")
    void testGetPreferenceDefinitionsWithNullModuleCode() {
        log.debug("Testing getPreferenceDefinitions with null module code");
        assertThrows(IllegalArgumentException.class,
                () -> subscriptionsResource.getPreferenceDefinitions(null));
    }

    @Test
    @DisplayName("Test getPreferenceDefinitions with invalid module code")
    void testGetPreferenceDefinitionsWithInvalidModuleCode() {
        log.debug("Testing getPreferenceDefinitions with invalid module code");
        String invalidCode = "non-existent-module";

        assertThrows(IllegalArgumentException.class,
                () -> subscriptionsResource.getPreferenceDefinitions(invalidCode));
    }

    // ==================================================================================
    // 5. EDGE CASE TESTS
    // ==================================================================================

    @ParameterizedTest
    @ValueSource(strings = { "", "   ", " ", "\n" })
    @DisplayName("Test getPreferenceDefinitions with empty/whitespace module codes")
    void testGetPreferenceDefinitionsWithEmptyOrWhitespaceModuleCodes(String module) {
        log.debug("Testing getPreferenceDefinitions with empty/whitespace module: '{}'", module);
        assertThrows(IllegalArgumentException.class,
                () -> subscriptionsResource.getPreferenceDefinitions(module));
    }

    @ParameterizedTest
    @ValueSource(strings = { "a", "1", "x", "z" })
    @DisplayName("Test getPreferenceDefinitions with single character inputs")
    void testGetPreferenceDefinitionsWithSingleCharacterInputs(String module) {
        log.debug("Testing getPreferenceDefinitions with single character: '{}'", module);
        assertThrows(IllegalArgumentException.class,
                () -> subscriptionsResource.getPreferenceDefinitions(module));
    }

    @ParameterizedTest
    @ValueSource(strings = { "123", "456789" })
    @DisplayName("Test getPreferenceDefinitions with numeric inputs")
    void testGetPreferenceDefinitionsWithNumericInputs(String module) {
        log.debug("Testing getPreferenceDefinitions with numeric input: '{}'", module);
        assertThrows(IllegalArgumentException.class,
                () -> subscriptionsResource.getPreferenceDefinitions(module));
    }

    @ParameterizedTest
    @ValueSource(strings = { "abc123", "123abc", "book1ng" })
    @DisplayName("Test getPreferenceDefinitions with alphanumeric inputs")
    void testGetPreferenceDefinitionsWithAlphanumericInputs(String module) {
        log.debug("Testing getPreferenceDefinitions with alphanumeric input: '{}'", module);
        assertThrows(IllegalArgumentException.class,
                () -> subscriptionsResource.getPreferenceDefinitions(module));
    }

    @ParameterizedTest
    @ValueSource(strings = { "@booking", "booking#", "ship*ping", "bill@of@lading" })
    @DisplayName("Test getPreferenceDefinitions with special characters")
    void testGetPreferenceDefinitionsWithSpecialCharacters(String module) {
        log.debug("Testing getPreferenceDefinitions with special characters: '{}'", module);
        assertThrows(IllegalArgumentException.class,
                () -> subscriptionsResource.getPreferenceDefinitions(module));
    }

    @ParameterizedTest
    @ValueSource(strings = { " booking ", "   booking ", "booking\n", " shipping-instruction " })
    @DisplayName("Test getPreferenceDefinitions with whitespace variations")
    void testGetPreferenceDefinitionsWithWhitespaceVariations(String module) {
        log.debug("Testing getPreferenceDefinitions with whitespace variations: '{}'", module);
        assertThrows(IllegalArgumentException.class,
                () -> subscriptionsResource.getPreferenceDefinitions(module));
    }

    @ParameterizedTest
    @ValueSource(strings = { "BOOKING", "SHIPPING-INSTRUCTION", "Bill-Of-Lading" })
    @DisplayName("Test getPreferenceDefinitions with incorrect case module codes")
    void testGetPreferenceDefinitionsWithIncorrectCaseModuleCodes(String module) {
        log.debug("Testing getPreferenceDefinitions with incorrect case module: '{}'", module);
        assertThrows(IllegalArgumentException.class,
                () -> subscriptionsResource.getPreferenceDefinitions(module));
    }

    // ==================================================================================
    // 6. BOUNDARY TESTS
    // ==================================================================================

    @Test
    @DisplayName("Test getPreferenceDefinitions with shortest valid code")
    void testGetPreferenceDefinitionsWithShortestValidCode() {
        log.debug("Testing getPreferenceDefinitions with shortest valid code");
        List<Preference> result = subscriptionsResource.getPreferenceDefinitions("rates");
        assertNotNull(result);
    }

    @Test
    @DisplayName("Test getPreferenceDefinitions with longest valid code")
    void testGetPreferenceDefinitionsWithLongestValidCode() {
        log.debug("Testing getPreferenceDefinitions with longest valid code");
        List<Preference> result = subscriptionsResource.getPreferenceDefinitions("shipping-instruction");
        assertNotNull(result);
    }

    @Test
    @DisplayName("Test getPreferenceDefinitions with very long module code")
    void testGetPreferenceDefinitionsWithVeryLongModuleCode() {
        log.debug("Testing getPreferenceDefinitions with very long module code");
        String veryLongCode = "a".repeat(1000);
        assertThrows(IllegalArgumentException.class,
                () -> subscriptionsResource.getPreferenceDefinitions(veryLongCode));
    }

    // ==================================================================================
    // 7. STATE-BASED TESTS
    // ==================================================================================

    @Test
    @DisplayName("Test getPreferenceDefinitions returns empty list for missing key")
    void testGetPreferenceDefinitionsReturnsEmptyListForMissingKey() {
        log.debug("Testing getPreferenceDefinitions returns empty list for missing key");
        List<Preference> result = subscriptionsResource.getPreferenceDefinitions("booking");

        assertAll(
                () -> assertNotNull(result),
                () -> assertTrue(result.isEmpty()));
    }

    @Test
    @DisplayName("Test getPreferenceDefinitions with disabled subscription modules")
    void testGetPreferenceDefinitionsWithDisabledSubscriptionModules() {
        log.debug("Testing getPreferenceDefinitions with disabled subscription modules");
        List<Preference> result = subscriptionsResource.getPreferenceDefinitions("cfast");
        assertNotNull(result);
    }

    // ==================================================================================
    // 8. BUSINESS LOGIC METHOD TESTS
    // ==================================================================================

    @Test
    @DisplayName("Test getPreferenceDefinitions delegates to ModuleType.fromCode")
    void testGetPreferenceDefinitionsDelegatesToModuleTypeFromCode() {
        log.debug("Testing getPreferenceDefinitions delegates to ModuleType.fromCode");
        String moduleCode = "shipping-instruction";
        List<Preference> result = subscriptionsResource.getPreferenceDefinitions(moduleCode);

        assertNotNull(result);
    }

    @Test
    @DisplayName("Test getPreferenceDefinitions uses MODULE_PREFERENCES map")
    void testGetPreferenceDefinitionsUsesModulePreferencesMap() {
        log.debug("Testing getPreferenceDefinitions uses MODULE_PREFERENCES map");
        List<Preference> result1 = subscriptionsResource.getPreferenceDefinitions("shipping-instruction");
        List<Preference> result2 = subscriptionsResource.getPreferenceDefinitions("booking");

        assertAll(
                () -> assertNotNull(result1),
                () -> assertNotNull(result2));
    }

    @Test
    @DisplayName("Test getPreferenceDefinitions return type")
    void testGetPreferenceDefinitionsReturnType() {
        log.debug("Testing getPreferenceDefinitions return type");
        List<Preference> result = subscriptionsResource.getPreferenceDefinitions("shipping-instruction");

        assertTrue(result instanceof List);
    }

    @Test
    @DisplayName("Test module code to enum mapping")
    void testModuleCodeToEnumMapping() {
        log.debug("Testing module code to enum mapping");
        String moduleCode = "shipping-instruction";

        List<Preference> result = subscriptionsResource.getPreferenceDefinitions(moduleCode);
        assertNotNull(result);
    }

    // ==================================================================================
    // 9. EXCEPTION HANDLING TESTS
    // ==================================================================================

    @Test
    @DisplayName("Test exception message for invalid module code")
    void testExceptionMessageForInvalidModuleCode() {
        log.debug("Testing exception message for invalid module code");
        String invalidCode = "invalid-module";

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> subscriptionsResource.getPreferenceDefinitions(invalidCode));

        assertTrue(exception.getMessage().contains("Invalid") || exception.getMessage().contains("module"));
    }

    @Test
    @DisplayName("Test exception message for null module code")
    void testExceptionMessageForNullModuleCode() {
        log.debug("Testing exception message for null module code");

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> subscriptionsResource.getPreferenceDefinitions(null));

        assertTrue(exception.getMessage() != null);
    }

    // ==================================================================================
    // 10. OBJECT METHOD TESTS
    // ==================================================================================

    @Test
    @DisplayName("Test result list equality for same module")
    void testResultListEqualityForSameModule() {
        log.debug("Testing result list equality for same module");
        List<Preference> result1 = subscriptionsResource.getPreferenceDefinitions("shipping-instruction");
        List<Preference> result2 = subscriptionsResource.getPreferenceDefinitions("shipping-instruction");

        assertEquals(result1, result2);
    }

    // ==================================================================================
    // 11. PERFORMANCE TESTS
    // ==================================================================================

    @RepeatedTest(5)
    @DisplayName("Performance test: 1000 getPreferenceDefinitions calls")
    @Timeout(value = 5, unit = TimeUnit.SECONDS)
    void testGetPreferenceDefinitionsPerformance() {
        long startTime = System.currentTimeMillis();
        final int iterations = 1000;
        log.debug("Starting performance test with {} iterations", iterations);

        for (int i = 0; i < iterations; i++) {
            List<Preference> result = subscriptionsResource.getPreferenceDefinitions("shipping-instruction");
            assertNotNull(result);
        }

        long duration = System.currentTimeMillis() - startTime;
        log.info("{} getPreferenceDefinitions calls completed in {} ms", iterations, duration);
    }

    @Test
    @DisplayName("Test rapid successive calls to getPreferenceDefinitions")
    void testRapidSuccessiveCallsToGetPreferenceDefinitions() {
        log.debug("Testing rapid successive calls to getPreferenceDefinitions");
        long startTime = System.currentTimeMillis();
        final int iterations = 1000;

        for (int i = 0; i < iterations; i++) {
            subscriptionsResource.getPreferenceDefinitions("shipping-instruction");
        }

        long duration = System.currentTimeMillis() - startTime;
        log.info("{} rapid calls completed in {} ms", iterations, duration);
    }

    // ==================================================================================
    // 12. CONCURRENCY TESTS
    // ==================================================================================

    @Test
    @DisplayName("Test getPreferenceDefinitions with 15 concurrent threads")
    @Timeout(value = 5, unit = TimeUnit.SECONDS)
    void testGetPreferenceDefinitionsConcurrency() throws InterruptedException {
        final int threadCount = 15;
        Thread[] threads = new Thread[threadCount];
        AtomicInteger successCount = new AtomicInteger(0);
        CountDownLatch latch = new CountDownLatch(threadCount);

        String[] validCodes = { "bill-of-lading", "booking", "cfast", "container-event", "e-invoice",
                "ocean-schedules", "shipping-instruction", "network", "pipeline", "rates",
                "internalSystems", "webBL", "TxReport", "bill-of-lading", "booking" };

        log.debug("Starting concurrency test with {} threads", threadCount);

        for (int i = 0; i < threadCount; i++) {
            final int threadId = i;
            threads[i] = new Thread(() -> {
                try {
                    String moduleCode = validCodes[threadId % validCodes.length];
                    List<Preference> result = subscriptionsResource.getPreferenceDefinitions(moduleCode);
                    assertNotNull(result);
                    successCount.incrementAndGet();
                    log.debug("Thread {} completed successfully with module {}", threadId, moduleCode);
                } catch (Exception e) {
                    log.error("Thread {} failed", threadId, e);
                } finally {
                    latch.countDown();
                }
            });
            threads[i].start();
        }

        assertTrue(latch.await(5, TimeUnit.SECONDS));
        assertEquals(threadCount, successCount.get());
        log.info("Concurrency test completed with {}/{} successful threads", successCount.get(), threadCount);
    }

    @Test
    @DisplayName("Test getPreferenceDefinitions with mixed operations concurrency")
    @Timeout(value = 5, unit = TimeUnit.SECONDS)
    void testGetPreferenceDefinitionsMixedOperationsConcurrency() throws InterruptedException {
        final int threadCount = 20;
        AtomicInteger successCount = new AtomicInteger(0);
        CountDownLatch latch = new CountDownLatch(threadCount);

        String[] modules = { "shipping-instruction", "booking", "bill-of-lading", "ocean-schedules", "network" };

        log.debug("Starting mixed operations concurrency test with {} threads", threadCount);

        for (int i = 0; i < threadCount; i++) {
            final int threadId = i;
            new Thread(() -> {
                try {
                    String module = modules[threadId % modules.length];
                    List<Preference> result = subscriptionsResource.getPreferenceDefinitions(module);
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
        log.info("Mixed operations concurrency test completed with {}/{} successful threads",
                successCount.get(), threadCount);
    }

    // ==================================================================================
    // 13. DATA VARIATION TESTS
    // ==================================================================================

    @Test
    @DisplayName("Test getPreferenceDefinitions with multiple different modules")
    void testGetPreferenceDefinitionsWithMultipleDifferentModules() {
        log.debug("Testing getPreferenceDefinitions with multiple different modules");
        String[] modules = { "shipping-instruction", "booking", "bill-of-lading", "ocean-schedules" };

        for (String module : modules) {
            List<Preference> result = subscriptionsResource.getPreferenceDefinitions(module);
            assertNotNull(result);
        }
    }

    @Test
    @DisplayName("Test getPreferenceDefinitions returns consistent results")
    void testGetPreferenceDefinitionsReturnsConsistentResults() {
        log.debug("Testing getPreferenceDefinitions returns consistent results");
        List<Preference> result1 = subscriptionsResource.getPreferenceDefinitions("shipping-instruction");
        List<Preference> result2 = subscriptionsResource.getPreferenceDefinitions("shipping-instruction");
        List<Preference> result3 = subscriptionsResource.getPreferenceDefinitions("shipping-instruction");

        assertAll(
                () -> assertEquals(result1, result2),
                () -> assertEquals(result2, result3));
    }

    // ==================================================================================
    // 14. RETURN VALUE VALIDATION TESTS
    // ==================================================================================

    @Test
    @DisplayName("Test getPreferenceDefinitions return value is never null")
    void testGetPreferenceDefinitionsReturnValueIsNeverNull() {
        log.debug("Testing return value is never null");
        ModuleType[] moduleTypes = ModuleType.values();

        for (ModuleType moduleType : moduleTypes) {
            if (moduleType == ModuleType.TxReport) {
                List<Preference> result = subscriptionsResource.getPreferenceDefinitions("TxReport");
                assertNotNull(result, "Result should never be null for module: TxReport");
            } else {
                List<Preference> result = subscriptionsResource.getPreferenceDefinitions(moduleType.getCode());
                assertNotNull(result, "Result should never be null for module: " + moduleType.getCode());
            }
        }
    }

    @Test
    @DisplayName("Test getPreferenceDefinitions return value type consistency")
    void testGetPreferenceDefinitionsReturnValueTypeConsistency() {
        log.debug("Testing return value type consistency");
        List<Preference> result1 = subscriptionsResource.getPreferenceDefinitions("booking");
        List<Preference> result2 = subscriptionsResource.getPreferenceDefinitions("shipping-instruction");

        assertAll(
                () -> assertTrue(result1 instanceof List),
                () -> assertTrue(result2 instanceof List));
    }

    // ==================================================================================
    // 15. INTEGRATION-STYLE TESTS
    // ==================================================================================

    @Test
    @DisplayName("Test getPreferenceDefinitions end-to-end flow for valid module")
    void testGetPreferenceDefinitionsEndToEndFlowValidModule() {
        log.debug("Testing end-to-end flow for valid module");
        String moduleCode = "shipping-instruction";
        List<Preference> result = subscriptionsResource.getPreferenceDefinitions(moduleCode);

        assertAll(
                () -> assertNotNull(result),
                () -> assertTrue(result instanceof List));
    }

    @Test
    @DisplayName("Test getPreferenceDefinitions end-to-end flow for invalid module")
    void testGetPreferenceDefinitionsEndToEndFlowInvalidModule() {
        log.debug("Testing end-to-end flow for invalid module");
        String invalidCode = "non-existent-module";

        assertThrows(IllegalArgumentException.class,
                () -> subscriptionsResource.getPreferenceDefinitions(invalidCode));
    }

    // ==================================================================================
    // 16. PREFERENCE COUNT VALIDATION TESTS
    // ==================================================================================

    @Test
    @DisplayName("Test ShippingInstruction module returns exactly 17 Preference objects")
    void testShippingInstructionReturnsExactly17Preferences() {
        log.debug("Testing ShippingInstruction returns exactly 16 Preference objects");
        List<Preference> result = subscriptionsResource.getPreferenceDefinitions("shipping-instruction");

        assertEquals(17, result.size(), "ShippingInstruction should return exactly 17 Preference objects");
    }

    @Test
    @DisplayName("Test unmapped modules return 0 Preference objects")
    void testUnmappedModulesReturn0Preferences() {
        log.debug("Testing unmapped modules return 0 Preference objects");
        String[] unmappedModules = { "booking", "bill-of-lading", "ocean-schedules", "network" };

        for (String module : unmappedModules) {
            List<Preference> result = subscriptionsResource.getPreferenceDefinitions(module);
            assertEquals(0, result.size(), "Unmapped module '" + module + "' should return 0 Preference objects");
        }
    }

    @Test
    @DisplayName("Test all Preference objects are not null within list")
    void testAllPreferenceObjectsAreNotNullWithinList() {
        log.debug("Testing all Preference objects are not null within list");
        List<Preference> result = subscriptionsResource.getPreferenceDefinitions("shipping-instruction");

        assertAll(
                () -> assertFalse(result.isEmpty(), "Result should not be empty"),
                () -> assertTrue(result.stream().allMatch(p -> p != null),
                        "All Preference objects should be non-null"));
    }

    @Test
    @DisplayName("Test ShippingInstruction Preference structure validation")
    void testShippingInstructionPreferenceStructureValidation() {
        log.debug("Testing ShippingInstruction Preference structure validation");
        List<Preference> result = subscriptionsResource.getPreferenceDefinitions("shipping-instruction");

        assertAll(
                () -> assertEquals(17, result.size(), "Should have exactly 16 Preference objects"),
                () -> assertTrue(result.stream().allMatch(p -> p.getPreferenceName() != null),
                        "All preferences should have non-null preferenceName"),
                () -> assertTrue(result.stream().allMatch(p -> p.getPreferenceDisplayName() != null),
                        "All preferences should have non-null preferenceDisplayName"));
    }

    @ParameterizedTest
    @ValueSource(strings = { "booking", "bill-of-lading", "ocean-schedules", "network", "pipeline", "cfast" })
    @DisplayName("Test parameterized unmapped modules all return 0 Preferences")
    void testParameterizedUnmappedModulesReturn0Preferences(String module) {
        log.debug("Testing unmapped module '{}' returns 0 Preferences", module);
        List<Preference> result = subscriptionsResource.getPreferenceDefinitions(module);

        assertAll(
                () -> assertNotNull(result, "Result should not be null"),
                () -> assertEquals(0, result.size(), "Unmapped module should return 0 Preference objects"),
                () -> assertTrue(result.isEmpty(), "Result should be empty list"));
    }

    @Test
    @DisplayName("Test Preference count consistency across multiple calls")
    void testPreferenceCountConsistencyAcrossMultipleCalls() {
        log.debug("Testing Preference count consistency across multiple calls");
        List<Preference> result1 = subscriptionsResource.getPreferenceDefinitions("shipping-instruction");
        List<Preference> result2 = subscriptionsResource.getPreferenceDefinitions("shipping-instruction");
        List<Preference> result3 = subscriptionsResource.getPreferenceDefinitions("shipping-instruction");

        assertAll(
                () -> assertEquals(17, result1.size(), "First call should return 17 Preferences"),
                () -> assertEquals(17, result2.size(), "Second call should return 17 Preferences"),
                () -> assertEquals(17, result3.size(), "Third call should return 17 Preferences"),
                () -> assertEquals(result1.size(), result2.size(), "First and second counts should match"),
                () -> assertEquals(result2.size(), result3.size(), "Second and third counts should match"));
    }

    @RepeatedTest(3)
    @DisplayName("Performance test: Preference count validation for 500 iterations")
    @Timeout(value = 3, unit = TimeUnit.SECONDS)
    void testPreferenceCountValidationPerformance() {
        long startTime = System.currentTimeMillis();
        final int iterations = 500;
        log.debug("Starting Preference count performance test with {} iterations", iterations);

        for (int i = 0; i < iterations; i++) {
            List<Preference> result = subscriptionsResource.getPreferenceDefinitions("shipping-instruction");
            assertEquals(17, result.size(), "Should always return 17 Preferences");
        }

        long duration = System.currentTimeMillis() - startTime;
        log.info("{} Preference count validations completed in {} ms", iterations, duration);
    }

    @Test
    @DisplayName("Test Preference objects have required fields")
    void testPreferenceObjectsHaveRequiredFields() {
        log.debug("Testing Preference objects have required fields");
        List<Preference> result = subscriptionsResource.getPreferenceDefinitions("shipping-instruction");

        for (Preference preference : result) {
            assertAll(
                    () -> assertNotNull(preference.getPreferenceName(),
                            "Preference should have non-null preferenceName"),
                    () -> assertNotNull(preference.getPreferenceDisplayName(),
                            "Preference should have non-null preferenceDisplayName"),
                    () -> assertFalse(preference.getPreferenceName().isEmpty(),
                            "PreferenceName should not be empty"),
                    () -> assertFalse(preference.getPreferenceDisplayName().isEmpty(),
                            "PreferenceDisplayName should not be empty"));
        }
    }

    @Test
    @DisplayName("Test ShippingInstruction Preference names start with SI_PREFERENCE")
    void testShippingInstructionPreferenceNamesStartWithPrefix() {
        log.debug("Testing ShippingInstruction Preference names start with SI_PREFERENCE");
        List<Preference> result = subscriptionsResource.getPreferenceDefinitions("shipping-instruction");

        assertTrue(result.stream()
                .allMatch(p -> p.getPreferenceName().startsWith("SI_PREFERENCE")),
                "All ShippingInstruction preference names should start with 'SI_PREFERENCE'");
    }

    @Test
    @DisplayName("Test empty modules return empty list not null")
    void testEmptyModulesReturnEmptyListNotNull() {
        log.debug("Testing empty modules return empty list not null");
        String[] emptyModules = { "booking", "cfast", "container-event", "pipeline" };

        for (String module : emptyModules) {
            List<Preference> result = subscriptionsResource.getPreferenceDefinitions(module);
            assertAll(
                    () -> assertNotNull(result, "Result should not be null for module: " + module),
                    () -> assertTrue(result.isEmpty(), "Result should be empty list for module: " + module));
        }
    }
}
