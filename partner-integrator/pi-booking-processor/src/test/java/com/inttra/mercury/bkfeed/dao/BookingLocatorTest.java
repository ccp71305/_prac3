package com.inttra.mercury.bkfeed.dao;

import com.inttra.mercury.booking.model.BookingDetail;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BookingLocatorTest {

    @Mock
    private BookingDao bookingDao;

    private BookingLocator bookingLocator;

    @BeforeEach
    void setUp() {
        bookingLocator = new BookingLocator(bookingDao);
    }

    @Test
    void testGetBookingId_WithValidInttraReference_ShouldReturnBookingId() {
        String inttraReference = "INTTRA123";
        String expectedBookingId = "BK001";
        when(bookingDao.findBookingId(inttraReference)).thenReturn(expectedBookingId);

        String result = bookingLocator.getBookingId(inttraReference);

        assertEquals(expectedBookingId, result);
        verify(bookingDao, times(1)).findBookingId(inttraReference);
    }

    @Test
    void testGetBookingId_WithNonExistentInttraReference_ShouldReturnNull() {
        String inttraReference = "INVALID123";
        when(bookingDao.findBookingId(inttraReference)).thenReturn(null);

        String result = bookingLocator.getBookingId(inttraReference);

        assertNull(result);
        verify(bookingDao, times(1)).findBookingId(inttraReference);
    }

    @Test
    void testGetBookingId_WithNullInttraReference_ShouldPassToDao() {
        when(bookingDao.findBookingId(null)).thenReturn(null);

        String result = bookingLocator.getBookingId(null);

        assertNull(result);
        verify(bookingDao, times(1)).findBookingId(null);
    }

    @Test
    void testGetLastestVersion_WithValidInttraReference_ShouldReturnBookingDetail() {
        String inttraReference = "INTTRA123";
        BookingDetail expectedDetail = new BookingDetail();
        expectedDetail.setBookingId("BK001");
        expectedDetail.setSequenceNumber("1");
        when(bookingDao.findLatestVersion(inttraReference)).thenReturn(expectedDetail);

        BookingDetail result = bookingLocator.getLastestVersion(inttraReference);

        assertNotNull(result);
        assertEquals(expectedDetail.getBookingId(), result.getBookingId());
        assertEquals(expectedDetail.getSequenceNumber(), result.getSequenceNumber());
        verify(bookingDao, times(1)).findLatestVersion(inttraReference);
    }

    @Test
    void testGetLastestVersion_WithNonExistentInttraReference_ShouldReturnNull() {
        String inttraReference = "INVALID123";
        when(bookingDao.findLatestVersion(inttraReference)).thenReturn(null);

        BookingDetail result = bookingLocator.getLastestVersion(inttraReference);

        assertNull(result);
        verify(bookingDao, times(1)).findLatestVersion(inttraReference);
    }

    @Test
    void testGetLastestVersion_WithNullInttraReference_ShouldPassToDao() {
        when(bookingDao.findLatestVersion(null)).thenReturn(null);

        BookingDetail result = bookingLocator.getLastestVersion(null);

        assertNull(result);
        verify(bookingDao, times(1)).findLatestVersion(null);
    }

    @Test
    void testGetLastestVersion_WithMultipleVersions_ShouldReturnLatest() {
        String inttraReference = "INTTRA123";
        BookingDetail latestDetail = new BookingDetail();
        latestDetail.setBookingId("BK001");
        latestDetail.setSequenceNumber("3");
        when(bookingDao.findLatestVersion(inttraReference)).thenReturn(latestDetail);

        BookingDetail result = bookingLocator.getLastestVersion(inttraReference);

        assertNotNull(result);
        assertEquals("3", result.getSequenceNumber());
        verify(bookingDao, times(1)).findLatestVersion(inttraReference);
    }

    @Test
    void testConstructor_WithBookingDao_ShouldInitialize() {
        BookingLocator locator = new BookingLocator(bookingDao);
        
        assertNotNull(locator);
    }
}
