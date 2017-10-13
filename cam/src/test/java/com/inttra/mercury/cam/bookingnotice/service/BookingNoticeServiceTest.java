package com.inttra.mercury.cam.bookingnotice.service;

import com.inttra.mercury.cam.bookingnotice.model.BookingNotice;
import com.inttra.mercury.cam.bookingnotice.model.BookingNoticeSubmitResponse;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;

@RunWith(MockitoJUnitRunner.class)
public class BookingNoticeServiceTest {

    @InjectMocks
    private BookingNoticeService bookingNoticeService;

    @Test
    public void shouldReturnValidTrackingId() {
        //given
        List<BookingNotice> bookingNotices = Stream.of(BookingNotice.builder().build()).collect(Collectors.toList());

        //when
        BookingNoticeSubmitResponse response = bookingNoticeService.submitBookings(bookingNotices, null);

        //then
        assertThat(response.getTrackingId()).hasSize(36);
    }
}
