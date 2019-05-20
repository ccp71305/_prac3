package com.inttra.mercury.sefeed.outprocessor.resource;

import com.codahale.metrics.annotation.Timed;
import com.google.inject.Inject;
import com.inttra.mercury.sefeed.outprocessor.processor.OutboundProcessor;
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
@Api(value = "Status Event Feed")
public class ContainerEventResource {

    private OutboundProcessor statusEventTask;

    @Inject
    public ContainerEventResource(OutboundProcessor statusEventTask) {
        this.statusEventTask = statusEventTask;
    }

    @Timed
    @POST
    @Path("/processstatuseventfeed")
    @ApiImplicitParams({@ApiImplicitParam(name = "Authorization", value = "Bearer <your-token-here>", required = true, dataType = "string", paramType = "header")})
    public Response processFeedMessage(@Context SecurityContext sc, String messageId) {
        try {
            statusEventTask.processMessage(messageId);
            return Response.ok().build();
        } catch (Exception ex) {
            return Response.status(Response.Status.BAD_REQUEST).entity(ex).build();
        }
    }
}
