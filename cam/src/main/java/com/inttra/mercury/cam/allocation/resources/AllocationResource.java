package com.inttra.mercury.cam.allocation.resources;

import com.codahale.metrics.annotation.Timed;
import com.google.inject.Inject;
import com.inttra.mercury.cam.allocation.model.Allocation;
import com.inttra.mercury.cam.allocation.service.AllocationService;
import lombok.extern.slf4j.Slf4j;

import javax.ws.rs.*;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.MediaType;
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

    @PUT
    @Timed
    public List<Allocation> update(@Context SecurityContext securityContext,
                                   @QueryParam("forecastId") String forecastId,
                                   @QueryParam("supplyId") String supplyId,
                                   @QueryParam("quantity") int quantity) {
        return allocationService.updateAllocations(forecastId, supplyId, quantity);
    }

    @GET
    @Path("supply")
    @Timed
    public List<Allocation> getSupplyAllocation(@Context SecurityContext securityContext,
                                                @QueryParam("supplyId") String supplyId) {
        return null;
    }

    @GET
    @Path("contract")
    @Timed
    public List<Allocation> getContractAllocation(@Context SecurityContext securityContext,
                                                  @QueryParam("contractId") String contractId) {
        return null;
    }

    @GET
    @Path("forecast")
    @Timed
    public List<Allocation> getForecastAllocation(@Context SecurityContext securityContext,
                                                  @QueryParam("forecastId") String forecastId) {
        return null;
    }
}
