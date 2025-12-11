package com.inttra.mercury.bkfeed.dao;

import com.inttra.mercury.bkfeed.vo.BookingSupplementDetails;
import com.inttra.mercury.bkfeed.vo.CBookingVO;
import com.inttra.mercury.common.ilog.NDataFeedSubType;
import org.jdbi.v3.core.Handle;
import org.jdbi.v3.core.Jdbi;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.Date;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BookingSupplementDaoTest {

    @Mock
    private Jdbi jdbi;

    @Mock
    private Handle handle;

    @Mock
    private Connection connection;

    @Mock
    private CallableStatement callableStatement;

    @Mock
    private ResultSet resultSet;

    private BookingSupplementDao bookingSupplementDao;

    @BeforeEach
    void setUp() {
        bookingSupplementDao = new BookingSupplementDao(jdbi);
    }

    @Test
    void testGetBookingSupplementDetails_WithValidData_ShouldReturnBookingSupplementDetails() throws SQLException {
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CARRIER);
        bookingVO.setVersionId(BigDecimal.valueOf(12345));

        LocalDate expectedVgmDate = LocalDate.of(2025, 12, 15);
        LocalDateTime expectedVersionDate = LocalDateTime.of(2025, 12, 10, 10, 30, 0);
        
        Date sqlVgmDate = Date.valueOf(expectedVgmDate);
        Timestamp sqlVersionDate = Timestamp.valueOf(expectedVersionDate);

        when(jdbi.open()).thenReturn(handle);
        when(handle.getConnection()).thenReturn(connection);
        when(connection.prepareCall(BookingFeedSql.BOOKING_FEED_SUPPLIMENT_SQL)).thenReturn(callableStatement);
        when(callableStatement.executeQuery()).thenReturn(resultSet);
        when(resultSet.next()).thenReturn(true);
        when(resultSet.getString("CarrierBookingNumber")).thenReturn("CARRIER123");
        when(resultSet.getString("CustomerShipmentId")).thenReturn("SHIPMENT456");
        when(resultSet.getDate("VGMCutoffDate")).thenReturn(sqlVgmDate);
        when(resultSet.getTimestamp("VersionDate")).thenReturn(sqlVersionDate);

        BookingSupplementDetails result = bookingSupplementDao.getBookingSupplementDetails(bookingVO);

        assertNotNull(result);
        assertEquals("CARRIER123", result.getCarrierReferenceNumber());
        assertEquals("SHIPMENT456", result.getShipmentId());
        assertEquals(expectedVgmDate, result.getVgmCutOffDate());
        assertEquals(expectedVersionDate, result.getVersionDate());

        verify(callableStatement).setBigDecimal(1, BigDecimal.valueOf(12345));
        verify(resultSet).close();
        verify(callableStatement).close();
        verify(connection).close();
        verify(handle).close();
    }

    @Test
    void testGetBookingSupplementDetails_WithNullVgmDate_ShouldReturnDetailsWithNullVgmDate() throws SQLException {
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CARRIER);
        bookingVO.setVersionId(BigDecimal.valueOf(12345));

        LocalDateTime expectedVersionDate = LocalDateTime.of(2025, 12, 10, 10, 30, 0);
        Timestamp sqlVersionDate = Timestamp.valueOf(expectedVersionDate);

        when(jdbi.open()).thenReturn(handle);
        when(handle.getConnection()).thenReturn(connection);
        when(connection.prepareCall(BookingFeedSql.BOOKING_FEED_SUPPLIMENT_SQL)).thenReturn(callableStatement);
        when(callableStatement.executeQuery()).thenReturn(resultSet);
        when(resultSet.next()).thenReturn(true);
        when(resultSet.getString("CarrierBookingNumber")).thenReturn("CARRIER123");
        when(resultSet.getString("CustomerShipmentId")).thenReturn("SHIPMENT456");
        when(resultSet.getDate("VGMCutoffDate")).thenReturn(null);
        when(resultSet.getTimestamp("VersionDate")).thenReturn(sqlVersionDate);

        BookingSupplementDetails result = bookingSupplementDao.getBookingSupplementDetails(bookingVO);

        assertNotNull(result);
        assertEquals("CARRIER123", result.getCarrierReferenceNumber());
        assertEquals("SHIPMENT456", result.getShipmentId());
        assertNull(result.getVgmCutOffDate());
        assertEquals(expectedVersionDate, result.getVersionDate());
    }

    @Test
    void testGetBookingSupplementDetails_WithNullVersionDate_ShouldReturnDetailsWithNullVersionDate() throws SQLException {
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CARRIER);
        bookingVO.setVersionId(BigDecimal.valueOf(12345));

        LocalDate expectedVgmDate = LocalDate.of(2025, 12, 15);
        Date sqlVgmDate = Date.valueOf(expectedVgmDate);

        when(jdbi.open()).thenReturn(handle);
        when(handle.getConnection()).thenReturn(connection);
        when(connection.prepareCall(BookingFeedSql.BOOKING_FEED_SUPPLIMENT_SQL)).thenReturn(callableStatement);
        when(callableStatement.executeQuery()).thenReturn(resultSet);
        when(resultSet.next()).thenReturn(true);
        when(resultSet.getString("CarrierBookingNumber")).thenReturn("CARRIER123");
        when(resultSet.getString("CustomerShipmentId")).thenReturn("SHIPMENT456");
        when(resultSet.getDate("VGMCutoffDate")).thenReturn(sqlVgmDate);
        when(resultSet.getTimestamp("VersionDate")).thenReturn(null);

        BookingSupplementDetails result = bookingSupplementDao.getBookingSupplementDetails(bookingVO);

        assertNotNull(result);
        assertEquals("CARRIER123", result.getCarrierReferenceNumber());
        assertEquals("SHIPMENT456", result.getShipmentId());
        assertEquals(expectedVgmDate, result.getVgmCutOffDate());
        assertNull(result.getVersionDate());
    }

    @Test
    void testGetBookingSupplementDetails_WithNoResults_ShouldReturnNull() throws SQLException {
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CARRIER);
        bookingVO.setVersionId(BigDecimal.valueOf(12345));

        when(jdbi.open()).thenReturn(handle);
        when(handle.getConnection()).thenReturn(connection);
        when(connection.prepareCall(BookingFeedSql.BOOKING_FEED_SUPPLIMENT_SQL)).thenReturn(callableStatement);
        when(callableStatement.executeQuery()).thenReturn(resultSet);
        when(resultSet.next()).thenReturn(false);

        BookingSupplementDetails result = bookingSupplementDao.getBookingSupplementDetails(bookingVO);

        assertNull(result);
        verify(resultSet).close();
        verify(callableStatement).close();
        verify(connection).close();
        verify(handle).close();
    }

    @Test
    void testGetBookingSupplementDetails_WithNullResultSet_ShouldReturnNull() throws SQLException {
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CARRIER);
        bookingVO.setVersionId(BigDecimal.valueOf(12345));

        when(jdbi.open()).thenReturn(handle);
        when(handle.getConnection()).thenReturn(connection);
        when(connection.prepareCall(BookingFeedSql.BOOKING_FEED_SUPPLIMENT_SQL)).thenReturn(callableStatement);
        when(callableStatement.executeQuery()).thenReturn(null);

        BookingSupplementDetails result = bookingSupplementDao.getBookingSupplementDetails(bookingVO);

        assertNull(result);
        verify(callableStatement).close();
        verify(connection).close();
        verify(handle).close();
    }

    @Test
    void testGetBookingSupplementDetails_WithNullBookingVO_ShouldThrowIllegalArgumentException() {
        when(jdbi.open()).thenReturn(handle);
        when(handle.getConnection()).thenReturn(connection);

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> bookingSupplementDao.getBookingSupplementDetails(null)
        );

        assertEquals("Version Id cannot be null", exception.getMessage());
    }

    @Test
    void testGetBookingSupplementDetails_WithNullVersionId_ShouldThrowIllegalArgumentException() {
        when(jdbi.open()).thenReturn(handle);
        when(handle.getConnection()).thenReturn(connection);

        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CARRIER);
        bookingVO.setVersionId(null);

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> bookingSupplementDao.getBookingSupplementDetails(bookingVO)
        );

        assertEquals("Version Id cannot be null", exception.getMessage());
    }

    @Test
    void testGetBookingSupplementDetails_WithSQLException_ShouldReturnNull() throws SQLException {
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CARRIER);
        bookingVO.setVersionId(BigDecimal.valueOf(12345));

        when(jdbi.open()).thenReturn(handle);
        when(handle.getConnection()).thenReturn(connection);
        when(connection.prepareCall(BookingFeedSql.BOOKING_FEED_SUPPLIMENT_SQL)).thenReturn(callableStatement);
        when(callableStatement.executeQuery()).thenThrow(new SQLException("Database error"));

        BookingSupplementDetails result = bookingSupplementDao.getBookingSupplementDetails(bookingVO);

        assertNull(result);
        verify(callableStatement).close();
        verify(connection).close();
        verify(handle).close();
    }

    @Test
    void testGetBookingSupplementDetails_WithExceptionDuringClose_ShouldHandleGracefully() throws SQLException {
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CARRIER);
        bookingVO.setVersionId(BigDecimal.valueOf(12345));

        when(jdbi.open()).thenReturn(handle);
        when(handle.getConnection()).thenReturn(connection);
        when(connection.prepareCall(BookingFeedSql.BOOKING_FEED_SUPPLIMENT_SQL)).thenReturn(callableStatement);
        when(callableStatement.executeQuery()).thenReturn(resultSet);
        when(resultSet.next()).thenReturn(false);
        doThrow(new SQLException("Close error")).when(resultSet).close();

        BookingSupplementDetails result = bookingSupplementDao.getBookingSupplementDetails(bookingVO);

        assertNull(result);
        // close() is called and exception is logged as warning
    }

    @Test
    void testGetBookingSupplementDetails_WithAllNullDates_ShouldReturnDetailsWithNullDates() throws SQLException {
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CARRIER);
        bookingVO.setVersionId(BigDecimal.valueOf(12345));

        when(jdbi.open()).thenReturn(handle);
        when(handle.getConnection()).thenReturn(connection);
        when(connection.prepareCall(BookingFeedSql.BOOKING_FEED_SUPPLIMENT_SQL)).thenReturn(callableStatement);
        when(callableStatement.executeQuery()).thenReturn(resultSet);
        when(resultSet.next()).thenReturn(true);
        when(resultSet.getString("CarrierBookingNumber")).thenReturn("CARRIER123");
        when(resultSet.getString("CustomerShipmentId")).thenReturn("SHIPMENT456");
        when(resultSet.getDate("VGMCutoffDate")).thenReturn(null);
        when(resultSet.getTimestamp("VersionDate")).thenReturn(null);

        BookingSupplementDetails result = bookingSupplementDao.getBookingSupplementDetails(bookingVO);

        assertNotNull(result);
        assertEquals("CARRIER123", result.getCarrierReferenceNumber());
        assertEquals("SHIPMENT456", result.getShipmentId());
        assertNull(result.getVgmCutOffDate());
        assertNull(result.getVersionDate());
    }

    @Test
    void testGetBookingSupplementDetails_WithNullStrings_ShouldReturnDetailsWithNullStrings() throws SQLException {
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CARRIER);
        bookingVO.setVersionId(BigDecimal.valueOf(12345));

        when(jdbi.open()).thenReturn(handle);
        when(handle.getConnection()).thenReturn(connection);
        when(connection.prepareCall(BookingFeedSql.BOOKING_FEED_SUPPLIMENT_SQL)).thenReturn(callableStatement);
        when(callableStatement.executeQuery()).thenReturn(resultSet);
        when(resultSet.next()).thenReturn(true);
        when(resultSet.getString("CarrierBookingNumber")).thenReturn(null);
        when(resultSet.getString("CustomerShipmentId")).thenReturn(null);
        when(resultSet.getDate("VGMCutoffDate")).thenReturn(null);
        when(resultSet.getTimestamp("VersionDate")).thenReturn(null);

        BookingSupplementDetails result = bookingSupplementDao.getBookingSupplementDetails(bookingVO);

        assertNotNull(result);
        assertNull(result.getCarrierReferenceNumber());
        assertNull(result.getShipmentId());
        assertNull(result.getVgmCutOffDate());
        assertNull(result.getVersionDate());
    }

    @Test
    void testConstructor_WithJdbi_ShouldInitialize() {
        BookingSupplementDao dao = new BookingSupplementDao(jdbi);
        
        assertNotNull(dao);
    }
}
