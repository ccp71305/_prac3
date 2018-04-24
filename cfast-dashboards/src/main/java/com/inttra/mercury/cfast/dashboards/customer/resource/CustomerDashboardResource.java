package com.inttra.mercury.cfast.dashboards.customer.resource;

import com.codahale.metrics.annotation.Timed;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.cfast.dashboards.customer.model.CustomerSummary;
import com.inttra.mercury.cfast.dashboards.customer.model.CustomerWeeklySummary;
import com.inttra.mercury.cfast.dashboards.customer.service.CustomerSummaryService;
import com.inttra.mercury.cfast.dashboards.util.TradeLane;
import com.inttra.mercury.cfast.networkclients.participant.CachingCompanyToParticipantResolver;
import lombok.extern.slf4j.Slf4j;
import org.hibernate.validator.constraints.NotBlank;
import org.hibernate.validator.constraints.NotEmpty;
import org.hibernate.validator.constraints.Range;

import javax.validation.constraints.NotNull;
import javax.validation.constraints.Pattern;
import javax.ws.rs.Consumes;
import javax.ws.rs.DefaultValue;
import javax.ws.rs.GET;
import javax.ws.rs.Path;
import javax.ws.rs.PathParam;
import javax.ws.rs.Produces;
import javax.ws.rs.QueryParam;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.SecurityContext;
import java.util.List;
import java.util.Set;

@Path("/customers")
@Slf4j
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
@Singleton
public class CustomerDashboardResource {
    private final CachingCompanyToParticipantResolver networkParticipantServiceClient;
    private final CustomerSummaryService customerSummaryService;

    @Inject
    public CustomerDashboardResource(CachingCompanyToParticipantResolver networkParticipantServiceClient, CustomerSummaryService customerSummaryService) {
        this.networkParticipantServiceClient = networkParticipantServiceClient;
        this.customerSummaryService = customerSummaryService;
    }

    @GET
    @Timed
    public List<CustomerSummary> getSelectedCustomersSummaries(@Context SecurityContext securityContext,
                                                               @NotNull @QueryParam("yearWeekFrom") Integer yearWeekFrom,
                                                               @NotNull @QueryParam("yearWeekUntil") Integer yearWeekUntil,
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
    @Timed
    public List<CustomerSummary> getCustomerTopSummaries(@Context SecurityContext securityContext,
                                                         @NotNull @QueryParam("yearWeekFrom") Integer yearWeekFrom,
                                                         @NotNull @QueryParam("yearWeekUntil") Integer yearWeekUntil,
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
    @Timed
    public List<CustomerWeeklySummary> getCustomerWeeklySummary(@Context SecurityContext securityContext,
                                                                @NotBlank @PathParam("customerId") String customerKey,
                                                                @NotNull @QueryParam("yearWeekFrom") Integer yearWeekFrom,
                                                                @NotNull @QueryParam("yearWeekUntil") Integer yearWeekUntil,
                                                                @Pattern(regexp = TradeLane.EMPTY_OR_CORRECT)
                                                                @QueryParam("tradeLane") String tradeLaneString,
                                                                @QueryParam("portOfLoad") Set<Integer> portsOfLoad,
                                                                @QueryParam("portOfDischarge") Set<Integer> portsOfDischarge) {
        final User user = (User) securityContext.getUserPrincipal();
        final int globalParticipantId = networkParticipantServiceClient.getGlobalParticipantId(user.getCompanyId());

        TradeLane tradeLane = TradeLane.of(tradeLaneString).orElse(null);

        return customerSummaryService.getCustomerWeeklySummaries(globalParticipantId, customerKey, yearWeekFrom, yearWeekUntil, tradeLane, portsOfLoad, portsOfDischarge);
    }
}
