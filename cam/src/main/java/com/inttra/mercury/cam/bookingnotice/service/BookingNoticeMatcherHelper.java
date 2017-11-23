package com.inttra.mercury.cam.bookingnotice.service;

import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.cam.allocation.model.Allocation;
import com.inttra.mercury.cam.bookingnotice.model.BookingNotice;
import com.inttra.mercury.cam.bookingnotice.persistence.BookingNoticeDao;
import com.inttra.mercury.cam.contract.model.Booking;
import com.inttra.mercury.cam.contract.service.ContractService;
import com.inttra.mercury.cam.redshift.model.BookingState;
import com.inttra.mercury.cam.supply.model.Supply;
import com.inttra.mercury.cam.supply.service.SupplyService;
import lombok.extern.slf4j.Slf4j;

import javax.inject.Inject;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Slf4j
public class BookingNoticeMatcherHelper {
    private final AllocationMatchingService allocationMatchingService;
    private final BookingNoticeDao bookingNoticeDao;
    private final SupplyService supplyService;
    private final ContractService contractService;

    @Inject
    public BookingNoticeMatcherHelper(AllocationMatchingService allocationMatchingService, BookingNoticeDao bookingNoticeDao,
                                      SupplyService supplyService, ContractService contractService) {
        this.allocationMatchingService = allocationMatchingService;
        this.bookingNoticeDao = bookingNoticeDao;
        this.supplyService = supplyService;
        this.contractService = contractService;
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
        if (bookingAllocation != null) {
            log.info("Allocation Action -" + bookingAllocation.getState() + "; teu -" + bookingAllocation.getTeu());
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
    }

    void updateContracts(InttraPrincipal inttraPrincipal, BookingAllocation bookingAllocation, Allocation allocation) {
        if (bookingAllocation != null) {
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
    }

    private Optional<String> getCarrierBookingNumber(List<BookingNotice> bkNotices) {
        return bkNotices.stream()
                .filter(notice -> BookingState.CONFIRM.getCode().equals(notice.getState()))
                .filter(bkNotice -> bkNotice.getCarrierBookingNumber() != null)
                .map(BookingNotice::getCarrierBookingNumber)
                .findFirst();
    }

}
