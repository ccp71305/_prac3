package com.inttra.mercury.bkfeed.service;

import com.inttra.mercury.bkfeed.dao.BookingDao;
import com.inttra.mercury.booking.model.BookingDetail;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class BookingPersistanceServiceTest {

    @Mock
    private BookingDao bookingDao;

    private BookingPersistanceService bookingPersistanceService;

    @BeforeEach
    public void setUp() {
        bookingPersistanceService = new BookingPersistanceService(bookingDao);
    }

    @Test
    public void testSave_WithValidBookingDetail_CallsDaoSave() {
        // Arrange
        BookingDetail bookingDetail = mock(BookingDetail.class);

        // Act
        bookingPersistanceService.save(bookingDetail);

        // Assert
        verify(bookingDao, times(1)).save(bookingDetail);
    }

    @Test
    public void testSave_WithNullBookingDetail_CallsDaoSave() {
        // Arrange
        BookingDetail bookingDetail = null;

        // Act
        bookingPersistanceService.save(bookingDetail);

        // Assert
        verify(bookingDao, times(1)).save((BookingDetail) null);
    }

    @Test
    public void testSave_MultipleCalls_CallsDaoMultipleTimes() {
        // Arrange
        BookingDetail bookingDetail1 = mock(BookingDetail.class);
        BookingDetail bookingDetail2 = mock(BookingDetail.class);

        // Act
        bookingPersistanceService.save(bookingDetail1);
        bookingPersistanceService.save(bookingDetail2);

        // Assert
        verify(bookingDao, times(1)).save(bookingDetail1);
        verify(bookingDao, times(1)).save(bookingDetail2);
    }
}
