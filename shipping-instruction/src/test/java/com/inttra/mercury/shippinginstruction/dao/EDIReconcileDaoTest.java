package com.inttra.mercury.shippinginstruction.dao;

import com.inttra.mercury.shippinginstruction.model.SIAcknowledgementStatus;
import org.jdbi.v3.core.Handle;
import org.jdbi.v3.core.Jdbi;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.RepeatedTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.mockito.ArgumentCaptor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Arrays;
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
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Comprehensive test suite for EDIReconcileDao class.
 * Tests cover: constructor, all public methods (getEDIReconcile,
 * acceptOrRejectSI, insertRejectEvent),
 * exception handling, branch coverage, mock verification following
 * custom-instructions standards.
 * 
 * Coverage targets: 100% line coverage, 95%+ branch coverage, 100% method
 * coverage
 */
class EDIReconcileDaoTest {
    private static final Logger log = LoggerFactory.getLogger(EDIReconcileDaoTest.class);

    private Jdbi mockJdbi;
    private Handle mockHandle;
    private Connection mockConnection;
    private Statement mockStatement;
    private PreparedStatement mockPreparedStatement;
    private ResultSet mockResultSet;

    private EDIReconcileDao ediReconcileDao;

    @BeforeEach
    void setUp() {
        mockJdbi = mock(Jdbi.class);
        mockHandle = mock(Handle.class);
        mockConnection = mock(Connection.class);
        mockStatement = mock(Statement.class);
        mockPreparedStatement = mock(PreparedStatement.class);
        mockResultSet = mock(ResultSet.class);

        ediReconcileDao = new EDIReconcileDao(mockJdbi);
    }

    // ========== Constructor Tests ==========

    @Test
    @DisplayName("Test constructor with valid Jdbi instance")
    void testConstructorWithValidJdbi() {
        EDIReconcileDao dao = new EDIReconcileDao(mockJdbi);
        assertNotNull(dao);
    }

    // ========== getEDIReconcile Happy Path Tests ==========

    @Test
    @DisplayName("Test getEDIReconcile returns list with single record")
    void testGetEDIReconcileSingleRecord() throws SQLException {
        // Arrange
        List<String> siIdList = Arrays.asList("12345");

        when(mockJdbi.open()).thenReturn(mockHandle);
        when(mockHandle.getConnection()).thenReturn(mockConnection);
        when(mockConnection.createStatement()).thenReturn(mockStatement);
        when(mockStatement.executeQuery(anyString())).thenReturn(mockResultSet);

        when(mockResultSet.next())
                .thenReturn(true)
                .thenReturn(false);
        when(mockResultSet.getString("carrier_acknowledgement_status")).thenReturn("ACCEPTED");
        when(mockResultSet.getString("carrier_acknowledgement_date")).thenReturn("2025-11-18");
        when(mockResultSet.getString("internal_reference")).thenReturn("12345");

        // Act
        List<EDIReconcile> result = ediReconcileDao.getEDIReconcile(siIdList);

        // Assert
        assertAll("Single record validation",
                () -> assertNotNull(result),
                () -> assertEquals(1, result.size()),
                () -> assertEquals("12345", result.get(0).getSiId()),
                () -> assertEquals("ACCEPTED", result.get(0).getAckStatus()),
                () -> assertEquals("2025-11-18", result.get(0).getAckDate()));

        verify(mockJdbi, times(1)).open();
        verify(mockStatement, times(1)).executeQuery(anyString());
    }

    @Test
    @DisplayName("Test getEDIReconcile returns list with multiple records")
    void testGetEDIReconcileMultipleRecords() throws SQLException {
        // Arrange
        List<String> siIdList = Arrays.asList("12345", "67890", "11111");

        when(mockJdbi.open()).thenReturn(mockHandle);
        when(mockHandle.getConnection()).thenReturn(mockConnection);
        when(mockConnection.createStatement()).thenReturn(mockStatement);
        when(mockStatement.executeQuery(anyString())).thenReturn(mockResultSet);

        when(mockResultSet.next())
                .thenReturn(true)
                .thenReturn(true)
                .thenReturn(true)
                .thenReturn(false);
        when(mockResultSet.getString("carrier_acknowledgement_status"))
                .thenReturn("ACCEPTED")
                .thenReturn("REJECTED")
                .thenReturn("PENDING");
        when(mockResultSet.getString("carrier_acknowledgement_date"))
                .thenReturn("2025-11-18")
                .thenReturn("2025-11-19")
                .thenReturn("2025-11-20");
        when(mockResultSet.getString("internal_reference"))
                .thenReturn("12345")
                .thenReturn("67890")
                .thenReturn("11111");

        // Act
        List<EDIReconcile> result = ediReconcileDao.getEDIReconcile(siIdList);

        // Assert
        assertAll("Multiple records validation",
                () -> assertNotNull(result),
                () -> assertEquals(3, result.size()),
                () -> assertEquals("12345", result.get(0).getSiId()),
                () -> assertEquals("ACCEPTED", result.get(0).getAckStatus()),
                () -> assertEquals("67890", result.get(1).getSiId()),
                () -> assertEquals("REJECTED", result.get(1).getAckStatus()),
                () -> assertEquals("11111", result.get(2).getSiId()),
                () -> assertEquals("PENDING", result.get(2).getAckStatus()));
    }

    @Test
    @DisplayName("Test getEDIReconcile returns empty list when no records found")
    void testGetEDIReconcileNoRecords() throws SQLException {
        // Arrange
        List<String> siIdList = Arrays.asList("99999");

        when(mockJdbi.open()).thenReturn(mockHandle);
        when(mockHandle.getConnection()).thenReturn(mockConnection);
        when(mockConnection.createStatement()).thenReturn(mockStatement);
        when(mockStatement.executeQuery(anyString())).thenReturn(mockResultSet);
        when(mockResultSet.next()).thenReturn(false);

        // Act
        List<EDIReconcile> result = ediReconcileDao.getEDIReconcile(siIdList);

        // Assert
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    @DisplayName("Test getEDIReconcile with empty list")
    void testGetEDIReconcileWithEmptyList() throws SQLException {
        // Arrange
        List<String> siIdList = Arrays.asList();

        when(mockJdbi.open()).thenReturn(mockHandle);
        when(mockHandle.getConnection()).thenReturn(mockConnection);
        when(mockConnection.createStatement()).thenReturn(mockStatement);
        when(mockStatement.executeQuery(anyString())).thenReturn(mockResultSet);
        when(mockResultSet.next()).thenReturn(false);

        // Act
        List<EDIReconcile> result = ediReconcileDao.getEDIReconcile(siIdList);

        // Assert
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    // ========== getEDIReconcile Exception Tests ==========

    @Test
    @DisplayName("Test getEDIReconcile throws RuntimeException on SQLException")
    void testGetEDIReconcileThrowsRuntimeException() throws SQLException {
        // Arrange
        List<String> siIdList = Arrays.asList("12345");

        when(mockJdbi.open()).thenReturn(mockHandle);
        when(mockHandle.getConnection()).thenReturn(mockConnection);
        when(mockConnection.createStatement()).thenThrow(new SQLException("Database error"));

        // Act & Assert
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            ediReconcileDao.getEDIReconcile(siIdList);
        });

        assertNotNull(exception.getCause());
        assertTrue(exception.getCause() instanceof SQLException);
        assertEquals("Database error", exception.getCause().getMessage());
    }

    @Test
    @DisplayName("Test getEDIReconcile throws RuntimeException on ResultSet error")
    void testGetEDIReconcileResultSetError() throws SQLException {
        // Arrange
        List<String> siIdList = Arrays.asList("12345");

        when(mockJdbi.open()).thenReturn(mockHandle);
        when(mockHandle.getConnection()).thenReturn(mockConnection);
        when(mockConnection.createStatement()).thenReturn(mockStatement);
        when(mockStatement.executeQuery(anyString())).thenReturn(mockResultSet);
        when(mockResultSet.next()).thenThrow(new SQLException("ResultSet error"));

        // Act & Assert
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            ediReconcileDao.getEDIReconcile(siIdList);
        });

        assertNotNull(exception.getCause());
        assertTrue(exception.getCause() instanceof SQLException);
    }

    // ========== acceptOrRejectSI Happy Path Tests ==========

    @Test
    @DisplayName("Test acceptOrRejectSI with ACCEPTED status returns true")
    void testAcceptOrRejectSIAcceptedReturnsTrue() throws SQLException {
        // Arrange
        String siInttraRef = "12345";
        SIAcknowledgementStatus status = SIAcknowledgementStatus.ACCEPTED;

        when(mockJdbi.open()).thenReturn(mockHandle);
        when(mockHandle.getConnection()).thenReturn(mockConnection);
        when(mockConnection.prepareStatement(anyString())).thenReturn(mockPreparedStatement);
        when(mockPreparedStatement.executeUpdate()).thenReturn(1);

        // Act
        boolean result = ediReconcileDao.acceptOrRejectSI(siInttraRef, status);

        // Assert
        assertTrue(result);

        ArgumentCaptor<String> stringCaptor = ArgumentCaptor.forClass(String.class);
        verify(mockPreparedStatement, times(3)).setString(anyInt(), stringCaptor.capture());

        List<String> capturedValues = stringCaptor.getAllValues();
        assertEquals("ACCEPTED", capturedValues.get(0));
        assertEquals("ACCEPTED", capturedValues.get(1));
        assertEquals("12345", capturedValues.get(2));
    }

    @Test
    @DisplayName("Test acceptOrRejectSI with REJECTED status returns true")
    void testAcceptOrRejectSIRejectedReturnsTrue() throws SQLException {
        // Arrange
        String siInttraRef = "67890";
        SIAcknowledgementStatus status = SIAcknowledgementStatus.REJECTED;

        when(mockJdbi.open()).thenReturn(mockHandle);
        when(mockHandle.getConnection()).thenReturn(mockConnection);
        when(mockConnection.prepareStatement(anyString())).thenReturn(mockPreparedStatement);
        when(mockPreparedStatement.executeUpdate()).thenReturn(2);

        // Act
        boolean result = ediReconcileDao.acceptOrRejectSI(siInttraRef, status);

        // Assert
        assertTrue(result);
        verify(mockPreparedStatement, times(1)).executeUpdate();
    }

    @Test
    @DisplayName("Test acceptOrRejectSI with NOACK status returns false (early return)")
    void testAcceptOrRejectSINoAckReturnsFalse() throws SQLException {
        // Arrange
        String siInttraRef = "12345";
        SIAcknowledgementStatus status = SIAcknowledgementStatus.NOACK;

        // Act
        boolean result = ediReconcileDao.acceptOrRejectSI(siInttraRef, status);

        // Assert
        assertFalse(result);
        verify(mockJdbi, never()).open();
        verify(mockPreparedStatement, never()).executeUpdate();
    }

    @Test
    @DisplayName("Test acceptOrRejectSI with PENDING status returns false (early return)")
    void testAcceptOrRejectSIPendingReturnsFalse() throws SQLException {
        // Arrange
        String siInttraRef = "12345";
        SIAcknowledgementStatus status = SIAcknowledgementStatus.PENDING;

        // Act
        boolean result = ediReconcileDao.acceptOrRejectSI(siInttraRef, status);

        // Assert
        assertFalse(result);
        verify(mockJdbi, never()).open();
    }

    @Test
    @DisplayName("Test acceptOrRejectSI returns false when no rows updated")
    void testAcceptOrRejectSINoRowsUpdated() throws SQLException {
        // Arrange
        String siInttraRef = "12345";
        SIAcknowledgementStatus status = SIAcknowledgementStatus.ACCEPTED;

        when(mockJdbi.open()).thenReturn(mockHandle);
        when(mockHandle.getConnection()).thenReturn(mockConnection);
        when(mockConnection.prepareStatement(anyString())).thenReturn(mockPreparedStatement);
        when(mockPreparedStatement.executeUpdate()).thenReturn(0);

        // Act
        boolean result = ediReconcileDao.acceptOrRejectSI(siInttraRef, status);

        // Assert
        assertFalse(result);
    }

    @ParameterizedTest
    @EnumSource(value = SIAcknowledgementStatus.class, names = { "ACCEPTED", "REJECTED" })
    @DisplayName("Test acceptOrRejectSI with all valid status enums")
    void testAcceptOrRejectSIAllValidStatuses(SIAcknowledgementStatus status) throws SQLException {
        // Arrange
        String siInttraRef = "12345";

        when(mockJdbi.open()).thenReturn(mockHandle);
        when(mockHandle.getConnection()).thenReturn(mockConnection);
        when(mockConnection.prepareStatement(anyString())).thenReturn(mockPreparedStatement);
        when(mockPreparedStatement.executeUpdate()).thenReturn(1);

        // Act
        boolean result = ediReconcileDao.acceptOrRejectSI(siInttraRef, status);

        // Assert
        assertTrue(result);
    }

    @ParameterizedTest
    @EnumSource(value = SIAcknowledgementStatus.class, names = { "NOACK", "PENDING" })
    @DisplayName("Test acceptOrRejectSI with invalid status enums returns false")
    void testAcceptOrRejectSIInvalidStatuses(SIAcknowledgementStatus status) {
        // Arrange
        String siInttraRef = "12345";

        // Act
        boolean result = ediReconcileDao.acceptOrRejectSI(siInttraRef, status);

        // Assert
        assertFalse(result);
    }

    // ========== acceptOrRejectSI Exception Tests ==========

    @Test
    @DisplayName("Test acceptOrRejectSI throws RuntimeException on SQLException")
    void testAcceptOrRejectSIThrowsRuntimeException() throws SQLException {
        // Arrange
        String siInttraRef = "12345";
        SIAcknowledgementStatus status = SIAcknowledgementStatus.ACCEPTED;

        when(mockJdbi.open()).thenReturn(mockHandle);
        when(mockHandle.getConnection()).thenReturn(mockConnection);
        when(mockConnection.prepareStatement(anyString())).thenThrow(new SQLException("Connection error"));

        // Act & Assert
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            ediReconcileDao.acceptOrRejectSI(siInttraRef, status);
        });

        assertNotNull(exception.getCause());
        assertTrue(exception.getCause() instanceof SQLException);
        assertEquals("Connection error", exception.getCause().getMessage());
    }

    @Test
    @DisplayName("Test acceptOrRejectSI throws RuntimeException on PreparedStatement error")
    void testAcceptOrRejectSIPreparedStatementError() throws SQLException {
        // Arrange
        String siInttraRef = "12345";
        SIAcknowledgementStatus status = SIAcknowledgementStatus.ACCEPTED;

        when(mockJdbi.open()).thenReturn(mockHandle);
        when(mockHandle.getConnection()).thenReturn(mockConnection);
        when(mockConnection.prepareStatement(anyString())).thenReturn(mockPreparedStatement);
        doThrow(new SQLException("Execute error")).when(mockPreparedStatement).executeUpdate();

        // Act & Assert
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            ediReconcileDao.acceptOrRejectSI(siInttraRef, status);
        });

        assertNotNull(exception.getCause());
        assertTrue(exception.getCause() instanceof SQLException);
    }

    // ========== insertRejectEvent Happy Path Tests ==========

    @Test
    @DisplayName("Test insertRejectEvent with REJECTED status returns true")
    void testInsertRejectEventRejectedReturnsTrue() throws SQLException {
        // Arrange
        String siInttraRef = "12345";
        SIAcknowledgementStatus status = SIAcknowledgementStatus.REJECTED;

        when(mockJdbi.open()).thenReturn(mockHandle);
        when(mockHandle.getConnection()).thenReturn(mockConnection);
        when(mockConnection.prepareStatement(anyString())).thenReturn(mockPreparedStatement);
        when(mockPreparedStatement.executeUpdate()).thenReturn(1);

        // Act
        boolean result = ediReconcileDao.insertRejectEvent(siInttraRef, status);

        // Assert
        assertTrue(result);

        ArgumentCaptor<Integer> intCaptor = ArgumentCaptor.forClass(Integer.class);
        verify(mockPreparedStatement).setInt(anyInt(), intCaptor.capture());
        assertEquals(12345, intCaptor.getValue());
    }

    @Test
    @DisplayName("Test insertRejectEvent with ACCEPTED status returns false (early return)")
    void testInsertRejectEventAcceptedReturnsFalse() throws SQLException {
        // Arrange
        String siInttraRef = "12345";
        SIAcknowledgementStatus status = SIAcknowledgementStatus.ACCEPTED;

        // Act
        boolean result = ediReconcileDao.insertRejectEvent(siInttraRef, status);

        // Assert
        assertFalse(result);
        verify(mockJdbi, never()).open();
        verify(mockPreparedStatement, never()).executeUpdate();
    }

    @Test
    @DisplayName("Test insertRejectEvent with PENDING status returns false (early return)")
    void testInsertRejectEventPendingReturnsFalse() {
        // Arrange
        String siInttraRef = "12345";
        SIAcknowledgementStatus status = SIAcknowledgementStatus.PENDING;

        // Act
        boolean result = ediReconcileDao.insertRejectEvent(siInttraRef, status);

        // Assert
        assertFalse(result);
    }

    @Test
    @DisplayName("Test insertRejectEvent with NOACK status returns false (early return)")
    void testInsertRejectEventNoAckReturnsFalse() {
        // Arrange
        String siInttraRef = "12345";
        SIAcknowledgementStatus status = SIAcknowledgementStatus.NOACK;

        // Act
        boolean result = ediReconcileDao.insertRejectEvent(siInttraRef, status);

        // Assert
        assertFalse(result);
    }

    @ParameterizedTest
    @EnumSource(value = SIAcknowledgementStatus.class, names = { "REJECTED" })
    @DisplayName("Test insertRejectEvent with valid REJECTED enum")
    void testInsertRejectEventValidStatus(SIAcknowledgementStatus status) throws SQLException {
        // Arrange
        String siInttraRef = "67890";

        when(mockJdbi.open()).thenReturn(mockHandle);
        when(mockHandle.getConnection()).thenReturn(mockConnection);
        when(mockConnection.prepareStatement(anyString())).thenReturn(mockPreparedStatement);
        when(mockPreparedStatement.executeUpdate()).thenReturn(1);

        // Act
        boolean result = ediReconcileDao.insertRejectEvent(siInttraRef, status);

        // Assert
        assertTrue(result);
    }

    @ParameterizedTest
    @EnumSource(value = SIAcknowledgementStatus.class, names = { "ACCEPTED", "PENDING", "NOACK" })
    @DisplayName("Test insertRejectEvent with non-REJECTED statuses returns false")
    void testInsertRejectEventInvalidStatuses(SIAcknowledgementStatus status) {
        // Arrange
        String siInttraRef = "12345";

        // Act
        boolean result = ediReconcileDao.insertRejectEvent(siInttraRef, status);

        // Assert
        assertFalse(result);
    }

    // ========== insertRejectEvent Exception Tests ==========

    @Test
    @DisplayName("Test insertRejectEvent catches SQLException and returns true")
    void testInsertRejectEventCatchesSQLException() throws SQLException {
        // Arrange
        String siInttraRef = "12345";
        SIAcknowledgementStatus status = SIAcknowledgementStatus.REJECTED;

        when(mockJdbi.open()).thenReturn(mockHandle);
        when(mockHandle.getConnection()).thenReturn(mockConnection);
        when(mockConnection.prepareStatement(anyString())).thenThrow(new SQLException("Insert error"));

        // Act - Exception is caught and logged, method returns true
        boolean result = ediReconcileDao.insertRejectEvent(siInttraRef, status);

        // Assert - Method still returns true despite exception (as per implementation)
        assertTrue(result);
    }

    @Test
    @DisplayName("Test insertRejectEvent with invalid number format")
    void testInsertRejectEventInvalidNumberFormat() throws SQLException {
        // Arrange
        String siInttraRef = "INVALID";
        SIAcknowledgementStatus status = SIAcknowledgementStatus.REJECTED;

        when(mockJdbi.open()).thenReturn(mockHandle);
        when(mockHandle.getConnection()).thenReturn(mockConnection);
        when(mockConnection.prepareStatement(anyString())).thenReturn(mockPreparedStatement);

        // Act & Assert - NumberFormatException should be caught
        boolean result = ediReconcileDao.insertRejectEvent(siInttraRef, status);

        // Method catches exception and returns true
        assertTrue(result);
    }

    // ========== Edge Cases Tests ==========

    @Test
    @DisplayName("Test with null siInttraRef parameter")
    void testWithNullSiInttraRef() throws SQLException {
        // Arrange
        String siInttraRef = null;
        SIAcknowledgementStatus status = SIAcknowledgementStatus.ACCEPTED;

        when(mockJdbi.open()).thenReturn(mockHandle);
        when(mockHandle.getConnection()).thenReturn(mockConnection);
        when(mockConnection.prepareStatement(anyString())).thenReturn(mockPreparedStatement);
        when(mockPreparedStatement.executeUpdate()).thenReturn(1);

        // Act
        boolean result = ediReconcileDao.acceptOrRejectSI(siInttraRef, status);

        // Assert
        assertTrue(result);
        verify(mockPreparedStatement).setString(3, null);
    }

    @Test
    @DisplayName("Test with empty string siInttraRef")
    void testWithEmptyStringSiInttraRef() throws SQLException {
        // Arrange
        String siInttraRef = "";
        SIAcknowledgementStatus status = SIAcknowledgementStatus.ACCEPTED;

        when(mockJdbi.open()).thenReturn(mockHandle);
        when(mockHandle.getConnection()).thenReturn(mockConnection);
        when(mockConnection.prepareStatement(anyString())).thenReturn(mockPreparedStatement);
        when(mockPreparedStatement.executeUpdate()).thenReturn(0);

        // Act
        boolean result = ediReconcileDao.acceptOrRejectSI(siInttraRef, status);

        // Assert
        assertFalse(result);
    }

    // ========== Performance Tests ==========

    @RepeatedTest(5)
    @DisplayName("Performance test: 100 getEDIReconcile calls")
    @Timeout(value = 3, unit = TimeUnit.SECONDS)
    void testPerformanceGetEDIReconcile() throws SQLException {
        // Arrange
        when(mockJdbi.open()).thenReturn(mockHandle);
        when(mockHandle.getConnection()).thenReturn(mockConnection);
        when(mockConnection.createStatement()).thenReturn(mockStatement);
        when(mockStatement.executeQuery(anyString())).thenReturn(mockResultSet);
        when(mockResultSet.next()).thenReturn(false);

        long startTime = System.currentTimeMillis();
        final int iterations = 100;
        log.debug("Starting performance test with {} iterations", iterations);

        // Act
        for (int i = 0; i < iterations; i++) {
            List<String> siIdList = Arrays.asList("SI-" + i);
            List<EDIReconcile> result = ediReconcileDao.getEDIReconcile(siIdList);
            assertNotNull(result);
        }

        // Assert
        long duration = System.currentTimeMillis() - startTime;
        log.info("{} getEDIReconcile calls completed in {} ms", iterations, duration);
        assertTrue(duration < 3000);
    }

    @RepeatedTest(5)
    @DisplayName("Performance test: 100 acceptOrRejectSI calls")
    @Timeout(value = 3, unit = TimeUnit.SECONDS)
    void testPerformanceAcceptOrRejectSI() throws SQLException {
        // Arrange
        when(mockJdbi.open()).thenReturn(mockHandle);
        when(mockHandle.getConnection()).thenReturn(mockConnection);
        when(mockConnection.prepareStatement(anyString())).thenReturn(mockPreparedStatement);
        when(mockPreparedStatement.executeUpdate()).thenReturn(1);

        long startTime = System.currentTimeMillis();
        final int iterations = 100;
        log.debug("Starting performance test with {} iterations", iterations);

        // Act
        for (int i = 0; i < iterations; i++) {
            SIAcknowledgementStatus status = (i % 2 == 0)
                    ? SIAcknowledgementStatus.ACCEPTED
                    : SIAcknowledgementStatus.REJECTED;
            boolean result = ediReconcileDao.acceptOrRejectSI("SI-" + i, status);
            assertTrue(result);
        }

        // Assert
        long duration = System.currentTimeMillis() - startTime;
        log.info("{} acceptOrRejectSI calls completed in {} ms", iterations, duration);
        assertTrue(duration < 3000);
    }

    // ========== Concurrency Tests ==========

    @Test
    @DisplayName("Concurrent acceptOrRejectSI calls with 15 threads")
    @Timeout(value = 5, unit = TimeUnit.SECONDS)
    void testConcurrencyAcceptOrRejectSI() throws InterruptedException, SQLException {
        // Arrange
        final int threadCount = 15;
        CountDownLatch latch = new CountDownLatch(threadCount);
        AtomicInteger successCount = new AtomicInteger(0);

        when(mockJdbi.open()).thenReturn(mockHandle);
        when(mockHandle.getConnection()).thenReturn(mockConnection);
        when(mockConnection.prepareStatement(anyString())).thenReturn(mockPreparedStatement);
        when(mockPreparedStatement.executeUpdate()).thenReturn(1);

        log.debug("Starting concurrency test with {} threads", threadCount);

        // Act
        for (int i = 0; i < threadCount; i++) {
            final int threadId = i;
            new Thread(() -> {
                try {
                    SIAcknowledgementStatus status = (threadId % 2 == 0)
                            ? SIAcknowledgementStatus.ACCEPTED
                            : SIAcknowledgementStatus.REJECTED;
                    boolean result = ediReconcileDao.acceptOrRejectSI("SI-" + threadId, status);
                    if (result) {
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
}
