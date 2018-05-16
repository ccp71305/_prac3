package com.inttra.mercury.cfast.dashboards.customer.resource;

import com.codahale.metrics.annotation.Timed;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.cfast.dashboards.core.allocation.LightAllocation;
import com.inttra.mercury.cfast.dashboards.core.allocation.LightAllocationService;
import com.inttra.mercury.cfast.dashboards.core.forecast.LightForecast;
import com.inttra.mercury.cfast.dashboards.core.forecast.LightForecastService;
import com.inttra.mercury.cfast.dashboards.customer.model.CustomerSummary;
import com.inttra.mercury.cfast.dashboards.customer.model.CustomerWeeklySummary;
import com.inttra.mercury.cfast.dashboards.customer.service.CustomerSummaryService;
import com.inttra.mercury.cfast.dashboards.util.TradeLane;
import com.inttra.mercury.cfast.dashboards.util.ValidYearAndWeek;
import com.inttra.mercury.cfast.networkclients.participant.CachingCompanyToParticipantResolver;
import io.swagger.annotations.Api;
import lombok.extern.slf4j.Slf4j;
import org.hibernate.validator.constraints.NotBlank;
import org.hibernate.validator.constraints.NotEmpty;
import org.hibernate.validator.constraints.Range;

import javax.validation.constraints.Pattern;
import javax.ws.rs.Consumes;
import javax.ws.rs.DefaultValue;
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
import java.util.List;
import java.util.Optional;
import java.util.Set;

@Path("/customers")
@Slf4j
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
@Singleton
@Api(value = "Customer Dashboard API")
public class CustomerDashboardResource {
    public static final String CUSTOMER_SPEC_SUMMARY_RESOURCE = "specific.summary.resource";
    public static final String CUSTOMER_TOP_SUMMARY_RESOURCE = "customer.top.summary.resource";
    public static final String CUSTOMER_DETAIL_RESOURCE = "customer.details.resource";
    private final CachingCompanyToParticipantResolver networkParticipantServiceClient;
    private final CustomerSummaryService customerSummaryService;
    private final LightForecastService lightForecastService;
    private final LightAllocationService lightAllocationService;


    @Inject
    public CustomerDashboardResource(CachingCompanyToParticipantResolver networkParticipantServiceClient, CustomerSummaryService customerSummaryService, LightForecastService lightForecastService, LightAllocationService lightAllocationService) {
        this.networkParticipantServiceClient = networkParticipantServiceClient;
        this.customerSummaryService = customerSummaryService;
        this.lightForecastService = lightForecastService;
        this.lightAllocationService = lightAllocationService;
    }

    @GET
    @Timed(name = CUSTOMER_SPEC_SUMMARY_RESOURCE, absolute = true)
    public List<CustomerSummary> getSelectedCustomersSummaries(@Context SecurityContext securityContext,
                                                               @ValidYearAndWeek @QueryParam("yearWeekFrom") Integer yearWeekFrom,
                                                               @ValidYearAndWeek @QueryParam("yearWeekUntil") Integer yearWeekUntil,
                                                               @Pattern(regexp = TradeLane.EMPTY_OR_CORRECT)
                                                               @QueryParam("tradeLane") String tradeLaneString,
                                                               @QueryParam("portOfLoad") Set<Integer> portsOfLoad,
                                                               @QueryParam("portOfDischarge") Set<Integer> portsOfDischarge,
                                                               @NotEmpty @QueryParam("customerKey") Set<String> customerKeys) {
        final User user = (User) securityContext.getUserPrincipal();
        final int globalParticipantId = networkParticipantServiceClient.getGlobalParticipantId(user.getCompanyId());

        TradeLane tradeLane = TradeLane.of(tradeLaneString).orElse(null);

        return customerSummaryService.getSpecificCustomerSummaries(globalParticipantId, yearWeekFrom, yearWeekUntil, tradeLane,
                portsOfLoad, portsOfDischarge, customerKeys);
    }

    @GET
    @Path("/top")
    @Timed(name = CUSTOMER_TOP_SUMMARY_RESOURCE, absolute = true)
    public List<CustomerSummary> getCustomerTopSummaries(@Context SecurityContext securityContext,
                                                         @ValidYearAndWeek @QueryParam("yearWeekFrom") Integer yearWeekFrom,
                                                         @ValidYearAndWeek @QueryParam("yearWeekUntil") Integer yearWeekUntil,
                                                         @Pattern(regexp = TradeLane.EMPTY_OR_CORRECT)
                                                         @QueryParam("tradeLane") String tradeLaneString,
                                                         @QueryParam("portOfLoad") Set<Integer> portsOfLoad,
                                                         @QueryParam("portOfDischarge") Set<Integer> portsOfDischarge,
                                                         @QueryParam("limit") @Range(min = 0, max = 100)
                                                         @DefaultValue("30") Integer limit) {
        final User user = (User) securityContext.getUserPrincipal();
        final int globalParticipantId = networkParticipantServiceClient.getGlobalParticipantId(user.getCompanyId());

        TradeLane tradeLane = TradeLane.of(tradeLaneString).orElse(null);

        return customerSummaryService.getTopLoadedCustomerSummaries(globalParticipantId, yearWeekFrom, yearWeekUntil,
                tradeLane, portsOfLoad, portsOfDischarge, limit);
    }

    @GET
    @Path("/details/{customerId}")
    @Timed(name = CUSTOMER_DETAIL_RESOURCE, absolute = true)
    public List<CustomerWeeklySummary> getCustomerWeeklySummary(@Context SecurityContext securityContext,
                                                                @NotBlank @PathParam("customerId") String customerKey,
                                                                @ValidYearAndWeek @QueryParam("yearWeekFrom") Integer yearWeekFrom,
                                                                @ValidYearAndWeek @QueryParam("yearWeekUntil") Integer yearWeekUntil,
                                                                @Pattern(regexp = TradeLane.EMPTY_OR_CORRECT)
                                                                @QueryParam("tradeLane") String tradeLaneString,
                                                                @QueryParam("portOfLoad") Set<Integer> portsOfLoad,
                                                                @QueryParam("portOfDischarge") Set<Integer> portsOfDischarge) {
        final User user = (User) securityContext.getUserPrincipal();
        final int globalParticipantId = networkParticipantServiceClient.getGlobalParticipantId(user.getCompanyId());

        TradeLane tradeLane = TradeLane.of(tradeLaneString).orElse(null);

        return customerSummaryService.getCustomerWeeklySummaries(globalParticipantId, customerKey, yearWeekFrom, yearWeekUntil, tradeLane, portsOfLoad, portsOfDischarge);
    }

    @GET
    @Path("/details/{customerId}/{yearAndWeek}")
    public List<LightForecast> getCustomerForecastsForWeek(@Context SecurityContext securityContext,
                                                           @NotBlank @PathParam("customerId") String customerKey,
                                                           @ValidYearAndWeek @PathParam("yearAndWeek") Integer yearAndWeek,
                                                           @Pattern(regexp = TradeLane.EMPTY_OR_CORRECT)
                                                           @QueryParam("tradeLane") String tradeLaneString,
                                                           @QueryParam("portOfLoad") Set<Integer> portsOfLoad,
                                                           @QueryParam("portOfDischarge") Set<Integer> portsOfDischarge) {
        final User user = (User) securityContext.getUserPrincipal();
        final int globalParticipantId = networkParticipantServiceClient.getGlobalParticipantId(user.getCompanyId());
        TradeLane tradeLane = TradeLane.of(tradeLaneString).orElse(null);

        return lightForecastService.getForecastsBy(globalParticipantId, customerKey, yearAndWeek, tradeLane, portsOfLoad, portsOfDischarge);
    }

    @GET
    @Path("/details/{customerId}/{yearAndWeek}/{forecastId}")
    public List<LightAllocation> getCustomerForecastAllocations(@Context SecurityContext securityContext,
                                                                @NotBlank @PathParam("customerId") String customerKey,
                                                                @ValidYearAndWeek @PathParam("yearAndWeek") Integer yearAndWeek,
                                                                @NotBlank @PathParam("forecastId") String forecastId) {
        final User user = (User) securityContext.getUserPrincipal();
        final int globalParticipantId = networkParticipantServiceClient.getGlobalParticipantId(user.getCompanyId());

        Optional<LightForecast> forecastById = lightForecastService.getForecastById(globalParticipantId, forecastId);
        if (forecastById.isPresent()) {
            LightForecast forecast = forecastById.get();
            if (!customerKey.equals(forecast.getCustomerKey()) || yearAndWeek != forecast.getYearAndWeek()) {
                throw new WebApplicationException(Response.Status.NOT_FOUND);
            }
            return lightAllocationService.getAllocationsByForecast(globalParticipantId, forecastId);
        } else {
            throw new WebApplicationException(Response.Status.NOT_FOUND);
        }
    }
}
