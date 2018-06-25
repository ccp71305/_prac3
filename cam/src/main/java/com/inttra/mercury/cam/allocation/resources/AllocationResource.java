package com.inttra.mercury.cam.allocation.resources;

import com.codahale.metrics.annotation.Timed;
import com.google.inject.Inject;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.cam.allocation.exceptions.ForecastSupplyNotFoundException;
import com.inttra.mercury.cam.allocation.model.Allocation;
import com.inttra.mercury.cam.allocation.model.AllocationDetails;
import com.inttra.mercury.cam.allocation.service.AllocationService;
import com.inttra.mercury.cam.core.exceptions.NetworkParticipantNotFoundException;
import com.inttra.mercury.cam.core.model.YearAndWeek;
import com.inttra.mercury.cam.core.tenant.TenantContext;
import com.inttra.mercury.cam.core.tenant.TenantContextFactory;
import com.inttra.mercury.cam.core.validation.ValidYearAndWeek;
import com.inttra.mercury.cam.forecast.model.Forecast;
import com.inttra.mercury.cam.forecast.service.ForecastService;
import com.inttra.mercury.cam.supply.model.Supply;
import com.inttra.mercury.cam.supply.service.SupplyService;
import io.swagger.annotations.Api;
import lombok.extern.slf4j.Slf4j;

import javax.annotation.security.RolesAllowed;
import javax.validation.constraints.Min;
import javax.ws.rs.Consumes;
import javax.ws.rs.GET;
import javax.ws.rs.PUT;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.QueryParam;
import javax.ws.rs.WebApplicationException;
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
@Api(value = "Allocation/Ready to Book API")
public class AllocationResource {

    private final AllocationService allocationService;
    private final ForecastService forecastService;
    private final SupplyService supplyService;
    private final TenantContextFactory tenantContextFactory;

    @Inject
    public AllocationResource(AllocationService allocationService, ForecastService forecastService,
                              SupplyService supplyService, TenantContextFactory tenantContextFactory) {
        this.allocationService = allocationService;
        this.forecastService = forecastService;
        this.supplyService = supplyService;
        this.tenantContextFactory = tenantContextFactory;
    }

    @PUT
    @Path("allocate-teu")
    @Timed
    @RolesAllowed({"ALLOCATION_EDIT", "ALLOCATION_SUPER"})
    public List<Allocation> allocateTeu(@Context SecurityContext securityContext,
                                        @QueryParam("forecastId") String forecastId,
                                        @QueryParam("supplyId") String supplyId,
                                        @QueryParam("quantity") @Min(value = 0L, message = "The value must be positive") int quantity) {
        try {
            final TenantContext tenantContext = tenantContextFactory.from(securityContext.getUserPrincipal());

            final Optional<Forecast> forecast = forecastService.findOne(tenantContext, forecastId);
            final Optional<Supply> supply = supplyService.findOne(tenantContext, supplyId);

            if (!forecast.isPresent() || !supply.isPresent()) {
                throw new ForecastSupplyNotFoundException(forecastId, supplyId);
            }

            if (quantity == 0) {
                return allocationService.deleteAllocation(tenantContext, forecast.get(), supply.get());
            } else {
                return allocationService.allocateTeu(tenantContext, forecast.get(), supply.get(), quantity);
            }
        } catch (NetworkParticipantNotFoundException e) {
            throw new WebApplicationException(e, Response.Status.BAD_REQUEST);
        } catch (ForecastSupplyNotFoundException e) {
            throw new WebApplicationException(e, Response.Status.NOT_FOUND);
        }
    }


    @GET
    @RolesAllowed({"ALLOCATION_VIEW"})
    public List<AllocationDetails> getAllocationDetails(@Context SecurityContext securityContext,
                                                        @ValidYearAndWeek @QueryParam("from") Integer yearAndWeekFrom,
                                                        @ValidYearAndWeek @QueryParam("to") Integer yearAndWeekTo) {
        if (yearAndWeekFrom > yearAndWeekTo) {
            throw new WebApplicationException("Range bounds are invalid, from is greater then to.", Response.Status.BAD_REQUEST);
        }

        final User user = (User) securityContext.getUserPrincipal();
        try {
            return allocationService.getAllocationDetails(user,
                    YearAndWeek.valueOf(yearAndWeekFrom), YearAndWeek.valueOf(yearAndWeekTo));
        } catch (NetworkParticipantNotFoundException e) {
            throw new WebApplicationException(e, Response.Status.BAD_REQUEST);
        }
    }
}
