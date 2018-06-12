package com.inttra.mercury.cam.bookingnotice.service;

import com.google.inject.Inject;
import com.inttra.mercury.cam.allocation.model.Allocation;
import com.inttra.mercury.cam.allocation.model.RichAllocation;
import com.inttra.mercury.cam.allocation.service.AllocationSearchCriteria;
import com.inttra.mercury.cam.allocation.service.AllocationService;
import com.inttra.mercury.cam.bookingnotice.model.BookingNotice;
import lombok.extern.slf4j.Slf4j;

import java.util.List;
import java.util.Objects;

import static java.util.Collections.emptyList;
import static java.util.stream.Collectors.toList;

@Slf4j
public class AllocationMatchingService {
    private final AllocationService allocationService;
    private final AllocationSearchCriteriaBuilder allocationSearchCriteriaBuilder;
    private final AllocationEquipmentMatcher allocationEquipmentMatcher;

    @Inject
    public AllocationMatchingService(AllocationService allocationService,
                                     AllocationSearchCriteriaBuilder allocationSearchCriteriaBuilder,
                                     AllocationEquipmentMatcher allocationEquipmentMatcher) {
        this.allocationService = allocationService;
        this.allocationSearchCriteriaBuilder = allocationSearchCriteriaBuilder;
        this.allocationEquipmentMatcher = allocationEquipmentMatcher;
    }

    public List<AllocationContainerMatch> matchAllocation(BookingNotice bookingNotice) {
        AllocationSearchCriteria searchCriteria;
        try {
            searchCriteria = allocationSearchCriteriaBuilder.createFromBookingNoticeHeader(bookingNotice);
            log.info("Allocation Matching by Request Params -> FFRef : {} -> {}",
                    bookingNotice.getFreightForwarderReference(),
                    searchCriteria);
        } catch (UnableToCreateSearchCriteriaException e) {
            log.error(e.getMessage());
            return emptyList();
        }

        List<RichAllocation> allocations = allocationService.findRichAllocations(bookingNotice.getFreightForwarderReference(), searchCriteria).stream()
                .filter(allocation -> Objects.isNull(allocation.getAllocation().getFFReferenceNumber()))
                .collect(toList());
        log.info("Allocations which are currently not allocated  -> FFRef : {} -> {}", allocations.size(), bookingNotice.getFreightForwarderReference());

        return allocationEquipmentMatcher.getBestMatches(allocations, bookingNotice);
    }


    List<AllocationContainerMatch> matchAllocationsWithBookingNoticeRequest(BookingNotice requestNotice) {
        List<AllocationContainerMatch> allocationContainerMatches = matchAllocation(requestNotice);
        for (AllocationContainerMatch allocationContainerMatch : allocationContainerMatches) {
            Allocation allocation = allocationContainerMatch.getAllocation();
            log.info("AllocationBooking Notice Request Matched Allocation -> FFRef : {} , ForecastId :{} , AllocationId :{}",
                    requestNotice.getFreightForwarderReference(), allocation.getForecastId(), allocation.getAllocationId());
            allocation.setFFReferenceNumber(requestNotice.getFreightForwarderReference());
            allocation.setInttraReferenceNumber(requestNotice.getInttraReference());
        }
        return allocationContainerMatches;
    }
}
