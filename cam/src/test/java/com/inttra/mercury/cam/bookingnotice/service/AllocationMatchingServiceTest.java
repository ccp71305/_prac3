package com.inttra.mercury.cam.bookingnotice.service;

import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.cam.allocation.model.Allocation;
import com.inttra.mercury.cam.allocation.service.AllocationSearchCriteria;
import com.inttra.mercury.cam.allocation.service.AllocationService;
import com.inttra.mercury.cam.bookingnotice.model.BookingNotice;
import com.inttra.mercury.cam.bookingnotice.model.Reference;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;

@RunWith(MockitoJUnitRunner.class)
public class AllocationMatchingServiceTest {
    @Mock
    private InttraPrincipal inttraPrincipal;

    @Mock
    private AllocationSearchCriteria allocationSearchCriteria;

    @Mock
    private AllocationService allocationService;
    @Mock
    private AllocationCriteriaBuilder allocationMatchingHelper;

    @InjectMocks
    private AllocationMatchingService allocationMatchingService;

    private Allocation allocation;
    private List<Allocation> allocations;
    private BookingNotice externalRequestBookingNotice;
    private BookingNotice externalConfirmBookingNoticeWithFFRef;

    @Before
    public void setUp() throws Exception {
        allocation = new Allocation();
        allocation.setAllocationId("ALLOCATION_ID");
        allocations = Arrays.asList(allocation);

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
    }

    @Test
    public void shouldMatchRequestParamsWithAllocations() throws UnableToMatchAllocationException {
        //given
        given(allocationMatchingHelper.prepareAllocationSearchCriteria(any(BookingNotice.class))).willReturn(allocationSearchCriteria);
        given(allocationService.findAllocations(any(AllocationSearchCriteria.class))).willReturn(allocations);

        //when
        Map<BookingNoticeIdentifiers, Allocation> map = allocationMatchingService
                .matchAllocations(inttraPrincipal, Arrays.asList(externalRequestBookingNotice));

        //then
        assertThat(map.keySet().stream().findFirst().get().getFfReferenceNumber()).isEqualTo("FFREF");
        assertThat(map.entrySet().stream().findFirst().get().getValue().getAllocationId()).isEqualTo("ALLOCATION_ID");
    }


    @Test
    public void shouldNotMatchRequestParamsWithAllocations() throws UnableToMatchAllocationException {
        //given
        given(allocationMatchingHelper.prepareAllocationSearchCriteria(any(BookingNotice.class))).willReturn(allocationSearchCriteria);
        given(allocationService.findAllocations(any(AllocationSearchCriteria.class))).willReturn(new ArrayList<>());

        //when
        Map<BookingNoticeIdentifiers, Allocation> map = allocationMatchingService
                .matchAllocations(inttraPrincipal, Arrays.asList(externalRequestBookingNotice));

        //then
        assertThat(map.size()).isEqualTo(0);
    }


    @Test
    public void shouldMatchFreightForwarderRefWithAllocations() throws UnableToMatchAllocationException {
        //given
        BookingNoticeIdentifiers bkIdentifier = new BookingNoticeIdentifiers("FFREF", null);
        Set<BookingNoticeIdentifiers> set = Stream.of(bkIdentifier).collect(Collectors.toSet());
        given(allocationService.findAllocations(any(String.class))).willReturn(Optional.of(allocation));

        //when
        Map<BookingNoticeIdentifiers, Allocation> map = allocationMatchingService.matchAllocations(set);

        //then
        Allocation result = map.get(bkIdentifier);
        assertThat(result.getAllocationId()).isEqualTo("ALLOCATION_ID");
    }


}
