package com.inttra.mercury.visibility.common.booking;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class BookingServiceImplTest {

    @Mock
    BookingDao dao;

    @Test
    void getBookingByInttraRef() {
        BookingServiceImpl service = new BookingServiceImpl(dao);
        doReturn(Optional.empty()).when(dao).findBookingByInttraReference(anyString());
        assertThat(service.getBookingByInttraRef("123")).isEmpty();
        verify(dao).findBookingByInttraReference("123");
    }
}