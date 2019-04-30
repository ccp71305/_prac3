package com.inttra.mercury.cam.supply.resources;

import com.codahale.metrics.annotation.Timed;
import com.inttra.mercury.cam.core.exceptions.NetworkParticipantNotFoundException;
import com.inttra.mercury.cam.core.model.RateType;
import com.inttra.mercury.cam.core.model.YearAndWeek;
import com.inttra.mercury.cam.core.tenant.TenantContext;
import com.inttra.mercury.cam.core.tenant.TenantContextFactory;
import com.inttra.mercury.cam.forecast.model.Forecast;
import com.inttra.mercury.cam.forecast.service.ForecastService;
import com.inttra.mercury.cam.supply.model.Supply;
import com.inttra.mercury.cam.supply.search.ManualSearchCriteria;
import com.inttra.mercury.cam.supply.search.SupplyManualSearchService;
import com.inttra.mercury.cam.supply.service.SupplyService;
import io.swagger.annotations.Api;
import lombok.extern.slf4j.Slf4j;

import javax.annotation.security.RolesAllowed;
import javax.inject.Inject;
import javax.validation.constraints.Pattern;
import javax.ws.rs.Consumes;
import javax.ws.rs.GET;
import javax.ws.rs.Path;
import javax.ws.rs.PathParam;
import javax.ws.rs.Produces;
import javax.ws.rs.QueryParam;
import javax.ws.rs.WebApplicationException;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.ws.rs.core.SecurityContext;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static com.inttra.mercury.cam.supply.model.SupplyDetails.TRADE_LANE_INVALID_MSG;
import static com.inttra.mercury.cam.supply.model.SupplyDetails.TRADE_LANE_PATTERN;

@Path("/supplies")
@Slf4j
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
@Api(value = "Supply Manual Search API")
public class SupplyManualSearchResource {
    private final TenantContextFactory tenantContextFactory;
    private final SupplyService supplyService;
    private final ForecastService forecastService;
    private final SupplyManualSearchService manualSearchService;

    @Inject
    public SupplyManualSearchResource(TenantContextFactory tenantContextFactory,
                                      SupplyService supplyService,
                                      ForecastService forecastService,
                                      SupplyManualSearchService manualSearchService) {
        this.tenantContextFactory = tenantContextFactory;
        this.supplyService = supplyService;
        this.forecastService = forecastService;
        this.manualSearchService = manualSearchService;
    }

    @GET
    @Path("/search/{forecastId}")
    @Timed
    @RolesAllowed({"SUPPLY_VIEW"})
    public List<Supply> search(@Context SecurityContext securityContext,
                               @PathParam("forecastId") String forecastId,
                               @QueryParam("pol") Integer portOfLoadLocationId,
                               @QueryParam("pod") Integer portOfDischargeLocationId,
                               @QueryParam("rateType") RateType rateType,
                               @QueryParam("carrierId") Integer carrierId,
                               @QueryParam("contractId") String contractId,
                               @Pattern(regexp = TRADE_LANE_PATTERN, message = TRADE_LANE_INVALID_MSG)
                               @QueryParam("tradeLane") String tradeLane,
                               @QueryParam("carrierServiceId") Integer carrierServiceId) {
        TenantContext tenantContext = tenantContextFactory.from(securityContext.getUserPrincipal());
        try {
            final Optional<Forecast> optionalForecast = forecastService.findOne(tenantContext, forecastId);

            if (optionalForecast.isPresent()) {
                Forecast forecast = optionalForecast.get();
                YearAndWeek yearAndWeek = YearAndWeek.valueOf(forecast.getYearAndWeek());
                List<Supply> sameWeekSupplies = supplyService.findRange(tenantContext, yearAndWeek, yearAndWeek);

                ManualSearchCriteria searchCriteria = ManualSearchCriteria.builder()
                        .portOfLoadLocationId(portOfLoadLocationId)
                        .portOfDischargeLocationId(portOfDischargeLocationId)
                        .rateType(rateType)
                        .carrierId(carrierId)
                        .contractId(contractId)
                        .tradeLane(tradeLane)
                        .carrierServiceId(carrierServiceId)
                        .build();
                return manualSearchService.search(sameWeekSupplies, searchCriteria);
            }
        } catch (NetworkParticipantNotFoundException ex) {
            throw new WebApplicationException(ex.getMessage(), Response.Status.BAD_REQUEST);
        }
        return Collections.emptyList();
    }
}
