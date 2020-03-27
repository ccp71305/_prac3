package com.inttra.mercury.visibility.resource;

import com.codahale.metrics.annotation.Timed;
import com.inttra.mercury.visibility.model.Container;
import com.inttra.mercury.visibility.service.ContainerTrackingService;
import lombok.extern.slf4j.Slf4j;
import org.hibernate.validator.constraints.NotEmpty;

import javax.inject.Inject;
import javax.ws.rs.GET;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.QueryParam;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.ws.rs.core.SecurityContext;
import java.util.List;

@Path("/")
@Slf4j
public class VisibilityResource {

    private ContainerTrackingService containerTrackingService;

    @Inject
    public VisibilityResource(ContainerTrackingService containerTrackingService) {
        this.containerTrackingService = containerTrackingService;
    }

    @GET
    @Timed
    @Path("/containers")
    @Produces(MediaType.APPLICATION_JSON)
    public List<Container> getContainers(@Context SecurityContext sc,
                                         @NotEmpty @QueryParam("inttra_reference") String inttraReference) {
        return containerTrackingService.getContainers(inttraReference);
    }

    @GET
    @Timed
    @Path("/{equipmentId}/events")
    @Produces(MediaType.APPLICATION_JSON)
    public Response getContainerEvents(@Context SecurityContext sc,
                                       @NotEmpty @QueryParam("inttra_reference") String inttraReference) {
        // TODO: return List<Event>
        return Response.status(Response.Status.OK).build();
    }
}
