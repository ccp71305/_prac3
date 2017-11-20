package com.inttra.mercury.cam.bookingnotice.service;

import com.google.inject.Inject;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.cam.allocation.model.Allocation;
import com.inttra.mercury.cam.allocation.service.AllocationSearchCriteria;
import com.inttra.mercury.cam.allocation.service.AllocationService;
import com.inttra.mercury.cam.bookingnotice.model.BookingNotice;
import lombok.extern.slf4j.Slf4j;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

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

    public Allocation matchAllocation(final InttraPrincipal inttraPrincipal, BookingNoticeIdentifiers bkIdentifiers) throws UnableToMatchAllocationException {
        return allocationService.findAllocations(inttraPrincipal, bkIdentifiers.getFfReferenceNumber(), bkIdentifiers.getInttraReferenceNumber())
                .orElseThrow(() -> new UnableToMatchAllocationException("Unable to find allocation for given booking notice"));
    }

    public Allocation matchAllocation(BookingNotice bookingNotice) throws UnableToMatchAllocationException {
        return findMatch(bookingNotice)
                .orElseThrow(() -> new UnableToMatchAllocationException("Unable to find allocation for given booking notice"));
    }

    public void persist(InttraPrincipal inttraPrincipal, Allocation allocation, String inttraReference,
                        String freightForwarderRef, double bookingTEU) {
        allocation.setFFReferenceNumber(freightForwarderRef);
        allocation.setInttraReferenceNumber(inttraReference);
        allocation.setBookedTEU(bookingTEU);
        allocationService.updateAllocationsWithBookingInfo(allocation, inttraPrincipal);
    }

    public Allocation persist(InttraPrincipal inttraPrincipal, Allocation allocation) {
        allocationService.updateAllocationsWithBookingInfo(allocation, inttraPrincipal);
        return allocation;
    }

    private Optional<Allocation> findMatch(BookingNotice requestNotice) {
        AllocationSearchCriteria searchCriteria;
        try {
            searchCriteria = allocationMatchingHelper.prepareAllocationSearchCriteria(requestNotice);
        } catch (UnableToCreateSearchCriteriaException e) {
            log.error(e.getMessage());
            return Optional.empty();
        }
        return allocationService.findAllocations(searchCriteria);
    }

    public Map<BookingNoticeIdentifiers, Allocation> matchAllocations(InttraPrincipal inttraPrincipal,
                                                                      List<BookingNotice> bookingNotices) {
        return bookingNotices
                .stream()
                .map(this::matchAllocationAndUpdateIdentifers)
                .filter(Objects::nonNull)
                .map(allocation -> persist(inttraPrincipal, allocation))
                .collect(Collectors.toMap((Allocation allocation) -> new BookingNoticeIdentifiers(allocation.getFFReferenceNumber(),
                                allocation.getInttraReferenceNumber()),
                        allocation -> allocation));
    }

    public Map<BookingNoticeIdentifiers, Allocation> matchAllocations(
            InttraPrincipal inttraPrincipal, Set<BookingNoticeIdentifiers> bkIdentifiers) {

        return bkIdentifiers
                .stream()
                .map(bkIdentifier -> matchAllocationAndUpdateIdentifers(inttraPrincipal, bkIdentifier))
                .filter(Objects::nonNull)
                .collect(Collectors.toMap((Allocation allocation) -> new BookingNoticeIdentifiers(allocation.getFFReferenceNumber(),
                                allocation.getInttraReferenceNumber()),
                        allocation -> allocation));
    }

    private Allocation matchAllocationAndUpdateIdentifers(BookingNotice requestNotice) {
        Allocation allocation = null;
        try {
            allocation = matchAllocation(requestNotice);
            allocation.setFFReferenceNumber(requestNotice.getFreightForwarderReference());
            allocation.setInttraReferenceNumber(requestNotice.getInttraReference());
        } catch (UnableToMatchAllocationException e) {
            log.warn("Could not match booking request with allocation");
        }
        return allocation;
    }

    private Allocation matchAllocationAndUpdateIdentifers(InttraPrincipal inttraPrincipal, BookingNoticeIdentifiers bkIdentifiers) {
        Allocation allocation = null;
        try {
            allocation = matchAllocation(inttraPrincipal, bkIdentifiers);
            if (allocation.getFFReferenceNumber() == null)
                allocation.setFFReferenceNumber(bkIdentifiers.getFfReferenceNumber());
            if (allocation.getInttraReferenceNumber() == null)
                allocation.setInttraReferenceNumber((bkIdentifiers.getInttraReferenceNumber()));
        } catch (UnableToMatchAllocationException e) {
            log.warn("Could not match booking request with allocation");
        }
        return allocation;
    }


}
