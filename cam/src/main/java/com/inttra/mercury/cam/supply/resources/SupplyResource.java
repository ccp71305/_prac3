package com.inttra.mercury.cam.supply.resources;

import com.codahale.metrics.annotation.Timed;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.cam.core.exceptions.NetworkParticipantNotFoundException;
import com.inttra.mercury.cam.core.model.RateType;
import com.inttra.mercury.cam.core.model.Seaport;
import com.inttra.mercury.cam.core.model.YearAndWeek;
import com.inttra.mercury.cam.core.validation.ValidYearAndWeek;
import com.inttra.mercury.cam.core.validation.ValidationException;
import com.inttra.mercury.cam.forecast.model.AllocationPreference;
import com.inttra.mercury.cam.forecast.model.Forecast;
import com.inttra.mercury.cam.forecast.service.ForecastService;
import com.inttra.mercury.cam.supply.model.MatchedSupply;
import com.inttra.mercury.cam.supply.model.MultiSupply;
import com.inttra.mercury.cam.supply.model.Supply;
import com.inttra.mercury.cam.supply.service.SupplyService;
import lombok.extern.slf4j.Slf4j;
import org.omg.CosNaming.NamingContextPackage.NotFound;

import javax.inject.Inject;
import javax.validation.Valid;
import javax.ws.rs.BadRequestException;
import javax.ws.rs.Consumes;
import javax.ws.rs.DELETE;
import javax.ws.rs.GET;
import javax.ws.rs.NotFoundException;
import javax.ws.rs.POST;
import javax.ws.rs.PUT;
import javax.ws.rs.Path;
import javax.ws.rs.PathParam;
import javax.ws.rs.Produces;
import javax.ws.rs.QueryParam;
import javax.ws.rs.WebApplicationException;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.ws.rs.core.SecurityContext;
import java.util.List;
import java.util.Optional;

@Path("/supplies")
@Slf4j
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public class SupplyResource {
    private final SupplyService supplyService;
    private final ForecastService forecastService;

    @Inject
    public SupplyResource(SupplyService supplyService, ForecastService forecastService) {
        this.supplyService = supplyService;
        this.forecastService = forecastService;
    }

    @GET
    @Timed
    public List<Supply> getSupplies(@Context SecurityContext securityContext,
                                    @ValidYearAndWeek @QueryParam("from") Integer from,
                                    @ValidYearAndWeek @QueryParam("to") Integer to) throws NetworkParticipantNotFoundException {
        if (from > to) {
            throw new WebApplicationException("Range bounds are invalid, from is greater then to.", Response.Status.BAD_REQUEST);
        }
        final User user = (User) securityContext.getUserPrincipal();
        try {
            return supplyService.find(user.getCompanyId(), YearAndWeek.valueOf(from), YearAndWeek.valueOf(to));
        } catch (NetworkParticipantNotFoundException e) {
            throw new WebApplicationException(e, Response.Status.BAD_REQUEST);
        }
    }

    @POST
    @Timed
    public List<Supply> saveSupplies(@Context SecurityContext securityContext, @Valid MultiSupply multiSupply) throws NetworkParticipantNotFoundException {
        final User user = (User) securityContext.getUserPrincipal();
        try {
            return supplyService.save(user, multiSupply);
        } catch (NetworkParticipantNotFoundException e) {
            throw new WebApplicationException(e, Response.Status.BAD_REQUEST);
        } catch (ValidationException e) {
            throw new WebApplicationException(e.getMessage(), Response.Status.BAD_REQUEST);
        }
    }

    @PUT
    @Path("/{id}")
    @Timed
    public Supply update(@Context SecurityContext securityContext,
                         @PathParam("id") String supplyId,
                         @Valid Supply supply) {
        final User user = (User) securityContext.getUserPrincipal();
        try {
            return supplyService.update(supplyId, supply, user);
        } catch (SupplyService.CannotEditSupplyException e) {
            throw new WebApplicationException(e, Response.Status.BAD_REQUEST);
        }
    }

    @DELETE
    @Path("{id}")
    @Timed
    public void deleteById(@Context SecurityContext securityContext,
                           @PathParam("id") String supplyId) {
        try {
            supplyService.delete(supplyId);
        } catch (SupplyService.CannotDeleteSupplyException e) {
            throw new WebApplicationException(e, Response.Status.BAD_REQUEST);
        }

    }

    @GET
    @Path("/best-match")
    @Timed
    public MatchedSupply search(@Context SecurityContext securityContext,
                                @QueryParam("forecastUniqueId") String forecastUniqueId) {
        final User user = (User) securityContext.getUserPrincipal();
        try {
            final Optional<Forecast> optionalForecast = forecastService.findOne(user.getCompanyId(), forecastUniqueId);

            return optionalForecast
                    .map(forecast -> supplyService.findMatchedSupplies(user.getCompanyId(), forecast))
                    .orElseThrow(NotFoundException::new);
        } catch (NetworkParticipantNotFoundException ex) {
            throw new WebApplicationException(ex.getMessage(), Response.Status.BAD_REQUEST);
        }
    }
}
