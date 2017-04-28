package com.inttra.mercury.oceanschedules.resources;

import com.codahale.metrics.annotation.Timed;
import com.google.inject.Singleton;

import javax.ws.rs.Consumes;
import javax.ws.rs.GET;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;

/**
 * Resource for Admin Use
 */
@Singleton
@Path("/oceanschedules/services")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class OceanSchedulesResource {

    /**
     * {@inheritDoc}
     */
    @GET
    @Timed
    @Path("/ping")
    public Response ping() {
        return Response.ok("{\"healthy\":\"true\"}", MediaType.APPLICATION_JSON).build();
    }
}
