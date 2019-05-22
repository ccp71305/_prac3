package com.inttra.mercury.cam.bookingnotice.commands;

import com.inttra.mercury.cam.bookingnotice.events.BookingEvent;
import com.inttra.mercury.cam.bookingnotice.events.BookingEventHandler;
import com.inttra.mercury.cam.bookingnotice.model.BookingNotice;

public class SetIsExceptionView implements BookingEventHandler {
    private final BookingNotice bookingNotice;

    public SetIsExceptionView(BookingNotice bookingNotice) {
        this.bookingNotice = bookingNotice;
        this.bookingNotice.setException(true);
    }

    @Override
    public void onTerminated(BookingEvent.Terminated terminated) {
        bookingNotice.setException(false);
    }

    @Override
    public void onAllocationMatchConfirmed(BookingEvent.AllocationMatchConfirmed allocationMatchConfirmed) {
        bookingNotice.setException(false);
    }
}
