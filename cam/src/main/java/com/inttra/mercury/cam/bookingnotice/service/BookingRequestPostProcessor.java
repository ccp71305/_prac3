package com.inttra.mercury.cam.bookingnotice.service;

import com.inttra.mercury.cam.allocation.service.AllocationService;
import com.inttra.mercury.cam.bookingnotice.model.BookingEvent;
import com.inttra.mercury.cam.bookingnotice.model.BookingEventHandler;

class BookingRequestPostProcessor implements BookingEventHandler {
    private final AllocationService allocationService;

    BookingRequestPostProcessor(AllocationService allocationService) {
        this.allocationService = allocationService;
    }

    @Override
    public void onTerminated(BookingEvent.Terminated terminated) {
        //release all matched
    }

    @Override
    public void onAllocationMatched(BookingEvent.AllocationMatched allocationMatched) {
        //log
    }

    @Override
    public void onInttraConfirmed(BookingEvent.InttraConfirmed confirmed) {
        //release all, select one
    }

    @Override
    public void onExternallyConfirmed(BookingEvent.ExternallyConfirmed confirmed) {
        //update all matched
    }

    @Override
    public void onAmendConfirmed(BookingEvent.AmendConfirmed amendConfirmed) {
        //release all, select one
    }
}
