package com.inttra.mercury.cam.supply.resources;

import com.codahale.metrics.annotation.Timed;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.cam.core.exceptions.NetworkParticipantNotFoundException;
import com.inttra.mercury.cam.core.model.YearAndWeek;
import com.inttra.mercury.cam.forecast.model.Forecast;
import com.inttra.mercury.cam.forecast.service.ForecastService;
import com.inttra.mercury.cam.supply.model.Supply;
import com.inttra.mercury.cam.supply.service.SupplyService;
import lombok.extern.slf4j.Slf4j;

import javax.inject.Inject;
import javax.ws.rs.Consumes;
import javax.ws.rs.GET;
import javax.ws.rs.Path;
import javax.ws.rs.PathParam;
import javax.ws.rs.Produces;
import javax.ws.rs.WebApplicationException;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.ws.rs.core.SecurityContext;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

@Path("/supplies")
@Slf4j
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public class SupplyManualSearchResource {
    private final SupplyService supplyService;
    private final ForecastService forecastService;

    @Inject
    public SupplyManualSearchResource(SupplyService supplyService, ForecastService forecastService) {
        this.supplyService = supplyService;
        this.forecastService = forecastService;
    }

    @GET
    @Path("/search/{forecastId}")
    @Timed
    public List<Supply> search(@Context SecurityContext securityContext,
                               @PathParam("forecastId") String forecastId) {
        final User user = (User) securityContext.getUserPrincipal();
        try {
            final Optional<Forecast> optionalForecast = forecastService.findOne(user.getCompanyId(), forecastId);

            if (optionalForecast.isPresent()) {
                Forecast forecast = optionalForecast.get();
                YearAndWeek yearAndWeek = YearAndWeek.valueOf(forecast.getYearAndWeek());

                // first cut is to return all supplies of the same week
                return supplyService.find(user.getCompanyId(), yearAndWeek, yearAndWeek);
            }
        } catch (NetworkParticipantNotFoundException ex) {
            throw new WebApplicationException(ex.getMessage(), Response.Status.BAD_REQUEST);
        }
        return Collections.emptyList();
    }
}
