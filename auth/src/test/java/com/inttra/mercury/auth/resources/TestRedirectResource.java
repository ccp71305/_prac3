package com.inttra.mercury.auth.resources;

import com.codahale.metrics.annotation.Timed;
import com.google.inject.Singleton;
import lombok.extern.slf4j.Slf4j;

import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;

@Singleton
@Path("/redirect")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@Slf4j
public class TestRedirectResource {

    @GET
    @Timed
    @Path("/validate")
    public String validateRedirect(@HeaderParam("Authorization") String authorization) {
        return authorization;
    }
}
