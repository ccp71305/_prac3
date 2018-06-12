package com.inttra.mercury.cam.bookingnotice.service;

import com.inttra.mercury.cam.bookingnotice.commands.BookingNoticeValidator;
import com.inttra.mercury.cam.bookingnotice.model.BookingNotice;
import com.inttra.mercury.cam.bookingnotice.persistence.BookingNoticeService;
import com.inttra.mercury.cam.core.tenant.TenantContext;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;

@RunWith(MockitoJUnitRunner.class)
public class BookingNoticeSubmitterServiceTest {

    private TenantContext tenantContext = TenantContext.builder().build();

    @Mock
    private BookingNoticeValidator bookingNoticeValidator;

    @Mock
    private BookingNoticeMatcher bookingNoticeMatcher;

    @Mock
    private BookingNoticeService bookingNoticeDao;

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
        verify(bookingNoticeDao).saveAll(any(), any());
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
}
