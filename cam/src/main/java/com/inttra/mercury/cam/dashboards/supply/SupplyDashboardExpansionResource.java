package com.inttra.mercury.cam.dashboards.supply;

import com.codahale.metrics.annotation.Timed;
import com.inttra.mercury.cam.core.exceptions.NetworkParticipantNotFoundException;
import com.inttra.mercury.cam.core.model.RateType;
import com.inttra.mercury.cam.core.model.YearAndWeek;
import com.inttra.mercury.cam.core.tenant.TenantContext;
import com.inttra.mercury.cam.core.tenant.TenantContextFactory;
import com.inttra.mercury.cam.core.validation.ValidYearAndWeek;
import com.inttra.mercury.cam.dashboards.supply.model.SupplyDashboardExpansion;
import io.swagger.annotations.Api;
import lombok.extern.slf4j.Slf4j;
import org.hibernate.validator.constraints.NotBlank;

import javax.annotation.security.RolesAllowed;
import javax.inject.Inject;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Pattern;
import javax.ws.rs.Consumes;
import javax.ws.rs.GET;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.QueryParam;
import javax.ws.rs.WebApplicationException;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.ws.rs.core.SecurityContext;

import static com.inttra.mercury.cam.supply.model.SupplyDetails.TRADE_LANE_INVALID_MSG;
import static com.inttra.mercury.cam.supply.model.SupplyDetails.TRADE_LANE_PATTERN;

@Path("/supplies/dashboard/expansion")
@Slf4j
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
@Api(value = "Supply Dashboard Expansion API")
public class SupplyDashboardExpansionResource {
    private final SupplyDashboardExpansionService dashboardExpansionService;
    private final TenantContextFactory tenantContextFactory;

    @Inject
    public SupplyDashboardExpansionResource(SupplyDashboardExpansionService dashboardExpansionService, TenantContextFactory tenantContextFactory) {
        this.dashboardExpansionService = dashboardExpansionService;
        this.tenantContextFactory = tenantContextFactory;
    }

    @GET
    @Timed
    @RolesAllowed({"SUPPLY_VIEW"})
    public SupplyDashboardExpansion getSupplyDashboardExpansion(@Context SecurityContext securityContext,
                                                                @ValidYearAndWeek @QueryParam("yearAndWeek") Integer yearAndWeekInt,
                                                                @Pattern(regexp = TRADE_LANE_PATTERN, message = TRADE_LANE_INVALID_MSG)
                                                                @NotBlank @QueryParam("tradeLane") String tradeLane,
                                                                @NotNull @QueryParam("rateType") RateType rateType,
                                                                @NotNull @QueryParam("serviceId") Integer serviceId) {
        try {
            YearAndWeek yearAndWeek = YearAndWeek.valueOf(yearAndWeekInt);
            TenantContext tenantContext = tenantContextFactory.from(securityContext.getUserPrincipal());
            return dashboardExpansionService.getExpansion(tenantContext, yearAndWeek, new SupplyDashboardFilter(tradeLane, rateType, serviceId));
        } catch (NetworkParticipantNotFoundException e) {
            throw new WebApplicationException(e, Response.Status.BAD_REQUEST);
        }
    }
}
