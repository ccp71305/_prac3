package com.inttra.mercury.visibility.resource;

import com.codahale.metrics.annotation.Timed;
import lombok.extern.slf4j.Slf4j;
import org.hibernate.validator.constraints.NotEmpty;

import javax.ws.rs.GET;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.QueryParam;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.ws.rs.core.SecurityContext;

@Path("/")
@Slf4j
public class VisibilityResource {

    @GET
    @Timed
    @Path("/containers")
    @Produces(MediaType.APPLICATION_JSON)
    public Response getContainers(@Context SecurityContext sc,
                                  @NotEmpty @QueryParam("inttra_reference") String inttraReference) {
        // TODO: return o List<Container>
        return Response.status(Response.Status.OK).build();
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
