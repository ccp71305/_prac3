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
        Map<String, Allocation> ffRefToAllocationMap = allocationMatchingService.matchAllocations(inttraPrincipal, getRequestNotices(bookingNotices));
        Map<String, List<BookingNotice>> ffRefToBookingNoticesMap = groupBookingNoticesByFreightForwarderRef(bookingNotices);
        Map<String, List<BookingNotice>> inttraRefToBookingNoticesMap = groupBookingNoticesByInttraRef(bookingNotices);
        ffRefToAllocationMap = matchAllocationsWithIdentifiers(inttraPrincipal, ffRefToBookingNoticesMap, inttraRefToBookingNoticesMap, ffRefToAllocationMap);

        ffRefToAllocationMap.forEach((ffRef, allocation) -> {
            String inttraRef = allocation.getInttraReferenceNumber() != null ? allocation.getInttraReferenceNumber() : getInttraRef(ffRef, ffRefToBookingNoticesMap);
            List<BookingNotice> bkNotices = getBookingNotices(ffRefToBookingNoticesMap, inttraRefToBookingNoticesMap, ffRef, inttraRef);
            if (inttraRef != null)
                inttraRef = bookingNoticeMatcherHelper.findInttraRefFromCarrierBookingNumber(bkNotices);

            List<BookingNotice> allbookingNotices = addBookingNoticesFromAllSources(ffRef, inttraRef, bkNotices);
            BookingAllocation bookingAllocation = getBookingAllocation(allbookingNotices);

            bookingNoticeMatcherHelper.updateAllocations(inttraPrincipal, ffRef, inttraRef, bookingAllocation, allocation);
            bookingNoticeMatcherHelper.updateContracts(inttraPrincipal, bookingAllocation, allocation);
        });
    }

    private Map<String, List<BookingNotice>> groupBookingNoticesByFreightForwarderRef(List<BookingNotice> bookingNotices) {
        return bookingNotices.stream()
                .filter(x -> Objects.nonNull(x.getFreightForwarderReference()))
                .collect(Collectors.groupingBy(BookingNotice::getFreightForwarderReference));
    }

    private Map<String, List<BookingNotice>> groupBookingNoticesByInttraRef(List<BookingNotice> bookingNotices) {
        return bookingNotices.stream()
                .filter(x -> Objects.nonNull(x.getInttraReference()))
                .collect(Collectors.groupingBy(BookingNotice::getInttraReference));
    }

    private String getInttraRef(String ffRef, Map<String, List<BookingNotice>> ffRefToBookingNoticesMap) {
        return ffRefToBookingNoticesMap
                .get(ffRef).stream()
                .filter(x -> Objects.nonNull(x.getInttraReference()))
                .map(BookingNotice::getInttraReference)
                .findFirst().orElse(null);
    }

    private List<BookingNotice> getBookingNotices(Map<String, List<BookingNotice>> ffRefToBookingNoticesMap,
                                                  Map<String, List<BookingNotice>> inttraRefToBookingNoticesMap,
                                                  String ffRef, String inttraRef) {
        List<BookingNotice> bkNotices = new ArrayList<>();
        if (ffRefToBookingNoticesMap.get(ffRef) != null)
            bkNotices.addAll(ffRefToBookingNoticesMap.get(ffRef));

        if (inttraRef != null && inttraRefToBookingNoticesMap.get(inttraRef) != null)
            bkNotices.addAll(inttraRefToBookingNoticesMap.get(inttraRef));
        return bkNotices.stream().distinct().collect(Collectors.toList());
    }

    private List<BookingNotice> getRequestNotices(List<BookingNotice> bookingNotices) {
        return bookingNotices.stream()
                .filter(notice -> BookingState.REQUEST.getCode().equals(notice.getState()))
                .collect(toList());
    }

    private List<BookingNotice> addBookingNoticesFromAllSources(String fFReferenceNumber, String inttraReference,
                                                                List<BookingNotice> newBookingNotices) {
        List<BookingNotice> allBookings = new ArrayList<>();
        allBookings.addAll(newBookingNotices);
        if (fFReferenceNumber != null)
            allBookings.addAll(getBookingNoticesByFFRef(fFReferenceNumber));
        if (inttraReference != null)
            allBookings.addAll(getBookingNoticesByINTTRARef(inttraReference));

        return allBookings.stream().distinct().collect(Collectors.toList());
    }

    private BookingAllocation getBookingAllocation(List<BookingNotice> bookingNotices) {
        bookingNotices.sort(Comparator.comparing(BookingNotice::getCreatedDateTimeUTC));
        return bookingAllocationService.getBookingAllocation(bookingNotices).orElse(null);
    }

    private Map<String, Allocation> matchAllocationsWithIdentifiers
            (InttraPrincipal inttraPrincipal,
             Map<String, List<BookingNotice>> ffRefToBookingNoticesMap,
             Map<String, List<BookingNotice>> inttraRefToBookingNoticesMap,
             Map<String, Allocation> identifierToAllocationMap
            ) {

        List<String> combinedList = Stream
                .concat(ffRefToBookingNoticesMap.keySet().stream(), inttraRefToBookingNoticesMap.keySet().stream())
                .filter(ffRef -> !identifierToAllocationMap.containsKey(ffRef))
                .collect(Collectors.toList());
        identifierToAllocationMap.putAll(allocationMatchingService.matchAllocationsByIdentifier(inttraPrincipal, combinedList));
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
