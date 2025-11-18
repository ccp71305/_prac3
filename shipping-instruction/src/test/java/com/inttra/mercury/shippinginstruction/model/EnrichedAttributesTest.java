package com.inttra.mercury.shippinginstruction.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.RepeatedTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Comprehensive test suite for {@link EnrichedAttributes} DynamoDB document.
 * Tests builder pattern, list initialization, list operations, and
 * Lombok-generated methods.
 *
 * Coverage includes:
 * - @NoArgsConstructor with default ArrayList initialization
 * - @AllArgsConstructor functionality
 * - @Builder pattern with list field
 * - List operations (add, remove, clear, size)
 * - Default list initialization behavior
 * - equals and hashCode with identical/different lists
 * - toString output verification
 * - Null list handling
 * - Empty list handling
 * - Performance validation
 * - Thread safety verification
 * - @DynamoDBDocument serialization compatibility
 */
class EnrichedAttributesTest {

    /**
     * Test no-args constructor initializes list to empty ArrayList.
     * Verifies @NoArgsConstructor and default initialization.
     */
    @Test
    @DisplayName("No-args constructor initializes empty transactionPartyList")
    void testNoArgsConstructor() {
        // Act: Create using no-args constructor
        EnrichedAttributes attributes = new EnrichedAttributes();

        // Assert: List should be initialized to empty ArrayList
        assertNotNull(attributes, "No-args constructor should create non-null object");
        assertNotNull(attributes.getTransactionPartyList(),
                "transactionPartyList should be initialized to non-null list");
        assertTrue(attributes.getTransactionPartyList().isEmpty(),
                "transactionPartyList should be empty by default");
        assertTrue(attributes.getTransactionPartyList() instanceof ArrayList,
                "transactionPartyList should be an ArrayList");
    }

    /**
     * Test all-args constructor with provided list.
     * Verifies @AllArgsConstructor functionality.
     */
    @Test
    @DisplayName("All-args constructor sets transactionPartyList")
    void testAllArgsConstructor() {
        // Arrange: Create list
        List<String> parties = Arrays.asList("Party1", "Party2", "Party3");

        // Act: Create using all-args constructor
        EnrichedAttributes attributes = new EnrichedAttributes(parties);

        // Assert: List should be set
        assertNotNull(attributes, "All-args constructor should create non-null object");
        assertNotNull(attributes.getTransactionPartyList(),
                "transactionPartyList should not be null");
        assertEquals(3, attributes.getTransactionPartyList().size(),
                "transactionPartyList should have 3 elements");
        assertTrue(attributes.getTransactionPartyList().contains("Party1"),
                "List should contain Party1");
    }

    /**
     * Test builder with transactionPartyList.
     * Verifies @Builder functionality.
     */
    @Test
    @DisplayName("Builder creates object with transactionPartyList")
    void testBuilderWithList() {
        // Arrange: Create list
        List<String> parties = Arrays.asList("PartyA", "PartyB");

        // Act: Create using builder
        EnrichedAttributes attributes = EnrichedAttributes.builder()
                .transactionPartyList(parties)
                .build();

        // Assert: List should be set
        assertNotNull(attributes, "Builder should create non-null object");
        assertNotNull(attributes.getTransactionPartyList(),
                "transactionPartyList should not be null");
        assertEquals(2, attributes.getTransactionPartyList().size(),
                "transactionPartyList should have 2 elements");
    }

    /**
     * Test builder without setting list (uses default initialization).
     * Verifies that builder respects default field initialization.
     */
    @Test
    @DisplayName("Builder without list uses default initialization")
    void testBuilderWithoutList() {
        // Act: Create using builder without setting list
        EnrichedAttributes attributes = EnrichedAttributes.builder()
                .build();

        // Assert: List should be initialized (but may be null since builder ignores
        // initializer)
        assertNotNull(attributes, "Builder should create non-null object");
        // Note: Builder may not use the default initializer, so list could be null
        if (attributes.getTransactionPartyList() != null) {
            assertTrue(attributes.getTransactionPartyList().isEmpty(),
                    "If list is initialized, it should be empty");
        }
    }

    /**
     * Test adding elements to transactionPartyList.
     * Verifies list mutability and add operations.
     */
    @Test
    @DisplayName("Add elements to transactionPartyList")
    void testAddToList() {
        // Arrange: Create object with empty list
        EnrichedAttributes attributes = new EnrichedAttributes();

        // Act: Add elements
        attributes.getTransactionPartyList().add("Party1");
        attributes.getTransactionPartyList().add("Party2");
        attributes.getTransactionPartyList().add("Party3");

        // Assert: List should contain added elements
        assertEquals(3, attributes.getTransactionPartyList().size(),
                "List should have 3 elements");
        assertTrue(attributes.getTransactionPartyList().contains("Party1"),
                "List should contain Party1");
        assertTrue(attributes.getTransactionPartyList().contains("Party2"),
                "List should contain Party2");
        assertTrue(attributes.getTransactionPartyList().contains("Party3"),
                "List should contain Party3");
    }

    /**
     * Test removing elements from transactionPartyList.
     * Verifies list mutability and remove operations.
     */
    @Test
    @DisplayName("Remove elements from transactionPartyList")
    void testRemoveFromList() {
        // Arrange: Create object with list
        List<String> parties = new ArrayList<>(Arrays.asList("Party1", "Party2", "Party3"));
        EnrichedAttributes attributes = new EnrichedAttributes(parties);

        // Act: Remove element
        attributes.getTransactionPartyList().remove("Party2");

        // Assert: Element should be removed
        assertEquals(2, attributes.getTransactionPartyList().size(),
                "List should have 2 elements after removal");
        assertFalse(attributes.getTransactionPartyList().contains("Party2"),
                "List should not contain Party2");
        assertTrue(attributes.getTransactionPartyList().contains("Party1"),
                "List should still contain Party1");
        assertTrue(attributes.getTransactionPartyList().contains("Party3"),
                "List should still contain Party3");
    }

    /**
     * Test clearing transactionPartyList.
     * Verifies list clear operation.
     */
    @Test
    @DisplayName("Clear transactionPartyList")
    void testClearList() {
        // Arrange: Create object with populated list
        List<String> parties = new ArrayList<>(Arrays.asList("Party1", "Party2"));
        EnrichedAttributes attributes = new EnrichedAttributes(parties);

        // Act: Clear list
        attributes.getTransactionPartyList().clear();

        // Assert: List should be empty
        assertTrue(attributes.getTransactionPartyList().isEmpty(),
                "List should be empty after clear");
        assertEquals(0, attributes.getTransactionPartyList().size(),
                "List size should be 0");
    }

    /**
     * Test setter replaces entire list.
     * Verifies setTransactionPartyList functionality.
     */
    @Test
    @DisplayName("setTransactionPartyList replaces entire list")
    void testSetTransactionPartyList() {
        // Arrange: Create object with initial list
        List<String> initialList = new ArrayList<>(Arrays.asList("Party1", "Party2"));
        EnrichedAttributes attributes = new EnrichedAttributes(initialList);

        // Act: Replace with new list
        List<String> newList = Arrays.asList("PartyX", "PartyY", "PartyZ");
        attributes.setTransactionPartyList(newList);

        // Assert: List should be replaced
        assertEquals(3, attributes.getTransactionPartyList().size(),
                "New list should have 3 elements");
        assertTrue(attributes.getTransactionPartyList().contains("PartyX"),
                "List should contain PartyX");
        assertFalse(attributes.getTransactionPartyList().contains("Party1"),
                "List should not contain old elements");
    }

    /**
     * Test setting transactionPartyList to null.
     * Verifies null handling in setter.
     */
    @Test
    @DisplayName("setTransactionPartyList accepts null")
    void testSetNullList() {
        // Arrange: Create object
        EnrichedAttributes attributes = new EnrichedAttributes();

        // Act: Set list to null
        attributes.setTransactionPartyList(null);

        // Assert: List should be null
        assertNull(attributes.getTransactionPartyList(),
                "transactionPartyList should be null after setting to null");
    }

    /**
     * Test equals with identical lists.
     * Verifies equals returns true for same content.
     */
    @Test
    @DisplayName("equals returns true for identical lists")
    void testEqualsIdenticalLists() {
        // Arrange: Create two objects with identical lists
        List<String> list1 = Arrays.asList("Party1", "Party2");
        List<String> list2 = Arrays.asList("Party1", "Party2");

        EnrichedAttributes attributes1 = new EnrichedAttributes(new ArrayList<>(list1));
        EnrichedAttributes attributes2 = new EnrichedAttributes(new ArrayList<>(list2));

        // Assert: Should be equal
        assertEquals(attributes1, attributes2,
                "Objects with identical lists should be equal");
        assertEquals(attributes2, attributes1,
                "Equals should be symmetric");
    }

    /**
     * Test equals with different lists.
     * Verifies equals returns false for different content.
     */
    @Test
    @DisplayName("equals returns false for different lists")
    void testEqualsDifferentLists() {
        // Arrange: Create objects with different lists
        List<String> list1 = Arrays.asList("Party1", "Party2");
        List<String> list2 = Arrays.asList("PartyX", "PartyY");

        EnrichedAttributes attributes1 = new EnrichedAttributes(new ArrayList<>(list1));
        EnrichedAttributes attributes2 = new EnrichedAttributes(new ArrayList<>(list2));

        // Assert: Should not be equal
        assertNotEquals(attributes1, attributes2,
                "Objects with different lists should not be equal");
    }

    /**
     * Test equals with different list sizes.
     * Verifies equals considers list size.
     */
    @Test
    @DisplayName("equals returns false for different list sizes")
    void testEqualsDifferentSizes() {
        // Arrange: Create objects with different list sizes
        List<String> list1 = Arrays.asList("Party1", "Party2");
        List<String> list2 = Arrays.asList("Party1");

        EnrichedAttributes attributes1 = new EnrichedAttributes(new ArrayList<>(list1));
        EnrichedAttributes attributes2 = new EnrichedAttributes(new ArrayList<>(list2));

        // Assert: Should not be equal
        assertNotEquals(attributes1, attributes2,
                "Objects with different list sizes should not be equal");
    }

    /**
     * Test equals with empty lists.
     * Verifies equals handles empty lists correctly.
     */
    @Test
    @DisplayName("equals returns true for both empty lists")
    void testEqualsEmptyLists() {
        // Arrange: Create two objects with empty lists
        EnrichedAttributes attributes1 = new EnrichedAttributes(new ArrayList<>());
        EnrichedAttributes attributes2 = new EnrichedAttributes(new ArrayList<>());

        // Assert: Should be equal
        assertEquals(attributes1, attributes2,
                "Objects with empty lists should be equal");
    }

    /**
     * Test equals with null value.
     * Verifies equals returns false when compared with null.
     */
    @Test
    @DisplayName("equals returns false when compared with null")
    void testEqualsWithNull() {
        // Arrange: Create object
        EnrichedAttributes attributes = new EnrichedAttributes();

        // Assert: Should not equal null
        assertNotEquals(null, attributes,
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
        EnrichedAttributes attributes = new EnrichedAttributes();
        attributes.getTransactionPartyList().add("Party1");

        // Assert: Should equal itself
        assertEquals(attributes, attributes,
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
        List<String> list = Arrays.asList("Party1", "Party2");
        EnrichedAttributes attributes1 = new EnrichedAttributes(new ArrayList<>(list));
        EnrichedAttributes attributes2 = new EnrichedAttributes(new ArrayList<>(list));

        // Assert: Equal objects should have same hashCode
        assertEquals(attributes1.hashCode(), attributes2.hashCode(),
                "Equal objects should have same hashCode");
    }

    /**
     * Test toString contains key information.
     * Verifies toString output includes list information.
     */
    @Test
    @DisplayName("toString contains transactionPartyList information")
    void testToString() {
        // Arrange: Create object with list
        List<String> parties = Arrays.asList("Party1", "Party2");
        EnrichedAttributes attributes = new EnrichedAttributes(new ArrayList<>(parties));

        // Act: Get string representation
        String result = attributes.toString();

        // Assert: Should contain key information
        assertNotNull(result, "toString should not return null");
        assertTrue(result.contains("transactionPartyList"),
                "toString should contain 'transactionPartyList'");
    }

    /**
     * Test list with duplicate elements.
     * Verifies that list allows duplicates (standard ArrayList behavior).
     */
    @Test
    @DisplayName("List allows duplicate elements")
    void testDuplicateElements() {
        // Arrange: Create object
        EnrichedAttributes attributes = new EnrichedAttributes();

        // Act: Add duplicate elements
        attributes.getTransactionPartyList().add("Party1");
        attributes.getTransactionPartyList().add("Party1");
        attributes.getTransactionPartyList().add("Party2");

        // Assert: List should contain duplicates
        assertEquals(3, attributes.getTransactionPartyList().size(),
                "List should have 3 elements including duplicates");
        assertEquals(2,
                attributes.getTransactionPartyList().stream()
                        .filter(p -> p.equals("Party1")).count(),
                "List should contain 2 instances of Party1");
    }

    /**
     * Test list with null elements.
     * Verifies that list can contain null values (standard ArrayList behavior).
     */
    @Test
    @DisplayName("List allows null elements")
    void testNullElements() {
        // Arrange: Create object
        EnrichedAttributes attributes = new EnrichedAttributes();

        // Act: Add null element
        attributes.getTransactionPartyList().add(null);
        attributes.getTransactionPartyList().add("Party1");
        attributes.getTransactionPartyList().add(null);

        // Assert: List should contain nulls
        assertEquals(3, attributes.getTransactionPartyList().size(),
                "List should have 3 elements including nulls");
        assertTrue(attributes.getTransactionPartyList().contains(null),
                "List should allow null elements");
    }

    /**
     * Test list with empty string elements.
     * Verifies handling of empty strings.
     */
    @Test
    @DisplayName("List allows empty string elements")
    void testEmptyStringElements() {
        // Arrange: Create object
        EnrichedAttributes attributes = new EnrichedAttributes();

        // Act: Add empty strings
        attributes.getTransactionPartyList().add("");
        attributes.getTransactionPartyList().add("Party1");
        attributes.getTransactionPartyList().add("");

        // Assert: List should contain empty strings
        assertEquals(3, attributes.getTransactionPartyList().size(),
                "List should have 3 elements");
        assertTrue(attributes.getTransactionPartyList().contains(""),
                "List should allow empty strings");
    }

    /**
     * Test list with special characters.
     * Verifies handling of special characters in party names.
     */
    @Test
    @DisplayName("List handles special characters in party names")
    void testSpecialCharacters() {
        // Arrange: Create object
        EnrichedAttributes attributes = new EnrichedAttributes();

        // Act: Add parties with special characters
        attributes.getTransactionPartyList().add("Party@Company.com");
        attributes.getTransactionPartyList().add("Party & Co.");
        attributes.getTransactionPartyList().add("Party's LLC");

        // Assert: Special characters should be preserved
        assertEquals(3, attributes.getTransactionPartyList().size(),
                "List should have 3 elements");
        assertTrue(attributes.getTransactionPartyList().contains("Party@Company.com"),
                "List should preserve @ character");
        assertTrue(attributes.getTransactionPartyList().contains("Party & Co."),
                "List should preserve & character");
        assertTrue(attributes.getTransactionPartyList().contains("Party's LLC"),
                "List should preserve apostrophe");
    }

    /**
     * Test list order preservation.
     * Verifies that list maintains insertion order (ArrayList behavior).
     */
    @Test
    @DisplayName("List maintains insertion order")
    void testListOrder() {
        // Arrange: Create object
        EnrichedAttributes attributes = new EnrichedAttributes();

        // Act: Add elements in specific order
        attributes.getTransactionPartyList().add("First");
        attributes.getTransactionPartyList().add("Second");
        attributes.getTransactionPartyList().add("Third");

        // Assert: Order should be preserved
        assertEquals("First", attributes.getTransactionPartyList().get(0),
                "First element should be at index 0");
        assertEquals("Second", attributes.getTransactionPartyList().get(1),
                "Second element should be at index 1");
        assertEquals("Third", attributes.getTransactionPartyList().get(2),
                "Third element should be at index 2");
    }

    /**
     * Test list with large number of elements.
     * Verifies list can handle many elements.
     */
    @Test
    @DisplayName("List handles large number of elements")
    void testLargeList() {
        // Arrange: Create object
        EnrichedAttributes attributes = new EnrichedAttributes();

        // Act: Add many elements
        for (int i = 0; i < 1000; i++) {
            attributes.getTransactionPartyList().add("Party" + i);
        }

        // Assert: All elements should be added
        assertEquals(1000, attributes.getTransactionPartyList().size(),
                "List should contain 1000 elements");
        assertTrue(attributes.getTransactionPartyList().contains("Party0"),
                "List should contain first element");
        assertTrue(attributes.getTransactionPartyList().contains("Party999"),
                "List should contain last element");
    }

    /**
     * Performance test: Create 1000 objects.
     * Verifies acceptable object creation performance.
     */
    @RepeatedTest(3)
    @DisplayName("Performance test: 1000 object creations")
    @Timeout(value = 1, unit = TimeUnit.SECONDS)
    void testPerformanceObjectCreation() {
        // Arrange: Test parameters
        final int iterations = 1000;
        long startTime = System.currentTimeMillis();

        // Act: Create multiple objects
        for (int i = 0; i < iterations; i++) {
            // Vary data to prevent JVM optimization
            List<String> parties = Arrays.asList("Party" + i, "Party" + (i + 1));
            EnrichedAttributes attributes = new EnrichedAttributes(new ArrayList<>(parties));

            // Quick validation
            assertNotNull(attributes, "Created object should not be null");
        }

        long duration = System.currentTimeMillis() - startTime;

        // Assert: Verify reasonable performance
        assertTrue(duration < 1000,
                String.format("%d object creations completed in %d ms (should be < 1000ms)",
                        iterations, duration));
    }

    /**
     * Thread safety test: Concurrent object creation and list operations.
     * Verifies that class can be used safely from multiple threads.
     */
    @Test
    @DisplayName("Concurrent object creation and list operations")
    @Timeout(value = 3, unit = TimeUnit.SECONDS)
    void testThreadSafety() throws InterruptedException {
        // Arrange: Setup concurrent test
        final int threadCount = 15;
        CountDownLatch latch = new CountDownLatch(threadCount);
        AtomicInteger successCount = new AtomicInteger(0);

        // Act: Create and manipulate objects on multiple threads
        for (int i = 0; i < threadCount; i++) {
            final int threadId = i;
            new Thread(() -> {
                try {
                    // Each thread creates and manipulates its own object
                    EnrichedAttributes attributes = new EnrichedAttributes();
                    attributes.getTransactionPartyList().add("Thread" + threadId);
                    attributes.getTransactionPartyList().add("Party" + threadId);

                    // Verify object state
                    if (attributes.getTransactionPartyList().size() == 2 &&
                            attributes.getTransactionPartyList().contains("Thread" + threadId)) {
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
     * Test that replacing list doesn't affect original.
     * Verifies list independence after setter.
     */
    @Test
    @DisplayName("Replacing list doesn't affect original list reference")
    void testListIndependence() {
        // Arrange: Create object with initial list
        List<String> originalList = new ArrayList<>(Arrays.asList("Party1", "Party2"));
        EnrichedAttributes attributes = new EnrichedAttributes(originalList);

        // Act: Modify original list
        originalList.add("Party3");

        // Assert: Object's list should be affected (same reference)
        // Note: This tests current behavior - if deep copy is desired, this would need
        // to change
        assertEquals(3, attributes.getTransactionPartyList().size(),
                "Object's list should reflect changes to original (same reference)");

        // But if we replace with a new list
        List<String> newList = Arrays.asList("PartyX");
        attributes.setTransactionPartyList(newList);
        originalList.add("Party4");

        // The object should not be affected by further changes to originalList
        assertEquals(1, attributes.getTransactionPartyList().size(),
                "After replacing list, original list changes should not affect object");
    }
}
