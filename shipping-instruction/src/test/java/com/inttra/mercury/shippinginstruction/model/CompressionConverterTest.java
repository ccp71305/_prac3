package com.inttra.mercury.shippinginstruction.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.RepeatedTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Comprehensive test suite for {@link CompressionConverter} DynamoDB type
 * converter.
 * Tests compression and decompression logic for large messages (>300KB) with
 * Base64 encoding.
 *
 * Coverage includes:
 * - Small messages (under 300KB) returned as-is without compression
 * - Large messages (over 300KB) compressed with GZIP and Base64 encoded
 * - "COMPRESSED|" prefix handling for compressed messages
 * - Round-trip conversion integrity (convert -> unconvert)
 * - Boundary conditions (exactly 300KB)
 * - Error scenarios (invalid Base64, corrupted compressed data)
 * - ISO-8859-1 charset handling
 * - Performance validation with bulk operations
 * - Thread safety verification
 */
class CompressionConverterTest {

    private CompressionConverter converter;
    private static final int MAX_CONTRACT_SIZE_BYTES = 1024 * 300; // 300KB
    private static final Charset CHARSET_ISO_8859 = Charset.forName("ISO-8859-1");
    private static final String COMPRESSED_PREFIX = "COMPRESSED|";

    /**
     * Initialize converter instance before each test.
     * Ensures test isolation and clean state.
     */
    @BeforeEach
    void setUp() {
        converter = new CompressionConverter();
    }

    /**
     * Test conversion of small message (under 300KB).
     * Verifies that small messages are returned as-is without compression.
     */
    @Test
    @DisplayName("Convert small message (under 300KB) without compression")
    void testConvertSmallMessage() {
        // Arrange: Small message (1KB)
        String smallMessage = "Test message content that is small";

        // Act: Convert
        String result = converter.convert(smallMessage);

        // Assert: Message should be unchanged (no compression)
        assertEquals(smallMessage, result,
                "Small message should be returned as-is without compression");
        assertFalse(result.startsWith(COMPRESSED_PREFIX),
                "Small message should not have COMPRESSED prefix");
    }

    /**
     * Test unconversion of small uncompressed message.
     * Verifies that unconverting non-compressed message returns original.
     */
    @Test
    @DisplayName("Unconvert small uncompressed message")
    void testUnconvertSmallMessage() {
        // Arrange: Small uncompressed message
        String smallMessage = "Test message content that is small";

        // Act: Unconvert
        String result = converter.unconvert(smallMessage);

        // Assert: Message should be unchanged
        assertEquals(smallMessage, result,
                "Uncompressed message should be returned as-is");
    }

    /**
     * Test conversion of large message (over 300KB).
     * Verifies that large messages are compressed and Base64 encoded.
     */
    @Test
    @DisplayName("Convert large message (over 300KB) with compression")
    void testConvertLargeMessage() {
        // Arrange: Large message (400KB of repetitive data)
        StringBuilder largeContent = new StringBuilder();
        int targetSize = MAX_CONTRACT_SIZE_BYTES + (50 * 1024); // 350KB
        String repeatUnit = "ABCDEFGHIJ";
        while (largeContent.toString().getBytes(CHARSET_ISO_8859).length < targetSize) {
            largeContent.append(repeatUnit);
        }
        String largeMessage = largeContent.toString();

        // Act: Convert
        String result = converter.convert(largeMessage);

        // Assert: Message should be compressed
        assertNotNull(result, "Converted message should not be null");
        assertTrue(result.startsWith(COMPRESSED_PREFIX),
                "Large message should have COMPRESSED prefix");
        assertTrue(result.length() < largeMessage.length(),
                String.format("Compressed message (%d bytes) should be smaller than original (%d bytes)",
                        result.length(), largeMessage.length()));
    }

    /**
     * Test unconversion of compressed large message.
     * Verifies that compressed messages can be decompressed and decoded correctly.
     */
    @Test
    @DisplayName("Unconvert compressed large message")
    void testUnconvertCompressedLargeMessage() {
        // Arrange: Create compressed message
        StringBuilder largeContent = new StringBuilder();
        int targetSize = MAX_CONTRACT_SIZE_BYTES + (50 * 1024); // 350KB
        String repeatUnit = "ABCDEFGHIJ";
        while (largeContent.toString().getBytes(CHARSET_ISO_8859).length < targetSize) {
            largeContent.append(repeatUnit);
        }
        String originalMessage = largeContent.toString();

        // First compress it
        String compressedMessage = converter.convert(originalMessage);

        // Act: Unconvert
        String result = converter.unconvert(compressedMessage);

        // Assert: Should match original
        assertEquals(originalMessage, result,
                "Uncompressed message should match original");
    }

    /**
     * Test round-trip conversion for small message.
     * Verifies data integrity through convert -> unconvert cycle for small
     * messages.
     */
    @Test
    @DisplayName("Round-trip conversion for small message maintains integrity")
    void testRoundTripSmallMessage() {
        // Arrange: Small message
        String originalMessage = "Small message for round-trip test";

        // Act: Perform round-trip conversion
        String converted = converter.convert(originalMessage);
        String unconverted = converter.unconvert(converted);

        // Assert: Should match original
        assertEquals(originalMessage, unconverted,
                "Round-trip conversion should maintain data integrity for small message");
    }

    /**
     * Test round-trip conversion for large message.
     * Verifies data integrity through convert -> unconvert cycle for large
     * messages.
     */
    @Test
    @DisplayName("Round-trip conversion for large message maintains integrity")
    void testRoundTripLargeMessage() {
        // Arrange: Large message (350KB)
        StringBuilder largeContent = new StringBuilder();
        int targetSize = MAX_CONTRACT_SIZE_BYTES + (50 * 1024);
        for (int i = 0; i < targetSize / 10; i++) {
            largeContent.append("Message").append(i);
        }
        String originalMessage = largeContent.toString();

        // Act: Perform round-trip conversion
        String converted = converter.convert(originalMessage);
        String unconverted = converter.unconvert(converted);

        // Assert: Should match original
        assertEquals(originalMessage, unconverted,
                "Round-trip conversion should maintain data integrity for large message");
    }

    /**
     * Test conversion at exact 300KB boundary.
     * Verifies behavior when message is exactly at the threshold.
     * Note: Messages over 300KB are compressed, so exactly 300KB should NOT be
     * compressed.
     */
    @Test
    @DisplayName("Convert message at exact 300KB boundary (not compressed)")
    void testConvertExact300KBMessage() {
        // Arrange: Message exactly at 300KB (should not be compressed as it's not >
        // 300KB)
        StringBuilder exactContent = new StringBuilder();
        while (exactContent.toString().getBytes(CHARSET_ISO_8859).length < MAX_CONTRACT_SIZE_BYTES) {
            exactContent.append("X");
        }
        // Truncate to exactly 300KB
        String exactMessage = exactContent.toString();
        byte[] exactBytes = exactMessage.getBytes(CHARSET_ISO_8859);
        if (exactBytes.length > MAX_CONTRACT_SIZE_BYTES) {
            exactMessage = new String(exactBytes, 0, MAX_CONTRACT_SIZE_BYTES, CHARSET_ISO_8859);
        }

        // Act: Convert
        String result = converter.convert(exactMessage);

        // Assert: Should not be compressed (only > 300KB is compressed)
        assertFalse(result.startsWith(COMPRESSED_PREFIX),
                "Message at exactly 300KB should not be compressed");
        assertEquals(exactMessage, result,
                "Message at exact threshold should be returned as-is");
    }

    /**
     * Test conversion just above 300KB boundary.
     * Verifies that messages just over the threshold are compressed.
     */
    @Test
    @DisplayName("Convert message just above 300KB boundary (compressed)")
    void testConvertJustAbove300KBMessage() {
        // Arrange: Message just over 300KB
        StringBuilder justOverContent = new StringBuilder();
        while (justOverContent.toString().getBytes(CHARSET_ISO_8859).length <= MAX_CONTRACT_SIZE_BYTES) {
            justOverContent.append("Y");
        }
        String justOverMessage = justOverContent.toString();

        // Act: Convert
        String result = converter.convert(justOverMessage);

        // Assert: Should be compressed
        assertTrue(result.startsWith(COMPRESSED_PREFIX),
                "Message just above 300KB should be compressed");
    }

    /**
     * Test unconversion of invalid Base64 data.
     * Verifies proper error handling for corrupted compressed messages.
     */
    @Test
    @DisplayName("Unconvert invalid Base64 data throws exception")
    void testUnconvertInvalidBase64() {
        // Arrange: Compressed prefix with invalid Base64
        String invalidBase64 = COMPRESSED_PREFIX + "!@#$%^&*()_INVALID_BASE64";

        // Act & Assert: Should throw IllegalArgumentException
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> converter.unconvert(invalidBase64),
                "Invalid Base64 should throw IllegalArgumentException");
        assertNotNull(exception.getCause(),
                "Exception should have a cause indicating Base64 decoding failure");
    }

    /**
     * Test unconversion of corrupted compressed data.
     * Verifies proper error handling when decompression fails.
     */
    @Test
    @DisplayName("Unconvert corrupted compressed data throws exception")
    void testUnconvertCorruptedCompressedData() {
        // Arrange: Valid Base64 but not valid GZIP data
        byte[] invalidGzipData = "This is not GZIP data".getBytes(CHARSET_ISO_8859);
        String invalidCompressed = COMPRESSED_PREFIX + Base64.getEncoder().encodeToString(invalidGzipData);

        // Act & Assert: Should throw IllegalArgumentException
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> converter.unconvert(invalidCompressed),
                "Corrupted GZIP data should throw IllegalArgumentException");
        assertNotNull(exception.getCause(),
                "Exception should have a cause indicating decompression failure");
    }

    /**
     * Test conversion of empty message.
     * Verifies handling of edge case with empty string.
     */
    @Test
    @DisplayName("Convert empty message")
    void testConvertEmptyMessage() {
        // Arrange: Empty message
        String emptyMessage = "";

        // Act: Convert
        String result = converter.convert(emptyMessage);

        // Assert: Should return empty string unchanged
        assertEquals(emptyMessage, result,
                "Empty message should be returned as-is");
        assertFalse(result.startsWith(COMPRESSED_PREFIX),
                "Empty message should not be compressed");
    }

    /**
     * Test unconversion of empty message.
     * Verifies handling of edge case with empty string.
     */
    @Test
    @DisplayName("Unconvert empty message")
    void testUnconvertEmptyMessage() {
        // Arrange: Empty message
        String emptyMessage = "";

        // Act: Unconvert
        String result = converter.unconvert(emptyMessage);

        // Assert: Should return empty string unchanged
        assertEquals(emptyMessage, result,
                "Empty message should be returned as-is");
    }

    /**
     * Test conversion of message with special characters.
     * Verifies ISO-8859-1 charset handling with extended ASCII characters.
     */
    @Test
    @DisplayName("Convert message with ISO-8859-1 special characters")
    void testConvertSpecialCharacters() {
        // Arrange: Message with ISO-8859-1 special characters
        String specialMessage = "Special chars: ñ é ü ö £ © ® ™ § ¶ † ‡";

        // Act: Round-trip conversion
        String converted = converter.convert(specialMessage);
        String unconverted = converter.unconvert(converted);

        // Assert: Should maintain character integrity
        assertEquals(specialMessage, unconverted,
                "Special ISO-8859-1 characters should be preserved");
    }

    /**
     * Test conversion of JSON message.
     * Verifies handling of common use case with JSON data.
     */
    @Test
    @DisplayName("Convert JSON message (common use case)")
    void testConvertJsonMessage() {
        // Arrange: Sample JSON message
        String jsonMessage = "{\"orderId\":\"123\",\"customer\":\"TestCorp\",\"items\":[{\"sku\":\"ABC\",\"qty\":10}]}";

        // Act: Round-trip conversion
        String converted = converter.convert(jsonMessage);
        String unconverted = converter.unconvert(converted);

        // Assert: Should maintain JSON structure
        assertEquals(jsonMessage, unconverted,
                "JSON message should be preserved through conversion");
    }

    /**
     * Test conversion of large JSON message.
     * Verifies compression of large JSON payloads.
     */
    @Test
    @DisplayName("Convert large JSON message (over 300KB)")
    void testConvertLargeJsonMessage() {
        // Arrange: Large JSON array (over 300KB)
        StringBuilder largeJson = new StringBuilder("[");
        int targetSize = MAX_CONTRACT_SIZE_BYTES + (50 * 1024);
        int itemCount = 0;
        while (largeJson.toString().getBytes(CHARSET_ISO_8859).length < targetSize) {
            if (itemCount > 0) {
                largeJson.append(",");
            }
            largeJson.append("{\"id\":").append(itemCount)
                    .append(",\"name\":\"Item").append(itemCount)
                    .append("\",\"description\":\"Description for item ").append(itemCount)
                    .append("\"}");
            itemCount++;
        }
        largeJson.append("]");
        String originalJson = largeJson.toString();

        // Act: Round-trip conversion
        String converted = converter.convert(originalJson);
        String unconverted = converter.unconvert(converted);

        // Assert: Should be compressed and maintain integrity
        assertTrue(converted.startsWith(COMPRESSED_PREFIX),
                "Large JSON should be compressed");
        assertEquals(originalJson, unconverted,
                "Large JSON should be preserved through compression");
    }

    /**
     * Test multiple conversions with varying message sizes.
     * Verifies consistent behavior across different sizes.
     */
    @Test
    @DisplayName("Convert multiple messages with varying sizes")
    void testConvertMultipleSizes() {
        // Arrange: Array of different message sizes
        int[] testSizes = { 100, 1024, 10240, 102400, MAX_CONTRACT_SIZE_BYTES - 1,
                MAX_CONTRACT_SIZE_BYTES + 1024 };

        for (int size : testSizes) {
            // Arrange: Create message of specific size
            StringBuilder content = new StringBuilder();
            while (content.toString().getBytes(CHARSET_ISO_8859).length < size) {
                content.append("X");
            }
            String message = content.substring(0,
                    Math.min(content.length(), size / "X".getBytes(CHARSET_ISO_8859).length));

            // Act: Round-trip conversion
            String converted = converter.convert(message);
            String unconverted = converter.unconvert(converted);

            // Assert: Verify integrity
            assertEquals(message, unconverted,
                    String.format("Message of size %d should be preserved", size));

            // Verify compression behavior based on size
            if (size > MAX_CONTRACT_SIZE_BYTES) {
                assertTrue(converted.startsWith(COMPRESSED_PREFIX),
                        String.format("Message of size %d (>300KB) should be compressed", size));
            }
        }
    }

    /**
     * Test that COMPRESSED prefix is properly handled.
     * Verifies that only messages with proper prefix are treated as compressed.
     */
    @Test
    @DisplayName("Unconvert handles COMPRESSED prefix correctly")
    void testUnconvertCompressedPrefix() {
        try {
            // Arrange: Small message that would not normally be compressed
            String smallMessage = "Small test message";

            // Manually compress and prefix (simulating stored compressed data)
            byte[] compressed = GZip.compress(smallMessage.getBytes(CHARSET_ISO_8859));
            String base64Compressed = Base64.getEncoder().encodeToString(compressed);
            String manualCompressed = COMPRESSED_PREFIX + base64Compressed;

            // Act: Unconvert
            String result = converter.unconvert(manualCompressed);

            // Assert: Should decompress correctly
            assertEquals(smallMessage, result,
                    "Message with COMPRESSED prefix should be decompressed");
        } catch (Exception e) {
            throw new RuntimeException("Test failed due to unexpected exception", e);
        }
    }

    /**
     * Performance test: Convert 100 messages of varying sizes.
     * Verifies acceptable conversion performance.
     */
    @RepeatedTest(3)
    @DisplayName("Performance test: 100 message conversions")
    @Timeout(value = 3, unit = TimeUnit.SECONDS)
    void testPerformanceConvert() {
        // Arrange: Test parameters
        final int iterations = 100;
        long startTime = System.currentTimeMillis();

        // Act: Perform multiple conversions with varying sizes
        for (int i = 0; i < iterations; i++) {
            // Vary message size to prevent JVM optimization
            int messageSize = 1000 + (i * 100);
            StringBuilder content = new StringBuilder();
            for (int j = 0; j < messageSize; j++) {
                content.append((char) ('A' + (j % 26)));
            }
            String message = content.toString();

            String result = converter.convert(message);

            // Quick validation
            assertNotNull(result, "Converted value should not be null");
        }

        long duration = System.currentTimeMillis() - startTime;

        // Assert: Verify reasonable performance
        assertTrue(duration < 3000,
                String.format("%d conversions completed in %d ms (should be < 3000ms)",
                        iterations, duration));
    }

    /**
     * Performance test: Unconvert 100 messages.
     * Verifies acceptable unconversion performance.
     */
    @RepeatedTest(3)
    @DisplayName("Performance test: 100 message unconversions")
    @Timeout(value = 3, unit = TimeUnit.SECONDS)
    void testPerformanceUnconvert() {
        // Arrange: Pre-create converted messages
        String[] convertedMessages = new String[100];
        for (int i = 0; i < 100; i++) {
            int messageSize = 1000 + (i * 100);
            StringBuilder content = new StringBuilder();
            for (int j = 0; j < messageSize; j++) {
                content.append((char) ('A' + (j % 26)));
            }
            convertedMessages[i] = converter.convert(content.toString());
        }

        long startTime = System.currentTimeMillis();

        // Act: Perform unconversions
        for (String converted : convertedMessages) {
            String result = converter.unconvert(converted);
            assertNotNull(result, "Unconverted value should not be null");
        }

        long duration = System.currentTimeMillis() - startTime;

        // Assert: Verify reasonable performance
        assertTrue(duration < 3000,
                String.format("%d unconversions completed in %d ms (should be < 3000ms)",
                        convertedMessages.length, duration));
    }

    /**
     * Thread safety test: Concurrent conversions.
     * Verifies that converter is thread-safe for concurrent operations.
     */
    @Test
    @DisplayName("Concurrent conversions are thread-safe")
    @Timeout(value = 5, unit = TimeUnit.SECONDS)
    void testThreadSafety() throws InterruptedException {
        // Arrange: Setup concurrent test
        final int threadCount = 15;
        CountDownLatch latch = new CountDownLatch(threadCount);
        AtomicInteger successCount = new AtomicInteger(0);

        // Act: Execute conversions on multiple threads
        for (int i = 0; i < threadCount; i++) {
            final int threadId = i;
            new Thread(() -> {
                try {
                    // Each thread uses different message
                    StringBuilder content = new StringBuilder();
                    int messageSize = 5000 + (threadId * 1000);
                    for (int j = 0; j < messageSize; j++) {
                        content.append((char) ('A' + ((threadId + j) % 26)));
                    }
                    String message = content.toString();

                    // Convert and unconvert
                    String converted = converter.convert(message);
                    String unconverted = converter.unconvert(converted);

                    // Verify data integrity
                    if (message.equals(unconverted)) {
                        successCount.incrementAndGet();
                    }
                } finally {
                    latch.countDown();
                }
            }).start();
        }

        // Assert: All threads completed successfully
        assertTrue(latch.await(5, TimeUnit.SECONDS),
                "All threads should complete within timeout");
        assertEquals(threadCount, successCount.get(),
                String.format("All %d threads should succeed, but only %d did",
                        threadCount, successCount.get()));
    }

    /**
     * Test that converter instance can be reused multiple times.
     * Verifies stateless behavior and instance reusability.
     */
    @Test
    @DisplayName("Converter instance is reusable for multiple operations")
    void testConverterReusability() {
        // Arrange: Multiple test messages
        String message1 = "First test message";
        String message2 = "Second test message with more content";
        String message3 = "Third test message with even more content to test";

        // Act: Use same converter instance multiple times
        String converted1 = converter.convert(message1);
        String converted2 = converter.convert(message2);
        String converted3 = converter.convert(message3);

        String unconverted1 = converter.unconvert(converted1);
        String unconverted2 = converter.unconvert(converted2);
        String unconverted3 = converter.unconvert(converted3);

        // Assert: Verify all operations succeeded correctly
        assertEquals(message1, unconverted1,
                "First conversion should be correct");
        assertEquals(message2, unconverted2,
                "Second conversion should be correct");
        assertEquals(message3, unconverted3,
                "Third conversion should be correct");
    }

    /**
     * Test compression effectiveness for repetitive data.
     * Verifies that compression achieves significant size reduction for
     * compressible data.
     */
    @Test
    @DisplayName("Compression achieves size reduction for repetitive data")
    void testCompressionEffectiveness() {
        // Arrange: Highly repetitive large message (should compress well)
        StringBuilder repetitive = new StringBuilder();
        String repeatUnit = "REPEAT_THIS_PATTERN";
        int targetSize = MAX_CONTRACT_SIZE_BYTES + (100 * 1024); // 400KB
        while (repetitive.toString().getBytes(CHARSET_ISO_8859).length < targetSize) {
            repetitive.append(repeatUnit);
        }
        String originalMessage = repetitive.toString();
        int originalSize = originalMessage.getBytes(CHARSET_ISO_8859).length;

        // Act: Convert (compress)
        String compressed = converter.convert(originalMessage);
        int compressedSize = compressed.getBytes(CHARSET_ISO_8859).length;

        // Assert: Compressed should be significantly smaller
        assertTrue(compressed.startsWith(COMPRESSED_PREFIX),
                "Message should be compressed");
        assertTrue(compressedSize < originalSize * 0.5,
                String.format("Compressed size (%d) should be < 50%% of original (%d) for repetitive data",
                        compressedSize, originalSize));
    }
}
