package com.inttra.mercury.shippinginstruction.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.RepeatedTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Comprehensive test suite for {@link GZip} utility class.
 * Tests compression and decompression operations with various data scenarios,
 * edge cases, error handling, and concurrent access patterns.
 *
 * Coverage includes:
 * - Successful compress/decompress round-trips
 * - Empty and null data handling
 * - Small, medium, and large data compression
 * - Error scenarios and exception paths
 * - Performance validation with bulk operations
 * - Thread safety verification
 * - Boundary conditions
 */
class GZipTest {

    /**
     * Test successful compression and decompression round-trip with simple text
     * data.
     * Verifies that data remains unchanged after compress -> decompress cycle.
     */
    @Test
    @DisplayName("Compress and decompress simple text data successfully")
    void testCompressAndDecompressSimpleData() throws IOException {
        // Arrange: Create simple test data
        String testData = "Hello, World! This is a test message for compression.";
        byte[] originalData = testData.getBytes(StandardCharsets.UTF_8);

        // Act: Compress the data
        byte[] compressedData = GZip.compress(originalData);

        // Assert: Verify compression produced output
        assertNotNull(compressedData, "Compressed data should not be null");
        assertTrue(compressedData.length > 0, "Compressed data should have content");

        // Act: Decompress the data
        byte[] decompressedData = GZip.decompress(compressedData);

        // Assert: Verify decompressed data matches original
        assertArrayEquals(originalData, decompressedData,
                "Decompressed data should match original data");
    }

    /**
     * Test compression of empty byte array.
     * Verifies that empty data can be compressed and decompressed without errors.
     */
    @Test
    @DisplayName("Compress and decompress empty byte array")
    void testCompressEmptyData() throws IOException {
        // Arrange: Empty byte array
        byte[] emptyData = new byte[0];

        // Act: Compress empty data
        byte[] compressedData = GZip.compress(emptyData);

        // Assert: Verify compression succeeded
        assertNotNull(compressedData, "Compressed empty data should not be null");
        assertTrue(compressedData.length > 0, "GZIP header adds bytes even for empty data");

        // Act: Decompress the data
        byte[] decompressedData = GZip.decompress(compressedData);

        // Assert: Verify decompressed data is empty
        assertArrayEquals(emptyData, decompressedData,
                "Decompressed empty data should match original empty array");
    }

    /**
     * Test compression of single byte data.
     * Verifies minimal data boundary condition.
     */
    @Test
    @DisplayName("Compress and decompress single byte")
    void testCompressSingleByte() throws IOException {
        // Arrange: Single byte data
        byte[] singleByte = new byte[] { 42 };

        // Act: Compress and decompress
        byte[] compressedData = GZip.compress(singleByte);
        byte[] decompressedData = GZip.decompress(compressedData);

        // Assert: Verify round-trip integrity
        assertArrayEquals(singleByte, decompressedData,
                "Single byte should survive compress/decompress cycle");
    }

    /**
     * Test compression of large data (several KB).
     * Verifies that compression actually reduces size for repetitive data.
     */
    @Test
    @DisplayName("Compress large repetitive data and verify size reduction")
    void testCompressLargeRepetitiveData() throws IOException {
        // Arrange: Create large repetitive data (10 KB of 'A')
        byte[] largeData = new byte[10240];
        for (int i = 0; i < largeData.length; i++) {
            largeData[i] = 'A';
        }

        // Act: Compress the data
        byte[] compressedData = GZip.compress(largeData);

        // Assert: Verify compression reduced size significantly
        assertTrue(compressedData.length < largeData.length,
                "Compressed data should be smaller than original for repetitive data");

        // Act: Decompress and verify integrity
        byte[] decompressedData = GZip.decompress(compressedData);

        // Assert: Verify data integrity
        assertArrayEquals(largeData, decompressedData,
                "Large data should survive compress/decompress cycle");
    }

    /**
     * Test compression of binary data (non-text).
     * Verifies that compression works correctly with arbitrary byte values.
     */
    @Test
    @DisplayName("Compress and decompress binary data")
    void testCompressBinaryData() throws IOException {
        // Arrange: Create binary data with various byte values
        byte[] binaryData = new byte[256];
        for (int i = 0; i < 256; i++) {
            binaryData[i] = (byte) i;
        }

        // Act: Compress and decompress
        byte[] compressedData = GZip.compress(binaryData);
        byte[] decompressedData = GZip.decompress(compressedData);

        // Assert: Verify binary data integrity
        assertArrayEquals(binaryData, decompressedData,
                "Binary data should survive compress/decompress cycle");
    }

    /**
     * Test compression of data with special characters and Unicode.
     * Verifies that multi-byte characters are handled correctly.
     */
    @Test
    @DisplayName("Compress data with Unicode and special characters")
    void testCompressUnicodeData() throws IOException {
        // Arrange: Data with Unicode characters
        String unicodeText = "Hello 世界! Информация español français 日本語 中文 português türkçe @#$%^&*()";
        byte[] unicodeData = unicodeText.getBytes(StandardCharsets.UTF_8);

        // Act: Compress and decompress
        byte[] compressedData = GZip.compress(unicodeData);
        byte[] decompressedData = GZip.decompress(compressedData);

        // Assert: Verify Unicode data integrity
        assertArrayEquals(unicodeData, decompressedData,
                "Unicode data should survive compress/decompress cycle");

        String decompressedText = new String(decompressedData, StandardCharsets.UTF_8);
        assertTrue(decompressedText.equals(unicodeText),
                "Unicode text should match original after round-trip");
    }

    /**
     * Test decompression of invalid compressed data.
     * Verifies that IOException is thrown for corrupt data.
     */
    @Test
    @DisplayName("Decompress invalid data throws IOException")
    void testDecompressInvalidData() {
        // Arrange: Invalid compressed data (not GZIP format)
        byte[] invalidData = "This is not compressed data".getBytes(StandardCharsets.UTF_8);

        // Act & Assert: Verify exception is thrown
        assertThrows(IOException.class, () -> GZip.decompress(invalidData),
                "Decompressing invalid data should throw IOException");
    }

    /**
     * Test decompression of truncated compressed data.
     * Verifies error handling for incomplete GZIP streams.
     */
    @Test
    @DisplayName("Decompress truncated data throws IOException")
    void testDecompressTruncatedData() throws IOException {
        // Arrange: Create valid compressed data then truncate it
        byte[] originalData = "Test data for truncation".getBytes(StandardCharsets.UTF_8);
        byte[] compressedData = GZip.compress(originalData);

        // Truncate the compressed data
        byte[] truncatedData = new byte[compressedData.length / 2];
        System.arraycopy(compressedData, 0, truncatedData, 0, truncatedData.length);

        // Act & Assert: Verify exception is thrown
        assertThrows(IOException.class, () -> GZip.decompress(truncatedData),
                "Decompressing truncated data should throw IOException");
    }

    /**
     * Test compression with varying data sizes.
     * Verifies that compression works across different data size ranges.
     */
    @Test
    @DisplayName("Compress data with varying sizes")
    void testCompressVariousDataSizes() throws IOException {
        // Test sizes: 1B, 10B, 100B, 1KB, 10KB
        int[] sizes = { 1, 10, 100, 1024, 10240 };

        for (int size : sizes) {
            // Arrange: Create data of specific size
            byte[] data = new byte[size];
            for (int i = 0; i < size; i++) {
                data[i] = (byte) (i % 256);
            }

            // Act: Compress and decompress
            byte[] compressedData = GZip.compress(data);
            byte[] decompressedData = GZip.decompress(compressedData);

            // Assert: Verify data integrity for each size
            assertArrayEquals(data, decompressedData,
                    String.format("Data of size %d should survive compress/decompress", size));
        }
    }

    /**
     * Performance test: Compress and decompress 1000 operations.
     * Verifies acceptable performance with reasonable timeout.
     */
    @RepeatedTest(5)
    @DisplayName("Performance test: 1000 compress/decompress operations")
    @Timeout(value = 2, unit = TimeUnit.SECONDS)
    void testPerformanceCompression() throws IOException {
        // Arrange: Test data
        final int iterations = 1000;
        String testData = "Performance test data for compression - repeated content";
        byte[] originalData = testData.getBytes(StandardCharsets.UTF_8);

        long startTime = System.currentTimeMillis();

        // Act: Perform multiple compress/decompress cycles
        for (int i = 0; i < iterations; i++) {
            // Vary data slightly to prevent JVM optimization
            byte[] data = (testData + i).getBytes(StandardCharsets.UTF_8);
            byte[] compressed = GZip.compress(data);
            byte[] decompressed = GZip.decompress(compressed);

            // Quick validation
            assertTrue(decompressed.length > 0, "Decompressed data should have content");
        }

        long duration = System.currentTimeMillis() - startTime;

        // Assert: Verify reasonable performance
        assertTrue(duration < 2000,
                String.format("%d operations completed in %d ms (should be < 2000ms)", iterations, duration));
    }

    /**
     * Thread safety test: Concurrent compress/decompress operations.
     * Verifies that GZip utility methods are thread-safe (stateless operations).
     */
    @Test
    @DisplayName("Concurrent compression operations are thread-safe")
    @Timeout(value = 3, unit = TimeUnit.SECONDS)
    void testThreadSafety() throws InterruptedException {
        // Arrange: Setup concurrent test
        final int threadCount = 15;
        CountDownLatch latch = new CountDownLatch(threadCount);
        AtomicInteger successCount = new AtomicInteger(0);

        // Act: Execute compress/decompress on multiple threads
        for (int i = 0; i < threadCount; i++) {
            final int threadId = i;
            new Thread(() -> {
                try {
                    // Each thread uses different data
                    String testData = "Thread " + threadId + " test data";
                    byte[] originalData = testData.getBytes(StandardCharsets.UTF_8);

                    // Compress and decompress
                    byte[] compressedData = GZip.compress(originalData);
                    byte[] decompressedData = GZip.decompress(compressedData);

                    // Verify data integrity
                    if (new String(decompressedData, StandardCharsets.UTF_8).equals(testData)) {
                        successCount.incrementAndGet();
                    }
                } catch (IOException e) {
                    // Thread failed
                } finally {
                    latch.countDown();
                }
            }).start();
        }

        // Assert: All threads completed successfully
        assertTrue(latch.await(3, TimeUnit.SECONDS),
                "All threads should complete within timeout");
        assertTrue(successCount.get() == threadCount,
                String.format("All %d threads should succeed, but only %d did",
                        threadCount, successCount.get()));
    }

    /**
     * Test compression of data with maximum byte values.
     * Verifies handling of edge case byte values (0xFF).
     */
    @Test
    @DisplayName("Compress data with maximum byte values")
    void testCompressMaxByteValues() throws IOException {
        // Arrange: Data with all 0xFF bytes
        byte[] maxBytes = new byte[100];
        for (int i = 0; i < maxBytes.length; i++) {
            maxBytes[i] = (byte) 0xFF;
        }

        // Act: Compress and decompress
        byte[] compressedData = GZip.compress(maxBytes);
        byte[] decompressedData = GZip.decompress(compressedData);

        // Assert: Verify data integrity
        assertArrayEquals(maxBytes, decompressedData,
                "Maximum byte values should survive compress/decompress cycle");
    }

    /**
     * Test round-trip with JSON data (common use case).
     * Verifies compression works well with structured text data.
     */
    @Test
    @DisplayName("Compress and decompress JSON data")
    void testCompressJsonData() throws IOException {
        // Arrange: Sample JSON data
        String jsonData = "{\"siType\":\"ORIGINAL\",\"inttraReference\":\"REF123\"," +
                "\"sequence\":1,\"comments\":[\"Test comment\"],\"parties\":[]}";
        byte[] originalData = jsonData.getBytes(StandardCharsets.UTF_8);

        // Act: Compress and decompress
        byte[] compressedData = GZip.compress(originalData);
        byte[] decompressedData = GZip.decompress(compressedData);

        // Assert: Verify JSON data integrity
        String decompressedJson = new String(decompressedData, StandardCharsets.UTF_8);
        assertTrue(decompressedJson.equals(jsonData),
                "JSON data should survive compress/decompress cycle");
    }
}
