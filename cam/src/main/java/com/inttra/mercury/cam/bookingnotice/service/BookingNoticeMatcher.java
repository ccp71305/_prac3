package com.inttra.mercury.cam.bookingnotice.service;

import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.cam.allocation.model.Allocation;
import com.inttra.mercury.cam.bookingnotice.model.BookingNotice;
import com.inttra.mercury.cam.bookingnotice.model.BookingProjection;
import com.inttra.mercury.cam.bookingnotice.persistence.BookingNoticeDao;
import com.inttra.mercury.cam.contract.service.ContractService;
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

import static com.inttra.mercury.cam.allocation.service.AllocationService.TERMINATING_INDICATOR;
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
    private final SupplyDao supplyDao;
    private final ContractService contractService;

    @Inject
    public BookingNoticeMatcher(AllocationMatchingService allocationMatchingService,
                                BookingNoticeDao bookingNoticeDao,
                                BookingAllocationService bookingAllocationService,
                                AllocationMatcher match,
                                SupplyMatcher supplyMatcher,
                                SupplyDao supplyDao,
                                ContractService contractService) {
        this.allocationMatchingService = allocationMatchingService;
        this.bookingNoticeDao = bookingNoticeDao;
        this.bookingAllocationService = bookingAllocationService;
        this.allocationMatcher = match;
        this.supplyMatcher = supplyMatcher;
        this.supplyDao = supplyDao;
        this.contractService = contractService;
    }

    public void match(InttraPrincipal inttraPrincipal, List<BookingNotice> bookingNotices) {
        List<BookingNotice> requestNotices = getRequestNotices(bookingNotices);

        Map<String, Optional<BookingIdentifiers>> allocationMatchResults = matchToAllocations(inttraPrincipal, requestNotices);

        Map<String, BookingIdentifiers> matchedRefs = getMatchedResults(allocationMatchResults);

        List<BookingNotice> nonMatchedBookingNotices = requestNotices.stream()
                .filter(bookingNotice -> !matchedRefs.containsKey(bookingNotice.getFreightForwarderReference()))
                .collect(toList());

        Map<BookingNotice, Optional<Supply>> supplyMatchResults = nonMatchedBookingNotices.stream()
                .collect(toMap(identity(), bookingNotice -> supplyMatcher.getBestMatchSupply(inttraPrincipal.getCompanyId(), bookingNotice)));

        Map<BookingNotice, Supply> matchedSupplies = getMatchedResults(supplyMatchResults);

        matchedSupplies.forEach((bookingNotice, supply) -> {
            matchedRefs.put(bookingNotice.getFreightForwarderReference(),
                    new BookingIdentifiers(bookingNotice.getFreightForwarderReference(), null, null, supply.getUniqueId(), supply));
        });

        matchedSupplies.forEach((bookingNotice, supply) -> updateSupply(supply.getUniqueId(), SupplyBooking.builder()
                .supplyId(supply.getUniqueId())
                .fFReferenceNumber(bookingNotice.getFreightForwarderReference())
                .inttraReferenceNumber(bookingNotice.getInttraReference())
                .build()));
        matchedSupplies.forEach(this::updateBookingNotice);

        Map<String, List<BookingNotice>> ffRefToBookingNoticesMap = groupBookingNoticesByFreightForwarderRef(bookingNotices);
        Map<String, List<BookingNotice>> inttraRefToBookingNoticesMap = groupBookingNoticesByInttraRef(bookingNotices);

        Map<String, BookingIdentifiers> ffRefToAllocationBookingIdentifiersMap = matchAllocationsWithIdentifiers(inttraPrincipal, ffRefToBookingNoticesMap, inttraRefToBookingNoticesMap, matchedRefs);

        ffRefToAllocationBookingIdentifiersMap.forEach((ffRef, bookingIdentifiers) -> {
            if (bookingIdentifiers.getAllocation() != null) {
                log.info("Processing FFRef : {}, Allocation Id :{}, Forecast Id : {}",
                        ffRef, bookingIdentifiers.getAllocation().getAllocationId(),
                        bookingIdentifiers.getAllocation().getForecastId());
            } else {
                log.info("Processing FFRef : {}, SupplyId Id :{}",
                        ffRef, bookingIdentifiers.getSupplyId());
            }
            String inttraRef = bookingIdentifiers.getInttraReferenceNumber();
            List<BookingNotice> allbookingNotices = getAllBookingNotices(ffRefToBookingNoticesMap, inttraRefToBookingNoticesMap, ffRef, inttraRef);
            BookingProjection bookingProjection = getBookingAllocation(allbookingNotices);
            if (bookingProjection != null) {
                log.info("FFRef : {} -> Booking State - {}, teu : {}", ffRef, bookingProjection.getState(), bookingProjection.getTeu());
                InttraPrincipal inttraPrincipalForUpdate = allocationMatcher.createInttraPrincipal(allbookingNotices.get(0).getBookerParticipantId());
                if (bookingIdentifiers.getAllocation() != null) {
                    allocationMatcher.updateAllocations(inttraPrincipalForUpdate, ffRef, inttraRef, bookingProjection, bookingIdentifiers.getAllocation());
                    allocationMatcher.updateContracts(inttraPrincipalForUpdate, bookingProjection, bookingIdentifiers.getAllocation());
                } else if (bookingIdentifiers.getSupplyId() != null) {
                    Supply supply = bookingIdentifiers.getSupply();
                    SupplyBooking supplyBooking = SupplyBooking.builder()
                            .supplyId(supply.getUniqueId())
                            .fFReferenceNumber(bookingIdentifiers.getFreightForwarderReferenceNumber())
                            .inttraReferenceNumber(bookingIdentifiers.getInttraReferenceNumber())
                            .bookedTeu(bookingProjection.getTeu())
                            .build();
                    updateSupply(supply.getUniqueId(), supplyBooking);
                    contractService.updateContracts(supply.getDetails().getContractId(), supplyBooking);
                }
                if (ffRefToBookingNoticesMap.containsKey(ffRef) && BookingAllocationStateType.Terminated.equals(bookingProjection.getState())) {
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

    private void updateSupply(String supplyId, SupplyBooking booking) {
        Optional<Supply> supplyOptional = supplyDao.findOne(supplyId);
        if (!supplyOptional.isPresent()) {
            return;
        }
        Supply supply = supplyOptional.get();
        if (supply.getBookings() == null) {
            supply.setBookings(new ArrayList<>());
        }

        if (booking.getBookedTeu() == TERMINATING_INDICATOR) {
            supply.getBookings().removeIf(bookingToRemove -> Objects.equals(booking.getSupplyId(), bookingToRemove.getSupplyId()));
        } else {
            Optional<SupplyBooking> existingBooking = supply.getBookings().stream()
                    .filter(aBooking -> Objects.equals(aBooking.getSupplyId(), booking.getSupplyId()))
                    .filter(aBooking -> Objects.equals(aBooking.getFFReferenceNumber(), booking.getFFReferenceNumber()))
                    .filter(aBooking -> Objects.equals(aBooking.getInttraReferenceNumber(), booking.getInttraReferenceNumber()))
                    .findFirst();
            if (existingBooking.isPresent()) {
                SupplyBooking supplyBooking = existingBooking.get();
                supplyBooking.setBookedTeu(booking.getBookedTeu());
                supplyBooking.setFFReferenceNumber(booking.getFFReferenceNumber());
                supplyBooking.setInttraReferenceNumber(booking.getInttraReferenceNumber());
            } else {
                supply.getBookings().add(booking);
            }
        }

        supplyDao.save(supply);
    }

    private void updateBookingNotice(BookingNotice bookingNotice, Supply supply) {
        bookingNotice.setSupplyId(supply.getUniqueId());
        bookingNotice.setMatched(true);
        bookingNoticeDao.save(bookingNotice);
    }

    private Map<String, Optional<BookingIdentifiers>> matchToAllocations(InttraPrincipal inttraPrincipal, List<BookingNotice> bookingNotices) {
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
                                return Optional.of(new BookingIdentifiers(ffReferenceNumber, allocationId, allocation, null, null));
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

    private Map<String, BookingIdentifiers> matchAllocationsWithIdentifiers
            (InttraPrincipal inttraPrincipal,
             Map<String, List<BookingNotice>> ffRefToBookingNoticesMap,
             Map<String, List<BookingNotice>> inttraRefToBookingNoticesMap,
             Map<String, BookingIdentifiers> identifierToAllocationMap
            ) {
        identifierToAllocationMap = matchAllocationsWithIdentifierFFRef(inttraPrincipal, ffRefToBookingNoticesMap,
                identifierToAllocationMap);
        return matchAllocationsWithIdentifierInttraRef(inttraPrincipal, inttraRefToBookingNoticesMap,
                identifierToAllocationMap);
    }

    private Map<String, BookingIdentifiers> matchAllocationsWithIdentifierFFRef
            (InttraPrincipal inttraPrincipal,
             Map<String, List<BookingNotice>> ffRefToBookingNoticesMap,
             Map<String, BookingIdentifiers> identifierToAllocationMap
            ) {
        identifierToAllocationMap.putAll(matchAllocationsWithFFRef(inttraPrincipal, ffRefToBookingNoticesMap.keySet()));
        identifierToAllocationMap.forEach((ffRef, BookingIdentifiers) -> {
            if (BookingIdentifiers.getInttraReferenceNumber() == null) {
                String inttraRef = getInttraReferenceNumber(ffRef, ffRefToBookingNoticesMap);
                BookingIdentifiers.setInttraReferenceNumber(inttraRef);
            }
        });
        return identifierToAllocationMap;
    }

    private Map<String, BookingIdentifiers> matchAllocationsWithIdentifierInttraRef
            (InttraPrincipal inttraPrincipal,
             Map<String, List<BookingNotice>> inttraRefToBookingNoticesMap,
             Map<String, BookingIdentifiers> identifierToAllocationMap
            ) {
        Map<String, String> ffRefToInttraRefMapReduced = inttraRefToBookingNoticesMap.keySet().stream()
                .filter(z -> getFreightForwarderRef(z, inttraRefToBookingNoticesMap) == null)
                .collect(Collectors.toMap(inttraRef -> inttraRef, bookingNotices -> bookingNotices));

        ffRefToInttraRefMapReduced.forEach((inttraRef, bookingNotices) -> {
            String freightForwarderRef = getFreightForwarderReferenceNumber(inttraRef, inttraRefToBookingNoticesMap);
            Map<String, BookingIdentifiers> allocationBkMap = matchAllocationsWithFFRef(inttraPrincipal, Sets.newSet(freightForwarderRef));
            Map<String, BookingIdentifiers> updAllocationBkMap = allocationBkMap.entrySet()
                    .stream()
                    .collect(Collectors.toMap(Map.Entry::getKey,
                            (Map.Entry<String, BookingIdentifiers> e) -> {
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

    private BookingProjection getBookingAllocation(List<BookingNotice> bookingNotices) {
        bookingNotices.sort(Comparator.comparing(BookingNotice::getCreatedDateTimeUTC));
        return bookingAllocationService.getBookingProjection(bookingNotices).orElse(null);
    }

    private Supply getSupply(BookingNotice bookingNotice) {
        if (bookingNotice.getSupplyId() == null) {
            return null;
        }
        return supplyDao.findOne(bookingNotice.getSupplyId()).orElse(null);
    }

    private Allocation getAllocation(BookingNotice bookingNotice) {
        if (bookingNotice.getAllocationId() == null) {
            return null;
        }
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

    private Map<String, BookingIdentifiers> matchAllocationsWithFFRef(InttraPrincipal inttraPrincipal, Set<String> set) {
        return set.stream()
                .filter(Objects::nonNull)
                .map(bookingNoticeDao::getBookingNoticesByFreightForwarderRef)
                .flatMap(Collection::stream)
                .filter(x -> Objects.nonNull(x.getAllocationId()) || Objects.nonNull(x.getSupplyId()))
                .collect(Collectors.toMap(BookingNotice::getFreightForwarderReference,
                        bkn -> new BookingIdentifiers(bkn.getFreightForwarderReference(), bkn.getAllocationId(), getAllocation(bkn),
                                //merge function for avoiding collisions, should not occur, provided the booking notice freight forwarder reference is unique
                                bkn.getSupplyId(), getSupply(bkn)), (b1, b2) -> b1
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
