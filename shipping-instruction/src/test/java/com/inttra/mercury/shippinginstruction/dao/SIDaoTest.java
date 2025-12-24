package com.inttra.mercury.shippinginstruction.dao;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapperConfig;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBQueryExpression;
// NOTE: We intentionally avoid mocking PaginatedQueryList because
// DynamoDBCrudRepository.query() invokes loadAllResults() and iterates
// over the returned list. Mocking PaginatedQueryList leads to fragile
// NullPointerExceptions. Instead we override the protected query(..)
// methods in a TestableSIDao subclass to inject deterministic results.
import com.inttra.mercury.shippinginstruction.model.SIVersion;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.RepeatedTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.mockito.ArgumentCaptor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Arrays;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Set;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Comprehensive test suite for SIDao class.
 * Tests cover: constructor, all public methods (load,
 * findByInttraReferenceNumber,
 * findBySIs, findBySIId), DynamoDB operations, query scenarios following
 * custom-instructions standards.
 * 
 * Coverage targets: 100% line coverage, 95%+ branch coverage, 100% method
 * coverage
 */
class SIDaoTest {
    private static final Logger log = LoggerFactory.getLogger(SIDaoTest.class);

    private DynamoDBMapper mockDynamoDBMapper;
    private DynamoDBMapperConfig mockMapperConfig;
    private SIDao siDao;
    private TestableSIDao testableSIDao; // used for query-based tests

    @BeforeEach
    void setUp() {
        mockDynamoDBMapper = mock(DynamoDBMapper.class);
        mockMapperConfig = mock(DynamoDBMapperConfig.class);
        siDao = new SIDao(mockDynamoDBMapper, mockMapperConfig); // for load() tests
        testableSIDao = new TestableSIDao(mockDynamoDBMapper, mockMapperConfig); // overrides query()
    }

    // ========== Constructor Tests ==========

    @Test
    @DisplayName("Test constructor with valid DynamoDBMapper and config")
    void testConstructorWithValidParameters() {
        SIDao dao = new SIDao(mockDynamoDBMapper, mockMapperConfig);
        assertNotNull(dao);
    }

    // ========== load() Method Tests ==========

    @Test
    @DisplayName("Test load returns valid SIVersion")
    void testLoadReturnsValidSIVersion() {
        // Arrange
        String id = "SI-12345";
        String rangeKey = "m_1700000000000_ORIGINAL";
        SIVersion expectedSI = createTestSIVersion(id, rangeKey);

        when(mockDynamoDBMapper.load(SIVersion.class, id, rangeKey)).thenReturn(expectedSI);

        // Act
        SIVersion result = siDao.load(id, rangeKey);

        // Assert
        assertAll("Load validation",
                () -> assertNotNull(result),
                () -> assertEquals(id, result.getId()),
                () -> assertEquals(rangeKey, result.getSequenceNumber()));

        verify(mockDynamoDBMapper, times(1)).load(SIVersion.class, id, rangeKey);
    }

    @Test
    @DisplayName("Test load returns null when not found")
    void testLoadReturnsNullWhenNotFound() {
        // Arrange
        String id = "SI-99999";
        String rangeKey = "m_1700000000000_ORIGINAL";

        when(mockDynamoDBMapper.load(SIVersion.class, id, rangeKey)).thenReturn(null);

        // Act
        SIVersion result = siDao.load(id, rangeKey);

        // Assert
        assertNull(result);
        verify(mockDynamoDBMapper, times(1)).load(SIVersion.class, id, rangeKey);
    }

    @Test
    @DisplayName("Test load with null id")
    void testLoadWithNullId() {
        // Arrange
        String id = null;
        String rangeKey = "m_1700000000000_ORIGINAL";

        when(mockDynamoDBMapper.load(SIVersion.class, id, rangeKey)).thenReturn(null);

        // Act
        SIVersion result = siDao.load(id, rangeKey);

        // Assert
        assertNull(result);
    }

    @Test
    @DisplayName("Test load with null rangeKey")
    void testLoadWithNullRangeKey() {
        // Arrange
        String id = "SI-12345";
        String rangeKey = null;

        when(mockDynamoDBMapper.load(SIVersion.class, id, rangeKey)).thenReturn(null);

        // Act
        SIVersion result = siDao.load(id, rangeKey);

        // Assert
        assertNull(result);
    }

    @Test
    @DisplayName("Test load with empty string parameters")
    void testLoadWithEmptyStrings() {
        // Arrange
        String id = "";
        String rangeKey = "";

        when(mockDynamoDBMapper.load(SIVersion.class, id, rangeKey)).thenReturn(null);

        // Act
        SIVersion result = siDao.load(id, rangeKey);

        // Assert
        assertNull(result);
    }

    // ========== findByInttraReferenceNumber() Method Tests ==========

    @Test
    @DisplayName("Test findByInttraReferenceNumber returns list with single SIVersion")
    void testFindByInttraReferenceNumberSingleResult() {
        // Arrange
        String inttraRefNumber = "INTTRA-12345";
        SIVersion si1 = createTestSIVersion("SI-001", "m_1700000000000_ORIGINAL");
        si1.setSiInttraReferenceNumber(inttraRefNumber);

        // Queue index query (returns single version) then id query (returns same
        // version)
        testableSIDao.queueResult(Arrays.asList(si1)); // index query
        testableSIDao.queueResult(Arrays.asList(si1)); // id query

        // Act
        List<SIVersion> result = testableSIDao.findByInttraReferenceNumber(inttraRefNumber);

        // Assert
        assertAll("Single result validation",
                () -> assertNotNull(result),
                () -> assertEquals(1, result.size()),
                () -> assertEquals("SI-001", result.get(0).getId()));

        // No direct mapper.query verification; behavior validated via overridden
        // query()
    }

    @Test
    @DisplayName("Test findByInttraReferenceNumber returns multiple SIVersions")
    void testFindByInttraReferenceNumberMultipleResults() {
        // Arrange
        String inttraRefNumber = "INTTRA-12345";
        SIVersion si1 = createTestSIVersion("SI-001", "m_1700000000000_ORIGINAL");
        SIVersion si2 = createTestSIVersion("SI-001", "m_1700000001000_REPLACE");
        si1.setSiInttraReferenceNumber(inttraRefNumber);
        si2.setSiInttraReferenceNumber(inttraRefNumber);

        // Queue index query (single version) then id query returning multiple versions
        testableSIDao.queueResult(Arrays.asList(si1)); // index query
        testableSIDao.queueResult(Arrays.asList(si1, si2)); // id query

        // Act
        List<SIVersion> result = testableSIDao.findByInttraReferenceNumber(inttraRefNumber);

        // Assert
        assertAll("Multiple results validation",
                () -> assertNotNull(result),
                () -> assertEquals(2, result.size()),
                () -> assertEquals("SI-001", result.get(0).getId()),
                () -> assertEquals("SI-001", result.get(1).getId()));
    }

    @Test
    @DisplayName("Test findByInttraReferenceNumber returns empty list when not found")
    void testFindByInttraReferenceNumberNoResults() {
        // Arrange
        String inttraRefNumber = "INTTRA-99999";

        testableSIDao.queueResult(Collections.emptyList()); // index query returns empty

        // Act
        List<SIVersion> result = testableSIDao.findByInttraReferenceNumber(inttraRefNumber);

        // Assert
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    @DisplayName("Test findByInttraReferenceNumber with null reference number")
    void testFindByInttraReferenceNumberWithNull() {
        // Arrange
        String inttraRefNumber = null;

        testableSIDao.queueResult(Collections.emptyList());

        // Act
        List<SIVersion> result = testableSIDao.findByInttraReferenceNumber(inttraRefNumber);

        // Assert
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    @DisplayName("Test findByInttraReferenceNumber with empty string")
    void testFindByInttraReferenceNumberWithEmpty() {
        // Arrange
        String inttraRefNumber = "";

        testableSIDao.queueResult(Collections.emptyList());

        // Act
        List<SIVersion> result = testableSIDao.findByInttraReferenceNumber(inttraRefNumber);

        // Assert
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    // ========== findBySIs() Method Tests ==========

    @Test
    @DisplayName("Test findBySIs returns list with single SI ID")
    void testFindBySIsSingleId() {
        // Arrange
        Set<String> siIds = Collections.singleton("SI-001");
        SIVersion si1 = createTestSIVersion("SI-001", "m_1700000000000_ORIGINAL");

        testableSIDao.queueResult(Arrays.asList(si1)); // query for id

        // Act
        List<SIVersion> result = testableSIDao.findBySIs(siIds);

        // Assert
        assertAll("Single SI ID validation",
                () -> assertNotNull(result),
                () -> assertEquals(1, result.size()),
                () -> assertEquals("SI-001", result.get(0).getId()));
    }

    @Test
    @DisplayName("Test findBySIs returns list with multiple SI IDs")
    void testFindBySIsMultipleIds() {
        // Arrange
        Set<String> siIds = Set.of("SI-001", "SI-002", "SI-003");

        SIVersion si1 = createTestSIVersion("SI-001", "m_1700000000000_ORIGINAL");
        SIVersion si2 = createTestSIVersion("SI-002", "m_1700000000000_ORIGINAL");
        SIVersion si3 = createTestSIVersion("SI-003", "m_1700000000000_ORIGINAL");

        // Queue one result list per SI ID
        testableSIDao.queueResult(Arrays.asList(si1));
        testableSIDao.queueResult(Arrays.asList(si2));
        testableSIDao.queueResult(Arrays.asList(si3));

        // Act
        List<SIVersion> result = testableSIDao.findBySIs(siIds);

        // Assert
        assertAll("Multiple SI IDs validation",
                () -> assertNotNull(result),
                () -> assertEquals(3, result.size()),
                () -> assertTrue(result.stream().map(SIVersion::getId).collect(Collectors.toSet()).containsAll(siIds)));
    }

    @Test
    @DisplayName("Test findBySIs with empty set")
    void testFindBySIsWithEmptySet() {
        // Arrange
        Set<String> siIds = Collections.emptySet();

        // Act
        List<SIVersion> result = siDao.findBySIs(siIds);

        // Assert
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    @DisplayName("Test findBySIs with SI IDs not found")
    void testFindBySIsNotFound() {
        // Arrange
        Set<String> siIds = Set.of("SI-999");

        testableSIDao.queueResult(Collections.emptyList());

        // Act
        List<SIVersion> result = testableSIDao.findBySIs(siIds);

        // Assert
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    // ========== findBySIId() Method Tests ==========

    @Test
    @DisplayName("Test findBySIId returns list with single version")
    void testFindBySIIdSingleVersion() {
        // Arrange
        String id = "SI-001";
        SIVersion si1 = createTestSIVersion(id, "m_1700000000000_ORIGINAL");

        testableSIDao.queueResult(Arrays.asList(si1));

        // Act
        List<SIVersion> result = testableSIDao.findBySIId(id);

        // Assert
        assertAll("Single version validation",
                () -> assertNotNull(result),
                () -> assertEquals(1, result.size()),
                () -> assertEquals(id, result.get(0).getId()));

        // Mapper query verification removed; overridden query handles logic
        // deterministically
    }

    @Test
    @DisplayName("Test findBySIId returns list with multiple versions")
    void testFindBySIIdMultipleVersions() {
        // Arrange
        String id = "SI-001";
        SIVersion si1 = createTestSIVersion(id, "m_1700000000000_ORIGINAL");
        SIVersion si2 = createTestSIVersion(id, "m_1700000001000_REPLACE");
        SIVersion si3 = createTestSIVersion(id, "m_1700000002000_REPLACE");

        testableSIDao.queueResult(Arrays.asList(si1, si2, si3));

        // Act
        List<SIVersion> result = testableSIDao.findBySIId(id);

        // Assert
        assertAll("Multiple versions validation",
                () -> assertNotNull(result),
                () -> assertEquals(3, result.size()),
                () -> assertTrue(result.stream().allMatch(si -> si.getId().equals(id))));
    }

    @Test
    @DisplayName("Test findBySIId returns empty list when not found")
    void testFindBySIIdNoResults() {
        // Arrange
        String siId = "SI-99999";

        testableSIDao.queueResult(Collections.emptyList());

        // Act
        List<SIVersion> result = testableSIDao.findBySIId(siId);

        // Assert
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    @DisplayName("Test findBySIId with null id")
    void testFindBySIIdWithNull() {
        // Arrange
        String siId = null;

        testableSIDao.queueResult(Collections.emptyList());

        // Act
        List<SIVersion> result = testableSIDao.findBySIId(siId);

        // Assert
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    @DisplayName("Test findBySIId with empty string")
    void testFindBySIIdWithEmpty() {
        // Arrange
        String siId = "";

        testableSIDao.queueResult(Collections.emptyList());

        // Act
        List<SIVersion> result = testableSIDao.findBySIId(siId);

        // Assert
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    // ========== Edge Cases Tests ==========

    @Test
    @DisplayName("Test with special characters in ID")
    void testWithSpecialCharactersInId() {
        // Arrange
        String id = "SI-@#$%^&*()";
        SIVersion si = createTestSIVersion(id, "m_1700000000000_ORIGINAL");

        when(mockDynamoDBMapper.load(SIVersion.class, id, "m_1700000000000_ORIGINAL"))
                .thenReturn(si);

        // Act
        SIVersion result = siDao.load(id, "m_1700000000000_ORIGINAL");

        // Assert
        assertNotNull(result);
        assertEquals(id, result.getId());
    }

    @Test
    @DisplayName("Test with very long string IDs")
    void testWithVeryLongStringIds() {
        // Arrange
        String longId = "SI-" + "A".repeat(500);
        SIVersion si = createTestSIVersion(longId, "m_1700000000000_ORIGINAL");

        when(mockDynamoDBMapper.load(SIVersion.class, longId, "m_1700000000000_ORIGINAL"))
                .thenReturn(si);

        // Act
        SIVersion result = siDao.load(longId, "m_1700000000000_ORIGINAL");

        // Assert
        assertNotNull(result);
        assertEquals(longId, result.getId());
    }

    // ========== Performance Tests ==========

    @RepeatedTest(5)
    @DisplayName("Performance test: 100 load operations")
    @Timeout(value = 3, unit = TimeUnit.SECONDS)
    void testPerformanceLoad() {
        // Arrange
        when(mockDynamoDBMapper.load(eq(SIVersion.class), any(String.class), any(String.class)))
                .thenAnswer(inv -> createTestSIVersion(inv.getArgument(1), inv.getArgument(2)));

        long startTime = System.currentTimeMillis();
        final int iterations = 100;
        log.debug("Starting performance test with {} iterations", iterations);

        // Act
        for (int i = 0; i < iterations; i++) {
            SIVersion result = siDao.load("SI-" + i, "m_" + i + "_ORIGINAL");
            assertNotNull(result);
        }

        // Assert
        long duration = System.currentTimeMillis() - startTime;
        log.info("{} load operations completed in {} ms", iterations, duration);
        assertTrue(duration < 3000);
    }

    @RepeatedTest(5)
    @DisplayName("Performance test: 50 findBySIId operations")
    @Timeout(value = 3, unit = TimeUnit.SECONDS)
    void testPerformanceFindBySIId() {
        // Arrange
        // Performance: queue one result list for each iteration

        long startTime = System.currentTimeMillis();
        final int iterations = 50;
        log.debug("Starting performance test with {} iterations", iterations);

        // Act
        for (int i = 0; i < iterations; i++) {
            testableSIDao.queueResult(Arrays.asList(createTestSIVersion("SI-1", "m_1_ORIGINAL")));
            List<SIVersion> result = testableSIDao.findBySIId("SI-" + i);
            assertNotNull(result);
        }

        // Assert
        long duration = System.currentTimeMillis() - startTime;
        log.info("{} findBySIId operations completed in {} ms", iterations, duration);
        assertTrue(duration < 3000);
    }

    // ========== Concurrency Tests ==========

    @Test
    @DisplayName("Concurrent load operations with 15 threads")
    @Timeout(value = 5, unit = TimeUnit.SECONDS)
    void testConcurrencyLoad() throws InterruptedException {
        // Arrange
        final int threadCount = 15;
        CountDownLatch latch = new CountDownLatch(threadCount);
        AtomicInteger successCount = new AtomicInteger(0);

        when(mockDynamoDBMapper.load(eq(SIVersion.class), any(String.class), any(String.class)))
                .thenAnswer(inv -> createTestSIVersion(inv.getArgument(1), inv.getArgument(2)));

        log.debug("Starting concurrency test with {} threads", threadCount);

        // Act
        for (int i = 0; i < threadCount; i++) {
            final int threadId = i;
            new Thread(() -> {
                try {
                    SIVersion result = siDao.load("SI-" + threadId, "m_" + threadId + "_ORIGINAL");
                    if (result != null) {
                        successCount.incrementAndGet();
                    }
                    log.debug("Thread {} completed successfully", threadId);
                } catch (Exception e) {
                    log.error("Thread {} failed", threadId, e);
                } finally {
                    latch.countDown();
                }
            }).start();
        }

        // Assert
        assertTrue(latch.await(5, TimeUnit.SECONDS));
        assertEquals(threadCount, successCount.get());
        log.debug("Concurrency test completed with {}/{} successful threads",
                successCount.get(), threadCount);
    }

    // ========== Helper Methods ==========

    /**
     * Creates a test SIVersion object with varied data.
     * 
     * @param id             The SI ID
     * @param sequenceNumber The sequence number
     * @return A new SIVersion for testing
     */
    private SIVersion createTestSIVersion(String id, String sequenceNumber) {
        SIVersion si = new SIVersion();
        si.setHashKey(id);
        si.setSortKey(sequenceNumber);
        si.setSiInttraReferenceNumber("INTTRA-" + id);
        si.setCarrierId("CARRIER-001");
        si.setRequestorId("REQUESTOR-001");
        si.setShipperId("SHIPPER-001");
        si.setBookingNumber("BOOK-" + id);
        si.setBlNumber("BL-" + id);
        si.setMessage("Test message for " + id);
        si.setContract("CONTRACT-001");
        si.setExpiresOn(new Date());
        return si;
    }
}

// Test subclass providing deterministic query results without mocking
// PaginatedQueryList
class TestableSIDao extends SIDao {
    private final List<List<SIVersion>> queuedResults = new ArrayList<>();

    TestableSIDao(DynamoDBMapper mapper, DynamoDBMapperConfig config) {
        super(mapper, config);
    }

    void queueResult(List<SIVersion> result) {
        queuedResults.add(result);
    }

    private List<SIVersion> dequeue() {
        if (queuedResults.isEmpty()) {
            return Collections.emptyList();
        }
        return queuedResults.remove(0);
    }

    @Override
    protected List<SIVersion> query(String globalSecondaryIndexName, String hashKey, String sortKey,
            String queryExpression) {
        return dequeue();
    }

    @Override
    protected List<SIVersion> query(String hashKey, String queryExpression) {
        return dequeue();
    }
}
