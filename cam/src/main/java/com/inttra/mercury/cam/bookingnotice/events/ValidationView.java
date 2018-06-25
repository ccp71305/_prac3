package com.inttra.mercury.cam.bookingnotice.events;

import com.inttra.mercury.cam.bookingnotice.model.BookingNoticeError;
import lombok.Value;

import java.util.ArrayList;
import java.util.List;

@Value
public class ValidationView implements BookingEventHandler {
    private final List<BookingEvent.RequestAccepted> requestsAccepted = new ArrayList<>();
    private final List<BookingEvent.ConfirmAccepted> confirmsAccepted = new ArrayList<>();
    private final List<BookingEvent.CancelAccepted> cancelsAccepted = new ArrayList<>();
    private final List<BookingNoticeError> responseErrors = new ArrayList<>();

    @Override
    public void onRequestAccepted(BookingEvent.RequestAccepted requestAccepted) {
        requestsAccepted.add(requestAccepted);
    }

    @Override
    public void onConfirmAccepted(BookingEvent.ConfirmAccepted confirmAccepted) {
        confirmsAccepted.add(confirmAccepted);
    }

    @Override
    public void onCancelAccepted(BookingEvent.CancelAccepted cancelAccepted) {
        cancelsAccepted.add(cancelAccepted);
    }

    @Override
    public void onRequestRejected(BookingEvent.RequestRejected requestRejected) {
        for (String reason : requestRejected.getReasons()) {
            final BookingNoticeError error = BookingNoticeError.builder()
                    .freightForwarderReference(requestRejected.getFreightForwarderReference())
                    .message(reason)
                    .build();
            responseErrors.add(error);
        }
    }
}
