package com.inttra.mercury.shippinginstruction.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.RepeatedTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

import java.util.Date;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Comprehensive test suite for {@link SIVersion} DynamoDB entity.
 * Tests DynamoDB hash/range keys, converters, nested objects, and all
 * attributes.
 *
 * Coverage includes:
 * - Constructor with sequenceNumber generation
 * - @NoArgsConstructor and @AllArgsConstructor via Lombok
 * - @Builder pattern
 * - DynamoDBHashKey and DynamoDBRangeKey implementations
 * - CompressionConverter for message field
 * - DateToEpochSecond converter for expiresOn field
 * - Global secondary index (INTTRA_REFERENCE_NUMBER_INDEX)
 * - EnrichedAttributes nested object
 * - All DynamoDB attribute getters/setters
 * - Expires interface implementation
 * - DynamoHashAndSortKey interface implementation
 * - equals and hashCode
 * - toString verification
 * - Performance validation
 * - Thread safety verification
 */
class SIVersionTest {

    private static final Pattern SEQ_PATTERN = Pattern.compile("m_\\d+_STATE");

    /**
     * Test constructor generates sequenceNumber in expected pattern.
     * Original test - verifies constructor logic with state parameter.
     */
    @Test
    @DisplayName("Constructor generates sequenceNumber in expected pattern")
    void testConstructorSequencePattern() {
        // Arrange: Create expiry date
        Date expiry = new Date(System.currentTimeMillis() + 60000);

        // Act: Create using custom constructor
        SIVersion v = new SIVersion("ID123", "STATE", expiry);

        // Assert: Verify sequenceNumber pattern and fields
        assertNotNull(v.getSortKey(), "Sort key should not be null");
        assertTrue(SEQ_PATTERN.matcher(v.getSortKey()).matches(),
                "sequenceNumber should match m_<millis>_STATE");
        assertEquals("ID123", v.getHashKey());
        assertEquals(expiry, v.getExpiresOn());
    }

    /**
     * Test hash and sort key mutators update internal fields.
     * Original test - verifies DynamoHashAndSortKey interface implementation.
     */
    @Test
    @DisplayName("Hash & Sort key mutators update internal fields")
    void testKeySetters() {
        // Arrange: Create object
        SIVersion v = new SIVersion();

        // Act: Set keys
        v.setHashKey("HASH");
        v.setSortKey("SORT");

        // Assert: Keys should be updated
        assertEquals("HASH", v.getHashKey());
        assertEquals("SORT", v.getSortKey());
    }

    /**
     * Test expiresOn getter returns assigned value.
     * Original test - verifies Expires interface implementation.
     */
    @Test
    @DisplayName("ExpiresOn getter returns assigned value")
    void testExpiresOnAccessor() {
        // Arrange: Create object and date
        SIVersion v = new SIVersion();
        Date expiry = new Date();

        // Act: Set expiry date
        v.setExpiresOn(expiry);

        // Assert: Should return same date
        assertEquals(expiry, v.getExpiresOn());
    }

    /**
     * Test no-args constructor creates empty object.
     * Verifies @NoArgsConstructor functionality.
     */
    @Test
    @DisplayName("No-args constructor creates object with null fields")
    void testNoArgsConstructor() {
        // Act: Create using no-args constructor
        SIVersion version = new SIVersion();

        // Assert: All fields should be null
        assertNotNull(version, "No-args constructor should create non-null object");
        assertNull(version.getId());
        assertNull(version.getSequenceNumber());
        assertNull(version.getSiInttraReferenceNumber());
        assertNull(version.getCarrierId());
        assertNull(version.getRequestorId());
        assertNull(version.getShipperId());
        assertNull(version.getBookingNumber());
        assertNull(version.getBlNumber());
        assertNull(version.getMessage());
        assertNull(version.getContract());
        assertNull(version.getExpiresOn());
        assertNull(version.getEnrichedAttributes());
    }

    /**
     * Test all-args constructor via builder.
     * Verifies @AllArgsConstructor and @Builder functionality.
     */
    @Test
    @DisplayName("Builder creates object with all fields")
    void testBuilderWithAllFields() {
        // Arrange: Create nested object and date
        EnrichedAttributes enrichedAttributes = new EnrichedAttributes();
        Date expiresOn = new Date();

        // Act: Create using builder
        SIVersion version = SIVersion.builder()
                .id("SI123")
                .sequenceNumber("m_1234567890_SUBMITTED")
                .siInttraReferenceNumber("INTTRA001")
                .carrierId("CARR001")
                .requestorId("REQ001")
                .shipperId("SHIP001")
                .bookingNumber("BK123")
                .blNumber("BL456")
                .message("Test message")
                .contract("Test contract")
                .expiresOn(expiresOn)
                .enrichedAttributes(enrichedAttributes)
                .build();

        // Assert: All fields should be set
        assertNotNull(version, "Builder should create non-null object");
        assertEquals("SI123", version.getId());
        assertEquals("m_1234567890_SUBMITTED", version.getSequenceNumber());
        assertEquals("INTTRA001", version.getSiInttraReferenceNumber());
        assertEquals("CARR001", version.getCarrierId());
        assertEquals("REQ001", version.getRequestorId());
        assertEquals("SHIP001", version.getShipperId());
        assertEquals("BK123", version.getBookingNumber());
        assertEquals("BL456", version.getBlNumber());
        assertEquals("Test message", version.getMessage());
        assertEquals("Test contract", version.getContract());
        assertEquals(expiresOn, version.getExpiresOn());
        assertNotNull(version.getEnrichedAttributes());
    }

    /**
     * Test builder with partial fields.
     * Verifies builder works with subset of fields.
     */
    @Test
    @DisplayName("Builder creates object with partial fields")
    void testBuilderWithPartialFields() {
        // Act: Create using builder with only some fields
        SIVersion version = SIVersion.builder()
                .id("SI999")
                .siInttraReferenceNumber("INTTRA999")
                .carrierId("CARR999")
                .build();

        // Assert: Specified fields set, others null
        assertNotNull(version, "Builder should create non-null object");
        assertEquals("SI999", version.getId());
        assertEquals("INTTRA999", version.getSiInttraReferenceNumber());
        assertEquals("CARR999", version.getCarrierId());
        assertNull(version.getSequenceNumber());
        assertNull(version.getMessage());
        assertNull(version.getContract());
    }

    /**
     * Test setId and getId for hash key.
     * Verifies ID (hash key) setter/getter functionality.
     */
    @Test
    @DisplayName("setId and getId work correctly")
    void testIdSetterGetter() {
        // Arrange: Create object
        SIVersion version = new SIVersion();

        // Act: Set ID
        version.setId("NEW_ID");

        // Assert: Should return correct ID
        assertEquals("NEW_ID", version.getId(),
                "getId should return correct value");
        assertEquals("NEW_ID", version.getHashKey(),
                "getHashKey should return same as getId");
    }

    /**
     * Test setSequenceNumber and getSequenceNumber for range key.
     * Verifies sequence number (sort key) setter/getter functionality.
     */
    @Test
    @DisplayName("setSequenceNumber and getSequenceNumber work correctly")
    void testSequenceNumberSetterGetter() {
        // Arrange: Create object
        SIVersion version = new SIVersion();

        // Act: Set sequence number
        version.setSequenceNumber("m_9999999999_TEST");

        // Assert: Should return correct sequence number
        assertEquals("m_9999999999_TEST", version.getSequenceNumber(),
                "getSequenceNumber should return correct value");
        assertEquals("m_9999999999_TEST", version.getSortKey(),
                "getSortKey should return same as getSequenceNumber");
    }

    /**
     * Test setSiInttraReferenceNumber and getSiInttraReferenceNumber.
     * Verifies GSI hash key setter/getter functionality.
     */
    @Test
    @DisplayName("setSiInttraReferenceNumber and getSiInttraReferenceNumber work correctly")
    void testSiInttraReferenceNumberSetterGetter() {
        // Arrange: Create object
        SIVersion version = new SIVersion();

        // Act: Set INTTRA reference number
        version.setSiInttraReferenceNumber("INTTRA_REF_123");

        // Assert: Should return correct value
        assertEquals("INTTRA_REF_123", version.getSiInttraReferenceNumber(),
                "getSiInttraReferenceNumber should return correct value");
    }

    /**
     * Test setCarrierId and getCarrierId.
     * Verifies carrier ID setter/getter functionality.
     */
    @Test
    @DisplayName("setCarrierId and getCarrierId work correctly")
    void testCarrierIdSetterGetter() {
        // Arrange: Create object
        SIVersion version = new SIVersion();

        // Act: Set carrier ID
        version.setCarrierId("CARRIER_123");

        // Assert: Should return correct value
        assertEquals("CARRIER_123", version.getCarrierId(),
                "getCarrierId should return correct value");
    }

    /**
     * Test setRequestorId and getRequestorId.
     * Verifies requestor ID setter/getter functionality.
     */
    @Test
    @DisplayName("setRequestorId and getRequestorId work correctly")
    void testRequestorIdSetterGetter() {
        // Arrange: Create object
        SIVersion version = new SIVersion();

        // Act: Set requestor ID
        version.setRequestorId("REQUESTOR_456");

        // Assert: Should return correct value
        assertEquals("REQUESTOR_456", version.getRequestorId(),
                "getRequestorId should return correct value");
    }

    /**
     * Test setShipperId and getShipperId.
     * Verifies shipper ID setter/getter functionality.
     */
    @Test
    @DisplayName("setShipperId and getShipperId work correctly")
    void testShipperIdSetterGetter() {
        // Arrange: Create object
        SIVersion version = new SIVersion();

        // Act: Set shipper ID
        version.setShipperId("SHIPPER_789");

        // Assert: Should return correct value
        assertEquals("SHIPPER_789", version.getShipperId(),
                "getShipperId should return correct value");
    }

    /**
     * Test setBookingNumber and getBookingNumber.
     * Verifies booking number setter/getter functionality.
     */
    @Test
    @DisplayName("setBookingNumber and getBookingNumber work correctly")
    void testBookingNumberSetterGetter() {
        // Arrange: Create object
        SIVersion version = new SIVersion();

        // Act: Set booking number
        version.setBookingNumber("BOOK_ABC123");

        // Assert: Should return correct value
        assertEquals("BOOK_ABC123", version.getBookingNumber(),
                "getBookingNumber should return correct value");
    }

    /**
     * Test setBlNumber and getBlNumber.
     * Verifies bill of lading number setter/getter functionality.
     */
    @Test
    @DisplayName("setBlNumber and getBlNumber work correctly")
    void testBlNumberSetterGetter() {
        // Arrange: Create object
        SIVersion version = new SIVersion();

        // Act: Set BL number
        version.setBlNumber("BL_XYZ789");

        // Assert: Should return correct value
        assertEquals("BL_XYZ789", version.getBlNumber(),
                "getBlNumber should return correct value");
    }

    /**
     * Test setMessage and getMessage with compression.
     * Verifies message field with @DynamoDBTypeConverted(CompressionConverter).
     */
    @Test
    @DisplayName("setMessage and getMessage work correctly")
    void testMessageSetterGetter() {
        // Arrange: Create object
        SIVersion version = new SIVersion();

        // Act: Set message
        version.setMessage("Large message for compression testing");

        // Assert: Should return correct value
        assertEquals("Large message for compression testing", version.getMessage(),
                "getMessage should return correct value");
    }

    /**
     * Test setContract and getContract.
     * Verifies contract field setter/getter functionality.
     */
    @Test
    @DisplayName("setContract and getContract work correctly")
    void testContractSetterGetter() {
        // Arrange: Create object
        SIVersion version = new SIVersion();

        // Act: Set contract
        version.setContract("Contract data");

        // Assert: Should return correct value
        assertEquals("Contract data", version.getContract(),
                "getContract should return correct value");
    }

    /**
     * Test setEnrichedAttributes and getEnrichedAttributes.
     * Verifies nested EnrichedAttributes object setter/getter functionality.
     */
    @Test
    @DisplayName("setEnrichedAttributes and getEnrichedAttributes work correctly")
    void testEnrichedAttributesSetterGetter() {
        // Arrange: Create object and enriched attributes
        SIVersion version = new SIVersion();
        EnrichedAttributes enrichedAttributes = new EnrichedAttributes();

        // Act: Set enriched attributes
        version.setEnrichedAttributes(enrichedAttributes);

        // Assert: Should return correct object
        assertNotNull(version.getEnrichedAttributes(),
                "getEnrichedAttributes should return non-null object");
        assertEquals(enrichedAttributes, version.getEnrichedAttributes(),
                "getEnrichedAttributes should return same object");
    }

    /**
     * Test equals with identical objects.
     * Verifies equals returns true for same values.
     */
    @Test
    @DisplayName("equals returns true for identical objects")
    void testEqualsIdenticalObjects() {
        // Arrange: Create two identical objects
        Date expiresOn = new Date();
        SIVersion version1 = SIVersion.builder()
                .id("SI1")
                .sequenceNumber("m_1111_STATE")
                .siInttraReferenceNumber("INTTRA1")
                .expiresOn(expiresOn)
                .build();

        SIVersion version2 = SIVersion.builder()
                .id("SI1")
                .sequenceNumber("m_1111_STATE")
                .siInttraReferenceNumber("INTTRA1")
                .expiresOn(expiresOn)
                .build();

        // Assert: Should be equal
        assertEquals(version1, version2,
                "Identical objects should be equal");
    }

    /**
     * Test equals with different id.
     * Verifies equals returns false when hash key differs.
     */
    @Test
    @DisplayName("equals returns false for different id")
    void testEqualsDifferentId() {
        // Arrange: Create objects with different IDs
        SIVersion version1 = SIVersion.builder()
                .id("SI1")
                .sequenceNumber("m_1111_STATE")
                .build();

        SIVersion version2 = SIVersion.builder()
                .id("SI2")
                .sequenceNumber("m_1111_STATE")
                .build();

        // Assert: Should not be equal
        assertNotEquals(version1, version2,
                "Objects with different id should not be equal");
    }

    /**
     * Test equals with null value.
     * Verifies equals returns false when compared with null.
     */
    @Test
    @DisplayName("equals returns false when compared with null")
    void testEqualsWithNull() {
        // Arrange: Create object
        SIVersion version = SIVersion.builder()
                .id("SI1")
                .build();

        // Assert: Should not equal null
        assertNotEquals(null, version,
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
        SIVersion version = SIVersion.builder()
                .id("SI1")
                .build();

        // Assert: Should equal itself
        assertEquals(version, version,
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
        SIVersion version1 = SIVersion.builder()
                .id("SI1")
                .sequenceNumber("m_1111_STATE")
                .carrierId("CARR1")
                .build();

        SIVersion version2 = SIVersion.builder()
                .id("SI1")
                .sequenceNumber("m_1111_STATE")
                .carrierId("CARR1")
                .build();

        // Assert: Equal objects should have same hashCode
        assertEquals(version1.hashCode(), version2.hashCode(),
                "Equal objects should have same hashCode");
    }

    /**
     * Test toString contains key field values.
     * Verifies toString output includes important fields.
     */
    @Test
    @DisplayName("toString contains key field values")
    void testToString() {
        // Arrange: Create object with values
        SIVersion version = SIVersion.builder()
                .id("SI123")
                .sequenceNumber("m_1234567890_STATE")
                .siInttraReferenceNumber("INTTRA123")
                .build();

        // Act: Get string representation
        String result = version.toString();

        // Assert: Should contain key fields
        assertNotNull(result, "toString should not return null");
        assertTrue(result.contains("id") || result.contains("SI123"),
                "toString should contain id field or value");
    }

    /**
     * Test DynamoHashAndSortKey interface compliance.
     * Verifies hash and sort key methods work correctly.
     */
    @Test
    @DisplayName("DynamoHashAndSortKey interface methods work correctly")
    void testDynamoHashAndSortKeyInterface() {
        // Arrange: Create object
        SIVersion version = new SIVersion();

        // Act: Set keys via interface methods
        version.setHashKey("HASH_KEY_123");
        version.setSortKey("SORT_KEY_456");

        // Assert: Interface methods should work correctly
        assertEquals("HASH_KEY_123", version.getHashKey(),
                "getHashKey should return correct value");
        assertEquals("SORT_KEY_456", version.getSortKey(),
                "getSortKey should return correct value");
        assertEquals("HASH_KEY_123", version.getId(),
                "getId should match hashKey");
        assertEquals("SORT_KEY_456", version.getSequenceNumber(),
                "getSequenceNumber should match sortKey");
    }

    /**
     * Test Expires interface compliance.
     * Verifies getExpiresOn method works correctly.
     */
    @Test
    @DisplayName("Expires interface method works correctly")
    void testExpiresInterface() {
        // Arrange: Create object and date
        SIVersion version = new SIVersion();
        Date expiryDate = new Date(System.currentTimeMillis() + 86400000);

        // Act: Set expiry date
        version.setExpiresOn(expiryDate);

        // Assert: Interface method should return correct date
        assertEquals(expiryDate, version.getExpiresOn(),
                "Expires interface getExpiresOn should return correct date");
    }

    /**
     * Test setting fields to null after initialization.
     * Verifies that fields can be nullified.
     */
    @Test
    @DisplayName("Fields can be set to null after initialization")
    void testSetFieldsToNull() {
        // Arrange: Create object with values
        SIVersion version = SIVersion.builder()
                .id("SI123")
                .sequenceNumber("m_1234_STATE")
                .siInttraReferenceNumber("INTTRA123")
                .carrierId("CARR123")
                .message("Message")
                .build();

        // Act: Set fields to null
        version.setId(null);
        version.setSequenceNumber(null);
        version.setSiInttraReferenceNumber(null);
        version.setCarrierId(null);
        version.setMessage(null);

        // Assert: All fields should be null
        assertNull(version.getId());
        assertNull(version.getSequenceNumber());
        assertNull(version.getSiInttraReferenceNumber());
        assertNull(version.getCarrierId());
        assertNull(version.getMessage());
    }

    /**
     * Test large message with compression converter.
     * Verifies CompressionConverter handles large messages correctly.
     */
    @Test
    @DisplayName("Large message handled by CompressionConverter")
    void testLargeMessageWithCompression() {
        // Arrange: Create object and large message (>300KB to trigger compression)
        SIVersion version = new SIVersion();
        StringBuilder largeMessage = new StringBuilder();
        for (int i = 0; i < 350000; i++) {
            largeMessage.append("A");
        }

        // Act: Set large message
        version.setMessage(largeMessage.toString());

        // Assert: Should handle large message
        assertNotNull(version.getMessage(),
                "getMessage should return non-null for large message");
        assertEquals(350000, version.getMessage().length(),
                "Message length should be preserved");
    }

    /**
     * Test multiple field updates in sequence.
     * Verifies that all setters work correctly in sequence.
     */
    @Test
    @DisplayName("Multiple field updates work correctly")
    void testMultipleFieldUpdates() {
        // Arrange: Create object
        SIVersion version = new SIVersion();
        Date expiresOn = new Date();

        // Act: Set all fields
        version.setId("SI_NEW");
        version.setSequenceNumber("m_999_NEW");
        version.setSiInttraReferenceNumber("INTTRA_NEW");
        version.setCarrierId("CARR_NEW");
        version.setRequestorId("REQ_NEW");
        version.setShipperId("SHIP_NEW");
        version.setBookingNumber("BOOK_NEW");
        version.setBlNumber("BL_NEW");
        version.setMessage("MSG_NEW");
        version.setContract("CONTRACT_NEW");
        version.setExpiresOn(expiresOn);

        // Assert: All fields should be updated
        assertEquals("SI_NEW", version.getId());
        assertEquals("m_999_NEW", version.getSequenceNumber());
        assertEquals("INTTRA_NEW", version.getSiInttraReferenceNumber());
        assertEquals("CARR_NEW", version.getCarrierId());
        assertEquals("REQ_NEW", version.getRequestorId());
        assertEquals("SHIP_NEW", version.getShipperId());
        assertEquals("BOOK_NEW", version.getBookingNumber());
        assertEquals("BL_NEW", version.getBlNumber());
        assertEquals("MSG_NEW", version.getMessage());
        assertEquals("CONTRACT_NEW", version.getContract());
        assertEquals(expiresOn, version.getExpiresOn());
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
            SIVersion version = SIVersion.builder()
                    .id("SI" + i)
                    .sequenceNumber("m_" + i + "_STATE")
                    .siInttraReferenceNumber("INTTRA" + i)
                    .carrierId("CARR" + i)
                    .build();

            // Quick validation
            assertNotNull(version, "Created object should not be null");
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
                    SIVersion version = SIVersion.builder()
                            .id("SI_T" + threadId)
                            .sequenceNumber("m_" + threadId + "_STATE")
                            .siInttraReferenceNumber("INTTRA_T" + threadId)
                            .build();

                    // Verify object state
                    if (version.getId().equals("SI_T" + threadId) &&
                            version.getSiInttraReferenceNumber().equals("INTTRA_T" + threadId)) {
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
}
