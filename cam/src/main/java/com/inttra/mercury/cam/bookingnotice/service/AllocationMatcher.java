package com.inttra.mercury.cam.bookingnotice.service;

import com.inttra.mercury.cam.allocation.model.AllocationRef;
import com.inttra.mercury.cam.bookingnotice.model.BookingNotice;
import com.inttra.mercury.cam.bookingnotice.model.BookingProjection;
import com.inttra.mercury.cam.bookingnotice.persistence.BookingNoticeDao;
import com.inttra.mercury.cam.contract.model.AllocationBooking;
import com.inttra.mercury.cam.contract.service.ContractService;
import com.inttra.mercury.cam.core.service.external.NetworkParticipantServiceClient;
import com.inttra.mercury.cam.core.tenant.TenantContext;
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

@Slf4j
public class AllocationMatcher {
    private final BookingNoticeDao bookingNoticeDao;
    private final SupplyService supplyService;
    private final ContractService contractService;
    private final NetworkParticipantServiceClient networkParticipantClient;

    @Inject
    public AllocationMatcher(BookingNoticeDao bookingNoticeDao,
                             SupplyService supplyService, ContractService contractService,
                             NetworkParticipantServiceClient networkParticipantClient) {
        this.bookingNoticeDao = bookingNoticeDao;
        this.supplyService = supplyService;
        this.contractService = contractService;
        this.networkParticipantClient = networkParticipantClient;
    }
//
//    void updateContracts(TenantContext tenantContext, BookingProjection bookingProjection, List<AllocationRef> allocationRefs, String ffRef, String inttraRef) {
//        for (AllocationRef ref : allocationRefs) {
//            Optional<Supply> supply = supplyService.findOne(tenantContext, ref.getSupplyId());
//            if (supply.isPresent()) {
//                String contractId = supply.get().getDetails().getContractId();
//                if (BookingAllocationStateType.Terminated.equals(bookingProjection.getState())) {
//                    AllocationBooking booking = new AllocationBooking(ref.getAllocationId(), ffRef, inttraRef, TERMINATING_INDICATOR);
//                    contractService.updateContracts(contractId, booking);
//                } else if (BookingAllocationStateType.Confirmed.equals(bookingProjection.getState())) {
//                    AllocationBooking booking = new AllocationBooking(ref.getAllocationId(), ffRef, inttraRef, ref.getTeuQuantity());
//                    contractService.updateContracts(contractId, booking);
//                }
//            }
//        }
//    }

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
}
