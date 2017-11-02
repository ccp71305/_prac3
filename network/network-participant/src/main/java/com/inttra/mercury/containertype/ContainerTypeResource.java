package com.inttra.mercury.containertype;

import com.codahale.metrics.annotation.Timed;
import lombok.extern.slf4j.Slf4j;

import javax.annotation.security.RolesAllowed;
import javax.ws.rs.Consumes;
import javax.ws.rs.GET;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.core.MediaType;
import java.util.List;

@Path("/containertype")
@Slf4j
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public class ContainerTypeResource {

    @GET
    @RolesAllowed({"NETWORK_USER","NETWORK_ADMIN"})
    @Timed
    @Path("/all")
    public List<ContainerType> getContainerTypes() {
        return ContainerType.ALL;
    }
}
