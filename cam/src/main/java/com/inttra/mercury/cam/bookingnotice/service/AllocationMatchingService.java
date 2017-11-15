package com.inttra.mercury.cam.bookingnotice.service;

import com.google.inject.Inject;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.cam.allocation.model.Allocation;
import com.inttra.mercury.cam.allocation.service.AllocationSearchCriteria;
import com.inttra.mercury.cam.allocation.service.AllocationService;
import com.inttra.mercury.cam.bookingnotice.model.BookingNotice;
import lombok.extern.slf4j.Slf4j;

import java.util.List;
import java.util.Optional;

@Slf4j
public class AllocationMatchingService {
    private final AllocationService allocationService;
    private final AllocationCriteriaBuilder allocationMatchingHelper;

    @Inject
    public AllocationMatchingService(AllocationService allocationService,
                                     AllocationCriteriaBuilder allocationCriteriaBuilder) {
        this.allocationService = allocationService;
        this.allocationMatchingHelper = allocationCriteriaBuilder;
    }

    public Allocation matchAllocation(String freightForwarderRef) throws UnableToMatchAllocationException {
        return allocationService.findAllocations(freightForwarderRef)
                .orElseThrow(() -> new UnableToMatchAllocationException("Unable to find allocation for given booking notice"));
    }

    public Allocation matchAllocation(BookingNotice bookingNotice) throws UnableToMatchAllocationException {
        return findMatch(bookingNotice)
                .orElseThrow(() -> new UnableToMatchAllocationException("Unable to find allocation for given booking notice"));
    }

    public void persist(InttraPrincipal inttraPrincipal, Allocation allocation, String inttraReference,
                        String freightForwarderRef, double bookingTEU) {
        allocationService.updateAllocationsWithBookingInfo(allocation, bookingTEU,
                inttraReference, freightForwarderRef, inttraPrincipal);
    }

    private Optional<Allocation> findMatch(BookingNotice requestNotice) {
        AllocationSearchCriteria searchCriteria;
        try {
            searchCriteria = allocationMatchingHelper.prepareAllocationSearchCriteria(requestNotice);
        } catch (UnableToCreateSearchCriteriaException e) {
            log.error(e.getMessage());
            return Optional.empty();
        }

        List<Allocation> allocations = allocationService.findAllocations(searchCriteria);
        if (!allocations.isEmpty()) {
            return Optional.of(allocations.get(0));
        }
        return Optional.empty();
    }
}
