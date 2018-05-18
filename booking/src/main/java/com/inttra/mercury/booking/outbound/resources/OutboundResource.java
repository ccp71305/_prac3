package com.inttra.mercury.booking.outbound.resources;

import com.codahale.metrics.annotation.Timed;
import com.inttra.mercury.booking.model.BookingDetail;
import com.inttra.mercury.booking.model.Channel;
import com.inttra.mercury.booking.model.Contract;
import com.inttra.mercury.booking.outbound.model.EnrichedAttributes;
import com.inttra.mercury.booking.outbound.services.EmailReferences;
import com.inttra.mercury.booking.outbound.services.OutboundService;
import javax.inject.Inject;
import javax.ws.rs.Consumes;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.container.AsyncResponse;
import javax.ws.rs.container.Suspended;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import org.glassfish.jersey.server.ManagedAsync;

import java.util.List;

@Path("/outbound")
@Consumes(MediaType.APPLICATION_JSON)
public class OutboundResource {

    private OutboundService outboundService;

    @Inject
    public OutboundResource(OutboundService outboundService) {
        this.outboundService = outboundService;
    }


    @Timed
    @POST
    @Path("/")
    @ManagedAsync
    void ProcessBookingOutbound(Contract inputContract, EnrichedAttributes enrichedAttributes,
                                Channel channel, EmailReferences emailReferences, @Suspended final AsyncResponse asyncResponse){
        asyncResponse.resume(Response.ok().build());
        outboundService.processOutbound(inputContract, enrichedAttributes, channel, emailReferences);
    }
}
