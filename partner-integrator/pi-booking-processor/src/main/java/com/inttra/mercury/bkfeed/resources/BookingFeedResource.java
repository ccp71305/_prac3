package com.inttra.mercury.bkfeed.resources;

import com.codahale.metrics.annotation.Timed;
import com.google.inject.Inject;
import com.inttra.mercury.bkfeed.handler.impl.BookingFeedHandler;
import com.inttra.mercury.common.util.CMessageContext;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;

import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.SecurityContext;

@Path("/")
@Consumes(MediaType.TEXT_PLAIN)
@Produces(MediaType.APPLICATION_JSON)
@Api(value = "Customer Booking API")
public class BookingFeedResource {

    private BookingFeedHandler bookingFeedHandler;

    @Inject
    public BookingFeedResource(BookingFeedHandler bookingFeedHandler){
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
}
