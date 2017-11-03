package com.inttra.mercury.cam.allocation.resources;

import com.codahale.metrics.annotation.Timed;
import com.google.inject.Inject;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.cam.allocation.model.Allocation;
import com.inttra.mercury.cam.allocation.service.AllocationService;
import com.inttra.mercury.cam.core.exceptions.NetworkParticipantNotFoundException;
import com.inttra.mercury.cam.forecast.model.Forecast;
import com.inttra.mercury.cam.forecast.service.ForecastService;
import com.inttra.mercury.cam.supply.model.Supply;
import com.inttra.mercury.cam.supply.service.SupplyService;
import lombok.extern.slf4j.Slf4j;

import javax.ws.rs.*;

import javax.ws.rs.core.Context;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.ws.rs.core.SecurityContext;
import java.util.List;
import java.util.Optional;

@Path("/allocations")
@Slf4j
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public class AllocationResource {

    private AllocationService allocationService;

    private SupplyService supplyService;

    private ForecastService forecastService;

    @Inject
    public AllocationResource(AllocationService allocationService,
                              SupplyService supplyService,
                              ForecastService forecastService) {
        this.allocationService = allocationService;
        this.supplyService = supplyService;
        this.forecastService = forecastService;
    }

    @POST
    @Timed
    public List<Allocation> create(@Context SecurityContext securityContext,
                                   @QueryParam("forecastId") String forecastId,
                                   @QueryParam("supplyId") String supplyId,
                                   @QueryParam("quantity") int quantity) {
        final User user = (User) securityContext.getUserPrincipal();

        try {
            final int inttraCompanyId = user.getCompanyId();
            final Optional<Forecast> optionalForecast = forecastService.findOne(inttraCompanyId, forecastId);
            final Optional<Supply> optionalSupply = supplyService.findOne(inttraCompanyId, supplyId);
            final Allocation allocation = allocationService.generateAllocation(forecastId, supplyId, quantity);

            optionalSupply.map(supply -> {
                supply.setAllocations(allocationService.createAllocation(supply.getAllocations(), allocation));
                supplyService.save(user, supply);
                return supply;
            }).orElseThrow(NotFoundException::new);

            optionalForecast.map(forecast -> {
                forecast.setAllocations(allocationService.createAllocation(forecast.getAllocations(), allocation));
                forecastService.save(user, forecast);
                return forecast;
            }).orElseThrow(NotFoundException::new);

            return optionalSupply.get().getAllocations();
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
            final int inttraCompanyId = user.getCompanyId();
            final Optional<Forecast> optionalForecast = forecastService.findOne(inttraCompanyId, forecastId);
            final Optional<Supply> optionalSupply = supplyService.findOne(inttraCompanyId, supplyId);
            final Allocation allocation = allocationService.generateAllocation(forecastId, supplyId, quantity);

            optionalSupply.map(supply -> {
                supply.setAllocations(allocationService.updateAllocation(supply.getAllocations(), allocation));
                supplyService.save(user, supply);
                return supply;
            }).orElseThrow(NotFoundException::new);

            optionalForecast.map(forecast -> {
                forecast.setAllocations(allocationService.updateAllocation(forecast.getAllocations(), allocation));
                forecastService.save(user, forecast);
                return forecast;
            }).orElseThrow(NotFoundException::new);

            return optionalSupply.get().getAllocations();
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
            final int inttraCompanyId = user.getCompanyId();
            final Optional<Forecast> optionalForecast = forecastService.findOne(inttraCompanyId, forecastId);
            final Optional<Supply> optionalSupply = supplyService.findOne(inttraCompanyId, supplyId);
            final Allocation allocation = allocationService.generateAllocation(forecastId, supplyId, 0);

            optionalSupply.map(supply -> {
                supply.setAllocations(allocationService.deleteAllocation(supply.getAllocations(), allocation));
                supplyService.save(user, supply);
                return supply;
            }).orElseThrow(NotFoundException::new);

            optionalForecast.map(forecast -> {
                forecast.setAllocations(allocationService.deleteAllocation(forecast.getAllocations(), allocation));
                forecastService.save(user, forecast);
                return forecast;
            }).orElseThrow(NotFoundException::new);

            return optionalSupply.get().getAllocations();
        } catch (NetworkParticipantNotFoundException e) {
            throw new WebApplicationException(e, Response.Status.BAD_REQUEST);
        }
    }

}
