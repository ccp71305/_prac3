package com.inttra.mercury.cam.forecast.resources;

import com.codahale.metrics.annotation.Timed;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.cam.core.exceptions.NetworkParticipantNotFoundException;
import com.inttra.mercury.cam.core.model.YearAndWeek;
import com.inttra.mercury.cam.core.validation.ValidYearAndWeek;
import com.inttra.mercury.cam.core.validation.ValidationException;
import com.inttra.mercury.cam.forecast.model.Forecast;
import com.inttra.mercury.cam.forecast.model.MultiForecast;
import com.inttra.mercury.cam.forecast.service.ForecastService;
import lombok.extern.slf4j.Slf4j;

import javax.inject.Inject;
import javax.validation.Valid;
import javax.ws.rs.*;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.ws.rs.core.SecurityContext;
import java.util.List;

@Deprecated
@Path("/forecast")
@Slf4j
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public class ForecastResourceOld {
    private final ForecastService forecastService;

    @Inject
    public ForecastResourceOld(ForecastService forecastService) {
        this.forecastService = forecastService;
    }

    @GET
    @Timed
    public List<Forecast> getForecasts(@Context SecurityContext securityContext,
                                       @ValidYearAndWeek @QueryParam("from") Integer from,
                                       @ValidYearAndWeek @QueryParam("to") Integer to) throws NetworkParticipantNotFoundException {
        if (from > to) {
            throw new WebApplicationException("Range bounds are invalid, from is greater then to.", Response.Status.BAD_REQUEST);
        }
        final User user = (User) securityContext.getUserPrincipal();
        try {
            return forecastService.find(user.getCompanyId(), YearAndWeek.valueOf(from), YearAndWeek.valueOf(to));
        } catch (NetworkParticipantNotFoundException e) {
            throw new WebApplicationException(e, Response.Status.BAD_REQUEST);
        }
    }

    @POST
    @Timed
    @Path("/save")
    public List<Forecast> saveForecasts(@Context SecurityContext securityContext, @Valid MultiForecast multiForecast) throws NetworkParticipantNotFoundException {
        final User user = (User) securityContext.getUserPrincipal();
        try {
            return forecastService.save(user, multiForecast.toSingleWeekForecasts());
        } catch (NetworkParticipantNotFoundException e) {
            throw new WebApplicationException(e, Response.Status.BAD_REQUEST);
        } catch (ValidationException e) {
            throw new WebApplicationException(e.getMessage(),Response.Status.BAD_REQUEST);
        }
    }

    @PUT
    @Path("/{uniqueId}")
    @Timed
    public Forecast updateForecast(@Context SecurityContext securityContext,
                                   @PathParam(value = "uniqueId") String uniqueId,
                                   @Valid Forecast forecast) throws NetworkParticipantNotFoundException {
        final User user = (User) securityContext.getUserPrincipal();
        try {
            forecast.setUniqueId(uniqueId);
            return forecastService.save(user, forecast);
        } catch (NetworkParticipantNotFoundException e) {
            throw new WebApplicationException(e, Response.Status.BAD_REQUEST);
        } catch (ValidationException e) {
            throw new WebApplicationException(e.getMessage(),Response.Status.BAD_REQUEST);
        }
    }
}
