package com.inttra.mercury.booking.outbound.resources;

import com.codahale.metrics.annotation.Timed;
import com.inttra.mercury.booking.model.BookingRequestContract;
import com.inttra.mercury.booking.outbound.model.ResolvedAttributes;
import com.inttra.mercury.booking.outbound.services.RequestService;
import javax.inject.Inject;
import javax.ws.rs.Consumes;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.container.AsyncResponse;
import javax.ws.rs.container.Suspended;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import org.glassfish.jersey.server.ManagedAsync;

@Path("/Outbound")
@Consumes(MediaType.APPLICATION_JSON)
public class RequestResource {

    private RequestService requestService;

    @Inject
    public RequestResource(RequestService requestService) {
        this.requestService = requestService;
    }


    @Timed
    @POST
    @Path("/ProcessRequest")
    @ManagedAsync
    void ProcessBookingOutbound(BookingRequestContract inputContract, ResolvedAttributes resolvedAttributes, @Suspended final AsyncResponse asyncResponse){
        asyncResponse.resume(Response.ok().build());
        requestService.processBookingOutbound(inputContract,resolvedAttributes);
    }
}
