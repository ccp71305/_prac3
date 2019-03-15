package com.inttra.mercury.kibisis.api.resources;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.kibisis.api.model.ThingData;
import com.inttra.mercury.kibisis.api.services.ThingDataService;
import io.swagger.annotations.Api;

import javax.validation.constraints.Min;
import javax.ws.rs.Consumes;
import javax.ws.rs.GET;
import javax.ws.rs.Path;
import javax.ws.rs.PathParam;
import javax.ws.rs.Produces;
import javax.ws.rs.QueryParam;
import javax.ws.rs.core.MediaType;
import java.util.List;

@Singleton
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@Path("/things")
@Api(value = "Historical Thing Data API")
public class ThingDataResource {
    private final ThingDataService thingDataService;

    @Inject
    public ThingDataResource(ThingDataService thingDataService) {
        this.thingDataService = thingDataService;
    }

    @GET
    @Path("/{thingId}/history")
    public List<ThingData> getThingData(@PathParam("thingId") String thingId,
                                        @Min(0) @QueryParam("days") Integer days) {
        return thingDataService.getThingData(thingId, days);
    }
}
