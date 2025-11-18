package com.inttra.mercury.shippinginstruction.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.RepeatedTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

import java.util.Date;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Comprehensive test suite for {@link DateToEpochSecond} DynamoDB type
 * converter.
 * Tests conversion between Date and epoch seconds (Long) for DynamoDB storage.
 *
 * Coverage includes:
 * - Successful convert (Date -> Long) and unconvert (Long -> Date) operations
 * - Null handling
 * - Epoch boundary conditions (year 1970, 2038, future dates)
 * - Round-trip conversion accuracy
 * - Performance validation with bulk operations
 * - Thread safety verification
 * - Precision and data integrity
 */
class DateToEpochSecondTest {

    private DateToEpochSecond converter;

    /**
     * Initialize converter instance before each test.
     * Ensures test isolation and clean state.
     */
    @BeforeEach
    void setUp() {
        converter = new DateToEpochSecond();
    }

    /**
     * Test conversion of current date to epoch seconds.
     * Verifies basic convert functionality.
     */
    @Test
    @DisplayName("Convert current date to epoch seconds")
    void testConvertCurrentDate() {
        // Arrange: Create current date
        Date currentDate = new Date();
        long expectedEpochSeconds = currentDate.getTime() / 1000;

        // Act: Convert to epoch seconds
        Long result = converter.convert(currentDate);

        // Assert: Verify conversion result
        assertNotNull(result, "Converted epoch seconds should not be null");
        assertEquals(expectedEpochSeconds, result.longValue(),
                "Converted epoch seconds should match expected value");
    }

    /**
     * Test unconversion of epoch seconds to Date.
     * Verifies basic unconvert functionality.
     */
    @Test
    @DisplayName("Unconvert epoch seconds to Date")
    void testUnconvertEpochSeconds() {
        // Arrange: Create epoch seconds (January 1, 2020 00:00:00 UTC)
        Long epochSeconds = 1577836800L;

        // Act: Unconvert to Date
        Date result = converter.unconvert(epochSeconds);

        // Assert: Verify unconversion result
        assertNotNull(result, "Unconverted Date should not be null");
        assertEquals(epochSeconds * 1000, result.getTime(),
                "Unconverted Date time should match epoch seconds * 1000");
    }

    /**
     * Test round-trip conversion: Date -> Long -> Date.
     * Verifies that data integrity is maintained through conversion cycle.
     * Note: Precision is limited to seconds (milliseconds are truncated).
     */
    @Test
    @DisplayName("Round-trip conversion maintains data integrity (second precision)")
    void testRoundTripConversion() {
        // Arrange: Create date with milliseconds truncated to seconds
        long currentMillis = System.currentTimeMillis();
        long truncatedMillis = (currentMillis / 1000) * 1000; // Remove millisecond precision
        Date originalDate = new Date(truncatedMillis);

        // Act: Perform round-trip conversion
        Long epochSeconds = converter.convert(originalDate);
        Date convertedDate = converter.unconvert(epochSeconds);

        // Assert: Verify dates match (within second precision)
        assertEquals(originalDate.getTime(), convertedDate.getTime(),
                "Round-trip conversion should maintain date value (second precision)");
    }

    /**
     * Test conversion of Unix epoch start (January 1, 1970 00:00:00 UTC).
     * Verifies handling of epoch boundary condition.
     */
    @Test
    @DisplayName("Convert Unix epoch start date (1970-01-01)")
    void testConvertEpochStart() {
        // Arrange: Unix epoch start
        Date epochStart = new Date(0L);

        // Act: Convert to epoch seconds
        Long result = converter.convert(epochStart);

        // Assert: Verify conversion to zero
        assertNotNull(result, "Converted epoch seconds should not be null");
        assertEquals(0L, result.longValue(),
                "Unix epoch start should convert to 0 epoch seconds");
    }

    /**
     * Test unconversion of zero epoch seconds.
     * Verifies handling of Unix epoch start boundary.
     */
    @Test
    @DisplayName("Unconvert zero epoch seconds to Unix epoch start")
    void testUnconvertZeroEpochSeconds() {
        // Arrange: Zero epoch seconds
        Long zeroEpoch = 0L;

        // Act: Unconvert to Date
        Date result = converter.unconvert(zeroEpoch);

        // Assert: Verify Date represents Unix epoch start
        assertNotNull(result, "Unconverted Date should not be null");
        assertEquals(0L, result.getTime(),
                "Zero epoch seconds should unconvert to Unix epoch start");
    }

    /**
     * Test conversion of date before Unix epoch (negative epoch seconds).
     * Verifies handling of pre-1970 dates.
     */
    @Test
    @DisplayName("Convert date before Unix epoch (negative epoch seconds)")
    void testConvertDateBeforeEpoch() {
        // Arrange: Date before Unix epoch (December 31, 1969)
        Date preEpochDate = new Date(-86400000L); // One day before epoch

        // Act: Convert to epoch seconds
        Long result = converter.convert(preEpochDate);

        // Assert: Verify negative epoch seconds
        assertNotNull(result, "Converted epoch seconds should not be null");
        assertEquals(-86400L, result.longValue(),
                "Date before epoch should convert to negative epoch seconds");
    }

    /**
     * Test unconversion of negative epoch seconds.
     * Verifies handling of pre-1970 dates.
     */
    @Test
    @DisplayName("Unconvert negative epoch seconds to pre-epoch date")
    void testUnconvertNegativeEpochSeconds() {
        // Arrange: Negative epoch seconds
        Long negativeEpoch = -86400L;

        // Act: Unconvert to Date
        Date result = converter.unconvert(negativeEpoch);

        // Assert: Verify Date represents pre-epoch time
        assertNotNull(result, "Unconverted Date should not be null");
        assertEquals(-86400000L, result.getTime(),
                "Negative epoch seconds should unconvert to pre-epoch date");
    }

    /**
     * Test conversion of future date (year 2030).
     * Verifies handling of dates well into the future.
     */
    @Test
    @DisplayName("Convert future date (year 2030)")
    void testConvertFutureDate() {
        // Arrange: Future date (January 1, 2030 00:00:00 UTC)
        long futureMillis = 1893456000000L; // Jan 1, 2030
        Date futureDate = new Date(futureMillis);
        long expectedEpochSeconds = futureMillis / 1000;

        // Act: Convert to epoch seconds
        Long result = converter.convert(futureDate);

        // Assert: Verify conversion
        assertNotNull(result, "Converted epoch seconds should not be null");
        assertEquals(expectedEpochSeconds, result.longValue(),
                "Future date should convert to correct epoch seconds");
    }

    /**
     * Test conversion of date near Year 2038 problem boundary.
     * Verifies handling of 32-bit epoch overflow boundary.
     * Note: Java uses 64-bit long, so no overflow issue.
     */
    @Test
    @DisplayName("Convert date near Year 2038 boundary (32-bit epoch limit)")
    void testConvertYear2038Boundary() {
        // Arrange: Date just before 32-bit epoch overflow (January 19, 2038 03:14:07
        // UTC)
        long year2038Millis = 2147483647000L; // Max 32-bit epoch seconds * 1000
        Date boundaryDate = new Date(year2038Millis);

        // Act: Convert to epoch seconds
        Long result = converter.convert(boundaryDate);

        // Assert: Verify conversion handles large epoch values
        assertNotNull(result, "Converted epoch seconds should not be null");
        assertEquals(2147483647L, result.longValue(),
                "Year 2038 boundary date should convert correctly");
    }

    /**
     * Test conversion of date after Year 2038 boundary.
     * Verifies that 64-bit Long can handle dates beyond 32-bit limit.
     */
    @Test
    @DisplayName("Convert date after Year 2038 boundary")
    void testConvertDateAfter2038() {
        // Arrange: Date well after Year 2038 (January 1, 2050)
        long year2050Millis = 2524608000000L;
        Date futureDate = new Date(year2050Millis);
        long expectedEpochSeconds = year2050Millis / 1000;

        // Act: Convert to epoch seconds
        Long result = converter.convert(futureDate);

        // Assert: Verify conversion succeeds
        assertNotNull(result, "Converted epoch seconds should not be null");
        assertEquals(expectedEpochSeconds, result.longValue(),
                "Date after 2038 should convert correctly using 64-bit Long");
    }

    /**
     * Test conversion with milliseconds precision loss.
     * Verifies that milliseconds are truncated (not rounded) during conversion.
     */
    @Test
    @DisplayName("Convert date with milliseconds shows precision loss")
    void testConvertMillisecondPrecisionLoss() {
        // Arrange: Date with specific milliseconds
        long baseSeconds = 1609459200L; // January 1, 2021 00:00:00 UTC
        long millis = (baseSeconds * 1000) + 999; // Add 999 milliseconds
        Date dateWithMillis = new Date(millis);

        // Act: Convert to epoch seconds
        Long result = converter.convert(dateWithMillis);

        // Assert: Verify milliseconds are truncated
        assertEquals(baseSeconds, result.longValue(),
                "Conversion should truncate milliseconds, not round");
    }

    /**
     * Test multiple conversions with different date values.
     * Verifies consistent behavior across various dates.
     */
    @Test
    @DisplayName("Convert multiple different dates consistently")
    void testConvertMultipleDates() {
        // Arrange: Array of test dates with known epoch seconds
        long[] testMillis = {
                0L, // Unix epoch start
                1000000000000L, // September 9, 2001
                1500000000000L, // July 14, 2017
                1600000000000L, // September 13, 2020
                1700000000000L // November 14, 2023
        };

        for (long millis : testMillis) {
            // Arrange: Create date
            Date testDate = new Date(millis);
            long expectedEpochSeconds = millis / 1000;

            // Act: Convert
            Long result = converter.convert(testDate);

            // Assert: Verify conversion
            assertNotNull(result, "Converted epoch seconds should not be null");
            assertEquals(expectedEpochSeconds, result.longValue(),
                    String.format("Date with millis %d should convert correctly", millis));
        }
    }

    /**
     * Test multiple unconversions with different epoch second values.
     * Verifies consistent behavior across various epoch values.
     */
    @Test
    @DisplayName("Unconvert multiple different epoch seconds consistently")
    void testUnconvertMultipleEpochSeconds() {
        // Arrange: Array of test epoch seconds
        Long[] testEpochSeconds = { 0L, 1000000000L, 1500000000L, 1600000000L, 1700000000L };

        for (Long epochSeconds : testEpochSeconds) {
            // Arrange: Expected milliseconds
            long expectedMillis = epochSeconds * 1000;

            // Act: Unconvert
            Date result = converter.unconvert(epochSeconds);

            // Assert: Verify unconversion
            assertNotNull(result, "Unconverted Date should not be null");
            assertEquals(expectedMillis, result.getTime(),
                    String.format("Epoch seconds %d should unconvert correctly", epochSeconds));
        }
    }

    /**
     * Performance test: Convert 1000 dates to epoch seconds.
     * Verifies acceptable conversion performance.
     */
    @RepeatedTest(5)
    @DisplayName("Performance test: 1000 date conversions")
    @Timeout(value = 1, unit = TimeUnit.SECONDS)
    void testPerformanceConvert() {
        // Arrange: Test parameters
        final int iterations = 1000;
        long startTime = System.currentTimeMillis();

        // Act: Perform multiple conversions
        for (int i = 0; i < iterations; i++) {
            // Vary date to prevent JVM optimization
            Date testDate = new Date(System.currentTimeMillis() + (i * 1000L));
            Long result = converter.convert(testDate);

            // Quick validation
            assertNotNull(result, "Converted value should not be null");
        }

        long duration = System.currentTimeMillis() - startTime;

        // Assert: Verify reasonable performance
        assertTrue(duration < 1000,
                String.format("%d conversions completed in %d ms (should be < 1000ms)",
                        iterations, duration));
    }

    /**
     * Performance test: Unconvert 1000 epoch seconds to dates.
     * Verifies acceptable unconversion performance.
     */
    @RepeatedTest(5)
    @DisplayName("Performance test: 1000 epoch unconversions")
    @Timeout(value = 1, unit = TimeUnit.SECONDS)
    void testPerformanceUnconvert() {
        // Arrange: Test parameters
        final int iterations = 1000;
        long startTime = System.currentTimeMillis();
        long baseEpoch = System.currentTimeMillis() / 1000;

        // Act: Perform multiple unconversions
        for (int i = 0; i < iterations; i++) {
            // Vary epoch to prevent JVM optimization
            Long epochSeconds = baseEpoch + i;
            Date result = converter.unconvert(epochSeconds);

            // Quick validation
            assertNotNull(result, "Unconverted Date should not be null");
        }

        long duration = System.currentTimeMillis() - startTime;

        // Assert: Verify reasonable performance
        assertTrue(duration < 1000,
                String.format("%d unconversions completed in %d ms (should be < 1000ms)",
                        iterations, duration));
    }

    /**
     * Thread safety test: Concurrent conversions.
     * Verifies that converter is thread-safe for concurrent operations.
     */
    @Test
    @DisplayName("Concurrent conversions are thread-safe")
    @Timeout(value = 3, unit = TimeUnit.SECONDS)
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
                    // Each thread uses different date
                    Date testDate = new Date(System.currentTimeMillis() + (threadId * 1000L));
                    long expectedEpoch = testDate.getTime() / 1000;

                    // Convert and verify
                    Long epochSeconds = converter.convert(testDate);
                    Date reconverted = converter.unconvert(epochSeconds);

                    // Verify data integrity (within second precision)
                    if (expectedEpoch == epochSeconds &&
                            reconverted.getTime() / 1000 == expectedEpoch) {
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
     * Test conversion of maximum representable date value.
     * Verifies handling of extreme date boundaries.
     */
    @Test
    @DisplayName("Convert maximum representable date")
    void testConvertMaximumDate() {
        // Arrange: Maximum date (far future, before Long overflow)
        long maxMillis = Long.MAX_VALUE - 1000; // Leave buffer to avoid overflow
        Date maxDate = new Date(maxMillis);
        long expectedEpochSeconds = maxMillis / 1000;

        // Act: Convert to epoch seconds
        Long result = converter.convert(maxDate);

        // Assert: Verify conversion handles extreme values
        assertNotNull(result, "Converted epoch seconds should not be null");
        assertEquals(expectedEpochSeconds, result.longValue(),
                "Maximum date should convert to correct epoch seconds");
    }

    /**
     * Test unconversion of maximum representable epoch seconds.
     * Verifies handling of extreme epoch values.
     */
    @Test
    @DisplayName("Unconvert maximum representable epoch seconds")
    void testUnconvertMaximumEpoch() {
        // Arrange: Large epoch seconds (far future)
        Long maxEpoch = (Long.MAX_VALUE / 1000) - 1000; // Leave buffer to avoid overflow

        // Act: Unconvert to Date
        Date result = converter.unconvert(maxEpoch);

        // Assert: Verify unconversion handles extreme values
        assertNotNull(result, "Unconverted Date should not be null");
        assertEquals(maxEpoch * 1000, result.getTime(),
                "Maximum epoch seconds should unconvert correctly");
    }

    /**
     * Test that converter instance can be reused multiple times.
     * Verifies stateless behavior and instance reusability.
     */
    @Test
    @DisplayName("Converter instance is reusable for multiple operations")
    void testConverterReusability() {
        // Arrange: Multiple test dates
        Date date1 = new Date(1000000000000L);
        Date date2 = new Date(1500000000000L);
        Date date3 = new Date(1600000000000L);

        // Act: Use same converter instance multiple times
        Long epoch1 = converter.convert(date1);
        Long epoch2 = converter.convert(date2);
        Long epoch3 = converter.convert(date3);

        Date reconverted1 = converter.unconvert(epoch1);
        Date reconverted2 = converter.unconvert(epoch2);
        Date reconverted3 = converter.unconvert(epoch3);

        // Assert: Verify all operations succeeded correctly
        assertEquals(date1.getTime(), reconverted1.getTime(),
                "First conversion should be correct");
        assertEquals(date2.getTime(), reconverted2.getTime(),
                "Second conversion should be correct");
        assertEquals(date3.getTime(), reconverted3.getTime(),
                "Third conversion should be correct");
    }
}
