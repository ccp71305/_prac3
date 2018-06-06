package com.inttra.mercury.cam.bookingnotice.service.rules;

import com.inttra.mercury.cam.allocation.service.AllocationService;
import com.inttra.mercury.cam.bookingnotice.model.BookingNotice;
import com.inttra.mercury.cam.bookingnotice.service.BookingAllocationStateType;
import com.inttra.mercury.cam.bookingnotice.model.BookingProjection;
import com.inttra.mercury.cam.redshift.model.BookingState;

import java.util.List;
import java.util.Optional;

public class TerminatingStateBookingProjectionRule implements BookingProjectionRule {
    @Override
    public Optional<BookingProjection> getBookingProjection(List<BookingNotice> bookingNotices) {
        return bookingNotices.stream()
                .filter(BookingNotice::isValid)
                .filter(this::isTerminatingState)
                .findFirst()
                .map(bNotice -> new BookingProjection(AllocationService.TERMINATING_INDICATOR,
                        BookingAllocationStateType.Terminated));
    }

    protected boolean isTerminatingState(BookingNotice bookingNotice) {
        return BookingState.DECLINE == BookingState.getByCode(bookingNotice.getState()) ||
                BookingState.CANCEL == BookingState.getByCode(bookingNotice.getState());
    }
}
