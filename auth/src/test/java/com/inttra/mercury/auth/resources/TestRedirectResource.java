package com.inttra.mercury.auth.resources;

import com.codahale.metrics.annotation.Timed;
import com.google.inject.Singleton;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.HeaderParam;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import lombok.extern.slf4j.Slf4j;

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
