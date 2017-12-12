package com.inttra.mercury.cam.bookingnotice.service;

import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.cam.bookingnotice.model.BookingNotice;
import com.inttra.mercury.cam.bookingnotice.model.Reference;
import com.inttra.mercury.cam.bookingnotice.persistence.BookingNoticeDao;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;

@RunWith(MockitoJUnitRunner.class)
public class BookingNoticeMatcherTest {

    @Mock
    private InttraPrincipal inttraPrincipal;

    @Mock
    private AllocationMatchingService allocationMatchingService;

    @Mock
    private BookingNoticeDao bookingNoticeDao;

    @Mock
    private BookingAllocationService bookingAllocationService;

    @Mock
    private BookingNoticeMatcherHelper bookingNoticeMatcherHelper;

    @InjectMocks
    private BookingNoticeMatcher bookingNoticeMatcher;

    @Test
    public void shouldMatchForNewAllocationMappings() {
        //given
        BookingNotice externalRequestBookingNotice = BookingNotice.builder()
                .createdDateTimeUTC(LocalDateTime.now())
                .source("External")
                .references(Arrays.asList(new Reference("FFReferenceNumber", "FFREF")))
                .state("Request")
                .build();
        List<BookingNotice> bookingNotices = Arrays.asList(externalRequestBookingNotice);

        //when
        bookingNoticeMatcher.matchAllocations(inttraPrincipal, bookingNotices);

        //then
        verify(bookingNoticeMatcherHelper).matchAllocations(any(), any(List.class));
    }
}
