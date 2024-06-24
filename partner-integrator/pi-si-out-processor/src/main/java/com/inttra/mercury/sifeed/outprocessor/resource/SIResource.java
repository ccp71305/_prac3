package com.inttra.mercury.sifeed.outprocessor.resource;

import com.codahale.metrics.annotation.Timed;
import com.google.inject.Inject;
import com.inttra.mercury.sifeed.outprocessor.processor.OutboundProcessor;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;

import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import java.util.Arrays;

@Path("/")
@Consumes(MediaType.TEXT_PLAIN)
@Produces(MediaType.APPLICATION_JSON)
@Api(value = "SI Feed")
public class SIResource {

    private OutboundProcessor siTask;

    @Inject
    public SIResource(OutboundProcessor siTask) {
        this.siTask = siTask;
    }

    @Timed
    @GET
    @Path("/processsifeed")
    @ApiImplicitParams({@ApiImplicitParam(name = "Authorization", value = "Bearer <your-token-here>", required = true, dataType = "string", paramType = "header")})
    public Response processFeedMessage(@QueryParam("keyId") String keyId, @QueryParam("sequence") String sequence) {
        try {
            siTask.processMessage(keyId, sequence);
            return Response.ok().build();
        } catch (Exception ex) {
            return Response.status(Response.Status.BAD_REQUEST).entity(ex).build();
        }
    }
}
