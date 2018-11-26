package com.inttra.mercury.aw.uploads.resources;

import com.codahale.metrics.annotation.Timed;
import io.swagger.annotations.Api;
import lombok.extern.slf4j.Slf4j;

import javax.ws.rs.Consumes;
import javax.ws.rs.GET;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;

@Path("/status")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@Slf4j
@Api(value = "Upload Status API")
public class StatusResource {
    @GET
    @Timed
    public Response status() {
        return Response.ok().build();
    }

    @GET
    @Path("/{application}")
    @Timed
    public Response statusByApplication() {
        return Response.ok().build();
    }

    @GET
    @Path("/{application}/{type}")
    @Timed
    public Response statusByApplicationAndType() {
        return Response.ok().build();
    }
}
