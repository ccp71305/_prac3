package com.inttra.mercury.cam.bookingnotice.service;

import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.cam.allocation.model.Allocation;
import com.inttra.mercury.cam.allocation.service.AllocationSearchCriteria;
import com.inttra.mercury.cam.allocation.service.AllocationService;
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
import java.util.Map;
import java.util.Optional;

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
    private BookingNoticeMatcherHelper bookingNoticeMatcherHelper;

    @Mock
    private InttraPrincipal inttraPrincipal;

    @Mock
    private AllocationService allocationService;

    @Mock
    private AllocationSearchCriteria allocationSearchCriteria;

    private BookingNotice externalConfirmBNWithCarrierBNFFRef;
    private BookingNotice inttraConfirmWithCarrierBN;
    private BookingNotice externalConfirmWithCarrierBN;

    @Mock
    private AllocationCriteriaBuilder allocationMatchingHelper;

    private Allocation allocation;
    private BookingNotice externalRequestBookingNotice;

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

        inttraConfirmWithCarrierBN = BookingNotice.builder()
                .createdDateTimeUTC(LocalDateTime.now())
                .source("Inttra")
                .inttraReference("INTTRAREF")
                .references(Arrays.asList(new Reference("CarrierBookingNumber", "99999")))
                .state("Confirm")
                .build();

        externalConfirmWithCarrierBN = BookingNotice.builder()
                .createdDateTimeUTC(LocalDateTime.now())
                .source("External")
                .freightForwarderReference("FFREF")
                .references(Arrays.asList(new Reference("CarrierBookingNumber", "99999"),
                        new Reference("FFReferenceNumber", "FFREF")))
                .state("Confirm")
                .build();
        allocation = new Allocation();
        allocation.setAllocationId("ALLOCATION_ID");
        allocation.setFFReferenceNumber("sa");

        externalRequestBookingNotice = BookingNotice.builder()
                .createdDateTimeUTC(LocalDateTime.now())
                .source("External")
                .references(Arrays.asList(new Reference("FFReferenceNumber", "FFREF")))
                .state("Request")
                .build();

    }


    @Test
    public void shouldMatchCarrierBookingNumberAndFindINTTRARef() throws UnableToMatchAllocationException {
        //given
        given(bookingNoticeDao.getBookingNoticesByCarrierBookingNumber(any())).willReturn(Arrays.asList(inttraConfirmWithCarrierBN));

        //when
        String inttraRef = bookingNoticeMatcherHelper
                .findInttraRefFromCarrierBookingNumber(Arrays.asList(externalConfirmBNWithCarrierBNFFRef));

        //then
        assertThat(inttraRef).isEqualTo("INTTRAREF");
    }


    @Test
    public void invokeUpdateAllocationForConfirmedBooking() {
        //given
        BookingAllocation bookingAllocation = new BookingAllocation(1, BookingAllocationStateType.Confirmed);

        //when
        bookingNoticeMatcherHelper.updateAllocations(null, "12345", "99999", bookingAllocation, null);

        //then
        verify(allocationMatchingService).persist(any(), any(), any(String.class), any(String.class), anyDouble());
    }

    @Test
    public void invokeUpdateAllocationForTerminatingBKStates() {
        //given
        BookingAllocation bookingAllocation = new BookingAllocation(1, BookingAllocationStateType.Terminated);

        //when
        bookingNoticeMatcherHelper.updateAllocations(null, "12345", "99999", bookingAllocation, null);

        //then
        verify(allocationMatchingService).persist(any(), any(), any(String.class), any(String.class), anyDouble());
    }

    @Test
    public void shouldGetInttraRefUsingCarrierBookingNumberMapping() throws UnableToMatchAllocationException {
        //given
        given(bookingNoticeDao.getBookingNoticesByFreightForwarderRef(any())).willReturn(Arrays.asList(externalConfirmWithCarrierBN));
        given(bookingNoticeDao.getBookingNoticesByCarrierBookingNumber(any())).willReturn(Arrays.asList(inttraConfirmWithCarrierBN));

        //when
        Optional<String> inttraRef = bookingNoticeMatcherHelper.getInttraRefFromFFRefUsingCarrierBN("FFREF");

        //then
        assertThat(inttraRef.get()).isEqualTo("INTTRAREF");
    }

    @Test
    public void shouldNotGetInttraRefUsingCarrierBookingNumberMapping() throws UnableToMatchAllocationException {
        //given
        given(bookingNoticeDao.getBookingNoticesByFreightForwarderRef(any())).willReturn(Arrays.asList(externalConfirmWithCarrierBN));
        //given(bookingNoticeDao.getBookingNoticesByCarrierBookingNumber(any())).willReturn(Arrays.asList(inttraConfirmWithCarrierBN));

        //when
        Optional<String> inttraRef = bookingNoticeMatcherHelper.getInttraRefFromFFRefUsingCarrierBN("FFREF");

        //then
        assertThat(inttraRef.isPresent()).isFalse();
    }

    @Test
    public void shouldGetFFRefUsingCarrierBookingNumberMapping() throws UnableToMatchAllocationException {
        //given
        given(bookingNoticeDao.getBookingNoticesByINTTRARef(any())).willReturn(Arrays.asList(inttraConfirmWithCarrierBN));
        given(bookingNoticeDao.getBookingNoticesByCarrierBookingNumber(any())).willReturn(Arrays.asList(externalConfirmWithCarrierBN));

        //when
        Optional<String> ffRef = bookingNoticeMatcherHelper.getFFRefFromInttraRefUsingCarrierBN("INTTRAREF", new HashMap<>());

        //then
        assertThat(ffRef.get()).isEqualTo("FFREF");
    }

    @Test
    public void shouldNotGetFFRefUsingCarrierBookingNumberMapping() throws UnableToMatchAllocationException {
        //given
        given(bookingNoticeDao.getBookingNoticesByINTTRARef(any())).willReturn(Arrays.asList(inttraConfirmWithCarrierBN));

        //when
        Optional<String> ffRef = bookingNoticeMatcherHelper.getFFRefFromInttraRefUsingCarrierBN("INTTRAREF", new HashMap<>());

        //then
        assertThat(ffRef.isPresent()).isFalse();
    }


    @Test
    public void shouldNotMatchRequestParamsWithAllocations() throws UnableToMatchAllocationException {

        //when
        Map<String, Allocation> map = bookingNoticeMatcherHelper
                .matchAllocations(inttraPrincipal, Arrays.asList(externalRequestBookingNotice));

        //then
        assertThat(map.size()).isEqualTo(0);
    }

    @Test
    public void shouldIgnoreDuplicateRequest() {
        //given
        BookingNotice bookingNotice = new BookingNotice();
        bookingNotice.setAllocationId("1");
        given(bookingNoticeDao.getBookingNoticesByFreightForwarderRef(any())).willReturn(Arrays.asList(bookingNotice));

        //when
        Map<String, Allocation> map = bookingNoticeMatcherHelper.matchAllocations(inttraPrincipal, Arrays.asList(externalRequestBookingNotice));

        //then
        assertThat(map.keySet().size()).isEqualTo(0);
    }

    @Test
    public void shouldMatchRequestWithAllocation() {
        //given
        given(allocationMatchingService.matchAllocationsWithBookingNoticeRequest(any())).willReturn(allocation);
        given(allocationMatchingService.persist(any(), any())).willReturn(allocation);
        BookingNotice bookingNotice = new BookingNotice();
        bookingNotice.setAllocationId(null);
        given(bookingNoticeDao.getBookingNoticesByFreightForwarderRef(any())).willReturn(Arrays.asList(bookingNotice));

        //when
        Map<String, Allocation> map = bookingNoticeMatcherHelper.matchAllocations(inttraPrincipal, Arrays.asList(externalRequestBookingNotice));

        //then
        assertThat(map.keySet().size()).isEqualTo(1);
    }

}
