package com.inttra.mercury.cam.bookingnotice.service;

import com.google.inject.Inject;
import com.inttra.mercury.cam.allocation.model.RichAllocation;
import com.inttra.mercury.cam.allocation.service.AllocationSearchCriteria;
import com.inttra.mercury.cam.allocation.service.AllocationService;
import com.inttra.mercury.cam.bookingnotice.model.BookingNotice;
import lombok.extern.slf4j.Slf4j;

import java.util.ArrayList;
import java.util.List;

@Slf4j
public class AllocationMatchingService {
    private final AllocationService allocationService;
    private final AllocationEquipmentMatcher allocationEquipmentMatcher;

    @Inject
    public AllocationMatchingService(AllocationService allocationService,
                                     AllocationEquipmentMatcher allocationEquipmentMatcher) {
        this.allocationService = allocationService;
        this.allocationEquipmentMatcher = allocationEquipmentMatcher;
    }

    public List<AllocationContainerMatch> matchAllocation(AllocationSearchCriteria searchCriteria, BookingNotice bookingNotice) {
        List<RichAllocation> allocations = new ArrayList<>(allocationService.findRichAllocations(bookingNotice.getFreightForwarderReference(), searchCriteria));
        log.info("Allocations which are currently not allocated  -> FFRef : {} -> {}", allocations.size(), bookingNotice.getFreightForwarderReference());

        return allocationEquipmentMatcher.getBestMatches(allocations, bookingNotice);
    }
}
