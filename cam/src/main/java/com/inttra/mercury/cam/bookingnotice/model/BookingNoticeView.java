package com.inttra.mercury.cam.bookingnotice.model;

import com.inttra.mercury.cam.bookingnotice.events.BookingEvent;
import com.inttra.mercury.cam.bookingnotice.events.BookingEventHandler;
import lombok.Getter;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Getter
public class BookingNoticeView implements BookingEventHandler {
    private boolean valid = true;
    private boolean confirmed;
    private boolean terminated;
    private LocalDateTime lastConfirm;
    private List<BookingEvent.AllocationMatched> allocationMatches = new ArrayList<>();
    private List<BookingEvent.SupplyMatched> supplyMatches = new ArrayList<>();

    @Override
    public void onTerminated(BookingEvent.Terminated terminated) {
        this.terminated = true;
    }

    @Override
    public void onAllocationMatched(BookingEvent.AllocationMatched allocationMatched) {
        allocationMatches.add(allocationMatched);
    }

    @Override
    public void onAllocationMatchReleased(BookingEvent.AllocationMatchReleased allocationMatchReleased) {
        allocationMatches.removeIf(match ->
                match.getUniqueMatchId().equals(allocationMatchReleased.getUniqueMatchId()));
    }

    @Override
    public void onSupplyMatched(BookingEvent.SupplyMatched supplyMatched) {
        supplyMatches.add(supplyMatched);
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
    public void onInttraConfirmed(BookingEvent.InttraConfirmed confirmed) {
        this.confirmed = true;
    }

    @Override
    public void onExternallyConfirmed(BookingEvent.ExternallyConfirmed confirmed) {
        this.confirmed = true;
    }

    @Override
    public void onAmendConfirmed(BookingEvent.AmendConfirmed amendConfirmed) {
        this.confirmed = true;
    }
}
