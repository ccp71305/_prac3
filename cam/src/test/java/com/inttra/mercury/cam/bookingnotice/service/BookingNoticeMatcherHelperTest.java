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

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyDouble;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verify;

@RunWith(MockitoJUnitRunner.class)
public class BookingNoticeMatcherHelperTest {

    @Mock
    private AllocationMatchingService allocationMatchingService;

    @Mock
    private BookingNoticeDao bookingNoticeDao;

    @InjectMocks
    private BookingNoticeMatcherHelper bookingNoticeMatcherHelperTest;

    private BookingNotice externalConfirmBNWithCarrierBNFFRef;
    private BookingNotice inttraConfirmBNWithCarrierBNInttraRef;


    @Before
    public void setUp() throws Exception {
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
    public void shouldMatchCarrierBookingNumberAndFindINTTRARef() throws UnableToMatchAllocationException {
        //given
        given(bookingNoticeDao.getBookingNoticesByCarrierBookingNumber(any())).willReturn(Arrays.asList(inttraConfirmBNWithCarrierBNInttraRef));

        //when
        BookingNoticeIdentifiers bkIdentifier = new BookingNoticeIdentifiers("FFREF", null);
        bookingNoticeMatcherHelperTest.enrichIdentifiersWithCarrierBookingNumberMapping(bkIdentifier, Arrays.asList(externalConfirmBNWithCarrierBNFFRef));

        //then
        assertThat(bkIdentifier.getInttraReferenceNumber()).isEqualTo("INTTRAREF");
    }

    @Test
    public void shouldMatchCarrierBookingNumberAndFindFFRef() throws UnableToMatchAllocationException {
        //given
        given(bookingNoticeDao.getBookingNoticesByCarrierBookingNumber(any())).willReturn(Arrays.asList(externalConfirmBNWithCarrierBNFFRef));

        //when
        BookingNoticeIdentifiers bkIdentifier = new BookingNoticeIdentifiers(null, "INTTRAREF");
        bookingNoticeMatcherHelperTest.enrichIdentifiersWithCarrierBookingNumberMapping(bkIdentifier, Arrays.asList(inttraConfirmBNWithCarrierBNInttraRef));

        //then
        assertThat(bkIdentifier.getFfReferenceNumber()).isEqualTo("FFREF");
    }

    @Test
    public void invokeUpdateAllocationForConfirmedBooking() {
        //given
        BookingAllocation bookingAllocation = new BookingAllocation(1, BookingAllocationStateType.Confirmed);
        BookingNoticeIdentifiers bkIdentifier = new BookingNoticeIdentifiers("12345", "99999");

        //when
        bookingNoticeMatcherHelperTest.updateAllocationsAndContracts(null, bkIdentifier, bookingAllocation, null);

        //then
        verify(allocationMatchingService).persist(any(), any(), any(String.class), any(String.class), anyDouble());
    }

    @Test
    public void invokeUpdateAllocationForTerminatingBKStates() {
        //given
        BookingAllocation bookingAllocation = new BookingAllocation(1, BookingAllocationStateType.Terminated);
        BookingNoticeIdentifiers bkIdentifier = new BookingNoticeIdentifiers("12345", "99999");

        //when
        bookingNoticeMatcherHelperTest.updateAllocationsAndContracts(null, bkIdentifier, bookingAllocation, null);

        //then
        verify(allocationMatchingService).persist(any(), any(), any(String.class), any(String.class), anyDouble());
    }

}
