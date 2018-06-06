package com.inttra.mercury.cam.bookingnotice.service;

import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.cam.allocation.model.AllocationRef;
import com.inttra.mercury.cam.allocation.service.AllocationService;
import com.inttra.mercury.cam.bookingnotice.model.BookingNotice;
import com.inttra.mercury.cam.bookingnotice.model.BookingProjection;
import com.inttra.mercury.cam.bookingnotice.persistence.BookingNoticeDao;
import com.inttra.mercury.cam.contract.service.ContractService;
import com.inttra.mercury.cam.core.TeuUtil;
import com.inttra.mercury.cam.core.tenant.TenantContext;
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
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static com.inttra.mercury.cam.allocation.service.AllocationService.TERMINATING_INDICATOR;
import static java.util.stream.Collectors.toList;

@Slf4j
public class BookingNoticeMatcher {
    private final AllocationMatchingService allocationMatchingService;
    private final BookingNoticeDao bookingNoticeDao;
    private final BookingAllocationService bookingAllocationService;
    private final AllocationMatcher allocationMatcher;
    private final SupplyMatcher supplyMatcher;
    private final SupplyDao supplyDao;
    private final ContractService contractService;
    private final AllocationService allocationService;

    @Inject
    public BookingNoticeMatcher(AllocationMatchingService allocationMatchingService,
                                BookingNoticeDao bookingNoticeDao,
                                BookingAllocationService bookingAllocationService,
                                AllocationMatcher match,
                                SupplyMatcher supplyMatcher,
                                SupplyDao supplyDao,
                                ContractService contractService, AllocationService allocationService) {
        this.allocationMatchingService = allocationMatchingService;
        this.bookingNoticeDao = bookingNoticeDao;
        this.bookingAllocationService = bookingAllocationService;
        this.allocationMatcher = match;
        this.supplyMatcher = supplyMatcher;
        this.supplyDao = supplyDao;
        this.contractService = contractService;
        this.allocationService = allocationService;
    }

    public void matchAll(TenantContext tenantContext, List<BookingNotice> bookingNotices) {
        for (BookingNotice bookingNotice : bookingNotices) {
            match(tenantContext, bookingNotice);
        }
    }

    public void match(TenantContext tenantContext, BookingNotice bookingNotice) {
        if (isValidExternalRequest(bookingNotice)) {
            List<AllocationContainerMatch> allocationContainerMatches = allocationMatchingService.matchAllocationsWithBookingNoticeRequest(bookingNotice);

            if (!allocationContainerMatches.isEmpty()) {
                allocationContainerMatches.forEach((allocationMatch) -> {
                    AllocationRef allocationRef = AllocationRef.from(allocationMatch.getAllocation());
                    allocationService.updateAllocationsWithBookingInfo(tenantContext, allocationRef, bookingNotice.getFreightForwarderReference(), bookingNotice.getInttraReference());
                });
                updateBookingNoticeForAllocate(bookingNotice, allocationContainerMatches);
            } else {
                Optional<Supply> bestMatchSupply = supplyMatcher.getBestMatchSupply(tenantContext.getPrincipal().getCompanyId(), bookingNotice);
                bestMatchSupply.ifPresent(supply -> {
                    updateSupply(supply.getUniqueId(), SupplyBooking.builder()
                            .supplyId(supply.getUniqueId())
                            .fFReferenceNumber(bookingNotice.getFreightForwarderReference())
                            .inttraReferenceNumber(bookingNotice.getInttraReference())
                            .build());
                    updateBookingNotice(bookingNotice, supply);
                });
            }
        }

        Map<String, List<BookingNotice>> ffRefToBookingNoticesMap = groupBookingNoticesByFreightForwarderRef(bookingNotice);
        Map<String, List<BookingNotice>> inttraRefToBookingNoticesMap = groupBookingNoticesByInttraRef(bookingNotice);

        Map<String, BookingIdentifiers> ffRefToAllocationBookingIdentifiersMap = matchAllocationsWithIdentifiers(tenantContext.getPrincipal(), ffRefToBookingNoticesMap, inttraRefToBookingNoticesMap);

        ffRefToAllocationBookingIdentifiersMap.forEach((ffRef, bookingIdentifiers) -> {
            if (bookingIdentifiers.getAllocationRefs() != null) {
                bookingIdentifiers.getAllocationRefs().forEach(ref -> {
                    log.info("Processing FFRef : {}, Allocation Id :{}, Forecast Id : {}",
                            ffRef, ref.getAllocationId(),
                            ref.getForecastId());
                });
            } else {
                log.info("Processing FFRef : {}, SupplyId Id :{}",
                        ffRef, bookingIdentifiers.getSupplyId());
            }
            String inttraRef = bookingIdentifiers.getInttraReferenceNumber();
            List<BookingNotice> allbookingNotices = getAllBookingNotices(ffRefToBookingNoticesMap, inttraRefToBookingNoticesMap, ffRef, inttraRef);
            BookingProjection bookingProjection = getBookingAllocation(allbookingNotices);
            if (bookingProjection != null) {
                log.info("FFRef : {} -> Booking State - {}, teu : {}", ffRef, bookingProjection.getState(), bookingProjection.getTeu());
                if (bookingIdentifiers.getAllocationRefs() != null) {
                    for (AllocationRef ref : bookingIdentifiers.getAllocationRefs()) {
                        if (bookingProjection.getState() == BookingAllocationStateType.Confirmed
                                || bookingProjection.getState() == BookingAllocationStateType.Terminated) {
                            allocationService.updateAllocationsWithBookingInfo(tenantContext, ref, ffRef, inttraRef);
                        }
                    }
                    allocationMatcher.updateContracts(tenantContext, bookingProjection, bookingIdentifiers.getAllocationRefs(), ffRef, inttraRef);
                } else if (bookingIdentifiers.getSupplyId() != null) {
                    String supplyId = bookingIdentifiers.getSupplyId();
                    SupplyBooking supplyBooking = SupplyBooking.builder()
                            .supplyId(supplyId)
                            .fFReferenceNumber(ffRef)
                            .inttraReferenceNumber(inttraRef)
                            .bookedTeu(bookingProjection.getTeu())
                            .build();
                    Supply supply = updateSupply(supplyId, supplyBooking);
                    contractService.updateContracts(supply.getDetails().getContractId(), supplyBooking);
                }
                if (ffRefToBookingNoticesMap.containsKey(ffRef) && BookingAllocationStateType.Terminated.equals(bookingProjection.getState())) {
                    updateBookingNoticeForTermination(allbookingNotices);
                }
            }
        });
    }

    private boolean isValidExternalRequest(BookingNotice bookingNotice) {
        return BookingState.REQUEST.getCode().equals(bookingNotice.getState())
                && BookingNoticeSourceType.External.toString().equals(bookingNotice.getSource())
                && bookingNotice.isValid();
    }

    private void updateBookingNoticeForAllocate(BookingNotice bookingNotice, List<AllocationContainerMatch> allocations) {
        List<AllocationRef> allocationRefs = allocations.stream()
                .map(match -> AllocationRef.builder()
                        .forecastId(match.getAllocation().getForecastId())
                        .supplyId(match.getAllocation().getSupplyId())
                        .distinguishedName(match.getAllocation().getDistinguishedName())
                        .allocationId(match.getAllocation().getAllocationId())
                        .teuQuantity(TeuUtil.calculateRoundedUpTeu(match.getBookingContainerType(), match.getBookingContainer().getCount()))
                        .build()).collect(toList());
        bookingNotice.setMatched(true);
        bookingNotice.setAllocationRefs(allocationRefs);
        bookingNoticeDao.save(bookingNotice);
    }

    private Supply updateSupply(String supplyId, SupplyBooking booking) {
        Optional<Supply> supplyOptional = supplyDao.findOne(supplyId);
        if (!supplyOptional.isPresent()) {
            return null;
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
        return supply;
    }

    private void updateBookingNotice(BookingNotice bookingNotice, Supply supply) {
        bookingNotice.setSupplyId(supply.getUniqueId());
        bookingNotice.setMatched(true);
        bookingNoticeDao.save(bookingNotice);
    }

    private Map<String, List<BookingNotice>> groupBookingNoticesByFreightForwarderRef(BookingNotice bookingNotice) {
        return Stream.of(bookingNotice)
                .filter(x -> Objects.nonNull(x.getFreightForwarderReference()))
                .collect(Collectors.groupingBy(BookingNotice::getFreightForwarderReference));
    }

    private Map<String, List<BookingNotice>> groupBookingNoticesByInttraRef(BookingNotice bookingNotice) {
        return Stream.of(bookingNotice)
                .filter(x -> Objects.nonNull(x.getInttraReference()))
                .collect(Collectors.groupingBy(BookingNotice::getInttraReference));
    }

    private Map<String, BookingIdentifiers> matchAllocationsWithIdentifiers
            (InttraPrincipal inttraPrincipal,
             Map<String, List<BookingNotice>> ffRefToBookingNoticesMap,
             Map<String, List<BookingNotice>> inttraRefToBookingNoticesMap) {
        Map<String, BookingIdentifiers> identifierToAllocationMap = matchAllocationsWithIdentifierFFRef(inttraPrincipal, ffRefToBookingNoticesMap);
        return matchAllocationsWithIdentifierInttraRef(inttraPrincipal, inttraRefToBookingNoticesMap,
                identifierToAllocationMap);
    }

    private Map<String, BookingIdentifiers> matchAllocationsWithIdentifierFFRef
            (InttraPrincipal inttraPrincipal,
             Map<String, List<BookingNotice>> ffRefToBookingNoticesMap) {
        Map<String, BookingIdentifiers> identifierToAllocationMap
                = ffRefToBookingNoticesMap.keySet().stream()
                .filter(Objects::nonNull)
                .map(bookingNoticeDao::getBookingNoticesByFreightForwarderRef)
                .flatMap(Collection::stream)
                .filter(x -> Objects.nonNull(x.getAllocationRefs()) || Objects.nonNull(x.getSupplyId()))
                .collect(Collectors.toMap(BookingNotice::getFreightForwarderReference,
                        bkn -> new BookingIdentifiers(bkn.getFreightForwarderReference(), bkn.getAllocationRefs(), bkn.getSupplyId()), (b1, b2) -> b1
                ));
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
            Map<String, BookingIdentifiers> allocationBkMap = matchAllocationsWithFFRef(Sets.newSet(freightForwarderRef));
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

    private List<BookingNotice> addBookingNoticesFromAllSources(String fFReferenceNumber, String inttraReference,
                                                                List<BookingNotice> newBookingNotices) {
        List<BookingNotice> allBookings = new ArrayList<>(newBookingNotices);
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

    private List<BookingNotice> getAllBookingNotices(Map<String, List<BookingNotice>> ffRefToBookingNoticesMap,
                                                     Map<String, List<BookingNotice>> inttraRefToBookingNoticesMap,
                                                     String ffRef,
                                                     String inttraRef) {
        List<BookingNotice> bkNotices = getBookingNotices(ffRefToBookingNoticesMap, inttraRefToBookingNoticesMap, ffRef, inttraRef);
        return addBookingNoticesFromAllSources(ffRef, inttraRef, bkNotices);
    }

    private Map<String, BookingIdentifiers> matchAllocationsWithFFRef(Set<String> set) {
        return set.stream()
                .filter(Objects::nonNull)
                .map(bookingNoticeDao::getBookingNoticesByFreightForwarderRef)
                .flatMap(Collection::stream)
                .filter(x -> Objects.nonNull(x.getAllocationRefs()) || Objects.nonNull(x.getSupplyId()))
                .collect(Collectors.toMap(BookingNotice::getFreightForwarderReference,
                        bkn -> new BookingIdentifiers(bkn.getFreightForwarderReference(), bkn.getAllocationRefs(), bkn.getSupplyId()), (b1, b2) -> b1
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

    private void updateBookingNoticeForTermination(List<BookingNotice> allBookingNotices) {
        allBookingNotices.stream()
                .filter(bookingNotice -> BookingState.REQUEST.getCode().equals(bookingNotice.getState()))
                .filter(bookingNotice -> Objects.nonNull(bookingNotice.getAllocationRefs()))
                .filter(BookingNotice::isValid)
                .findFirst()
                .ifPresent(this::updateBookingNoticeForRelease);
    }


    private void updateBookingNoticeForRelease(BookingNotice bookingNotice) {
        bookingNotice.setAllocationRefs(null);
        bookingNotice.setSupplyId(null);
        bookingNoticeDao.save(bookingNotice);
    }
}
