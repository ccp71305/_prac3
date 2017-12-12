package com.inttra.mercury.cam.bookingnotice.service;

import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.cam.allocation.model.Allocation;
import com.inttra.mercury.cam.bookingnotice.model.BookingNotice;
import com.inttra.mercury.cam.bookingnotice.persistence.BookingNoticeDao;
import com.inttra.mercury.cam.redshift.model.BookingState;
import lombok.extern.slf4j.Slf4j;
import org.mockito.internal.util.collections.Sets;

import javax.inject.Inject;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.StringTokenizer;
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

    public void matchAllocations(InttraPrincipal inttraPrincipal, List<BookingNotice> bookingNotices) {
        Map<String, AllocationBookingIdentifiers> ffRefToAllocationBookingIdentifiersMap = newAllocationMatching(inttraPrincipal, bookingNotices);
        Map<String, List<BookingNotice>> ffRefToBookingNoticesMap = groupBookingNoticesByFreightForwarderRef(bookingNotices);
        Map<String, List<BookingNotice>> inttraRefToBookingNoticesMap = groupBookingNoticesByInttraRef(bookingNotices);
        ffRefToAllocationBookingIdentifiersMap = matchAllocationsWithIdentifiers(inttraPrincipal, ffRefToBookingNoticesMap, inttraRefToBookingNoticesMap, ffRefToAllocationBookingIdentifiersMap);

        ffRefToAllocationBookingIdentifiersMap.forEach((ffRef, allocationBookingIdentifiers) -> {
            log.info("Processing FFRef : {}, Allocation Id :{}, Forecast Id : {}",
                    ffRef, allocationBookingIdentifiers.getAllocation().getAllocationId(),
                    allocationBookingIdentifiers.getAllocation().getForecastId());
            String inttraRef = allocationBookingIdentifiers.getInttraReferenceNumber();
            List<BookingNotice> allbookingNotices = getAllBookingNotices(ffRefToBookingNoticesMap, inttraRefToBookingNoticesMap, ffRef, inttraRef);
            BookingAllocation bookingAllocation = getBookingAllocation(allbookingNotices);
            if (bookingAllocation != null) {
                log.info("FFRef : {} -> Booking State - {}, teu : {}", ffRef, bookingAllocation.getState(), bookingAllocation.getTeu());
                InttraPrincipal inttraPrincipalForUpdate = bookingNoticeMatcherHelper.createInttraPrincipal(allbookingNotices.get(0).getBookerParticipantId());
                bookingNoticeMatcherHelper.updateAllocations(inttraPrincipalForUpdate, ffRef, inttraRef, bookingAllocation, allocationBookingIdentifiers.getAllocation());
                bookingNoticeMatcherHelper.updateContracts(inttraPrincipalForUpdate, bookingAllocation, allocationBookingIdentifiers.getAllocation());
                if (ffRefToBookingNoticesMap.containsKey(ffRef) && BookingAllocationStateType.Terminated.equals(bookingAllocation.getState())) {
                    updateBookingNoticeForTermination(allbookingNotices, allocationBookingIdentifiers);
                }
            }
        });
    }

    private Map<String, AllocationBookingIdentifiers> newAllocationMatching(InttraPrincipal inttraPrincipal, List<BookingNotice> bookingNotices) {
        Map<String, Allocation> ffRefToAllocationMap = bookingNoticeMatcherHelper.matchAllocations(inttraPrincipal, getRequestNotices(bookingNotices));
        ffRefToAllocationMap.forEach((ffRef, allocation) -> {
                    Optional<BookingNotice> bookingNotice = getRequestNoticesByFFRef(bookingNotices, ffRef);
                    if (bookingNotice.isPresent()) {
                        bookingNoticeMatcherHelper.updateBookingNoticeForAllocate(bookingNotice.get(), allocation);
                    }
                }
        );
        return transform(ffRefToAllocationMap);
    }

    private Optional<BookingNotice> getRequestNoticesByFFRef(List<BookingNotice> bookingNotices, String ffRef) {
        return bookingNotices.stream()
                .filter(notice -> BookingState.REQUEST.getCode().equals(notice.getState()))
                .filter(notice -> notice.getFreightForwarderReference().equals(ffRef))
                .findFirst();
    }


    private Map<String, AllocationBookingIdentifiers> transform(Map<String, Allocation> ffRefToAllocationMap) {
        return ffRefToAllocationMap.entrySet().stream().
                collect(Collectors.toMap(Map.Entry::getKey,
                        y -> new AllocationBookingIdentifiers(y.getValue().getFFReferenceNumber(), y.getValue().getAllocationId(), y.getValue())
                ));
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

    private Map<String, AllocationBookingIdentifiers> matchAllocationsWithIdentifiers
            (InttraPrincipal inttraPrincipal,
             Map<String, List<BookingNotice>> ffRefToBookingNoticesMap,
             Map<String, List<BookingNotice>> inttraRefToBookingNoticesMap,
             Map<String, AllocationBookingIdentifiers> identifierToAllocationMap
            ) {
        identifierToAllocationMap = matchAllocationsWithIdentifierFFRef(inttraPrincipal, ffRefToBookingNoticesMap,
                identifierToAllocationMap);
        return matchAllocationsWithIdentifierInttraRef(inttraPrincipal, inttraRefToBookingNoticesMap,
                identifierToAllocationMap);
    }

    private Map<String, AllocationBookingIdentifiers> matchAllocationsWithIdentifierFFRef
            (InttraPrincipal inttraPrincipal,
             Map<String, List<BookingNotice>> ffRefToBookingNoticesMap,
             Map<String, AllocationBookingIdentifiers> identifierToAllocationMap
            ) {
        identifierToAllocationMap.putAll(matchAllocationsWithFFRef(inttraPrincipal, ffRefToBookingNoticesMap.keySet()));
        identifierToAllocationMap.forEach((ffRef, AllocationBookingIdentifiers) -> {
            if (AllocationBookingIdentifiers.getInttraReferenceNumber() == null) {
                String inttraRef = getInttraReferenceNumber(ffRef, ffRefToBookingNoticesMap);
                AllocationBookingIdentifiers.setInttraReferenceNumber(inttraRef);
            }
        });
        return identifierToAllocationMap;
    }

    private Map<String, AllocationBookingIdentifiers> matchAllocationsWithIdentifierInttraRef
            (InttraPrincipal inttraPrincipal,
             Map<String, List<BookingNotice>> inttraRefToBookingNoticesMap,
             Map<String, AllocationBookingIdentifiers> identifierToAllocationMap
            ) {
        Map<String, String> ffRefToInttraRefMapReduced = inttraRefToBookingNoticesMap.keySet().stream()
                .filter(z -> getFreightForwarderRef(z, inttraRefToBookingNoticesMap) == null)
                .collect(Collectors.toMap(inttraRef -> inttraRef, bookingNotices -> bookingNotices));

        ffRefToInttraRefMapReduced.forEach((inttraRef, bookingNotices) -> {
            String freightForwarderRef = getFreightForwarderReferenceNumber(inttraRef, inttraRefToBookingNoticesMap);
            Map<String, AllocationBookingIdentifiers> allocationBkMap = matchAllocationsWithFFRef(inttraPrincipal, Sets.newSet(freightForwarderRef));
            Map<String, AllocationBookingIdentifiers> updAllocationBkMap = allocationBkMap.entrySet()
                    .stream()
                    .collect(Collectors.toMap(Map.Entry::getKey,
                            (Map.Entry<String, AllocationBookingIdentifiers> e) -> {
                                e.getValue().setInttraReferenceNumber(inttraRef);
                                return e.getValue();
                            })
                    );
            identifierToAllocationMap.putAll(updAllocationBkMap);
        });
        return identifierToAllocationMap;
    }

    private List<BookingNotice> getBookingNotices(Map<String, List<BookingNotice>> ffRefToBookingNoticesMap,
                                                  Map<String, List<BookingNotice>> inttraRefToBookingNoticesMap,
                                                  String ffRef, String inttraRef) {
        List<BookingNotice> bkNotices = new ArrayList<>();
        if (ffRefToBookingNoticesMap.get(ffRef) != null)
            bkNotices.addAll(ffRefToBookingNoticesMap.get(ffRef));

        if (inttraRef != null && inttraRefToBookingNoticesMap.get(inttraRef) != null)
            bkNotices.addAll(inttraRefToBookingNoticesMap.get(inttraRef));
        return new ArrayList<>(bkNotices);
    }

    private String getInttraRef(String ffRef, Map<String, List<BookingNotice>> ffRefToBookingNoticesMap) {
        return ffRefToBookingNoticesMap
                .get(ffRef).stream()
                .filter(x -> Objects.nonNull(x.getInttraReference()))
                .map(BookingNotice::getInttraReference)
                .findFirst().orElse(null);
    }

    private String getFreightForwarderRef(String inttraRef, Map<String, List<BookingNotice>> inttraRefToBookingNoticesMap) {
        return inttraRefToBookingNoticesMap
                .get(inttraRef).stream()
                .filter(x -> Objects.nonNull(x.getFreightForwarderReference()))
                .map(BookingNotice::getFreightForwarderReference)
                .findFirst().orElse(null);
    }

    private List<BookingNotice> getRequestNotices(List<BookingNotice> bookingNotices) {
        return bookingNotices.stream()
                .filter(notice -> BookingState.REQUEST.getCode().equals(notice.getState()))
                .filter(notice -> BookingNoticeSourceType.External.toString().equals(notice.getSource()))
                .collect(toList());
    }

    private List<BookingNotice> addBookingNoticesFromAllSources(String fFReferenceNumber, String inttraReference,
                                                                List<BookingNotice> newBookingNotices) {
        List<BookingNotice> allBookings = new ArrayList<>();
        allBookings.addAll(newBookingNotices);
        if (fFReferenceNumber != null)
            allBookings.addAll(bookingNoticeMatcherHelper.getBookingNoticesByFFRef(fFReferenceNumber));
        if (inttraReference != null)
            allBookings.addAll(bookingNoticeMatcherHelper.getBookingNoticesByINTTRARef(inttraReference));

        return new ArrayList<>(allBookings);
    }

    private BookingAllocation getBookingAllocation(List<BookingNotice> bookingNotices) {
        bookingNotices.sort(Comparator.comparing(BookingNotice::getCreatedDateTimeUTC));
        return bookingAllocationService.getBookingAllocation(bookingNotices).orElse(null);
    }

    private Allocation getAllocation(BookingNotice bookingNotice) {
        StringTokenizer foreCastIdAllocIdTokenizer = new StringTokenizer(bookingNotice.getAllocationId(), "|");
        String forecastId = foreCastIdAllocIdTokenizer.nextToken();
        String allocationId = foreCastIdAllocIdTokenizer.nextToken();
        InttraPrincipal principalForSearch = bookingNoticeMatcherHelper.createInttraPrincipal(bookingNotice.getBookerParticipantId());
        return allocationMatchingService.getAllocation(principalForSearch, forecastId, allocationId).orElse(null);
    }

    private List<BookingNotice> getAllBookingNotices(Map<String, List<BookingNotice>> ffRefToBookingNoticesMap,
                                                     Map<String, List<BookingNotice>> inttraRefToBookingNoticesMap,
                                                     String ffRef,
                                                     String inttraRef) {
        List<BookingNotice> bkNotices = getBookingNotices(ffRefToBookingNoticesMap, inttraRefToBookingNoticesMap, ffRef, inttraRef);
        return addBookingNoticesFromAllSources(ffRef, inttraRef, bkNotices);
    }

    private Map<String, AllocationBookingIdentifiers> matchAllocationsWithFFRef(InttraPrincipal inttraPrincipal, Set<String> set) {
        return set.stream()
                .filter(Objects::nonNull)
                .map(bookingNoticeDao::getBookingNoticesByFreightForwarderRef)
                .flatMap(Collection::stream)
                .filter(x -> Objects.nonNull(x.getAllocationId()))
                .collect(Collectors.toMap(BookingNotice::getFreightForwarderReference,
                        bkn -> new AllocationBookingIdentifiers(bkn.getFreightForwarderReference(), bkn.getAllocationId(), getAllocation(bkn))
                ));
    }

    private String getInttraReferenceNumber(String freightForwarderRef, Map<String, List<BookingNotice>> ffRefToBookingNoticesMap) {
        String inttraRef = getInttraRef(freightForwarderRef, ffRefToBookingNoticesMap);
        if (inttraRef == null) {
            inttraRef = bookingNoticeMatcherHelper.getBookingNoticesByFFRef(freightForwarderRef).stream().filter(x -> x.getInttraReference() != null)
                    .map(BookingNotice::getInttraReference).findFirst().orElse(null);
            if (inttraRef == null) {
                inttraRef = bookingNoticeMatcherHelper.getInttraRefFromFFRefUsingCarrierBN(freightForwarderRef).orElse(null);
            }
        }
        return inttraRef;
    }

    private String getFreightForwarderReferenceNumber(String inttraRef, Map<String, List<BookingNotice>> inttraRefToBookingNoticesMap) {
        String freightForwarderRef = bookingNoticeDao.getBookingNoticesByINTTRARef(inttraRef).stream()
                .filter(x -> Objects.nonNull(x.getFreightForwarderReference()))
                .map(BookingNotice::getFreightForwarderReference).findFirst().orElse(null);
        if (freightForwarderRef == null) {
            freightForwarderRef = bookingNoticeMatcherHelper.getFFRefFromInttraRefUsingCarrierBN(inttraRef,
                    inttraRefToBookingNoticesMap).orElse(null);
        }
        return freightForwarderRef;
    }

    private void updateBookingNoticeForTermination(List<BookingNotice> allbookingNotices,
                                                   AllocationBookingIdentifiers allocationBookingIndentifiers) {
        allbookingNotices.stream()
                .filter(bookingNotice -> BookingState.REQUEST.getCode().equals(bookingNotice.getState()))
                .filter(bookingNotice -> Objects.nonNull(bookingNotice.getAllocationId()))
                .findFirst()
                .ifPresent(bookingNotice -> bookingNoticeMatcherHelper.updateBookingNoticeForRelease(bookingNotice));
    }
}
