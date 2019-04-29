package com.inttra.mercury.bkfeed.resources;

import com.codahale.metrics.annotation.Timed;
import com.google.inject.Inject;
import com.inttra.mercury.bkfeed.handler.impl.CBookingFeedHandler;
import com.inttra.mercury.common.util.CMessageContext;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;

import javax.ws.rs.Consumes;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.ws.rs.core.SecurityContext;

@Path("/")
@Consumes(MediaType.TEXT_PLAIN)
@Produces(MediaType.APPLICATION_JSON)
@Api(value = "Customer Booking API")
public class BookingFeedResource {

    private CBookingFeedHandler bookingFeedHandler;

    @Inject
    public BookingFeedResource(CBookingFeedHandler bookingFeedHandler){
        this.bookingFeedHandler = bookingFeedHandler;
    }

    @Timed
    @POST
    @Path("/processfeed")
    @ApiImplicitParams({ @ApiImplicitParam(name = "Authorization", value = "Bearer <your-token-here>", required = true, dataType = "string", paramType = "header") })
    public Response processFeedMessage(@Context SecurityContext sc, String message) {
        try {
            CMessageContext messageContext = CMessageContext.getMessageContext(message);
            bookingFeedHandler.processMessage(messageContext);
            return Response.ok().build();
        }
        catch (Exception ex) {
            return Response.status(Response.Status.BAD_REQUEST).entity(ex).build();
        }
    }

    @Timed
    @POST
    @Path("/Test")
    @ApiImplicitParams({ @ApiImplicitParam(name = "Authorization", value = "Bearer <your-token-here>", required = true, dataType = "string", paramType = "header") })
    public String processTest(@Context SecurityContext sc, String nameStr) {
        return sc.getUserPrincipal().toString();
    }
}
