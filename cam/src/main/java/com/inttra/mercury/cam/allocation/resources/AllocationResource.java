package com.inttra.mercury.cam.allocation.resources;

import com.codahale.metrics.annotation.Timed;
import com.google.inject.Inject;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.cam.allocation.model.Allocation;
import com.inttra.mercury.cam.allocation.service.AllocationService;
import com.inttra.mercury.cam.core.exceptions.NetworkParticipantNotFoundException;
import lombok.extern.slf4j.Slf4j;

import javax.ws.rs.*;

import org.eclipse.jetty.http.HttpMethod;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.ws.rs.core.SecurityContext;
import java.util.List;

@Path("/allocations")
@Slf4j
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public class AllocationResource {

    private AllocationService allocationService;

    @Inject
    public AllocationResource(AllocationService allocationService) {
        this.allocationService = allocationService;
    }

    @POST
    @Timed
    public List<Allocation> create(@Context SecurityContext securityContext,
                                   @QueryParam("forecastId") String forecastId,
                                   @QueryParam("supplyId") String supplyId,
                                   @QueryParam("quantity") int quantity) {
        final User user = (User) securityContext.getUserPrincipal();

        try {
            return allocationService.changeAllocations(HttpMethod.POST, forecastId, supplyId, quantity, user);
        } catch (NetworkParticipantNotFoundException e) {
            throw new WebApplicationException(e, Response.Status.BAD_REQUEST);
        }
    }

    @PUT
    @Timed
    public List<Allocation> update(@Context SecurityContext securityContext,
                                   @QueryParam("forecastId") String forecastId,
                                   @QueryParam("supplyId") String supplyId,
                                   @QueryParam("quantity") int quantity) {
        final User user = (User) securityContext.getUserPrincipal();

        try {
            return allocationService.changeAllocations(HttpMethod.PUT, forecastId, supplyId, quantity, user);
        } catch (NetworkParticipantNotFoundException e) {
            throw new WebApplicationException(e, Response.Status.BAD_REQUEST);
        }
    }

    @DELETE
    @Timed
    public List<Allocation> delete(@Context SecurityContext securityContext,
                                   @QueryParam("forecastId") String forecastId,
                                   @QueryParam("supplyId") String supplyId) {
        final User user = (User) securityContext.getUserPrincipal();

        try {
            return allocationService.changeAllocations(HttpMethod.DELETE, forecastId, supplyId, 0, user);
        } catch (NetworkParticipantNotFoundException e) {
            throw new WebApplicationException(e, Response.Status.BAD_REQUEST);
        }
    }

}
