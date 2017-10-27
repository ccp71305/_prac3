package com.inttra.mercury.cam.bookingnotice.service;

import com.google.common.collect.ImmutableList;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.cam.bookingnotice.model.BookingNotice;
import com.inttra.mercury.cam.bookingnotice.model.BookingNoticeError;
import com.inttra.mercury.cam.bookingnotice.persistence.BookingNoticeWriter;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyZeroInteractions;

@RunWith(MockitoJUnitRunner.class)
public class BookingNoticeServiceTest {

    @Mock
    private User user;

    @Mock
    private BookingNoticeValidator bookingNoticeValidator;

    @Mock
    private BookingNoticeWriter bookingNoticeWriter;

    @InjectMocks
    private BookingNoticeService bookingNoticeService;

    @Test
    public void shouldInvokeWriterAndReturnValidTrackingId() {
        //given
        List<BookingNotice> bookingNotices = Stream.of(BookingNotice.builder().build()).collect(Collectors.toList());

        //when
        String response = bookingNoticeService.submitBookings(bookingNotices, user);

        //then
        assertThat(response).hasSize(36);
        verify(bookingNoticeWriter).saveAll(any());
    }

    @Test
    public void shouldThrowValidationException() {
        //given
        BookingNoticeError error = new BookingNoticeError();
        given(bookingNoticeValidator.validate(any())).willReturn(ImmutableList.of(error));
        List<BookingNotice> bookingNotices = ImmutableList.of(BookingNotice.builder().build());

        //when
        assertThatThrownBy(() -> bookingNoticeService.submitBookings(
                bookingNotices,
                user))
                .isExactlyInstanceOf(ValidationException.class);

        //then
        verifyZeroInteractions(bookingNoticeWriter);
    }

}
