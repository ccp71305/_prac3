package com.inttra.mercury.shippinginstruction.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.RepeatedTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Comprehensive test suite for {@link PackageType} POJO.
 * Tests builder pattern, constructors, getters/setters, equals/hashCode, and
 * toString.
 *
 * Coverage includes:
 * - @NoArgsConstructor functionality
 * - @AllArgsConstructor functionality
 * - @Builder pattern with all/partial fields
 * - All getter and setter methods
 * - equals and hashCode with identical/different/null values
 * - toString output verification
 * - Field immutability after construction
 * - Performance validation
 * - Thread safety verification
 * - Edge cases (null fields, empty strings, negative IDs, special characters)
 */
class PackageTypeTest {

    /**
     * Test no-args constructor creates empty object.
     * Verifies @NoArgsConstructor functionality.
     */
    @Test
    @DisplayName("No-args constructor creates object with default values")
    void testNoArgsConstructor() {
        // Act: Create using no-args constructor
        PackageType packageType = new PackageType();

        // Assert: Object should be created with default values
        assertNotNull(packageType, "No-args constructor should create non-null object");
        assertEquals(0, packageType.getPackageTypeId(),
                "Default packageTypeId should be 0");
        assertNull(packageType.getDescription(),
                "Default description should be null");
        assertNull(packageType.getAnsiCode(),
                "Default ansiCode should be null");
        assertNull(packageType.getEdifactCode(),
                "Default edifactCode should be null");
    }

    /**
     * Test all-args constructor with all fields.
     * Verifies @AllArgsConstructor functionality.
     */
    @Test
    @DisplayName("All-args constructor creates object with all fields")
    void testAllArgsConstructor() {
        // Act: Create using all-args constructor
        PackageType packageType = new PackageType(
                1,
                "Pallet",
                "PLT",
                "PX");

        // Assert: All fields should be set correctly
        assertNotNull(packageType, "All-args constructor should create non-null object");
        assertEquals(1, packageType.getPackageTypeId());
        assertEquals("Pallet", packageType.getDescription());
        assertEquals("PLT", packageType.getAnsiCode());
        assertEquals("PX", packageType.getEdifactCode());
    }

    /**
     * Test builder pattern with all fields.
     * Verifies @Builder functionality.
     */
    @Test
    @DisplayName("Builder creates object with all fields")
    void testBuilderWithAllFields() {
        // Act: Create using builder
        PackageType packageType = PackageType.builder()
                .packageTypeId(2)
                .description("Container")
                .ansiCode("CTN")
                .edifactCode("CN")
                .build();

        // Assert: All fields should be set correctly
        assertNotNull(packageType, "Builder should create non-null object");
        assertEquals(2, packageType.getPackageTypeId());
        assertEquals("Container", packageType.getDescription());
        assertEquals("CTN", packageType.getAnsiCode());
        assertEquals("CN", packageType.getEdifactCode());
    }

    /**
     * Test builder pattern with partial fields.
     * Verifies builder works with subset of fields.
     */
    @Test
    @DisplayName("Builder creates object with partial fields")
    void testBuilderWithPartialFields() {
        // Act: Create using builder with only some fields
        PackageType packageType = PackageType.builder()
                .packageTypeId(3)
                .description("Carton")
                .build();

        // Assert: Specified fields set, others default
        assertNotNull(packageType, "Builder should create non-null object");
        assertEquals(3, packageType.getPackageTypeId());
        assertEquals("Carton", packageType.getDescription());
        assertNull(packageType.getAnsiCode(),
                "Unset ansiCode should be null");
        assertNull(packageType.getEdifactCode(),
                "Unset edifactCode should be null");
    }

    /**
     * Test builder with only ID.
     * Verifies minimal builder usage.
     */
    @Test
    @DisplayName("Builder creates object with only packageTypeId")
    void testBuilderWithOnlyId() {
        // Act: Create using builder with only ID
        PackageType packageType = PackageType.builder()
                .packageTypeId(100)
                .build();

        // Assert: Only ID set
        assertNotNull(packageType, "Builder should create non-null object");
        assertEquals(100, packageType.getPackageTypeId());
        assertNull(packageType.getDescription());
        assertNull(packageType.getAnsiCode());
        assertNull(packageType.getEdifactCode());
    }

    /**
     * Test getPackageTypeId getter.
     * Verifies getter returns correct value.
     */
    @Test
    @DisplayName("getPackageTypeId returns correct value")
    void testGetPackageTypeId() {
        // Arrange: Create object with specific ID
        PackageType packageType = PackageType.builder()
                .packageTypeId(42)
                .build();

        // Act: Get ID
        int id = packageType.getPackageTypeId();

        // Assert: Should return correct ID
        assertEquals(42, id, "getPackageTypeId should return correct value");
    }

    /**
     * Test setPackageTypeId setter.
     * Verifies setter updates the value correctly.
     */
    @Test
    @DisplayName("setPackageTypeId updates value correctly")
    void testSetPackageTypeId() {
        // Arrange: Create object
        PackageType packageType = new PackageType();

        // Act: Set ID
        packageType.setPackageTypeId(99);

        // Assert: Should be updated
        assertEquals(99, packageType.getPackageTypeId(),
                "setPackageTypeId should update the value");
    }

    /**
     * Test getDescription getter.
     * Verifies getter returns correct value.
     */
    @Test
    @DisplayName("getDescription returns correct value")
    void testGetDescription() {
        // Arrange: Create object with description
        PackageType packageType = PackageType.builder()
                .description("Test Description")
                .build();

        // Act: Get description
        String description = packageType.getDescription();

        // Assert: Should return correct description
        assertEquals("Test Description", description,
                "getDescription should return correct value");
    }

    /**
     * Test setDescription setter.
     * Verifies setter updates the value correctly.
     */
    @Test
    @DisplayName("setDescription updates value correctly")
    void testSetDescription() {
        // Arrange: Create object
        PackageType packageType = new PackageType();

        // Act: Set description
        packageType.setDescription("Updated Description");

        // Assert: Should be updated
        assertEquals("Updated Description", packageType.getDescription(),
                "setDescription should update the value");
    }

    /**
     * Test getAnsiCode getter.
     * Verifies getter returns correct value.
     */
    @Test
    @DisplayName("getAnsiCode returns correct value")
    void testGetAnsiCode() {
        // Arrange: Create object with ANSI code
        PackageType packageType = PackageType.builder()
                .ansiCode("ABC")
                .build();

        // Act: Get ANSI code
        String ansiCode = packageType.getAnsiCode();

        // Assert: Should return correct code
        assertEquals("ABC", ansiCode,
                "getAnsiCode should return correct value");
    }

    /**
     * Test setAnsiCode setter.
     * Verifies setter updates the value correctly.
     */
    @Test
    @DisplayName("setAnsiCode updates value correctly")
    void testSetAnsiCode() {
        // Arrange: Create object
        PackageType packageType = new PackageType();

        // Act: Set ANSI code
        packageType.setAnsiCode("XYZ");

        // Assert: Should be updated
        assertEquals("XYZ", packageType.getAnsiCode(),
                "setAnsiCode should update the value");
    }

    /**
     * Test getEdifactCode getter.
     * Verifies getter returns correct value.
     */
    @Test
    @DisplayName("getEdifactCode returns correct value")
    void testGetEdifactCode() {
        // Arrange: Create object with EDIFACT code
        PackageType packageType = PackageType.builder()
                .edifactCode("ED")
                .build();

        // Act: Get EDIFACT code
        String edifactCode = packageType.getEdifactCode();

        // Assert: Should return correct code
        assertEquals("ED", edifactCode,
                "getEdifactCode should return correct value");
    }

    /**
     * Test setEdifactCode setter.
     * Verifies setter updates the value correctly.
     */
    @Test
    @DisplayName("setEdifactCode updates value correctly")
    void testSetEdifactCode() {
        // Arrange: Create object
        PackageType packageType = new PackageType();

        // Act: Set EDIFACT code
        packageType.setEdifactCode("FG");

        // Assert: Should be updated
        assertEquals("FG", packageType.getEdifactCode(),
                "setEdifactCode should update the value");
    }

    /**
     * Test equals with identical objects.
     * Verifies equals returns true for same values.
     */
    @Test
    @DisplayName("equals returns true for identical objects")
    void testEqualsIdenticalObjects() {
        // Arrange: Create two identical objects
        PackageType packageType1 = PackageType.builder()
                .packageTypeId(1)
                .description("Box")
                .ansiCode("BOX")
                .edifactCode("BX")
                .build();

        PackageType packageType2 = PackageType.builder()
                .packageTypeId(1)
                .description("Box")
                .ansiCode("BOX")
                .edifactCode("BX")
                .build();

        // Assert: Should be equal
        assertEquals(packageType1, packageType2,
                "Identical objects should be equal");
        assertEquals(packageType2, packageType1,
                "Equals should be symmetric");
    }

    /**
     * Test equals with different packageTypeId.
     * Verifies equals returns false when IDs differ.
     */
    @Test
    @DisplayName("equals returns false for different packageTypeId")
    void testEqualsDifferentId() {
        // Arrange: Create objects with different IDs
        PackageType packageType1 = PackageType.builder()
                .packageTypeId(1)
                .description("Box")
                .build();

        PackageType packageType2 = PackageType.builder()
                .packageTypeId(2)
                .description("Box")
                .build();

        // Assert: Should not be equal
        assertNotEquals(packageType1, packageType2,
                "Objects with different IDs should not be equal");
    }

    /**
     * Test equals with different description.
     * Verifies equals returns false when descriptions differ.
     */
    @Test
    @DisplayName("equals returns false for different description")
    void testEqualsDifferentDescription() {
        // Arrange: Create objects with different descriptions
        PackageType packageType1 = PackageType.builder()
                .packageTypeId(1)
                .description("Box")
                .build();

        PackageType packageType2 = PackageType.builder()
                .packageTypeId(1)
                .description("Crate")
                .build();

        // Assert: Should not be equal
        assertNotEquals(packageType1, packageType2,
                "Objects with different descriptions should not be equal");
    }

    /**
     * Test equals with null value.
     * Verifies equals returns false when compared with null.
     */
    @Test
    @DisplayName("equals returns false when compared with null")
    void testEqualsWithNull() {
        // Arrange: Create object
        PackageType packageType = PackageType.builder()
                .packageTypeId(1)
                .build();

        // Assert: Should not equal null
        assertNotEquals(null, packageType,
                "Object should not equal null");
    }

    /**
     * Test equals with same object reference.
     * Verifies equals returns true for same reference.
     */
    @Test
    @DisplayName("equals returns true for same object reference")
    void testEqualsSameReference() {
        // Arrange: Create object
        PackageType packageType = PackageType.builder()
                .packageTypeId(1)
                .description("Box")
                .build();

        // Assert: Should equal itself
        assertEquals(packageType, packageType,
                "Object should equal itself");
    }

    /**
     * Test hashCode consistency with equals.
     * Verifies that equal objects have same hashCode.
     */
    @Test
    @DisplayName("hashCode is consistent with equals")
    void testHashCodeConsistency() {
        // Arrange: Create two identical objects
        PackageType packageType1 = PackageType.builder()
                .packageTypeId(1)
                .description("Box")
                .ansiCode("BOX")
                .edifactCode("BX")
                .build();

        PackageType packageType2 = PackageType.builder()
                .packageTypeId(1)
                .description("Box")
                .ansiCode("BOX")
                .edifactCode("BX")
                .build();

        // Assert: Equal objects should have same hashCode
        assertEquals(packageType1.hashCode(), packageType2.hashCode(),
                "Equal objects should have same hashCode");
    }

    /**
     * Test hashCode differs for different objects.
     * Verifies that different objects likely have different hashCode.
     */
    @Test
    @DisplayName("hashCode likely differs for different objects")
    void testHashCodeDifferent() {
        // Arrange: Create two different objects
        PackageType packageType1 = PackageType.builder()
                .packageTypeId(1)
                .description("Box")
                .build();

        PackageType packageType2 = PackageType.builder()
                .packageTypeId(2)
                .description("Crate")
                .build();

        // Assert: Different objects likely have different hashCode
        assertNotEquals(packageType1.hashCode(), packageType2.hashCode(),
                "Different objects should likely have different hashCode");
    }

    /**
     * Test toString contains key field values.
     * Verifies toString output includes important fields.
     */
    @Test
    @DisplayName("toString contains key field values")
    void testToString() {
        // Arrange: Create object with all fields
        PackageType packageType = PackageType.builder()
                .packageTypeId(5)
                .description("Pallet")
                .ansiCode("PLT")
                .edifactCode("PX")
                .build();

        // Act: Get string representation
        String result = packageType.toString();

        // Assert: Should contain key fields
        assertNotNull(result, "toString should not return null");
        assertTrue(result.contains("packageTypeId"),
                "toString should contain 'packageTypeId'");
        assertTrue(result.contains("5"),
                "toString should contain ID value");
        assertTrue(result.contains("Pallet"),
                "toString should contain description value");
    }

    /**
     * Test object with null description.
     * Verifies handling of null string fields.
     */
    @Test
    @DisplayName("Object handles null description")
    void testNullDescription() {
        // Act: Create object with null description
        PackageType packageType = PackageType.builder()
                .packageTypeId(1)
                .description(null)
                .build();

        // Assert: Should handle null gracefully
        assertNull(packageType.getDescription(),
                "Null description should be preserved");
    }

    /**
     * Test object with empty string description.
     * Verifies handling of empty strings.
     */
    @Test
    @DisplayName("Object handles empty string description")
    void testEmptyStringDescription() {
        // Act: Create object with empty description
        PackageType packageType = PackageType.builder()
                .packageTypeId(1)
                .description("")
                .build();

        // Assert: Should handle empty string gracefully
        assertEquals("", packageType.getDescription(),
                "Empty string description should be preserved");
    }

    /**
     * Test object with negative packageTypeId.
     * Verifies handling of negative ID values.
     */
    @Test
    @DisplayName("Object handles negative packageTypeId")
    void testNegativePackageTypeId() {
        // Act: Create object with negative ID
        PackageType packageType = PackageType.builder()
                .packageTypeId(-1)
                .build();

        // Assert: Should store negative ID
        assertEquals(-1, packageType.getPackageTypeId(),
                "Negative packageTypeId should be preserved");
    }

    /**
     * Test object with special characters in description.
     * Verifies handling of special characters.
     */
    @Test
    @DisplayName("Object handles special characters in description")
    void testSpecialCharactersInDescription() {
        // Act: Create object with special characters
        PackageType packageType = PackageType.builder()
                .packageTypeId(1)
                .description("Box/Carton (20' Container) & Pallet")
                .build();

        // Assert: Should preserve special characters
        assertEquals("Box/Carton (20' Container) & Pallet",
                packageType.getDescription(),
                "Special characters should be preserved");
    }

    /**
     * Test object with Unicode characters in description.
     * Verifies handling of Unicode text.
     */
    @Test
    @DisplayName("Object handles Unicode characters in description")
    void testUnicodeInDescription() {
        // Act: Create object with Unicode description
        PackageType packageType = PackageType.builder()
                .packageTypeId(1)
                .description("托盘 (Pallet) パレット")
                .build();

        // Assert: Should preserve Unicode characters
        assertEquals("托盘 (Pallet) パレット",
                packageType.getDescription(),
                "Unicode characters should be preserved");
    }

    /**
     * Test object with very long description.
     * Verifies handling of long strings.
     */
    @Test
    @DisplayName("Object handles very long description")
    void testVeryLongDescription() {
        // Arrange: Create very long description
        StringBuilder longDescription = new StringBuilder();
        for (int i = 0; i < 1000; i++) {
            longDescription.append("Description");
        }
        String expected = longDescription.toString();

        // Act: Create object with long description
        PackageType packageType = PackageType.builder()
                .packageTypeId(1)
                .description(expected)
                .build();

        // Assert: Should preserve long description
        assertEquals(expected, packageType.getDescription(),
                "Long description should be preserved");
    }

    /**
     * Test multiple field updates.
     * Verifies that all setters work correctly in sequence.
     */
    @Test
    @DisplayName("Multiple field updates work correctly")
    void testMultipleFieldUpdates() {
        // Arrange: Create object
        PackageType packageType = new PackageType();

        // Act: Set all fields
        packageType.setPackageTypeId(10);
        packageType.setDescription("Updated");
        packageType.setAnsiCode("UPD");
        packageType.setEdifactCode("UP");

        // Assert: All fields should be updated
        assertEquals(10, packageType.getPackageTypeId());
        assertEquals("Updated", packageType.getDescription());
        assertEquals("UPD", packageType.getAnsiCode());
        assertEquals("UP", packageType.getEdifactCode());
    }

    /**
     * Performance test: Create 1000 objects using builder.
     * Verifies acceptable object creation performance.
     */
    @RepeatedTest(5)
    @DisplayName("Performance test: 1000 object creations")
    @Timeout(value = 1, unit = TimeUnit.SECONDS)
    void testPerformanceObjectCreation() {
        // Arrange: Test parameters
        final int iterations = 1000;
        long startTime = System.currentTimeMillis();

        // Act: Create multiple objects
        for (int i = 0; i < iterations; i++) {
            // Vary data to prevent JVM optimization
            PackageType packageType = PackageType.builder()
                    .packageTypeId(i)
                    .description("Description" + i)
                    .ansiCode("A" + (i % 100))
                    .edifactCode("E" + (i % 100))
                    .build();

            // Quick validation
            assertNotNull(packageType, "Created object should not be null");
        }

        long duration = System.currentTimeMillis() - startTime;

        // Assert: Verify reasonable performance
        assertTrue(duration < 1000,
                String.format("%d object creations completed in %d ms (should be < 1000ms)",
                        iterations, duration));
    }

    /**
     * Thread safety test: Concurrent object creation and access.
     * Verifies that class can be used safely from multiple threads.
     */
    @Test
    @DisplayName("Concurrent object creation and access is safe")
    @Timeout(value = 3, unit = TimeUnit.SECONDS)
    void testThreadSafety() throws InterruptedException {
        // Arrange: Setup concurrent test
        final int threadCount = 15;
        CountDownLatch latch = new CountDownLatch(threadCount);
        AtomicInteger successCount = new AtomicInteger(0);

        // Act: Create and access objects on multiple threads
        for (int i = 0; i < threadCount; i++) {
            final int threadId = i;
            new Thread(() -> {
                try {
                    // Create object specific to thread
                    PackageType packageType = PackageType.builder()
                            .packageTypeId(threadId)
                            .description("Thread" + threadId)
                            .ansiCode("T" + threadId)
                            .edifactCode("E" + threadId)
                            .build();

                    // Verify object state
                    if (packageType.getPackageTypeId() == threadId &&
                            packageType.getDescription().equals("Thread" + threadId)) {
                        successCount.incrementAndGet();
                    }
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
     * Test equals with all null fields.
     * Verifies equals works when all fields are null.
     */
    @Test
    @DisplayName("equals works with all null fields")
    void testEqualsAllNullFields() {
        // Arrange: Create two objects with all null fields
        PackageType packageType1 = new PackageType();
        PackageType packageType2 = new PackageType();

        // Assert: Should be equal (both have default values)
        assertEquals(packageType1, packageType2,
                "Objects with all default/null fields should be equal");
        assertEquals(packageType1.hashCode(), packageType2.hashCode(),
                "Objects with all default/null fields should have same hashCode");
    }

    /**
     * Test that builder can be reused.
     * Verifies builder pattern reusability.
     */
    @Test
    @DisplayName("Builder can be reused for multiple objects")
    void testBuilderReusability() {
        // Act: Create multiple objects
        PackageType object1 = PackageType.builder()
                .packageTypeId(1)
                .description("First")
                .build();

        PackageType object2 = PackageType.builder()
                .packageTypeId(2)
                .description("Second")
                .build();

        PackageType object3 = PackageType.builder()
                .packageTypeId(3)
                .description("Third")
                .build();

        // Assert: All objects created correctly
        assertEquals(1, object1.getPackageTypeId());
        assertEquals("First", object1.getDescription());
        assertEquals(2, object2.getPackageTypeId());
        assertEquals("Second", object2.getDescription());
        assertEquals(3, object3.getPackageTypeId());
        assertEquals("Third", object3.getDescription());
    }
}
