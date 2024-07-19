package com.inttra.mercury.booking.resources;

import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.booking.model.Channel;
import com.inttra.mercury.booking.model.Common.Types.DateFormat;
import com.inttra.mercury.booking.model.Contract;
import com.inttra.mercury.booking.service.BookingResult;

import jakarta.ws.rs.core.Response;
import java.text.SimpleDateFormat;
import java.time.LocalDateTime;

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

    //Validate Date, override to Current Date if no valid date provided. 
    public static void setCreationDate(Contract message) {
        try {
            SimpleDateFormat simpleDateFormat = new SimpleDateFormat(DateFormat.CCYYMMDDHHMM.toString());
            message.setCreationDate(new com.inttra.mercury.booking.model.Common.Artifacts.Date(
                    simpleDateFormat.parse(message.getCreationDate().getDateValue()).toString() ,
                    DateFormat.CCYYMMDDHHMM));
        } catch (Exception e) {
            message.setCreationDate(new com.inttra.mercury.booking.model.Common.Artifacts.Date(
                    DateFormat.CCYYMMDDHHMM.toString(LocalDateTime.now()),
                    DateFormat.CCYYMMDDHHMM));
        }
    }
}
