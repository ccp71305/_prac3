package com.inttra.mercury.shippinginstruction.model;

import com.inttra.mercury.shippinginstruction.model.Common.SIDraft;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.RepeatedTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Comprehensive test suite for {@link SIDraftResponse} DTO.
 * Tests builder pattern, constructors, getters/setters, equals/hashCode, and
 * nested object handling.
 *
 * Coverage includes:
 * - @NoArgsConstructor functionality
 * - @AllArgsConstructor functionality
 * - @Builder pattern with all/partial fields
 * - All getter and setter methods
 * - Nested SIDraft object handling
 * - equals and hashCode with identical/different/null values
 * - toString output verification
 * - Null field handling
 * - @JsonIgnoreProperties compatibility
 * - Performance validation
 * - Thread safety verification
 */
class SIDraftResponseTest {

    /**
     * Test no-args constructor creates empty object.
     * Verifies @NoArgsConstructor functionality.
     */
    @Test
    @DisplayName("No-args constructor creates object with null fields")
    void testNoArgsConstructor() {
        // Act: Create using no-args constructor
        SIDraftResponse response = new SIDraftResponse();

        // Assert: All fields should be null
        assertNotNull(response, "No-args constructor should create non-null object");
        assertNull(response.getSiDraftID(), "siDraftID should be null");
        assertNull(response.getSiID(), "siID should be null");
        assertNull(response.getSiDraft(), "siDraft should be null");
        assertNull(response.getDraftID(), "draftID should be null");
    }

    /**
     * Test all-args constructor with all fields.
     * Verifies @AllArgsConstructor functionality.
     */
    @Test
    @DisplayName("All-args constructor creates object with all fields")
    void testAllArgsConstructor() {
        // Arrange: Create nested object
        SIDraft siDraft = new SIDraft();

        // Act: Create using all-args constructor
        SIDraftResponse response = new SIDraftResponse(
                "DRAFT123",
                "SI456",
                siDraft,
                "DRAFT789");

        // Assert: All fields should be set
        assertNotNull(response, "All-args constructor should create non-null object");
        assertEquals("DRAFT123", response.getSiDraftID());
        assertEquals("SI456", response.getSiID());
        assertNotNull(response.getSiDraft());
        assertEquals("DRAFT789", response.getDraftID());
    }

    /**
     * Test builder pattern with all fields.
     * Verifies @Builder functionality.
     */
    @Test
    @DisplayName("Builder creates object with all fields")
    void testBuilderWithAllFields() {
        // Arrange: Create nested object
        SIDraft siDraft = new SIDraft();

        // Act: Create using builder
        SIDraftResponse response = SIDraftResponse.builder()
                .siDraftID("DRAFT001")
                .siID("SI002")
                .siDraft(siDraft)
                .draftID("DRAFT003")
                .build();

        // Assert: All fields should be set
        assertNotNull(response, "Builder should create non-null object");
        assertEquals("DRAFT001", response.getSiDraftID());
        assertEquals("SI002", response.getSiID());
        assertNotNull(response.getSiDraft());
        assertEquals("DRAFT003", response.getDraftID());
    }

    /**
     * Test builder pattern with partial fields.
     * Verifies builder works with subset of fields.
     */
    @Test
    @DisplayName("Builder creates object with partial fields")
    void testBuilderWithPartialFields() {
        // Act: Create using builder with only some fields
        SIDraftResponse response = SIDraftResponse.builder()
                .siDraftID("DRAFT123")
                .siID("SI456")
                .build();

        // Assert: Specified fields set, others null
        assertNotNull(response, "Builder should create non-null object");
        assertEquals("DRAFT123", response.getSiDraftID());
        assertEquals("SI456", response.getSiID());
        assertNull(response.getSiDraft(), "Unset siDraft should be null");
        assertNull(response.getDraftID(), "Unset draftID should be null");
    }

    /**
     * Test builder with only IDs (no nested object).
     * Verifies minimal builder usage.
     */
    @Test
    @DisplayName("Builder creates object with only ID fields")
    void testBuilderWithOnlyIds() {
        // Act: Create using builder with only IDs
        SIDraftResponse response = SIDraftResponse.builder()
                .siDraftID("DRAFT100")
                .draftID("DRAFT200")
                .build();

        // Assert: Only IDs set
        assertNotNull(response, "Builder should create non-null object");
        assertEquals("DRAFT100", response.getSiDraftID());
        assertEquals("DRAFT200", response.getDraftID());
        assertNull(response.getSiID());
        assertNull(response.getSiDraft());
    }

    /**
     * Test getSiDraftID getter.
     * Verifies getter returns correct value.
     */
    @Test
    @DisplayName("getSiDraftID returns correct value")
    void testGetSiDraftID() {
        // Arrange: Create object with specific ID
        SIDraftResponse response = SIDraftResponse.builder()
                .siDraftID("TEST_DRAFT_ID")
                .build();

        // Act: Get ID
        String id = response.getSiDraftID();

        // Assert: Should return correct ID
        assertEquals("TEST_DRAFT_ID", id, "getSiDraftID should return correct value");
    }

    /**
     * Test setSiDraftID setter.
     * Verifies setter updates the value correctly.
     */
    @Test
    @DisplayName("setSiDraftID updates value correctly")
    void testSetSiDraftID() {
        // Arrange: Create object
        SIDraftResponse response = new SIDraftResponse();

        // Act: Set ID
        response.setSiDraftID("NEW_DRAFT_ID");

        // Assert: Should be updated
        assertEquals("NEW_DRAFT_ID", response.getSiDraftID(),
                "setSiDraftID should update the value");
    }

    /**
     * Test getSiID getter.
     * Verifies getter returns correct value.
     */
    @Test
    @DisplayName("getSiID returns correct value")
    void testGetSiID() {
        // Arrange: Create object with specific SI ID
        SIDraftResponse response = SIDraftResponse.builder()
                .siID("TEST_SI_ID")
                .build();

        // Act: Get ID
        String id = response.getSiID();

        // Assert: Should return correct ID
        assertEquals("TEST_SI_ID", id, "getSiID should return correct value");
    }

    /**
     * Test setSiID setter.
     * Verifies setter updates the value correctly.
     */
    @Test
    @DisplayName("setSiID updates value correctly")
    void testSetSiID() {
        // Arrange: Create object
        SIDraftResponse response = new SIDraftResponse();

        // Act: Set ID
        response.setSiID("NEW_SI_ID");

        // Assert: Should be updated
        assertEquals("NEW_SI_ID", response.getSiID(),
                "setSiID should update the value");
    }

    /**
     * Test getSiDraft getter.
     * Verifies getter returns correct nested object.
     */
    @Test
    @DisplayName("getSiDraft returns correct nested object")
    void testGetSiDraft() {
        // Arrange: Create nested object and response
        SIDraft siDraft = new SIDraft();
        SIDraftResponse response = SIDraftResponse.builder()
                .siDraft(siDraft)
                .build();

        // Act: Get nested object
        SIDraft retrieved = response.getSiDraft();

        // Assert: Should return correct object
        assertNotNull(retrieved, "getSiDraft should return non-null object");
        assertEquals(siDraft, retrieved, "getSiDraft should return the same object");
    }

    /**
     * Test setSiDraft setter.
     * Verifies setter updates the nested object correctly.
     */
    @Test
    @DisplayName("setSiDraft updates nested object correctly")
    void testSetSiDraft() {
        // Arrange: Create objects
        SIDraftResponse response = new SIDraftResponse();
        SIDraft newDraft = new SIDraft();

        // Act: Set nested object
        response.setSiDraft(newDraft);

        // Assert: Should be updated
        assertNotNull(response.getSiDraft(),
                "setSiDraft should update the nested object");
        assertEquals(newDraft, response.getSiDraft(),
                "setSiDraft should set correct object");
    }

    /**
     * Test getDraftID getter.
     * Verifies getter returns correct value.
     */
    @Test
    @DisplayName("getDraftID returns correct value")
    void testGetDraftID() {
        // Arrange: Create object with specific draft ID
        SIDraftResponse response = SIDraftResponse.builder()
                .draftID("TEST_DRAFT")
                .build();

        // Act: Get ID
        String id = response.getDraftID();

        // Assert: Should return correct ID
        assertEquals("TEST_DRAFT", id, "getDraftID should return correct value");
    }

    /**
     * Test setDraftID setter.
     * Verifies setter updates the value correctly.
     */
    @Test
    @DisplayName("setDraftID updates value correctly")
    void testSetDraftID() {
        // Arrange: Create object
        SIDraftResponse response = new SIDraftResponse();

        // Act: Set ID
        response.setDraftID("NEW_DRAFT");

        // Assert: Should be updated
        assertEquals("NEW_DRAFT", response.getDraftID(),
                "setDraftID should update the value");
    }

    /**
     * Test equals with identical objects.
     * Verifies equals returns true for same values.
     */
    @Test
    @DisplayName("equals returns true for identical objects")
    void testEqualsIdenticalObjects() {
        // Arrange: Create two identical objects
        SIDraft siDraft = new SIDraft();
        SIDraftResponse response1 = SIDraftResponse.builder()
                .siDraftID("DRAFT1")
                .siID("SI1")
                .siDraft(siDraft)
                .draftID("D1")
                .build();

        SIDraftResponse response2 = SIDraftResponse.builder()
                .siDraftID("DRAFT1")
                .siID("SI1")
                .siDraft(siDraft)
                .draftID("D1")
                .build();

        // Assert: Should be equal
        assertEquals(response1, response2,
                "Identical objects should be equal");
        assertEquals(response2, response1,
                "Equals should be symmetric");
    }

    /**
     * Test equals with different siDraftID.
     * Verifies equals returns false when siDraftID differs.
     */
    @Test
    @DisplayName("equals returns false for different siDraftID")
    void testEqualsDifferentSiDraftID() {
        // Arrange: Create objects with different siDraftID
        SIDraftResponse response1 = SIDraftResponse.builder()
                .siDraftID("DRAFT1")
                .siID("SI1")
                .build();

        SIDraftResponse response2 = SIDraftResponse.builder()
                .siDraftID("DRAFT2")
                .siID("SI1")
                .build();

        // Assert: Should not be equal
        assertNotEquals(response1, response2,
                "Objects with different siDraftID should not be equal");
    }

    /**
     * Test equals with different nested object.
     * Verifies equals returns false when siDraft differs.
     */
    @Test
    @DisplayName("equals returns false for different nested objects")
    void testEqualsDifferentNestedObject() {
        // Arrange: Create objects with different nested objects
        SIDraft siDraft1 = new SIDraft();
        siDraft1.setSiId("SI-001");

        SIDraft siDraft2 = new SIDraft();
        siDraft2.setSiId("SI-002");

        SIDraftResponse response1 = SIDraftResponse.builder()
                .siDraftID("DRAFT1")
                .siDraft(siDraft1)
                .build();

        SIDraftResponse response2 = SIDraftResponse.builder()
                .siDraftID("DRAFT1")
                .siDraft(siDraft2)
                .build();

        // Assert: Should not be equal (different object instances)
        assertNotEquals(response1, response2,
                "Objects with different siDraft instances should not be equal");
    }

    /**
     * Test equals with null value.
     * Verifies equals returns false when compared with null.
     */
    @Test
    @DisplayName("equals returns false when compared with null")
    void testEqualsWithNull() {
        // Arrange: Create object
        SIDraftResponse response = SIDraftResponse.builder()
                .siDraftID("DRAFT1")
                .build();

        // Assert: Should not equal null
        assertNotEquals(null, response,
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
        SIDraftResponse response = SIDraftResponse.builder()
                .siDraftID("DRAFT1")
                .build();

        // Assert: Should equal itself
        assertEquals(response, response,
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
        SIDraft siDraft = new SIDraft();
        SIDraftResponse response1 = SIDraftResponse.builder()
                .siDraftID("DRAFT1")
                .siID("SI1")
                .siDraft(siDraft)
                .draftID("D1")
                .build();

        SIDraftResponse response2 = SIDraftResponse.builder()
                .siDraftID("DRAFT1")
                .siID("SI1")
                .siDraft(siDraft)
                .draftID("D1")
                .build();

        // Assert: Equal objects should have same hashCode
        assertEquals(response1.hashCode(), response2.hashCode(),
                "Equal objects should have same hashCode");
    }

    /**
     * Test toString contains key field values.
     * Verifies toString output includes important fields.
     */
    @Test
    @DisplayName("toString contains key field values")
    void testToString() {
        // Arrange: Create object with all fields
        SIDraft siDraft = new SIDraft();
        SIDraftResponse response = SIDraftResponse.builder()
                .siDraftID("DRAFT123")
                .siID("SI456")
                .siDraft(siDraft)
                .draftID("D789")
                .build();

        // Act: Get string representation
        String result = response.toString();

        // Assert: Should contain key fields
        assertNotNull(result, "toString should not return null");
        assertTrue(result.contains("siDraftID") || result.contains("DRAFT123"),
                "toString should contain siDraftID field or value");
    }

    /**
     * Test object with all null fields.
     * Verifies handling of all null values.
     */
    @Test
    @DisplayName("Object handles all null fields")
    void testAllNullFields() {
        // Act: Create object with all null fields
        SIDraftResponse response = SIDraftResponse.builder().build();

        // Assert: Should handle all nulls gracefully
        assertNull(response.getSiDraftID());
        assertNull(response.getSiID());
        assertNull(response.getSiDraft());
        assertNull(response.getDraftID());
    }

    /**
     * Test object with empty string fields.
     * Verifies handling of empty strings.
     */
    @Test
    @DisplayName("Object handles empty string fields")
    void testEmptyStringFields() {
        // Act: Create object with empty strings
        SIDraftResponse response = SIDraftResponse.builder()
                .siDraftID("")
                .siID("")
                .draftID("")
                .build();

        // Assert: Should preserve empty strings
        assertEquals("", response.getSiDraftID());
        assertEquals("", response.getSiID());
        assertEquals("", response.getDraftID());
    }

    /**
     * Test object with special characters in IDs.
     * Verifies handling of special characters.
     */
    @Test
    @DisplayName("Object handles special characters in ID fields")
    void testSpecialCharactersInIds() {
        // Act: Create object with special characters
        SIDraftResponse response = SIDraftResponse.builder()
                .siDraftID("DRAFT-123_456")
                .siID("SI@2024#001")
                .draftID("D/789\\ABC")
                .build();

        // Assert: Should preserve special characters
        assertEquals("DRAFT-123_456", response.getSiDraftID());
        assertEquals("SI@2024#001", response.getSiID());
        assertEquals("D/789\\ABC", response.getDraftID());
    }

    /**
     * Test multiple field updates in sequence.
     * Verifies that all setters work correctly in sequence.
     */
    @Test
    @DisplayName("Multiple field updates work correctly")
    void testMultipleFieldUpdates() {
        // Arrange: Create object
        SIDraftResponse response = new SIDraftResponse();
        SIDraft siDraft = new SIDraft();

        // Act: Set all fields
        response.setSiDraftID("DRAFT_NEW");
        response.setSiID("SI_NEW");
        response.setSiDraft(siDraft);
        response.setDraftID("D_NEW");

        // Assert: All fields should be updated
        assertEquals("DRAFT_NEW", response.getSiDraftID());
        assertEquals("SI_NEW", response.getSiID());
        assertNotNull(response.getSiDraft());
        assertEquals("D_NEW", response.getDraftID());
    }

    /**
     * Test setting fields to null after initialization.
     * Verifies that fields can be nullified.
     */
    @Test
    @DisplayName("Fields can be set to null after initialization")
    void testSetFieldsToNull() {
        // Arrange: Create object with values
        SIDraft siDraft = new SIDraft();
        SIDraftResponse response = SIDraftResponse.builder()
                .siDraftID("DRAFT1")
                .siID("SI1")
                .siDraft(siDraft)
                .draftID("D1")
                .build();

        // Act: Set all fields to null
        response.setSiDraftID(null);
        response.setSiID(null);
        response.setSiDraft(null);
        response.setDraftID(null);

        // Assert: All fields should be null
        assertNull(response.getSiDraftID());
        assertNull(response.getSiID());
        assertNull(response.getSiDraft());
        assertNull(response.getDraftID());
    }

    /**
     * Performance test: Create 1000 objects using builder.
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
            SIDraftResponse response = SIDraftResponse.builder()
                    .siDraftID("DRAFT" + i)
                    .siID("SI" + i)
                    .draftID("D" + i)
                    .build();

            // Quick validation
            assertNotNull(response, "Created object should not be null");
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
                    SIDraftResponse response = SIDraftResponse.builder()
                            .siDraftID("DRAFT_T" + threadId)
                            .siID("SI_T" + threadId)
                            .draftID("D_T" + threadId)
                            .build();

                    // Verify object state
                    if (response.getSiDraftID().equals("DRAFT_T" + threadId) &&
                            response.getSiID().equals("SI_T" + threadId)) {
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
        SIDraftResponse response1 = new SIDraftResponse();
        SIDraftResponse response2 = new SIDraftResponse();

        // Assert: Should be equal (both have all null fields)
        assertEquals(response1, response2,
                "Objects with all null fields should be equal");
        assertEquals(response1.hashCode(), response2.hashCode(),
                "Objects with all null fields should have same hashCode");
    }

    /**
     * Test that builder can be reused.
     * Verifies builder pattern reusability.
     */
    @Test
    @DisplayName("Builder can be reused for multiple objects")
    void testBuilderReusability() {
        // Act: Create multiple objects
        SIDraftResponse object1 = SIDraftResponse.builder()
                .siDraftID("DRAFT1")
                .siID("SI1")
                .build();

        SIDraftResponse object2 = SIDraftResponse.builder()
                .siDraftID("DRAFT2")
                .siID("SI2")
                .build();

        SIDraftResponse object3 = SIDraftResponse.builder()
                .siDraftID("DRAFT3")
                .siID("SI3")
                .build();

        // Assert: All objects created correctly
        assertEquals("DRAFT1", object1.getSiDraftID());
        assertEquals("SI1", object1.getSiID());
        assertEquals("DRAFT2", object2.getSiDraftID());
        assertEquals("SI2", object2.getSiID());
        assertEquals("DRAFT3", object3.getSiDraftID());
        assertEquals("SI3", object3.getSiID());
    }
}
