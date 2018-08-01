package com.inttra.mercury.cfast.dashboards.supply.resources;

import com.codahale.metrics.annotation.Timed;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.cfast.dashboards.core.supply.LightSupply;
import com.inttra.mercury.cfast.dashboards.core.supply.LightSupplyService;
import com.inttra.mercury.cfast.dashboards.core.tenant.TenantContext;
import com.inttra.mercury.cfast.dashboards.core.tenant.TenantContextFactory;
import com.inttra.mercury.cfast.dashboards.supply.domain.filters.SupplyFilter;
import com.inttra.mercury.cfast.dashboards.supply.domain.filters.SupplyDetailFilter;
import com.inttra.mercury.cfast.dashboards.supply.domain.filters.SupplySummaryFilter;
import com.inttra.mercury.cfast.dashboards.supply.domain.model.SupplyDetailDashboard;
import com.inttra.mercury.cfast.dashboards.supply.domain.model.SupplySummaryDashboard;
import com.inttra.mercury.cfast.dashboards.supply.domain.services.SupplyDetailService;
import com.inttra.mercury.cfast.dashboards.supply.domain.services.SupplySummaryService;
import com.inttra.mercury.cfast.dashboards.util.TradeLane;
import com.inttra.mercury.cfast.dashboards.util.ValidYearAndWeek;
import com.inttra.mercury.cfast.ddbmodel.RateType;
import io.swagger.annotations.Api;
import lombok.extern.slf4j.Slf4j;
import org.hibernate.validator.constraints.NotBlank;

import javax.validation.constraints.NotNull;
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
import javax.ws.rs.core.SecurityContext;
import java.util.List;

@Path("/supplies")
@Slf4j
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@Singleton
@Api(value = "Supply Dashboard API")
public class SupplyDashboardResource {
    private static final String SUPPLY_SUMMARY_TIMER_STATS = "supply.summary.resource";
    private static final String SUPPLY_DETAIL_TIMER_STATS = "supply.detail.resource";
    private static final String SUPPLY_TIMER_STATS = "supply.debug.resource";
    private static final String SUPPLY_SUMMARY_ERROR = "Error during retrieval of the supply summary dashboard";
    private static final String SUPPLY_DETAIL_ERROR = "Error during retrieval of the supply detail dashboard";
    private static final String SUPPLY_ERROR = "Error during retrieval of the supplies";

    private final SupplySummaryService supplySummaryService;
    private final SupplyDetailService supplyDetailService;
    private final LightSupplyService lightSupplyService;
    private final TenantContextFactory tenantContextFactory;

    @Inject
    public SupplyDashboardResource(SupplySummaryService supplySummaryService,
                                   SupplyDetailService supplyDetailService,
                                   LightSupplyService lightSupplyService,
                                   TenantContextFactory tenantContextFactory) {
        this.supplySummaryService = supplySummaryService;
        this.supplyDetailService = supplyDetailService;
        this.lightSupplyService = lightSupplyService;
        this.tenantContextFactory = tenantContextFactory;
    }

    @GET
    @Timed(name = SUPPLY_SUMMARY_TIMER_STATS, absolute = true)
    public SupplySummaryDashboard supplySummaryDashboard(@Context SecurityContext securityContext,
                                                         @ValidYearAndWeek @QueryParam("yearWeek") int yearWeek,
                                                         @NotBlank @Pattern(regexp = TradeLane.CORRECT) @QueryParam("tradeLane") String tradeLane,
                                                         @NotNull @QueryParam("rateType") RateType rateType) {
        try {
            TenantContext tenantContext = tenantContextFactory.from(securityContext.getUserPrincipal());
            SupplySummaryFilter supplySummaryFilter = new SupplySummaryFilter(
                    yearWeek, tradeLane, rateType);
            return supplySummaryService.supplySummaryDashboard(tenantContext, supplySummaryFilter);
        } catch (Exception e) {
            log.error(SUPPLY_SUMMARY_ERROR, e);
            throw new WebApplicationException(SUPPLY_SUMMARY_ERROR, e);
        }
    }

    @GET
    @Path("/{carrierId}")
    @Timed(name = SUPPLY_DETAIL_TIMER_STATS, absolute = true)
    public SupplyDetailDashboard supplyDetailDashboard(@Context SecurityContext securityContext,
                                                       @PathParam("carrierId") int carrierId,
                                                       @ValidYearAndWeek @QueryParam("yearWeek") int yearWeek,
                                                       @NotBlank @Pattern(regexp = TradeLane.CORRECT) @QueryParam("tradeLane") String tradeLane,
                                                       @NotNull @QueryParam("rateType") RateType rateType) {
        try {
            TenantContext tenantContext = tenantContextFactory.from(securityContext.getUserPrincipal());
            SupplyDetailFilter supplyDetailFilter = new SupplyDetailFilter(
                    carrierId, yearWeek, tradeLane, rateType);
            return supplyDetailService.supplyDetailDashboard(tenantContext, supplyDetailFilter);
        } catch (Exception e) {
            log.error(SUPPLY_DETAIL_ERROR, e);
            throw new WebApplicationException(SUPPLY_DETAIL_ERROR, e);
        }
    }

    @GET
    @Path("/{carrierId}/{serviceId}")
    @Timed(name = SUPPLY_TIMER_STATS, absolute = true)
    public List<LightSupply> supplies(@Context SecurityContext securityContext,
                                      @PathParam("carrierId") int carrierId,
                                      @PathParam("serviceId") int serviceId,
                                      @ValidYearAndWeek @QueryParam("yearWeek") int yearWeek,
                                      @NotBlank @Pattern(regexp = TradeLane.CORRECT) @QueryParam("tradeLane") String tradeLane,
                                      @NotNull @QueryParam("rateType") RateType rateType) {
        try {
            TenantContext tenantContext = tenantContextFactory.from(securityContext.getUserPrincipal());
            SupplyFilter supplyFilter = new SupplyFilter(
                    carrierId, serviceId, yearWeek, tradeLane, rateType);
            return lightSupplyService.getSuppliesBy(tenantContext, supplyFilter);
        } catch (Exception e) {
            log.error(SUPPLY_ERROR, e);
            throw new WebApplicationException(SUPPLY_ERROR, e);
        }
    }
}
