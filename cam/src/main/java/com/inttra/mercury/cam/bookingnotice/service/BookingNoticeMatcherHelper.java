package com.inttra.mercury.cam.bookingnotice.service;

import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.cam.allocation.model.Allocation;
import com.inttra.mercury.cam.bookingnotice.model.BookingNotice;
import com.inttra.mercury.cam.bookingnotice.persistence.BookingNoticeDao;
import com.inttra.mercury.cam.redshift.model.BookingState;
import lombok.extern.slf4j.Slf4j;

import javax.inject.Inject;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Slf4j
public class BookingNoticeMatcherHelper {
    private final AllocationMatchingService allocationMatchingService;
    private final BookingNoticeDao bookingNoticeDao;

    @Inject
    public BookingNoticeMatcherHelper(AllocationMatchingService allocationMatchingService, BookingNoticeDao bookingNoticeDao) {
        this.allocationMatchingService = allocationMatchingService;
        this.bookingNoticeDao = bookingNoticeDao;
    }

    void enrichIdentifiersWithCarrierBookingNumberMapping(BookingNoticeIdentifiers bnIdentifier, List<BookingNotice> bkNotices) {
        if (isIdentifiersComplete(bnIdentifier)) {
            return;
        }
        Optional<String> carrierBookingNumber = getCarrierBookingNumber(bkNotices);

        if (carrierBookingNumber.isPresent()) {
            List<BookingNotice> bns = bookingNoticeDao.getBookingNoticesByCarrierBookingNumber(carrierBookingNumber.get());
            if (bnIdentifier.getFfReferenceNumber() != null) {
                bns.stream().filter(bn -> Objects.nonNull(bn.getInttraReference()))
                        .map(BookingNotice::getInttraReference)
                        .findFirst()
                        .ifPresent(bnIdentifier::setInttraReferenceNumber);
            } else if (bnIdentifier.getInttraReferenceNumber() != null) {
                bns.stream().filter(bn -> Objects.nonNull(bn.getFreightForwarderReference()))
                        .map(BookingNotice::getFreightForwarderReference)
                        .findFirst()
                        .ifPresent(bnIdentifier::setFfReferenceNumber);
            }
        }
    }

    void updateAllocationsAndContracts(InttraPrincipal inttraPrincipal, BookingNoticeIdentifiers bnIdentifier,
                                       BookingAllocation bookingAllocation,
                                       Allocation allocation) {
        if (bookingAllocation != null) {
            log.info("Allocation Action -" + bookingAllocation.getState() + "; teu -" + bookingAllocation.getTeu());
            if (BookingAllocationStateType.Terminated.equals(bookingAllocation.getState())) {
                allocationMatchingService.persist(inttraPrincipal, allocation,
                        bnIdentifier.getInttraReferenceNumber(),
                        bnIdentifier.getFfReferenceNumber(), bookingAllocation.getTeu());
            } else if (BookingAllocationStateType.Confirmed.equals(bookingAllocation.getState())) {
                allocationMatchingService.persist(inttraPrincipal, allocation,
                        bnIdentifier.getInttraReferenceNumber(),
                        bnIdentifier.getFfReferenceNumber(), bookingAllocation.getTeu());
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

    private boolean isIdentifiersComplete(BookingNoticeIdentifiers bnIdentifier) {
        return bnIdentifier.getFfReferenceNumber() != null && bnIdentifier.getInttraReferenceNumber() != null;
    }
}
