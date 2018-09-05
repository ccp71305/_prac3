package com.inttra.mercury.cam.supply.resources;

import com.codahale.metrics.annotation.Timed;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.cam.core.exceptions.NetworkParticipantNotFoundException;
import com.inttra.mercury.cam.forecast.model.AllocationPreference;
import com.inttra.mercury.cam.forecast.model.Forecast;
import com.inttra.mercury.cam.forecast.service.ForecastService;
import com.inttra.mercury.cam.supply.model.MatchedSupply;
import com.inttra.mercury.cam.supply.model.Supply;
import com.inttra.mercury.cam.supply.service.SupplyBestMatchService;
import io.swagger.annotations.Api;
import lombok.extern.slf4j.Slf4j;

import javax.annotation.security.RolesAllowed;
import javax.inject.Inject;
import javax.ws.rs.Consumes;
import javax.ws.rs.GET;
import javax.ws.rs.NotFoundException;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.QueryParam;
import javax.ws.rs.WebApplicationException;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.ws.rs.core.SecurityContext;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;


@Path("/supplies")
@Slf4j
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
@Api(value = "Supply Best Match API")
public class SupplyBestMatchResource {
    private final SupplyBestMatchService supplyBestMatchService;
    private final ForecastService forecastService;

    @Inject
    public SupplyBestMatchResource(SupplyBestMatchService supplyBestMatchService, ForecastService forecastService) {
        this.supplyBestMatchService = supplyBestMatchService;
        this.forecastService = forecastService;
    }

    @GET
    @Path("/best-match")
    @Timed
    @RolesAllowed({"SUPPLY_VIEW"})
    public MatchedSupply search(@Context SecurityContext securityContext,
                                @QueryParam("forecastUniqueId") String forecastUniqueId) {
        final User user = (User) securityContext.getUserPrincipal();
        try {
            final Optional<Forecast> optionalForecast = forecastService.findOne(user.getCompanyId(), forecastUniqueId);

            return optionalForecast
                    .map(forecast -> {
                        Map<AllocationPreference, List<Supply>> matchingSupplies = supplyBestMatchService.findMatchingSupplies(user.getCompanyId(), forecast);
                        List<List<Supply>> supplies = new ArrayList<>(matchingSupplies.values());
                        return MatchedSupply.builder().allocationPreferenceMatches(supplies).build();
                    })
                    .orElseThrow(NotFoundException::new);
        } catch (NetworkParticipantNotFoundException ex) {
            throw new WebApplicationException(ex.getMessage(), Response.Status.BAD_REQUEST);
        }
    }
}
