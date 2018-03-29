package com.inttra.mercury.cam.bookingnotice.service;

import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.cam.allocation.model.Allocation;
import com.inttra.mercury.cam.bookingnotice.model.BookingNotice;
import com.inttra.mercury.cam.bookingnotice.model.Container;
import com.inttra.mercury.cam.bookingnotice.persistence.BookingNoticeDao;
import com.inttra.mercury.cam.core.TeuUtil;
import com.inttra.mercury.cam.core.model.ContainerType;
import com.inttra.mercury.cam.core.service.external.CachingContainerTypeService;
import com.inttra.mercury.cam.redshift.model.BookingState;
import com.inttra.mercury.cam.supply.model.Supply;
import com.inttra.mercury.cam.supply.model.SupplyBooking;
import com.inttra.mercury.cam.supply.persistence.SupplyDao;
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

import static java.util.function.Function.identity;
import static java.util.stream.Collectors.toList;
import static java.util.stream.Collectors.toMap;

@Slf4j
public class BookingNoticeMatcher {
    private final AllocationMatchingService allocationMatchingService;
    private final BookingNoticeDao bookingNoticeDao;
    private final BookingAllocationService bookingAllocationService;
    private final AllocationMatcher allocationMatcher;
    private final SupplyMatcher supplyMatcher;
    private final CachingContainerTypeService containerTypeService;
    private final SupplyDao supplyDao;

    @Inject
    public BookingNoticeMatcher(AllocationMatchingService allocationMatchingService,
                                BookingNoticeDao bookingNoticeDao,
                                BookingAllocationService bookingAllocationService,
                                AllocationMatcher match,
                                SupplyMatcher supplyMatcher,
                                CachingContainerTypeService containerTypeService,
                                SupplyDao supplyDao) {
        this.allocationMatchingService = allocationMatchingService;
        this.bookingNoticeDao = bookingNoticeDao;
        this.bookingAllocationService = bookingAllocationService;
        this.allocationMatcher = match;
        this.supplyMatcher = supplyMatcher;
        this.containerTypeService = containerTypeService;
        this.supplyDao = supplyDao;
    }

    public void match(InttraPrincipal inttraPrincipal, List<BookingNotice> bookingNotices) {
        List<BookingNotice> requestNotices = getRequestNotices(bookingNotices);

        Map<String, Optional<AllocationBookingIdentifiers>> allocationMatchResults = matchToAllocations(inttraPrincipal, requestNotices);

        Map<String, AllocationBookingIdentifiers> matchedRefs = getMatchedResults(allocationMatchResults);

        List<BookingNotice> nonMatchedBookingNotices = requestNotices.stream()
                .filter(bookingNotice -> !matchedRefs.containsKey(bookingNotice.getFreightForwarderReference()))
                .collect(toList());

        Map<BookingNotice, Optional<Supply>> supplyMatchResults = nonMatchedBookingNotices.stream()
                .collect(toMap(identity(), bookingNotice -> supplyMatcher.findSupply(inttraPrincipal.getCompanyId(), bookingNotice)));

        Map<BookingNotice, Supply> matchedSupplies = getMatchedResults(supplyMatchResults);

        matchedSupplies.forEach(this::updateSupply);
        matchedSupplies.forEach(this::updateBookingNotice);

        Map<String, List<BookingNotice>> ffRefToBookingNoticesMap = groupBookingNoticesByFreightForwarderRef(bookingNotices);
        Map<String, List<BookingNotice>> inttraRefToBookingNoticesMap = groupBookingNoticesByInttraRef(bookingNotices);

        Map<String, AllocationBookingIdentifiers> ffRefToAllocationBookingIdentifiersMap = matchAllocationsWithIdentifiers(inttraPrincipal, ffRefToBookingNoticesMap, inttraRefToBookingNoticesMap, matchedRefs);

        ffRefToAllocationBookingIdentifiersMap.forEach((ffRef, allocationBookingIdentifiers) -> {
            log.info("Processing FFRef : {}, Allocation Id :{}, Forecast Id : {}",
                    ffRef, allocationBookingIdentifiers.getAllocation().getAllocationId(),
                    allocationBookingIdentifiers.getAllocation().getForecastId());
            String inttraRef = allocationBookingIdentifiers.getInttraReferenceNumber();
            List<BookingNotice> allbookingNotices = getAllBookingNotices(ffRefToBookingNoticesMap, inttraRefToBookingNoticesMap, ffRef, inttraRef);
            BookingAllocation bookingAllocation = getBookingAllocation(allbookingNotices);
            if (bookingAllocation != null) {
                log.info("FFRef : {} -> Booking State - {}, teu : {}", ffRef, bookingAllocation.getState(), bookingAllocation.getTeu());
                InttraPrincipal inttraPrincipalForUpdate = allocationMatcher.createInttraPrincipal(allbookingNotices.get(0).getBookerParticipantId());
                allocationMatcher.updateAllocations(inttraPrincipalForUpdate, ffRef, inttraRef, bookingAllocation, allocationBookingIdentifiers.getAllocation());
                allocationMatcher.updateContracts(inttraPrincipalForUpdate, bookingAllocation, allocationBookingIdentifiers.getAllocation());
                if (ffRefToBookingNoticesMap.containsKey(ffRef) && BookingAllocationStateType.Terminated.equals(bookingAllocation.getState())) {
                    updateBookingNoticeForTermination(allbookingNotices);
                }
            }
        });
    }

    private <K, V> Map<K, V> getMatchedResults(Map<K, Optional<V>> matchResults) {
        return matchResults.entrySet().stream()
                .filter(e -> e.getValue().isPresent())
                .collect(toMap(Map.Entry::getKey, e -> e.getValue().get()));
    }

    private void updateSupply(BookingNotice bookingNotice, Supply supply) {
        if (supply.getBookings() == null) {
            supply.setBookings(new ArrayList<>());
        }

        SupplyBooking supplyBooking = SupplyBooking.builder()
                .fFReferenceNumber(bookingNotice.getFreightForwarderReference())
                .inttraReferenceNumber(bookingNotice.getInttraReference())
                .bookedTeu(calculateTotalTEU(bookingNotice.getContainers()))
                .build();

        supply.getBookings().add(supplyBooking);
        supplyDao.save(supply);
    }

    private void updateBookingNotice(BookingNotice bookingNotice, Supply supply) {
        bookingNotice.setSupplyId(supply.getUniqueId());
        bookingNotice.setMatched(true);
        bookingNoticeDao.save(bookingNotice);
    }

    private double calculateTotalTEU(List<Container> containers) {
        Container container = containers.get(0);
        Optional<ContainerType> containerType = containerTypeService.getContainerType(container.getContainerISOCode());

        if (containerType.isPresent()) {
            return TeuUtil.calculateTeu(containerType.get(), container.getCount());
        } else {
            throw new RuntimeException("unknown Container type.");
        }
    }

    private Map<String, Optional<AllocationBookingIdentifiers>> matchToAllocations(InttraPrincipal inttraPrincipal, List<BookingNotice> bookingNotices) {
        Map<String, BookingNotice> refToBookingNotices = bookingNotices.stream()
                .collect(toMap(BookingNotice::getFreightForwarderReference, identity()));

        Map<String, Optional<Allocation>> bookingNoticeMatch = allocationMatcher.matchAllocations(bookingNotices);

        bookingNoticeMatch.forEach((ffReference, allocationOptional) ->
                allocationOptional.ifPresent((allocation) -> {
                    allocationMatchingService.persist(inttraPrincipal, allocation);
                    allocationMatcher.updateBookingNoticeForAllocate(refToBookingNotices.get(ffReference), allocation);
                }));

        return bookingNoticeMatch.entrySet().stream()
                .collect(toMap(
                        Map.Entry::getKey,
                        entry -> {
                            Optional<Allocation> allocationOptional = entry.getValue();
                            if (allocationOptional.isPresent()) {
                                Allocation allocation = allocationOptional.get();
                                String ffReferenceNumber = allocation.getFFReferenceNumber();
                                String allocationId = allocation.getAllocationId();
                                return Optional.of(new AllocationBookingIdentifiers(ffReferenceNumber, allocationId, allocation));
                            } else {
                                return Optional.empty();
                            }

                        }));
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
            allBookings.addAll(allocationMatcher.getBookingNoticesByFFRef(fFReferenceNumber));
        if (inttraReference != null)
            allBookings.addAll(allocationMatcher.getBookingNoticesByINTTRARef(inttraReference));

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
        InttraPrincipal principalForSearch = allocationMatcher.createInttraPrincipal(bookingNotice.getBookerParticipantId());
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
            inttraRef = allocationMatcher.getBookingNoticesByFFRef(freightForwarderRef).stream().filter(x -> x.getInttraReference() != null)
                    .map(BookingNotice::getInttraReference).findFirst().orElse(null);
            if (inttraRef == null) {
                inttraRef = allocationMatcher.getInttraRefFromFFRefUsingCarrierBN(freightForwarderRef).orElse(null);
            }
        }
        return inttraRef;
    }

    private String getFreightForwarderReferenceNumber(String inttraRef, Map<String, List<BookingNotice>> inttraRefToBookingNoticesMap) {
        String freightForwarderRef = bookingNoticeDao.getBookingNoticesByINTTRARef(inttraRef).stream()
                .filter(x -> Objects.nonNull(x.getFreightForwarderReference()))
                .map(BookingNotice::getFreightForwarderReference).findFirst().orElse(null);
        if (freightForwarderRef == null) {
            freightForwarderRef = allocationMatcher.getFFRefFromInttraRefUsingCarrierBN(inttraRef,
                    inttraRefToBookingNoticesMap).orElse(null);
        }
        return freightForwarderRef;
    }

    private void updateBookingNoticeForTermination(List<BookingNotice> allbookingNotices) {
        allbookingNotices.stream()
                .filter(bookingNotice -> BookingState.REQUEST.getCode().equals(bookingNotice.getState()))
                .filter(bookingNotice -> Objects.nonNull(bookingNotice.getAllocationId()))
                .findFirst()
                .ifPresent(allocationMatcher::updateBookingNoticeForRelease);
    }
}
