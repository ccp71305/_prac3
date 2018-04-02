package com.inttra.mercury.cam.bookingnotice.service;

import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.cam.allocation.model.Allocation;
import com.inttra.mercury.cam.bookingnotice.model.BookingNotice;
import com.inttra.mercury.cam.bookingnotice.model.BookingProjection;
import com.inttra.mercury.cam.bookingnotice.persistence.BookingNoticeDao;
import com.inttra.mercury.cam.contract.model.Booking;
import com.inttra.mercury.cam.contract.service.ContractService;
import com.inttra.mercury.cam.core.service.external.NetworkParticipantServiceClient;
import com.inttra.mercury.cam.redshift.model.BookingState;
import com.inttra.mercury.cam.supply.model.Supply;
import com.inttra.mercury.cam.supply.service.SupplyService;
import lombok.extern.slf4j.Slf4j;

import javax.inject.Inject;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

import static com.inttra.mercury.cam.allocation.service.AllocationService.TERMINATING_INDICATOR;
import static java.util.stream.Collectors.toList;
import static java.util.stream.Collectors.toMap;

@Slf4j
public class AllocationMatcher {
    private final AllocationMatchingService allocationMatchingService;
    private final BookingNoticeDao bookingNoticeDao;
    private final SupplyService supplyService;
    private final ContractService contractService;
    private final NetworkParticipantServiceClient networkParticipantClient;

    @Inject
    public AllocationMatcher(AllocationMatchingService allocationMatchingService, BookingNoticeDao bookingNoticeDao,
                             SupplyService supplyService, ContractService contractService,
                             NetworkParticipantServiceClient networkParticipantClient) {
        this.allocationMatchingService = allocationMatchingService;
        this.bookingNoticeDao = bookingNoticeDao;
        this.supplyService = supplyService;
        this.contractService = contractService;
        this.networkParticipantClient = networkParticipantClient;
    }

    Map<String, Optional<Allocation>> matchAllocations(List<BookingNotice> bookingNoticesWithRequestState) {
        List<BookingNotice> bookingNoticeStream = bookingNoticesWithRequestState
                .stream()
                .filter(this::freightForwarderRefNotAllocated)
                .collect(toList());
        return bookingNoticeStream.stream()
                .collect(toMap(
                        BookingNotice::getFreightForwarderReference,
                        allocationMatchingService::matchAllocationsWithBookingNoticeRequest));
    }

    private boolean freightForwarderRefNotAllocated(BookingNotice bookingNotice) {
        return getBookingNoticesByFFRef(bookingNotice.getFreightForwarderReference())
                .stream()
                .noneMatch(bkNotice -> Objects.nonNull(bkNotice.getAllocationId()));
    }

    String findInttraRefFromCarrierBookingNumber(List<BookingNotice> bkNotices) {
        Optional<String> carrierBookingNumber = getCarrierBookingNumber(bkNotices);
        if (carrierBookingNumber.isPresent()) {
            List<BookingNotice> bns = bookingNoticeDao.getBookingNoticesByCarrierBookingNumber(carrierBookingNumber.get());
            return bns.stream().filter(bn -> Objects.nonNull(bn.getInttraReference()))
                    .map(BookingNotice::getInttraReference)
                    .findFirst().orElse(null);
        }
        return null;
    }

    void updateAllocations(InttraPrincipal inttraPrincipal, String ffReference, String inttraReference,
                           BookingProjection bookingProjection,
                           Allocation allocation) {
        if (BookingAllocationStateType.Terminated.equals(bookingProjection.getState())) {
            allocationMatchingService.persist(inttraPrincipal, allocation,
                    inttraReference,
                    ffReference, bookingProjection.getTeu());
        } else if (BookingAllocationStateType.Confirmed.equals(bookingProjection.getState())) {
            allocationMatchingService.persist(inttraPrincipal, allocation,
                    inttraReference,
                    ffReference, bookingProjection.getTeu());
        }
    }

    void updateBookingNoticeForAllocate(BookingNotice bookingNotice, Allocation allocation) {
        bookingNotice.setMatched(true);
        bookingNotice.setAllocationId(constructAllocationId(allocation.getForecastId(), allocation.getAllocationId()));
        bookingNoticeDao.save(bookingNotice);
    }

    void updateBookingNoticeForRelease(BookingNotice bookingNotice) {
        bookingNotice.setAllocationId(null);
        bookingNotice.setSupplyId(null);
        bookingNoticeDao.save(bookingNotice);
    }

    private String constructAllocationId(String forecastId, String allocationId) {
        return forecastId + "|" + allocationId;
    }

    void updateContracts(InttraPrincipal inttraPrincipal, BookingProjection bookingProjection, Allocation allocation) {
        Optional<Supply> supply = supplyService.findOne(inttraPrincipal.getCompanyId(), allocation.getSupplyId());
        String contractId = supply.get().getDetails().getContractId();
        if (BookingAllocationStateType.Terminated.equals(bookingProjection.getState())) {
            Booking booking = new Booking(allocation.getAllocationId(), allocation.getFFReferenceNumber(),
                    allocation.getInttraReferenceNumber(), TERMINATING_INDICATOR);
            contractService.updateContracts(contractId, booking);
        } else if (BookingAllocationStateType.Confirmed.equals(bookingProjection.getState())) {
            Booking booking = new Booking(allocation.getAllocationId(), allocation.getFFReferenceNumber(),
                    allocation.getInttraReferenceNumber(), allocation.getBookedTeu());
            contractService.updateContracts(contractId, booking);
        }
    }

    private Optional<String> getCarrierBookingNumber(List<BookingNotice> bkNotices) {
        return bkNotices.stream()
                .filter(notice -> BookingState.CONFIRM.getCode().equals(notice.getState()))
                .filter(bkNotice -> bkNotice.getCarrierBookingNumber() != null)
                .map(BookingNotice::getCarrierBookingNumber)
                .findFirst();
    }

    Optional<String> getInttraRefFromFFRefUsingCarrierBN(String freightForwarderRef) {
        Optional<String> carrierBN = getBookingNoticesByFFRef(freightForwarderRef).stream()
                .filter(x -> Objects.nonNull(x.getCarrierBookingNumber()))
                .map(BookingNotice::getCarrierBookingNumber)
                .findFirst();
        if (carrierBN.isPresent()) {
            return getBookingNoticesByCarrierBookingNumber(carrierBN.get()).stream()
                    .filter(x -> Objects.nonNull(x.getInttraReference()))
                    .map(BookingNotice::getInttraReference)
                    .findFirst();
        }
        return Optional.empty();
    }

    private Optional<String> getCarrierBookingNumber(String inttraRef, Map<String, List<BookingNotice>> inttraRefToBookingNoticesMap) {
        Optional<String> carrierBN = Optional.empty();
        if (inttraRefToBookingNoticesMap.get(inttraRef) != null) {
            carrierBN = inttraRefToBookingNoticesMap.get(inttraRef)
                    .stream()
                    .filter(Objects::nonNull)
                    .filter(x -> Objects.nonNull(x.getCarrierBookingNumber()))
                    .map(BookingNotice::getCarrierBookingNumber)
                    .findFirst();
        }
        if (!carrierBN.isPresent()) {
            carrierBN = getBookingNoticesByINTTRARef(inttraRef).stream()
                    .filter(x -> Objects.nonNull(x.getCarrierBookingNumber()))
                    .map(BookingNotice::getCarrierBookingNumber)
                    .findFirst();
        }
        return carrierBN;
    }

    Optional<String> getFFRefFromInttraRefUsingCarrierBN(String inttraRef, Map<String, List<BookingNotice>> inttraRefToBookingNoticesMap) {
        Optional<String> carrierBN = getCarrierBookingNumber(inttraRef, inttraRefToBookingNoticesMap);
        if (carrierBN.isPresent()) {
            return getBookingNoticesByCarrierBookingNumber(carrierBN.get()).stream().filter(x -> x.getFreightForwarderReference() != null)
                    .map(BookingNotice::getFreightForwarderReference)
                    .findFirst();
        }
        return Optional.empty();
    }

    List<BookingNotice> getBookingNoticesByFFRef(String freightForwardReference) {
        List<BookingNotice> bookingNotices = bookingNoticeDao.getBookingNoticesByFreightForwarderRef(freightForwardReference);
        return Optional.ofNullable(bookingNotices).orElse(new ArrayList<>());
    }

    List<BookingNotice> getBookingNoticesByINTTRARef(String inttraReference) {
        List<BookingNotice> bookingNotices = bookingNoticeDao.getBookingNoticesByINTTRARef(inttraReference);
        return Optional.ofNullable(bookingNotices).orElse(new ArrayList<>());
    }

    List<BookingNotice> getBookingNoticesByCarrierBookingNumber(String carrierBookingNumber) {
        List<BookingNotice> bookingNotices = bookingNoticeDao.getBookingNoticesByCarrierBookingNumber(carrierBookingNumber);
        return Optional.ofNullable(bookingNotices).orElse(new ArrayList<>());
    }

    InttraPrincipal createInttraPrincipal(Integer networkParticipantId) {
        InttraPrincipal inttraPrincipal = new InttraPrincipal();
        inttraPrincipal.setCompanyId(getBookerInttraCompanyId(networkParticipantId));
        return inttraPrincipal;
    }

    private Integer getBookerInttraCompanyId(Integer networkParticipantId) {
        return networkParticipantClient.getNetworkParticipantById(networkParticipantId)
                .orElseThrow(() -> new InvalidBookingNoticeException("Can't find inttra id for given network participant id: " + networkParticipantId))
                .getInttraCompanyId();
    }
}
