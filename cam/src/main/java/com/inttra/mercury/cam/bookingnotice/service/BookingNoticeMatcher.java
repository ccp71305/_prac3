package com.inttra.mercury.cam.bookingnotice.service;

import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.cam.allocation.model.Allocation;
import com.inttra.mercury.cam.bookingnotice.model.BookingNotice;
import com.inttra.mercury.cam.bookingnotice.persistence.BookingNoticeDao;
import com.inttra.mercury.cam.redshift.model.BookingState;
import lombok.extern.slf4j.Slf4j;

import javax.inject.Inject;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

import static java.util.stream.Collectors.toList;

@Slf4j
public class BookingNoticeMatcher {
    private final AllocationMatchingService allocationMatchingService;
    private final BookingNoticeDao bookingNoticeDao;
    private final BookingAllocationService bookingAllocationService;
    private final BookingNoticeMatcherHelper bookingNoticeMatcherHelper;

    @Inject
    public BookingNoticeMatcher(AllocationMatchingService allocationMatchingService, BookingNoticeDao bookingNoticeDao,
                                BookingAllocationService bookingAllocationService, BookingNoticeMatcherHelper bookingNoticeMatcherHelper) {
        this.allocationMatchingService = allocationMatchingService;
        this.bookingNoticeDao = bookingNoticeDao;
        this.bookingAllocationService = bookingAllocationService;
        this.bookingNoticeMatcherHelper = bookingNoticeMatcherHelper;
    }

    void matchAllocations(InttraPrincipal inttraPrincipal, List<BookingNotice> bookingNotices) {
        Map<BookingNoticeIdentifiers, Allocation> identifierToAllocationMap =
                allocationMatchingService.matchAllocations(inttraPrincipal, getRequestNotices(bookingNotices));

        Map<BookingNoticeIdentifiers, List<BookingNotice>> identifierToBookingNoticesMap = groupBookingNoticesByIdentifiers(bookingNotices);

        final Map<BookingNoticeIdentifiers, Allocation> updIdentifierToAllocationMap = matchAllocationsWithIdentifiers(inttraPrincipal, identifierToBookingNoticesMap, identifierToAllocationMap);

        identifierToBookingNoticesMap.forEach((bnIdentifier, bkNotices) -> {
            bookingNoticeMatcherHelper.enrichIdentifiersWithCarrierBookingNumberMapping(bnIdentifier, bkNotices);
            List<BookingNotice> allbookingNotices = addBookingNoticesFromAllSources(bnIdentifier, bkNotices);
            BookingAllocation bookingAllocation = getBookingAllocation(allbookingNotices);
            Allocation allocation = updIdentifierToAllocationMap.get(bnIdentifier);
            if (allocation != null) {
                bookingNoticeMatcherHelper.updateAllocations(inttraPrincipal, bnIdentifier, bookingAllocation, allocation);
                bookingNoticeMatcherHelper.updateContracts(inttraPrincipal, bookingAllocation, allocation);
            }
        });

    }

    private List<BookingNotice> getRequestNotices(List<BookingNotice> bookingNotices) {
        return bookingNotices.stream()
                .filter(notice -> BookingState.REQUEST.getCode().equals(notice.getState()))
                .collect(toList());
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
        List<BookingNotice> allBookings = new ArrayList<>();
        allBookings.addAll(newBookingNotices);
        if (bookingNoticeIdentifiers.getFfReferenceNumber() != null)
            allBookings.addAll(getBookingNoticesByFFRef(bookingNoticeIdentifiers.getFfReferenceNumber()));
        if (bookingNoticeIdentifiers.getInttraReferenceNumber() != null)
            allBookings.addAll(getBookingNoticesByINTTRARef(bookingNoticeIdentifiers.getInttraReferenceNumber()));

        return allBookings.stream().distinct().collect(Collectors.toList());
    }

    private BookingAllocation getBookingAllocation(List<BookingNotice> bookingNotices) {
        bookingNotices.sort(Comparator.comparing(BookingNotice::getCreatedDateTimeUTC));
        return bookingAllocationService.getBookingAllocation(bookingNotices).orElse(null);
    }

    private Map<BookingNoticeIdentifiers, Allocation> matchAllocationsWithIdentifiers
            (InttraPrincipal inttraPrincipal, Map<BookingNoticeIdentifiers, List<BookingNotice>> groupFFRefMap,
             Map<BookingNoticeIdentifiers, Allocation> identifierToAllocationMap) {
        Set<BookingNoticeIdentifiers> identifiers = groupFFRefMap.keySet()
                .stream()
                .filter(bnIdentifier -> !identifierToAllocationMap.containsKey(bnIdentifier))
                .collect(Collectors.toSet());
        identifierToAllocationMap.putAll(allocationMatchingService.matchAllocations(inttraPrincipal, identifiers));
        return identifierToAllocationMap;
    }

    private List<BookingNotice> getBookingNoticesByFFRef(String freightForwardReference) {
        List<BookingNotice> bookingNotices = bookingNoticeDao.getBookingNoticesByFreightForwarderRef(freightForwardReference);
        return Optional.ofNullable(bookingNotices).orElse(new ArrayList<>());
    }

    private List<BookingNotice> getBookingNoticesByINTTRARef(String inttraReference) {
        List<BookingNotice> bookingNotices = bookingNoticeDao.getBookingNoticesByINTTRARef(inttraReference);
        return Optional.ofNullable(bookingNotices).orElse(new ArrayList<>());
    }

}
