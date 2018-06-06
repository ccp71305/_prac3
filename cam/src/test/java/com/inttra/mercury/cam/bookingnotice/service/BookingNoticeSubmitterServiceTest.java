package com.inttra.mercury.cam.bookingnotice.service;

import com.google.common.collect.ImmutableList;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.cam.bookingnotice.model.BookingNotice;
import com.inttra.mercury.cam.bookingnotice.model.BookingNoticeError;
import com.inttra.mercury.cam.bookingnotice.persistence.BookingNoticeDao;
import com.inttra.mercury.cam.core.model.Audit;
import com.inttra.mercury.cam.core.service.AuditService;
import com.inttra.mercury.cam.core.tenant.TenantContext;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static java.util.Collections.singletonList;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyZeroInteractions;

@RunWith(MockitoJUnitRunner.class)
public class BookingNoticeSubmitterServiceTest {

    private TenantContext tenantContext = TenantContext.builder().build();

    @Mock
    private BookingNoticeValidator bookingNoticeValidator;

    @Mock
    private BookingNoticeMatcher bookingNoticeMatcher;

    @Mock
    private BookingNoticeDao bookingNoticeDao;

    @Mock
    private BookingNoticeStore bookingNoticeStore;

    private BookingNoticeSubmitterService bookingNoticeService;

    @Before
    public void setUp() {
        bookingNoticeService = new BookingNoticeSubmitterService(bookingNoticeValidator, bookingNoticeMatcher, bookingNoticeStore, Runnable::run);
    }

    @Test
    public void shouldInvokePersistenceWriterAndReturnValidTrackingId() {
        //given
        List<BookingNotice> bookingNotices = Stream.of(BookingNotice.builder().build()).collect(Collectors.toList());

        //when
        String response = bookingNoticeService.submitBookingNoticesAsync(tenantContext, bookingNotices);

        //then
        assertThat(response).hasSize(36);
        verify(bookingNoticeDao).saveAll(any());
    }

    @Test
    public void shouldInvokeMatcher() {
        //given
        List<BookingNotice> bookingNotices = Stream.of(BookingNotice.builder().build()).collect(Collectors.toList());

        //when
        String response = bookingNoticeService.submitBookingNoticesAsync(tenantContext, bookingNotices);

        //then
        verify(bookingNoticeMatcher).match(any(), any());
    }


    @Test
    public void shouldThrowValidationException() {
        //given
        BookingNoticeError error = new BookingNoticeError();
        given(bookingNoticeValidator.validate(any())).willReturn(ImmutableList.of(error));
        List<BookingNotice> bookingNotices = ImmutableList.of(BookingNotice.builder().build());

        //when
        assertThatThrownBy(() -> bookingNoticeService.submitBookingNoticesAsync(
                any(),
                bookingNotices))
                .isExactlyInstanceOf(ValidationException.class);

        //then
        verifyZeroInteractions(bookingNoticeDao);
    }

}
