package com.inttra.mercury.cam.bookingnotice.model;

import com.inttra.mercury.cam.bookingnotice.events.BookingEvent;
import com.inttra.mercury.cam.bookingnotice.events.BookingEventHandler;
import lombok.Getter;

import java.util.ArrayList;
import java.util.List;

@Getter
public class BookingNoticeView implements BookingEventHandler {
    private boolean valid = true;
    private boolean externallyConfirmed;
    private boolean terminated;
    private List<BookingEvent.AllocationMatched> allocationMatches = new ArrayList<>();
    private List<BookingEvent.SupplyMatched> supplyMatches = new ArrayList<>();
    private String latestConfirmedAmendId;

    @Override
    public void onTerminated(BookingEvent.Terminated terminated) {
        this.terminated = true;
    }

    @Override
    public void onAllocationMatched(BookingEvent.AllocationMatched allocationMatched) {
        allocationMatches.add(allocationMatched);
        externallyConfirmed = false;
    }

    @Override
    public void onAllocationMatchReleased(BookingEvent.AllocationMatchReleased allocationMatchReleased) {
        allocationMatches.removeIf(match ->
                match.getUniqueMatchId().equals(allocationMatchReleased.getUniqueMatchId()));
    }

    @Override
    public void onSupplyMatched(BookingEvent.SupplyMatched supplyMatched) {
        supplyMatches.add(supplyMatched);
        externallyConfirmed = false;
    }

    @Override
    public void onSupplyMatchReleased(BookingEvent.SupplyMatchReleased supplyMatchReleased) {
        supplyMatches.removeIf(match ->
                match.getParentBookingRequestId().equals(supplyMatchReleased.getParentBookingRequestId()));
    }

    @Override
    public void onRequestRejected(BookingEvent.RequestRejected requestRejected) {
        valid = false;
    }

    @Override
    public void onAmendRejected(BookingEvent.AmendRejected amendRejected) {
        valid = false;
    }

    @Override
    public void onConfirmRejected(BookingEvent.ConfirmRejected confirmRejected) {
        valid = false;
    }

    @Override
    public void onCancelRejected(BookingEvent.CancelRejected cancelRejected) {
        valid = false;
    }

    @Override
    public void onExternallyConfirmed(BookingEvent.ExternallyConfirmed confirmed) {
        this.externallyConfirmed = true;
    }

    @Override
    public void onAmendConfirmed(BookingEvent.AmendConfirmed amendConfirmed) {
        latestConfirmedAmendId = amendConfirmed.getSourceBookingNoticeId();
    }
}
