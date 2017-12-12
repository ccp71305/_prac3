package com.inttra.mercury.cam.bookingnotice.service;

import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.cam.allocation.model.Allocation;
import com.inttra.mercury.cam.bookingnotice.model.BookingNotice;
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
import java.util.function.Function;
import java.util.stream.Collectors;

@Slf4j
public class BookingNoticeMatcherHelper {
    private final AllocationMatchingService allocationMatchingService;
    private final BookingNoticeDao bookingNoticeDao;
    private final SupplyService supplyService;
    private final ContractService contractService;
    private final NetworkParticipantServiceClient networkParticipantClient;

    @Inject
    public BookingNoticeMatcherHelper(AllocationMatchingService allocationMatchingService, BookingNoticeDao bookingNoticeDao,
                                      SupplyService supplyService, ContractService contractService,
                                      NetworkParticipantServiceClient networkParticipantClient) {
        this.allocationMatchingService = allocationMatchingService;
        this.bookingNoticeDao = bookingNoticeDao;
        this.supplyService = supplyService;
        this.contractService = contractService;
        this.networkParticipantClient = networkParticipantClient;
    }

    Map<String, Allocation> matchAllocations(InttraPrincipal inttraPrincipal, List<BookingNotice> bookingNoticesWithRequestState) {
        return bookingNoticesWithRequestState
                .stream()
                .filter(this::freightForwarderRefNotAllocated)
                .map(allocationMatchingService::matchAllocationsWithBookingNoticeRequest)
                .filter(Objects::nonNull)
                .map(allocation -> allocationMatchingService.persist(inttraPrincipal, allocation))
                .collect(Collectors.toMap(Allocation::getFFReferenceNumber, Function.identity()));
    }

    private boolean freightForwarderRefNotAllocated(BookingNotice bookingNotice) {
        return !getBookingNoticesByFFRef(bookingNotice.getFreightForwarderReference())
                .stream()
                .anyMatch(bkNotice -> Objects.nonNull(bkNotice.getAllocationId()));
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
                           BookingAllocation bookingAllocation,
                           Allocation allocation) {
        if (BookingAllocationStateType.Terminated.equals(bookingAllocation.getState())) {
            allocationMatchingService.persist(inttraPrincipal, allocation,
                    inttraReference,
                    ffReference, bookingAllocation.getTeu());
        } else if (BookingAllocationStateType.Confirmed.equals(bookingAllocation.getState())) {
            allocationMatchingService.persist(inttraPrincipal, allocation,
                    inttraReference,
                    ffReference, bookingAllocation.getTeu());
        }
    }

    void updateBookingNoticeForAllocate(BookingNotice bookingNotice, Allocation allocation) {
        bookingNotice.setMatched(true);
        bookingNotice.setAllocationId(constructAllocationId(allocation.getForecastId(), allocation.getAllocationId()));
        bookingNoticeDao.save(bookingNotice);
    }

    void updateBookingNoticeForRelease(BookingNotice bookingNotice) {
        bookingNotice.setAllocationId(null);
        bookingNoticeDao.save(bookingNotice);
    }

    private String constructAllocationId(String forecastId, String allocationId) {
        return forecastId + "|" + allocationId;
    }

    void updateContracts(InttraPrincipal inttraPrincipal, BookingAllocation bookingAllocation, Allocation allocation) {
        Optional<Supply> supply = supplyService.findOne(inttraPrincipal.getCompanyId(), allocation.getSupplyId());
        String contractId = supply.get().getDetails().getContractId();
        if (BookingAllocationStateType.Terminated.equals(bookingAllocation.getState())) {
            Booking booking = new Booking(allocation.getAllocationId(), allocation.getFFReferenceNumber(),
                    allocation.getInttraReferenceNumber(), -1);
            contractService.updateContracts(inttraPrincipal, contractId, booking);
        } else if (BookingAllocationStateType.Confirmed.equals(bookingAllocation.getState())) {
            Booking booking = new Booking(allocation.getAllocationId(), allocation.getFFReferenceNumber(),
                    allocation.getInttraReferenceNumber(), allocation.getBookedTeu());
            contractService.updateContracts(inttraPrincipal, contractId, booking);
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
