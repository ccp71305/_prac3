package com.inttra.mercury.visibility.resource;

import com.codahale.metrics.annotation.Timed;
import com.inttra.mercury.visibility.model.Container;
import com.inttra.mercury.visibility.service.ContainerTrackingService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;

import javax.inject.Inject;
import javax.ws.rs.GET;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.QueryParam;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.SecurityContext;
import java.util.Collections;
import java.util.List;

@Path("/")
@Slf4j
@Deprecated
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
                                         @QueryParam("broad_search_key") String broadSearchKey) {
        if (broadSearchKey != null) {
            return containerTrackingService.searchContainerEventsThroughAllKeys(broadSearchKey);
        }
        return Collections.emptyList();
    }
}
