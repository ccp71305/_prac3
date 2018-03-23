package com.inttra.mercury.cam.bookingnotice.service;

import com.google.common.collect.ImmutableList;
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
import java.util.Arrays;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;

@RunWith(MockitoJUnitRunner.class)
public class AllocationMatchingServiceTest {
    public static final String ALLOCATION_ID1 = "96dacaee-316f-4e78-bf70-ca99290b0272";
    public static final String ALLOCATION_ID2 = "3f88ce51-ce7a-496d-9eea-182c015b33cd";
    public static final String FFREF = "C701031169";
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

    private BookingNotice externalRequestBookingNotice;

    @Before
    public void setUp() throws Exception {
        externalRequestBookingNotice = BookingNotice.builder()
                .createdDateTimeUTC(LocalDateTime.now())
                .source("External")
                .references(Arrays.asList(new Reference("FFReferenceNumber", FFREF)))
                .state("Request")
                .build();
    }

    @Test
    public void shouldMatchFreightForwarderRefWithAllocations() throws UnableToMatchAllocationException {
        //given
        Allocation allocation = createAllocation(ALLOCATION_ID1, 100);
        given(allocationService.findAllocations(any(InttraPrincipal.class), any()))
                .willReturn(Optional.of(allocation));

        //when
        Allocation matchedAllocation = allocationMatchingService.matchAllocation(inttraPrincipal, FFREF);

        //then
        assertThat(matchedAllocation.getAllocationId()).isEqualTo(ALLOCATION_ID1);
    }

    @Test
    public void shouldMatchWithEqualTeu() throws UnableToMatchAllocationException {
        //given
        Allocation allocation = createAllocation(ALLOCATION_ID1, 1000);
        given(allocationSearchCriteria.getTeuQuantity()).willReturn(1000);
        given(allocationService.findAllocations(eq(FFREF), eq(allocationSearchCriteria)))
                .willReturn(ImmutableList.of(allocation));
        given(allocationMatchingHelper.prepareAllocationSearchCriteria(externalRequestBookingNotice))
                .willReturn(allocationSearchCriteria);

        //when
        Allocation matchedAllocation = allocationMatchingService.matchAllocation(externalRequestBookingNotice);

        //then
        assertThat(matchedAllocation.getAllocationId()).isEqualTo(ALLOCATION_ID1);
    }

    @Test
    public void shouldMatchWithLowerTeu() throws UnableToMatchAllocationException {
        //given
        Allocation allocation = createAllocation(ALLOCATION_ID1, 1000);
        given(allocationSearchCriteria.getTeuQuantity()).willReturn(500);
        given(allocationService.findAllocations(eq(FFREF), eq(allocationSearchCriteria)))
                .willReturn(ImmutableList.of(allocation));
        given(allocationMatchingHelper.prepareAllocationSearchCriteria(externalRequestBookingNotice))
                .willReturn(allocationSearchCriteria);

        //when
        Allocation matchedAllocation = allocationMatchingService.matchAllocation(externalRequestBookingNotice);

        //then
        assertThat(matchedAllocation.getAllocationId()).isEqualTo(ALLOCATION_ID1);
    }


    @Test
    public void shouldMatchForOverbooking() throws UnableToMatchAllocationException {
        //given
        Allocation allocation = createAllocation(ALLOCATION_ID1, 1000);
        given(allocationSearchCriteria.getTeuQuantity()).willReturn(2000);
        given(allocationService.findAllocations(eq(FFREF), eq(allocationSearchCriteria)))
                .willReturn(ImmutableList.of(allocation));
        given(allocationMatchingHelper.prepareAllocationSearchCriteria(externalRequestBookingNotice))
                .willReturn(allocationSearchCriteria);

        //when
        Allocation matchedAllocation = allocationMatchingService.matchAllocation(externalRequestBookingNotice);

        //then
        assertThat(matchedAllocation.getAllocationId()).isEqualTo(ALLOCATION_ID1);
    }

    @Test
    public void shouldMatchWithMinimalOverbooking() throws UnableToMatchAllocationException {
        //given
        Allocation allocation1 = createAllocation(ALLOCATION_ID2, 700);
        Allocation allocation2 = createAllocation(ALLOCATION_ID2, 500);
        given(allocationSearchCriteria.getTeuQuantity()).willReturn(1000);
        given(allocationService.findAllocations(eq(FFREF), eq(allocationSearchCriteria)))
                .willReturn(ImmutableList.of(allocation1, allocation2));
        given(allocationMatchingHelper.prepareAllocationSearchCriteria(externalRequestBookingNotice))
                .willReturn(allocationSearchCriteria);

        //when
        Allocation matchedAllocation = allocationMatchingService.matchAllocation(externalRequestBookingNotice);

        //then
        assertThat(matchedAllocation.getAllocationId()).isEqualTo(ALLOCATION_ID1);
    }

    @Test
    public void shouldMatchWithMaximalBooking() throws UnableToMatchAllocationException {
        //given
        Allocation allocation1 = createAllocation(ALLOCATION_ID1, 700);
        Allocation allocation2 = createAllocation(ALLOCATION_ID2, 500);
        given(allocationSearchCriteria.getTeuQuantity()).willReturn(400);
        given(allocationService.findAllocations(eq(FFREF), eq(allocationSearchCriteria)))
                .willReturn(ImmutableList.of(allocation1, allocation2));
        given(allocationMatchingHelper.prepareAllocationSearchCriteria(externalRequestBookingNotice))
                .willReturn(allocationSearchCriteria);

        //when
        Allocation matchedAllocation = allocationMatchingService.matchAllocation(externalRequestBookingNotice);

        //then
        assertThat(matchedAllocation.getAllocationId()).isEqualTo(ALLOCATION_ID2);
    }

    private Allocation createAllocation(String allocationId, int qty) {
        Allocation allocation = new Allocation();
        allocation.setAllocationId(allocationId);
        allocation.setQuantity(qty);
        return allocation;
    }
}
