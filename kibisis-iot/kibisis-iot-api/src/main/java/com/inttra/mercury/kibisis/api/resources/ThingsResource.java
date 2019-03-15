package com.inttra.mercury.kibisis.api.resources;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.kibisis.api.model.Thing;
import com.inttra.mercury.kibisis.api.services.ThingsService;
import io.swagger.annotations.Api;

import javax.ws.rs.Consumes;
import javax.ws.rs.GET;
import javax.ws.rs.Path;
import javax.ws.rs.PathParam;
import javax.ws.rs.Produces;
import javax.ws.rs.core.MediaType;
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
}
