package com.inttra.mercury.cam.bookingnotice.service;

import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.cam.allocation.model.Allocation;
import com.inttra.mercury.cam.bookingnotice.model.BookingNotice;
import com.inttra.mercury.cam.bookingnotice.model.Reference;
import com.inttra.mercury.cam.bookingnotice.persistence.BookingNoticeDao;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static java.util.stream.Collectors.toMap;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.BDDMockito.given;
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
    private AllocationMatcher bookingNoticeMatcherHelper;

    @InjectMocks
    private BookingNoticeMatcher bookingNoticeMatcher;

    @Before
    public void setUp() {
        given(bookingNoticeMatcherHelper.matchAllocations(anyList())).willAnswer(invocation -> {
            List<BookingNotice> bookingNotices = invocation.getArgument(0);
            return bookingNotices.stream().collect(
                    toMap(
                            BookingNotice::getFreightForwarderReference,
                            bookingNotice -> Optional.of(new Allocation())
                    ));
        });
    }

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
        bookingNoticeMatcher.match(inttraPrincipal, bookingNotices);

        //then
        verify(bookingNoticeMatcherHelper).matchAllocations(any(List.class));
    }
}
