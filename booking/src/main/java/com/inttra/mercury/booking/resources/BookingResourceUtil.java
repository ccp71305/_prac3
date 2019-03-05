package com.inttra.mercury.booking.resources;

import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.booking.model.Channel;
import com.inttra.mercury.booking.service.BookingResult;

import javax.ws.rs.core.Response;

public class BookingResourceUtil {

    /**
     * Calculate the default channel for a given actor. Assumes users are coming in
     * through the web, clients through API.
     *
     * EDI will be managed / submitted through BookingProcessorTask
     * Email will be handled by a email receiver service.
     *
     */
    public static Channel calcDefaultChannel(InttraPrincipal actor) {
        return actor instanceof User ? Channel.WEB : Channel.API;
    }

    public static Response calcResponse(BookingResult bookingResult) {
        switch (bookingResult.getDisposition()) {
            case APPLIED:
            case APPLIED_WITH_WARNINGS:
            case IGNORED:
                return Response.ok(bookingResult).build();
            case REJECTED:
                return Response.status(Response.Status.BAD_REQUEST).entity(bookingResult).build();
            case DELETED:
                return Response.ok(String.format("Successfully deleted booking. InttraRef: %s",
                        bookingResult.getBooking().getInttraReferenceNumber()))
                        .build();
            default:
                throw new IllegalArgumentException(String.format("Unknown BookingDisposition %s", bookingResult.getDisposition()));
        }
    }
}
