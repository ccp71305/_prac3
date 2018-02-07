package com.inttra.mercury.booking.outbound.resources;

import com.codahale.metrics.annotation.Timed;
import com.inttra.mercury.booking.model.CancelMessage;
import com.inttra.mercury.booking.outbound.model.ResolvedAttributes;
import com.inttra.mercury.booking.outbound.services.CancelService;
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
public class CancelResource {

    private CancelService cancelService;

    @Inject
    public CancelResource(CancelService cancelService){
        this.cancelService = cancelService;
    }


    @Timed
    @POST
    @Path("/ProcessCancel")
    @ManagedAsync
    void ProcessBookingOutbound(CancelMessage inputMessage, ResolvedAttributes resolvedAttributes, @Suspended final AsyncResponse asyncResponse){
        asyncResponse.resume(Response.ok().build());
        cancelService.processBookingOutbound(inputMessage, resolvedAttributes);
    }
}
