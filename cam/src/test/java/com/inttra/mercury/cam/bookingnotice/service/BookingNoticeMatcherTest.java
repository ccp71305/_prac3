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
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyDouble;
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

    @InjectMocks
    private BookingNoticeMatcher BookingNoticeMatcher;

    private Allocation allocation;
    private BookingNotice externalRequestBookingNotice;
    private BookingNotice externalConfirmBookingNoticeWithFFRef;
    private BookingNotice externalConfirmBNWithCarrierBNFFRef;
    private BookingNotice inttraConfirmBNWithCarrierBNInttraRef;


    @Before
    public void setUp() throws Exception {
        allocation = new Allocation();
        allocation.setAllocationId("ALLOCATION_ID");

        externalRequestBookingNotice = BookingNotice.builder()
                .createdDateTimeUTC(LocalDateTime.now())
                .source("External")
                .references(Arrays.asList(new Reference("FFReferenceNumber", "FFREF")))
                .state("Request")
                .build();

        externalConfirmBookingNoticeWithFFRef = BookingNotice.builder()
                .createdDateTimeUTC(LocalDateTime.now())
                .source("External")
                .references(Arrays.asList(new Reference("FFReferenceNumber", "FFREF")))
                .state("Confirm")
                .build();

        externalConfirmBNWithCarrierBNFFRef = BookingNotice.builder()
                .createdDateTimeUTC(LocalDateTime.now())
                .source("External")
                .freightForwarderReference("FFREF")
                .references(Arrays.asList(new Reference("CarrierBookingNumber", "99999"),
                        new Reference("FFReferenceNumber", "FFREF")))
                .state("Confirm")
                .build();

        inttraConfirmBNWithCarrierBNInttraRef = BookingNotice.builder()
                .createdDateTimeUTC(LocalDateTime.now())
                .source("External")
                .inttraReference("INTTRAREF")
                .references(Arrays.asList(new Reference("CarrierBookingNumber", "99999")))
                .state("Confirm")
                .build();

    }

    @Test
    public void shouldMatchRequestParamsWithAllocations() throws UnableToMatchAllocationException {
        //given
        given(allocationMatchingService.matchAllocation(any(BookingNotice.class))).willReturn(allocation);

        //when
        Map<BookingNoticeIdentifiers, Allocation> map = BookingNoticeMatcher
                .matchAllRequestParamsWithAllocations(inttraPrincipal, Arrays.asList(externalRequestBookingNotice));

        //then
        assertThat(map.keySet().stream().findFirst().get().getFfReferenceNumber()).isEqualTo("FFREF");
        assertThat(map.entrySet().stream().findFirst().get().getValue().getAllocationId()).isEqualTo("ALLOCATION_ID");
    }

    @Test
    public void shouldNotMatchRequestParamsWithAllocations() throws UnableToMatchAllocationException {
        //given
        given(allocationMatchingService.matchAllocation(any(BookingNotice.class)))
                .willThrow(new UnableToMatchAllocationException(""));

        //when
        Map<BookingNoticeIdentifiers, Allocation> map = BookingNoticeMatcher
                .matchAllRequestParamsWithAllocations(inttraPrincipal, Arrays.asList(externalRequestBookingNotice));

        //then
        assertThat(map.size()).isEqualTo(0);
    }

    @Test
    public void shouldMatchFreightForwarderRefWithAllocations() throws UnableToMatchAllocationException {
        //given
        given(allocationMatchingService.matchAllocation(any(String.class))).willReturn(allocation);
        Map<BookingNoticeIdentifiers, List<BookingNotice>> groupFFRefMap = new HashMap<>();
        BookingNoticeIdentifiers bkIdentifier = new BookingNoticeIdentifiers("FFREF", null);
        groupFFRefMap.put(bkIdentifier, Arrays.asList(externalConfirmBookingNoticeWithFFRef));
        Map<BookingNoticeIdentifiers, Allocation> identifierToAllocationMap = new HashMap<>();

        //when
        Map<BookingNoticeIdentifiers, Allocation> map = BookingNoticeMatcher.matchAllocationsWithIdentifiers(groupFFRefMap, identifierToAllocationMap);

        //then
        Allocation result = map.get(bkIdentifier);
        assertThat(result.getAllocationId()).isEqualTo("ALLOCATION_ID");
    }

    @Test
    public void shouldNotMatchFreightForwarderRefWithAllocations() throws UnableToMatchAllocationException {
        //given
        given(allocationMatchingService.matchAllocation(any(String.class))).willThrow(new UnableToMatchAllocationException(""));
        Map<BookingNoticeIdentifiers, List<BookingNotice>> groupFFRefMap = new HashMap<>();
        BookingNoticeIdentifiers bkIdentifier = new BookingNoticeIdentifiers("FFREF", null);
        groupFFRefMap.put(bkIdentifier, Arrays.asList(externalConfirmBookingNoticeWithFFRef));
        Map<BookingNoticeIdentifiers, Allocation> identifierToAllocationMap = new HashMap<>();

        //when
        Map<BookingNoticeIdentifiers, Allocation> map = BookingNoticeMatcher.matchAllocationsWithIdentifiers(groupFFRefMap, identifierToAllocationMap);

        //then
        assertThat(map.size()).isEqualTo(0);
    }

    @Test
    public void shouldMatchCarrierBookingNumberAndFindINTTRARef() throws UnableToMatchAllocationException {
        //given
        given(bookingNoticeDao.getBookingNoticesByCarrierBookingNumber(any())).willReturn(Arrays.asList(inttraConfirmBNWithCarrierBNInttraRef));

        //when
        BookingNoticeIdentifiers bkIdentifier = new BookingNoticeIdentifiers("FFREF", null);
        BookingNoticeMatcher.enrichIdentifiersWithCarrierBookingNumberMapping(bkIdentifier, Arrays.asList(externalConfirmBNWithCarrierBNFFRef));

        //then
        assertThat(bkIdentifier.getInttraReferenceNumber()).isEqualTo("INTTRAREF");
    }

    @Test
    public void shouldMatchCarrierBookingNumberAndFindFFRef() throws UnableToMatchAllocationException {
        //given
        given(bookingNoticeDao.getBookingNoticesByCarrierBookingNumber(any())).willReturn(Arrays.asList(externalConfirmBNWithCarrierBNFFRef));

        //when
        BookingNoticeIdentifiers bkIdentifier = new BookingNoticeIdentifiers(null, "INTTRAREF");
        BookingNoticeMatcher.enrichIdentifiersWithCarrierBookingNumberMapping(bkIdentifier, Arrays.asList(inttraConfirmBNWithCarrierBNInttraRef));

        //then
        assertThat(bkIdentifier.getFfReferenceNumber()).isEqualTo("FFREF");
    }

    @Test
    public void invokeUpdateAllocationForConfirmedBooking() {
        //given
        BookingAllocation bookingAllocation = new BookingAllocation(1, BookingAllocationStateType.Confirmed);
        BookingNoticeIdentifiers bkIdentifier = new BookingNoticeIdentifiers("12345", "99999");

        //when
        BookingNoticeMatcher.updateAllocationsAndContracts(null, bkIdentifier, bookingAllocation, null);

        //then
        verify(allocationMatchingService).persist(any(), any(), any(String.class), any(String.class), anyDouble());
    }

    @Test
    public void invokeUpdateAllocationForTerminatingBKStates() {
        //given
        BookingAllocation bookingAllocation = new BookingAllocation(1, BookingAllocationStateType.Terminated);
        BookingNoticeIdentifiers bkIdentifier = new BookingNoticeIdentifiers("12345", "99999");

        //when
        BookingNoticeMatcher.updateAllocationsAndContracts(null, bkIdentifier, bookingAllocation, null);

        //then
        verify(allocationMatchingService).persist(any(), any(), any(String.class), any(String.class), anyDouble());
    }

}
