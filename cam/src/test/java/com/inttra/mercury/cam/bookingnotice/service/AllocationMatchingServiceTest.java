package com.inttra.mercury.cam.bookingnotice.service;

import com.google.common.collect.ImmutableList;
import com.inttra.mercury.cam.allocation.model.Allocation;
import com.inttra.mercury.cam.allocation.service.AllocationSearchCriteria;
import com.inttra.mercury.cam.allocation.service.AllocationService;
import com.inttra.mercury.cam.bookingnotice.model.BookingNotice;
import com.inttra.mercury.cam.bookingnotice.model.Container;
import com.inttra.mercury.cam.bookingnotice.model.Reference;
import com.inttra.mercury.cam.core.model.ContainerType;
import com.inttra.mercury.cam.core.service.external.ContainerTypeServiceClient;
import org.apache.commons.lang.StringUtils;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;

@RunWith(MockitoJUnitRunner.class)
public class AllocationMatchingServiceTest {
    private static final String ALLOCATION_ID1 = "96dacaee-316f-4e78-bf70-ca99290b0272";
    private static final String ALLOCATION_ID2 = "3f88ce51-ce7a-496d-9eea-182c015b33cd";
    private static final String FFREF = "C701031169";
    private static final AllocationSearchCriteria allocationSearchCriteria = AllocationSearchCriteria.builder().build();

    @Mock
    private AllocationService allocationService;

    @Mock
    private AllocationSearchCriteriaBuilder allocationSearchCriteriaBuilder;

    @Mock
    private ContainerTypeServiceClient containerTypeService;

    @InjectMocks
    private AllocationMatchingService allocationMatchingService;

    @Before
    public void setUp() throws Exception {
        given(containerTypeService.getContainerType(any()))
                .willReturn(Optional.of(ContainerType.TEU1));
    }

    @Test
    public void shouldMatchWithEqualTeu() throws UnableToMatchAllocationException {
        //given
        Allocation allocation = createAllocation(ALLOCATION_ID1, 1000);
        given(allocationService.findAllocations(eq(FFREF), eq(allocationSearchCriteria)))
                .willReturn(ImmutableList.of(allocation));
        BookingNotice bookingNotice = createBookingNotice(1000);
        given(allocationSearchCriteriaBuilder.createFromBookingNoticeHeader(bookingNotice))
                .willReturn(allocationSearchCriteria);

        //when
        Allocation matchedAllocation = allocationMatchingService.matchAllocation(bookingNotice);

        //then
        assertThat(matchedAllocation.getAllocationId()).isEqualTo(ALLOCATION_ID1);
    }

    @Test
    public void shouldMatchWithLowerTeu() throws UnableToMatchAllocationException {
        //given
        Allocation allocation = createAllocation(ALLOCATION_ID1, 1000);
        given(allocationService.findAllocations(eq(FFREF), eq(allocationSearchCriteria)))
                .willReturn(ImmutableList.of(allocation));
        BookingNotice bookingNotice = createBookingNotice(500);
        given(allocationSearchCriteriaBuilder.createFromBookingNoticeHeader(bookingNotice))
                .willReturn(allocationSearchCriteria);

        //when
        Allocation matchedAllocation = allocationMatchingService.matchAllocation(bookingNotice);

        //then
        assertThat(matchedAllocation.getAllocationId()).isEqualTo(ALLOCATION_ID1);
    }


    @Test
    public void shouldMatchForOverbooking() throws UnableToMatchAllocationException {
        //given
        Allocation allocation = createAllocation(ALLOCATION_ID1, 1000);
        given(allocationService.findAllocations(eq(FFREF), eq(allocationSearchCriteria)))
                .willReturn(ImmutableList.of(allocation));
        BookingNotice bookingNotice = createBookingNotice(2000);
        given(allocationSearchCriteriaBuilder.createFromBookingNoticeHeader(bookingNotice))
                .willReturn(allocationSearchCriteria);

        //when
        Allocation matchedAllocation = allocationMatchingService.matchAllocation(bookingNotice);

        //then
        assertThat(matchedAllocation.getAllocationId()).isEqualTo(ALLOCATION_ID1);
    }

    @Test
    public void shouldMatchWithMinimalOverbooking() throws UnableToMatchAllocationException {
        //given
        Allocation allocation1 = createAllocation(ALLOCATION_ID1, 700);
        Allocation allocation2 = createAllocation(ALLOCATION_ID2, 500);
        given(allocationService.findAllocations(eq(FFREF), eq(allocationSearchCriteria)))
                .willReturn(ImmutableList.of(allocation1, allocation2));
        BookingNotice bookingNotice = createBookingNotice(1000);
        given(allocationSearchCriteriaBuilder.createFromBookingNoticeHeader(bookingNotice))
                .willReturn(allocationSearchCriteria);

        //when
        Allocation matchedAllocation = allocationMatchingService.matchAllocation(bookingNotice);

        //then
        assertThat(matchedAllocation.getAllocationId()).isEqualTo(ALLOCATION_ID1);
    }

    @Test
    public void shouldMatchWithMaximalBooking() throws UnableToMatchAllocationException {
        //given
        Allocation allocation1 = createAllocation(ALLOCATION_ID1, 700);
        Allocation allocation2 = createAllocation(ALLOCATION_ID2, 500);
        given(allocationService.findAllocations(eq(FFREF), eq(allocationSearchCriteria)))
                .willReturn(ImmutableList.of(allocation1, allocation2));
        BookingNotice bookingNotice = createBookingNotice(400);
        given(allocationSearchCriteriaBuilder.createFromBookingNoticeHeader(bookingNotice))
                .willReturn(allocationSearchCriteria);

        //when
        Allocation matchedAllocation = allocationMatchingService.matchAllocation(bookingNotice);

        //then
        assertThat(matchedAllocation.getAllocationId()).isEqualTo(ALLOCATION_ID2);
    }

    private Allocation createAllocation(String allocationId, int qty) {
        Allocation allocation = new Allocation();
        allocation.setAllocationId(allocationId);
        allocation.setQuantity(qty);
        return allocation;
    }

    private BookingNotice createBookingNotice(int teu) {
        return BookingNotice.builder()
                .createdDateTimeUTC(LocalDateTime.now())
                .source("External")
                .references(Arrays.asList(new Reference("FFReferenceNumber", FFREF)))
                .containers(Collections.singletonList(new Container(StringUtils.EMPTY, teu)))
                .state("Request")
                .build();
    }
}
