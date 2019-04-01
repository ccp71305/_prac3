package com.inttra.mercury.kibisis.api.resources;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.kibisis.api.model.Thing;
import com.inttra.mercury.kibisis.api.services.ThingsService;
import io.swagger.annotations.Api;

import javax.ws.rs.Consumes;
import javax.ws.rs.DELETE;
import javax.ws.rs.GET;
import javax.ws.rs.Path;
import javax.ws.rs.PathParam;
import javax.ws.rs.Produces;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import java.util.List;
import java.util.Optional;

@Singleton
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@Path("/things")
@Api(value = "Actual Thing Status API")
public class ThingsResource {
    private final ThingsService thingsService;

    @Inject
    public ThingsResource(ThingsService thingsService) {
        this.thingsService = thingsService;
    }

    @GET
    public List<Thing> getAllThings() {
        return thingsService.getAllThings();
    }

    @GET
    @Path("/{thingId}")
    public Optional<Thing> getThing(@PathParam("thingId") String thingId) {
        return thingsService.getThing(thingId);
    }

    @DELETE
    @Path("/{thingId}")
    public Response deleteThing(@PathParam("thingId") String thingId) {
        Optional<Thing> deleted = thingsService.delete(thingId);
        if (deleted.isPresent()) {
            return Response.ok().build();
        } else {
            return Response.status(Response.Status.NOT_FOUND).build();
        }
    }
}
