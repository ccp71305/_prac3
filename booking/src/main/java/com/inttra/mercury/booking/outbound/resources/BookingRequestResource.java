package com.inttra.mercury.booking.outbound.resources;

import com.inttra.mercury.booking.model.BookingRequestContract;
import com.inttra.mercury.booking.outbound.model.ResolvedAttributes;
import com.inttra.mercury.booking.outbound.services.BookingRequestService;
import javax.inject.Inject;
import javax.ws.rs.Consumes;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.container.AsyncResponse;
import javax.ws.rs.container.Suspended;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import org.glassfish.jersey.server.ManagedAsync;

@Path("/Outbound/BookingRequest")
@Consumes(MediaType.APPLICATION_JSON)
public class BookingRequestResource {

    private BookingRequestService bookingRequestService;

    @Inject
    public BookingRequestResource(BookingRequestService bookingRequestService) {
        this.bookingRequestService = bookingRequestService;
    }


    @POST
    @Path("Process")
    @ManagedAsync
    void ProcessBookingOutbound(BookingRequestContract inputContract, ResolvedAttributes resolvedAttributes, @Suspended final AsyncResponse asyncResponse){
        asyncResponse.resume(Response.ok().build());
        bookingRequestService.processBookingOutbound(inputContract,resolvedAttributes);
    }
}
