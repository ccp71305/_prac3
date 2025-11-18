package com.inttra.mercury.shippinginstruction.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.RepeatedTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Comprehensive test suite for {@link SIAcknowledgementStatus} enum.
 * Tests all enum values, description mappings, fromValue lookup, and edge
 * cases.
 *
 * Coverage includes:
 * - All four enum values (ACCEPTED, REJECTED, PENDING, NOACK)
 * - fromValue with valid descriptions
 * - fromValue with invalid/null/empty descriptions
 * - getDescription for each enum value
 * - Enum ordinal consistency
 * - Performance validation
 * - Thread safety verification
 * - Enum immutability and identity
 */
class SIAcknowledgementStatusTest {

    /**
     * Test all enum values exist and are accessible.
     * Verifies enum completeness.
     */
    @Test
    @DisplayName("All enum values are defined")
    void testAllEnumValuesDefined() {
        // Act: Get all values
        SIAcknowledgementStatus[] values = SIAcknowledgementStatus.values();

        // Assert: Verify count and presence
        assertEquals(4, values.length, "Should have exactly 4 enum values");
        assertEquals(SIAcknowledgementStatus.ACCEPTED, values[0]);
        assertEquals(SIAcknowledgementStatus.REJECTED, values[1]);
        assertEquals(SIAcknowledgementStatus.PENDING, values[2]);
        assertEquals(SIAcknowledgementStatus.NOACK, values[3]);
    }

    /**
     * Test each enum value with parameterized test.
     * Verifies that each enum value is not null and has proper description.
     */
    @ParameterizedTest
    @EnumSource(SIAcknowledgementStatus.class)
    @DisplayName("Each enum value has valid description")
    void testEachEnumValueHasDescription(SIAcknowledgementStatus status) {
        // Assert: Verify description exists
        assertNotNull(status, "Enum value should not be null");
        assertNotNull(status.getDescription(), "Description should not be null");
        assertTrue(status.getDescription().length() > 0,
                "Description should not be empty");
    }

    /**
     * Test ACCEPTED enum value and description.
     * Verifies ACCEPTED enum constant.
     */
    @Test
    @DisplayName("ACCEPTED enum has correct description")
    void testAcceptedEnum() {
        // Act: Get description
        String description = SIAcknowledgementStatus.ACCEPTED.getDescription();

        // Assert: Verify description
        assertEquals("ACCEPTED", description,
                "ACCEPTED enum should have 'ACCEPTED' description");
    }

    /**
     * Test REJECTED enum value and description.
     * Verifies REJECTED enum constant.
     */
    @Test
    @DisplayName("REJECTED enum has correct description")
    void testRejectedEnum() {
        // Act: Get description
        String description = SIAcknowledgementStatus.REJECTED.getDescription();

        // Assert: Verify description
        assertEquals("REJECTED", description,
                "REJECTED enum should have 'REJECTED' description");
    }

    /**
     * Test PENDING enum value and description.
     * Verifies PENDING enum constant.
     */
    @Test
    @DisplayName("PENDING enum has correct description")
    void testPendingEnum() {
        // Act: Get description
        String description = SIAcknowledgementStatus.PENDING.getDescription();

        // Assert: Verify description
        assertEquals("PENDING", description,
                "PENDING enum should have 'PENDING' description");
    }

    /**
     * Test NOACK enum value and description.
     * Verifies NOACK enum constant with special "N/A" description.
     */
    @Test
    @DisplayName("NOACK enum has correct description (N/A)")
    void testNoackEnum() {
        // Act: Get description
        String description = SIAcknowledgementStatus.NOACK.getDescription();

        // Assert: Verify description
        assertEquals("N/A", description,
                "NOACK enum should have 'N/A' description");
    }

    /**
     * Test fromValue with ACCEPTED description.
     * Verifies lookup functionality for ACCEPTED.
     */
    @Test
    @DisplayName("fromValue returns ACCEPTED for 'ACCEPTED' description")
    void testFromValueAccepted() {
        // Act: Lookup by description
        SIAcknowledgementStatus result = SIAcknowledgementStatus.fromValue("ACCEPTED");

        // Assert: Verify correct enum returned
        assertNotNull(result, "fromValue should return non-null for valid description");
        assertEquals(SIAcknowledgementStatus.ACCEPTED, result,
                "fromValue should return ACCEPTED for 'ACCEPTED' description");
    }

    /**
     * Test fromValue with REJECTED description.
     * Verifies lookup functionality for REJECTED.
     */
    @Test
    @DisplayName("fromValue returns REJECTED for 'REJECTED' description")
    void testFromValueRejected() {
        // Act: Lookup by description
        SIAcknowledgementStatus result = SIAcknowledgementStatus.fromValue("REJECTED");

        // Assert: Verify correct enum returned
        assertNotNull(result, "fromValue should return non-null for valid description");
        assertEquals(SIAcknowledgementStatus.REJECTED, result,
                "fromValue should return REJECTED for 'REJECTED' description");
    }

    /**
     * Test fromValue with PENDING description.
     * Verifies lookup functionality for PENDING.
     */
    @Test
    @DisplayName("fromValue returns PENDING for 'PENDING' description")
    void testFromValuePending() {
        // Act: Lookup by description
        SIAcknowledgementStatus result = SIAcknowledgementStatus.fromValue("PENDING");

        // Assert: Verify correct enum returned
        assertNotNull(result, "fromValue should return non-null for valid description");
        assertEquals(SIAcknowledgementStatus.PENDING, result,
                "fromValue should return PENDING for 'PENDING' description");
    }

    /**
     * Test fromValue with NOACK description (N/A).
     * Verifies lookup functionality for NOACK with special description.
     */
    @Test
    @DisplayName("fromValue returns NOACK for 'N/A' description")
    void testFromValueNoack() {
        // Act: Lookup by description
        SIAcknowledgementStatus result = SIAcknowledgementStatus.fromValue("N/A");

        // Assert: Verify correct enum returned
        assertNotNull(result, "fromValue should return non-null for valid description");
        assertEquals(SIAcknowledgementStatus.NOACK, result,
                "fromValue should return NOACK for 'N/A' description");
    }

    /**
     * Test fromValue with null description.
     * Verifies null handling in lookup.
     */
    @Test
    @DisplayName("fromValue returns null for null description")
    void testFromValueNull() {
        // Act: Lookup with null
        SIAcknowledgementStatus result = SIAcknowledgementStatus.fromValue(null);

        // Assert: Should return null
        assertNull(result,
                "fromValue should return null for null description");
    }

    /**
     * Test fromValue with empty string description.
     * Verifies empty string handling in lookup.
     */
    @Test
    @DisplayName("fromValue returns null for empty description")
    void testFromValueEmptyString() {
        // Act: Lookup with empty string
        SIAcknowledgementStatus result = SIAcknowledgementStatus.fromValue("");

        // Assert: Should return null
        assertNull(result,
                "fromValue should return null for empty description");
    }

    /**
     * Test fromValue with invalid description.
     * Verifies handling of non-existent descriptions.
     */
    @ParameterizedTest
    @ValueSource(strings = { "INVALID", "Unknown", "ACCEPT", "REJECT", "accept", "rejected" })
    @DisplayName("fromValue returns null for invalid descriptions")
    void testFromValueInvalidDescriptions(String invalidDescription) {
        // Act: Lookup with invalid description
        SIAcknowledgementStatus result = SIAcknowledgementStatus.fromValue(invalidDescription);

        // Assert: Should return null
        assertNull(result,
                String.format("fromValue should return null for invalid description '%s'",
                        invalidDescription));
    }

    /**
     * Test fromValue is case-sensitive.
     * Verifies that case matters in description matching.
     */
    @Test
    @DisplayName("fromValue is case-sensitive")
    void testFromValueCaseSensitive() {
        // Act: Lookup with different cases
        SIAcknowledgementStatus lowercase = SIAcknowledgementStatus.fromValue("accepted");
        SIAcknowledgementStatus mixedCase = SIAcknowledgementStatus.fromValue("Accepted");

        // Assert: Should return null (case-sensitive)
        assertNull(lowercase,
                "fromValue should be case-sensitive, 'accepted' should return null");
        assertNull(mixedCase,
                "fromValue should be case-sensitive, 'Accepted' should return null");
    }

    /**
     * Test fromValue with whitespace in description.
     * Verifies that whitespace matters in matching.
     */
    @Test
    @DisplayName("fromValue does not trim whitespace")
    void testFromValueWithWhitespace() {
        // Act: Lookup with whitespace
        SIAcknowledgementStatus leadingSpace = SIAcknowledgementStatus.fromValue(" ACCEPTED");
        SIAcknowledgementStatus trailingSpace = SIAcknowledgementStatus.fromValue("ACCEPTED ");
        SIAcknowledgementStatus bothSpaces = SIAcknowledgementStatus.fromValue(" ACCEPTED ");

        // Assert: Should return null (exact match required)
        assertNull(leadingSpace,
                "fromValue should not match with leading whitespace");
        assertNull(trailingSpace,
                "fromValue should not match with trailing whitespace");
        assertNull(bothSpaces,
                "fromValue should not match with surrounding whitespace");
    }

    /**
     * Test round-trip: enum to description back to enum.
     * Verifies that getDescription and fromValue are consistent.
     */
    @ParameterizedTest
    @EnumSource(SIAcknowledgementStatus.class)
    @DisplayName("Round-trip: enum -> description -> enum maintains identity")
    void testRoundTripConversion(SIAcknowledgementStatus original) {
        // Act: Get description and convert back
        String description = original.getDescription();
        SIAcknowledgementStatus converted = SIAcknowledgementStatus.fromValue(description);

        // Assert: Should be the same enum
        assertEquals(original, converted,
                String.format("Round-trip conversion should maintain identity for %s", original));
    }

    /**
     * Test enum ordinal values are consistent.
     * Verifies that enum ordinals match expected positions.
     */
    @Test
    @DisplayName("Enum ordinal values are consistent")
    void testEnumOrdinals() {
        // Assert: Verify ordinal positions
        assertEquals(0, SIAcknowledgementStatus.ACCEPTED.ordinal(),
                "ACCEPTED should be at ordinal 0");
        assertEquals(1, SIAcknowledgementStatus.REJECTED.ordinal(),
                "REJECTED should be at ordinal 1");
        assertEquals(2, SIAcknowledgementStatus.PENDING.ordinal(),
                "PENDING should be at ordinal 2");
        assertEquals(3, SIAcknowledgementStatus.NOACK.ordinal(),
                "NOACK should be at ordinal 3");
    }

    /**
     * Test valueOf with enum name.
     * Verifies standard enum valueOf functionality.
     */
    @Test
    @DisplayName("valueOf returns correct enum for enum name")
    void testValueOf() {
        // Act: Use valueOf
        SIAcknowledgementStatus accepted = SIAcknowledgementStatus.valueOf("ACCEPTED");
        SIAcknowledgementStatus rejected = SIAcknowledgementStatus.valueOf("REJECTED");
        SIAcknowledgementStatus pending = SIAcknowledgementStatus.valueOf("PENDING");
        SIAcknowledgementStatus noack = SIAcknowledgementStatus.valueOf("NOACK");

        // Assert: Verify correct enums returned
        assertEquals(SIAcknowledgementStatus.ACCEPTED, accepted);
        assertEquals(SIAcknowledgementStatus.REJECTED, rejected);
        assertEquals(SIAcknowledgementStatus.PENDING, pending);
        assertEquals(SIAcknowledgementStatus.NOACK, noack);
    }

    /**
     * Test enum constants are unique.
     * Verifies that all enum values are distinct.
     */
    @Test
    @DisplayName("All enum constants are unique")
    void testEnumUniqueness() {
        // Arrange: Collect all enums in a set
        Set<SIAcknowledgementStatus> uniqueEnums = new HashSet<>();
        for (SIAcknowledgementStatus status : SIAcknowledgementStatus.values()) {
            uniqueEnums.add(status);
        }

        // Assert: Set size should equal array length (all unique)
        assertEquals(SIAcknowledgementStatus.values().length, uniqueEnums.size(),
                "All enum constants should be unique");
    }

    /**
     * Test enum descriptions are unique.
     * Verifies that all descriptions are distinct.
     */
    @Test
    @DisplayName("All enum descriptions are unique")
    void testDescriptionUniqueness() {
        // Arrange: Collect all descriptions in a set
        Set<String> uniqueDescriptions = new HashSet<>();
        for (SIAcknowledgementStatus status : SIAcknowledgementStatus.values()) {
            uniqueDescriptions.add(status.getDescription());
        }

        // Assert: Set size should equal array length (all unique)
        assertEquals(SIAcknowledgementStatus.values().length, uniqueDescriptions.size(),
                "All enum descriptions should be unique");
    }

    /**
     * Test enum identity with == operator.
     * Verifies that enum constants can be compared with ==.
     */
    @Test
    @DisplayName("Enum constants maintain identity (== comparison)")
    void testEnumIdentity() {
        // Act: Compare enum instances
        SIAcknowledgementStatus accepted1 = SIAcknowledgementStatus.ACCEPTED;
        SIAcknowledgementStatus accepted2 = SIAcknowledgementStatus.valueOf("ACCEPTED");
        SIAcknowledgementStatus fromValue = SIAcknowledgementStatus.fromValue("ACCEPTED");

        // Assert: All should be the same instance
        assertTrue(accepted1 == accepted2,
                "Enum constants should maintain identity with valueOf");
        assertTrue(accepted1 == fromValue,
                "Enum constants should maintain identity with fromValue");
    }

    /**
     * Test enum equals and hashCode.
     * Verifies that enums work correctly in collections.
     */
    @Test
    @DisplayName("Enum equals and hashCode work correctly")
    void testEnumEqualsAndHashCode() {
        // Arrange: Same enum values
        SIAcknowledgementStatus accepted1 = SIAcknowledgementStatus.ACCEPTED;
        SIAcknowledgementStatus accepted2 = SIAcknowledgementStatus.valueOf("ACCEPTED");
        SIAcknowledgementStatus rejected = SIAcknowledgementStatus.REJECTED;

        // Assert: Test equals
        assertEquals(accepted1, accepted2, "Same enum values should be equal");
        assertNotEquals(accepted1, rejected, "Different enum values should not be equal");

        // Assert: Test hashCode
        assertEquals(accepted1.hashCode(), accepted2.hashCode(),
                "Same enum values should have same hashCode");
        assertNotEquals(accepted1.hashCode(), rejected.hashCode(),
                "Different enum values should likely have different hashCode");
    }

    /**
     * Test toString returns enum name.
     * Verifies that toString returns the enum constant name.
     */
    @Test
    @DisplayName("toString returns enum constant name")
    void testToString() {
        // Act: Get toString values
        String acceptedStr = SIAcknowledgementStatus.ACCEPTED.toString();
        String rejectedStr = SIAcknowledgementStatus.REJECTED.toString();
        String pendingStr = SIAcknowledgementStatus.PENDING.toString();
        String noackStr = SIAcknowledgementStatus.NOACK.toString();

        // Assert: Should return enum names
        assertEquals("ACCEPTED", acceptedStr);
        assertEquals("REJECTED", rejectedStr);
        assertEquals("PENDING", pendingStr);
        assertEquals("NOACK", noackStr);
    }

    /**
     * Performance test: 1000 fromValue lookups.
     * Verifies acceptable lookup performance.
     */
    @RepeatedTest(5)
    @DisplayName("Performance test: 1000 fromValue lookups")
    @Timeout(value = 1, unit = TimeUnit.SECONDS)
    void testFromValuePerformance() {
        // Arrange: Test descriptions
        String[] descriptions = { "ACCEPTED", "REJECTED", "PENDING", "N/A" };
        final int iterations = 1000;
        long startTime = System.currentTimeMillis();

        // Act: Perform multiple lookups
        for (int i = 0; i < iterations; i++) {
            // Vary description to prevent JVM optimization
            String description = descriptions[i % descriptions.length];
            SIAcknowledgementStatus result = SIAcknowledgementStatus.fromValue(description);

            // Quick validation
            assertNotNull(result, "fromValue should return valid enum");
        }

        long duration = System.currentTimeMillis() - startTime;

        // Assert: Verify reasonable performance
        assertTrue(duration < 1000,
                String.format("%d lookups completed in %d ms (should be < 1000ms)",
                        iterations, duration));
    }

    /**
     * Performance test: 1000 getDescription calls.
     * Verifies acceptable getter performance.
     */
    @RepeatedTest(5)
    @DisplayName("Performance test: 1000 getDescription calls")
    @Timeout(value = 1, unit = TimeUnit.SECONDS)
    void testGetDescriptionPerformance() {
        // Arrange: All enum values
        SIAcknowledgementStatus[] statuses = SIAcknowledgementStatus.values();
        final int iterations = 1000;
        long startTime = System.currentTimeMillis();

        // Act: Perform multiple getDescription calls
        for (int i = 0; i < iterations; i++) {
            // Vary enum to prevent JVM optimization
            SIAcknowledgementStatus status = statuses[i % statuses.length];
            String description = status.getDescription();

            // Quick validation
            assertNotNull(description, "Description should not be null");
        }

        long duration = System.currentTimeMillis() - startTime;

        // Assert: Verify reasonable performance
        assertTrue(duration < 1000,
                String.format("%d getDescription calls completed in %d ms (should be < 1000ms)",
                        iterations, duration));
    }

    /**
     * Thread safety test: Concurrent fromValue lookups.
     * Verifies that fromValue is thread-safe.
     */
    @Test
    @DisplayName("Concurrent fromValue lookups are thread-safe")
    @Timeout(value = 3, unit = TimeUnit.SECONDS)
    void testThreadSafety() throws InterruptedException {
        // Arrange: Setup concurrent test
        final int threadCount = 15;
        CountDownLatch latch = new CountDownLatch(threadCount);
        AtomicInteger successCount = new AtomicInteger(0);
        String[] descriptions = { "ACCEPTED", "REJECTED", "PENDING", "N/A" };

        // Act: Execute lookups on multiple threads
        for (int i = 0; i < threadCount; i++) {
            final int threadId = i;
            new Thread(() -> {
                try {
                    // Each thread performs multiple lookups
                    String description = descriptions[threadId % descriptions.length];
                    for (int j = 0; j < 100; j++) {
                        SIAcknowledgementStatus result = SIAcknowledgementStatus.fromValue(description);
                        if (result != null && result.getDescription().equals(description)) {
                            // Success
                        } else {
                            return; // Failed
                        }
                    }
                    successCount.incrementAndGet();
                } finally {
                    latch.countDown();
                }
            }).start();
        }

        // Assert: All threads completed successfully
        assertTrue(latch.await(3, TimeUnit.SECONDS),
                "All threads should complete within timeout");
        assertEquals(threadCount, successCount.get(),
                String.format("All %d threads should succeed, but only %d did",
                        threadCount, successCount.get()));
    }

    /**
     * Test that fromValue can be called multiple times consistently.
     * Verifies idempotency of fromValue method.
     */
    @Test
    @DisplayName("fromValue is idempotent (consistent results)")
    void testFromValueIdempotency() {
        // Act: Call fromValue multiple times with same input
        SIAcknowledgementStatus result1 = SIAcknowledgementStatus.fromValue("ACCEPTED");
        SIAcknowledgementStatus result2 = SIAcknowledgementStatus.fromValue("ACCEPTED");
        SIAcknowledgementStatus result3 = SIAcknowledgementStatus.fromValue("ACCEPTED");

        // Assert: All results should be identical (same instance)
        assertTrue(result1 == result2,
                "Multiple fromValue calls should return same instance");
        assertTrue(result2 == result3,
                "Multiple fromValue calls should return same instance");
        assertEquals(SIAcknowledgementStatus.ACCEPTED, result1,
                "fromValue should consistently return ACCEPTED");
    }
}
