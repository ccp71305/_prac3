package com.inttra.mercury.cam.bookingnotice.service;

import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.cam.allocation.model.Allocation;
import com.inttra.mercury.cam.bookingnotice.model.BookingNotice;
import com.inttra.mercury.cam.bookingnotice.persistence.BookingNoticeDao;
import com.inttra.mercury.cam.redshift.model.BookingState;
import lombok.extern.slf4j.Slf4j;

import javax.inject.Inject;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static java.util.stream.Collectors.toList;

@Slf4j
public class BookingNoticeMatcher {
    private final AllocationMatchingService allocationMatchingService;
    private final BookingNoticeDao bookingNoticeDao;
    private final BookingAllocationService bookingAllocationService;

    @Inject
    public BookingNoticeMatcher(AllocationMatchingService allocationMatchingService, BookingNoticeDao bookingNoticeDao,
                                BookingAllocationService bookingAllocationService) {
        this.allocationMatchingService = allocationMatchingService;
        this.bookingNoticeDao = bookingNoticeDao;
        this.bookingAllocationService = bookingAllocationService;
    }

    public void matchAllocations(InttraPrincipal inttraPrincipal, List<BookingNotice> bookingNotices) {
        Map<BookingNoticeIdentifiers, Allocation> identifierToAllocationMap = matchAllRequestParamsWithAllocations(inttraPrincipal, bookingNotices);

        Map<BookingNoticeIdentifiers, List<BookingNotice>> identifierToBookingNoticesMap = groupBookingNoticesByIdentifiers(bookingNotices);

        final Map<BookingNoticeIdentifiers, Allocation> updIdentifierToAllocationMap = matchAllocationsWithIdentifiers(identifierToBookingNoticesMap, identifierToAllocationMap);

        identifierToBookingNoticesMap.forEach((bnIdentifier, bkNotices) -> {
            enrichIdentifiersWithCarrierBookingNumberMapping(bnIdentifier, bkNotices);
            List<BookingNotice> allbookingNotices = addBookingNoticesFromAllSources(bnIdentifier, bkNotices);
            BookingAllocation bookingAllocation = getBookingAllocation(allbookingNotices);
            updateAllocationsAndContracts(inttraPrincipal, bnIdentifier, bookingAllocation, updIdentifierToAllocationMap.get(bnIdentifier));
        });

    }

    private List<BookingNotice> getRequestNotices(List<BookingNotice> bookingNotices) {
        return bookingNotices.stream()
                .filter(notice -> BookingState.REQUEST.getCode().equals(notice.getState()))
                .collect(toList());
    }

    Map<BookingNoticeIdentifiers, Allocation> matchAllRequestParamsWithAllocations(InttraPrincipal inttraPrincipal,
                                                                                   List<BookingNotice> bookingNotices) {
        List<BookingNotice> requests = getRequestNotices(bookingNotices);
        Map<BookingNoticeIdentifiers, Allocation> identifierToAllocationMap = new HashMap<>();
        requests.forEach(requestNotice -> matchRequestBookingNoticeAndUpdateAllocation(inttraPrincipal, requestNotice, identifierToAllocationMap));
        return identifierToAllocationMap;
    }

    private void matchRequestBookingNoticeAndUpdateAllocation(InttraPrincipal inttraPrincipal, BookingNotice requestNotice,
                                                              Map<BookingNoticeIdentifiers, Allocation>
                                                                      identifierToAllocationMap) {
        try {
            Allocation allocation = allocationMatchingService.matchAllocation(requestNotice);
            requestNotice.setMatched(true);
            BookingNoticeIdentifiers bookingNoticeIdentifiers = BookingNoticeIdentifiers.builder()
                    .ffReferenceNumber(requestNotice.getFreightForwarderReference())
                    .build();
            identifierToAllocationMap.put(bookingNoticeIdentifiers, allocation);
            allocationMatchingService.persist(inttraPrincipal, allocation,
                    bookingNoticeIdentifiers.getInttraReferenceNumber(),
                    bookingNoticeIdentifiers.getFfReferenceNumber(), 0);
            log.info("Allocation found for Request -" + allocation.getAllocationId());
        } catch (UnableToMatchAllocationException e) {
            log.warn("Could not match booking request with allocation");
        }
    }

    private Map<BookingNoticeIdentifiers, List<BookingNotice>> groupBookingNoticesByIdentifiers(List<BookingNotice> bookingNotices) {
        return bookingNotices.stream()
                .collect(Collectors.groupingBy(
                        bookingNotice -> new BookingNoticeIdentifiers(bookingNotice.getFreightForwarderReference(),
                                bookingNotice.getInttraReference())
                ));
    }

    private List<BookingNotice> addBookingNoticesFromAllSources(BookingNoticeIdentifiers bookingNoticeIdentifiers,
                                                                List<BookingNotice> newBookingNotices) {
        return Stream.of(newBookingNotices,
                getBookingNoticesByFFRef(bookingNoticeIdentifiers.getFfReferenceNumber()),
                getBookingNoticesByINTTRARef(bookingNoticeIdentifiers.getInttraReferenceNumber()))
                .flatMap(Collection::stream)
                .collect(Collectors.toList());
    }

    private BookingAllocation getBookingAllocation(List<BookingNotice> bookingNotices) {
        bookingNotices.sort((bn1, bn2) -> bn1.getCreatedDateTimeUTC().compareTo(bn2.getCreatedDateTimeUTC()));
        return bookingAllocationService.getBookingAllocation(bookingNotices).orElse(null);
    }

    Map<BookingNoticeIdentifiers, Allocation> matchAllocationsWithIdentifiers
            (Map<BookingNoticeIdentifiers, List<BookingNotice>> groupFFRefMap,
             Map<BookingNoticeIdentifiers, Allocation> identifierToAllocationMap) {
        groupFFRefMap.keySet()
                .stream()
                .filter(bnIdentifier -> !identifierToAllocationMap.containsKey(bnIdentifier))
                .forEach(bnIdentifier -> matchExistingAllocation(bnIdentifier, identifierToAllocationMap));
        return identifierToAllocationMap;
    }

    private void matchExistingAllocation(BookingNoticeIdentifiers bnIdentifier,
                                         Map<BookingNoticeIdentifiers, Allocation> identifierToAllocationMap) {
        try {
            Allocation allocation = allocationMatchingService.matchAllocation(bnIdentifier.getFfReferenceNumber());
            identifierToAllocationMap.put(bnIdentifier, allocation);
            log.info("Existing Allocations found -" + allocation.getAllocationId());
        } catch (UnableToMatchAllocationException ex) {
            log.warn("Unable to Match");
        }
    }

    void enrichIdentifiersWithCarrierBookingNumberMapping(BookingNoticeIdentifiers bnIdentifier, List<BookingNotice> bkNotices) {
        Optional<String> carrierBookingNumber = bkNotices.stream()
                .filter(notice -> BookingState.CONFIRM.getCode().equals(notice.getState()))
                .filter(bkNotice -> bkNotice.getCarrierBookingNumber() != null)
                .map(BookingNotice::getCarrierBookingNumber)
                .findFirst();

        if ((bnIdentifier.getFfReferenceNumber() == null || bnIdentifier.getInttraReferenceNumber() == null)
                && carrierBookingNumber.isPresent()) {
            List<BookingNotice> bns = bookingNoticeDao.getBookingNoticesByCarrierBookingNumber(carrierBookingNumber.get());
            if (bnIdentifier.getFfReferenceNumber() != null) {
                bns.stream().filter(bn -> Objects.nonNull(bn.getInttraReference()))
                        .map(BookingNotice::getInttraReference)
                        .findFirst()
                        .ifPresent(bnIdentifier::setInttraReferenceNumber);
            } else if (bnIdentifier.getInttraReferenceNumber() != null) {
                bns.stream().filter(bn -> Objects.nonNull(bn.getFreightForwarderReference()))
                        .map(BookingNotice::getFreightForwarderReference)
                        .findFirst()
                        .ifPresent(bnIdentifier::setFfReferenceNumber);
            }
        }
    }

    void updateAllocationsAndContracts(InttraPrincipal inttraPrincipal, BookingNoticeIdentifiers bnIdentifier,
                                       BookingAllocation bookingAllocation,
                                       Allocation allocation) {

        if (bookingAllocation != null) {
            log.info("Allocation Action -" + bookingAllocation.getState() + "; teu -" + bookingAllocation.getTeu());
            if (BookingAllocationStateType.Terminated.equals(bookingAllocation.getState())) {
                allocationMatchingService.persist(inttraPrincipal, allocation,
                        bnIdentifier.getInttraReferenceNumber(),
                        bnIdentifier.getFfReferenceNumber(), bookingAllocation.getTeu());
            } else if (BookingAllocationStateType.Confirmed.equals(bookingAllocation.getState())) {
                allocationMatchingService.persist(inttraPrincipal, allocation,
                        bnIdentifier.getInttraReferenceNumber(),
                        bnIdentifier.getFfReferenceNumber(), bookingAllocation.getTeu());
            }
        }
    }

    private List<BookingNotice> getBookingNoticesByFFRef(String freightForwardReference) {
        return bookingNoticeDao.getBookingNoticesByFreightForwarderRef(freightForwardReference);
    }

    private List<BookingNotice> getBookingNoticesByINTTRARef(String inttraReference) {
        return bookingNoticeDao.getBookingNoticesByINTTRARef(inttraReference);
    }

}
