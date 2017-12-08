package com.inttra.mercury.cam.bookingnotice.service;

import com.inttra.mercury.cam.allocation.service.AllocationService;
import com.inttra.mercury.cam.bookingnotice.model.BookingNotice;
import com.inttra.mercury.cam.redshift.model.BookingState;

import java.util.List;
import java.util.Optional;

public class TerminatingStateBookingAllocationRule implements BookingAllocationRule {
    @Override
    public Optional<BookingAllocation> getBookingAllocation(List<BookingNotice> bookingNotices) {
        return bookingNotices.stream()
                .filter(this::isTerminatingState)
                .findFirst()
                .map(bNotice -> new BookingAllocation(AllocationService.TERMINATING_INDICATOR,
                        BookingAllocationStateType.Terminated));
    }

    protected boolean isTerminatingState(BookingNotice bookingNotice) {
        return BookingState.DECLINE == BookingState.getByCode(bookingNotice.getState()) ||
                BookingState.CANCEL == BookingState.getByCode(bookingNotice.getState());
    }
}
