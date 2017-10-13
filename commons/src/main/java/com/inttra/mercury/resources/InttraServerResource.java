package com.inttra.mercury.resources;

import com.codahale.metrics.annotation.Timed;
import com.google.inject.Singleton;
import com.inttra.mercury.resources.util.AppVersion;

import javax.ws.rs.Consumes;
import javax.ws.rs.GET;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/**
 * Resource for Admin Use
 */
@Singleton
@Path("/services")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class InttraServerResource {

    @GET
    @Timed
    @Path("/ping")
    public Response ping() {
        return Response.ok("{\"healthy\":\"true\"}", MediaType.APPLICATION_JSON).build();
    }

    @GET
    @Path("/version")
    public Response getAppVersion() throws IOException {
        final Properties properties = new Properties();
        InputStream resourceAsStream = getClass().getClassLoader().getResourceAsStream("git.properties");
        if (resourceAsStream != null) {
            properties.load(resourceAsStream);
        }
        return Response.ok(new AppVersion(properties), MediaType.APPLICATION_JSON_TYPE).build();
    }
}
