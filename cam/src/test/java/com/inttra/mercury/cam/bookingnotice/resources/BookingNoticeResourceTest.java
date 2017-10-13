package com.inttra.mercury.cam.bookingnotice.resources;

import com.inttra.mercury.cam.bookingnotice.model.BookingNotice;
import com.inttra.mercury.cam.bookingnotice.service.BookingNoticeService;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import javax.ws.rs.core.SecurityContext;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;

@RunWith(MockitoJUnitRunner.class)
public class BookingNoticeResourceTest {

    @Mock
    private BookingNoticeService bookingNoticeService;

    @Mock
    private SecurityContext securityContext;

    @InjectMocks
    private BookingNoticeResource bookingNoticeResource;

    @Test
    public void shouldInvokeBookingNoticeService() throws Exception {
        //given
        List<BookingNotice> bookingNotices = Stream.of(BookingNotice.builder().build()).collect(Collectors.toList());

        //when
        bookingNoticeResource.submitBookings(securityContext, bookingNotices);

        //then
        verify(bookingNoticeService).submitBookings(any(), any());

    }
}
