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
import java.util.Map;
import java.util.Optional;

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
    private BookingNotice externalRequestBookingNotice;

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
    }

    @Test
    public void shouldMatchRequestParamsWithAllocations() throws UnableToMatchAllocationException {
        //given
        given(allocationMatchingHelper.prepareAllocationSearchCriteria(any(BookingNotice.class))).willReturn(allocationSearchCriteria);
        given(allocationService.findAllocations(any(), any(AllocationSearchCriteria.class))).willReturn(Arrays.asList(allocation));

        //when
        Map<String, Allocation> map = allocationMatchingService
                .matchAllocations(inttraPrincipal, Arrays.asList(externalRequestBookingNotice));

        //then
        assertThat(map.keySet().stream().findFirst().get()).isEqualTo("FFREF");
        assertThat(map.entrySet().stream().findFirst().get().getValue().getAllocationId()).isEqualTo("ALLOCATION_ID");
    }


    @Test
    public void shouldNotMatchRequestParamsWithAllocations() throws UnableToMatchAllocationException {
        //given
        given(allocationMatchingHelper.prepareAllocationSearchCriteria(any(BookingNotice.class))).willReturn(allocationSearchCriteria);
        given(allocationService.findAllocations(any(), any(AllocationSearchCriteria.class))).willReturn(new ArrayList<>());

        //when
        Map<String, Allocation> map = allocationMatchingService
                .matchAllocations(inttraPrincipal, Arrays.asList(externalRequestBookingNotice));

        //then
        assertThat(map.size()).isEqualTo(0);
    }

    @Test
    public void shouldMatchFreightForwarderRefWithAllocations() throws UnableToMatchAllocationException {
        //given
        given(allocationService.findAllocations(any(InttraPrincipal.class), any())).willReturn(Optional.of(allocation));

        //when
        Allocation allocation = allocationMatchingService.matchAllocation(inttraPrincipal, "FFREF");

        //then
        assertThat(allocation.getAllocationId()).isEqualTo("ALLOCATION_ID");
    }

}
