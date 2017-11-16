package com.inttra.mercury.cam.bookingnotice.service;

import com.google.common.collect.ImmutableList;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.cam.bookingnotice.model.BookingNotice;
import com.inttra.mercury.cam.bookingnotice.model.BookingNoticeError;
import com.inttra.mercury.cam.bookingnotice.persistence.BookingNoticeDao;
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
    private InttraPrincipal inttraPrincipal;

    @Mock
    private BookingNoticeValidator bookingNoticeValidator;

    @Mock
    private BookingNoticeMatcher bookingNoticeMatcher;

    @Mock
    private BookingNoticeDao bookingNoticeDao;

    @InjectMocks
    private BookingNoticeService bookingNoticeService;

    @Test
    public void shouldInvokePersistenceWriterAndReturnValidTrackingId() {
        //given
        List<BookingNotice> bookingNotices = Stream.of(BookingNotice.builder().build()).collect(Collectors.toList());

        //when
        String response = bookingNoticeService.submitBookingNotices(inttraPrincipal, bookingNotices);

        //then
        assertThat(response).hasSize(36);
        verify(bookingNoticeDao).saveAll(any());
    }

    @Test
    public void shouldInvokeMatcher() {
        //given
        List<BookingNotice> bookingNotices = Stream.of(BookingNotice.builder().build()).collect(Collectors.toList());

        //when
        String response = bookingNoticeService.submitBookingNotices(inttraPrincipal, bookingNotices);

        //then
        verify(bookingNoticeMatcher).matchAllocations(any(), any());
    }


    @Test
    public void shouldThrowValidationException() {
        //given
        BookingNoticeError error = new BookingNoticeError();
        given(bookingNoticeValidator.validate(any())).willReturn(ImmutableList.of(error));
        List<BookingNotice> bookingNotices = ImmutableList.of(BookingNotice.builder().build());

        //when
        assertThatThrownBy(() -> bookingNoticeService.submitBookingNotices(
                any(),
                bookingNotices))
                .isExactlyInstanceOf(ValidationException.class);

        //then
        verifyZeroInteractions(bookingNoticeDao);
    }

    @Test
    public void shouldInvokeBookingNoticeDaoWithFreightForwardReference() {
        // when
        bookingNoticeService.getBookingNoticesByFreightForwarderRef("test");

        // then
        verify(bookingNoticeDao).getBookingNoticesByFreightForwarderRef(any(String.class));
    }

}
