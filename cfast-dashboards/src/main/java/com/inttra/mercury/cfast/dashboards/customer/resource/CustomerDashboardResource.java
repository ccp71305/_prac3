package com.inttra.mercury.cfast.dashboards.customer.resource;

import com.codahale.metrics.annotation.Timed;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.cfast.dashboards.customer.model.CustomerSummary;
import com.inttra.mercury.cfast.dashboards.customer.model.CustomerWeeklySummary;
import com.inttra.mercury.cfast.dashboards.customer.service.CustomerSummaryService;
import com.inttra.mercury.cfast.dashboards.util.YearAndWeek;
import com.inttra.mercury.cfast.dashboards.util.TradeLane;
import lombok.extern.slf4j.Slf4j;
import org.hibernate.validator.constraints.NotBlank;

import javax.validation.constraints.Pattern;
import javax.ws.rs.Consumes;
import javax.ws.rs.DefaultValue;
import javax.ws.rs.GET;
import javax.ws.rs.Path;
import javax.ws.rs.PathParam;
import javax.ws.rs.Produces;
import javax.ws.rs.QueryParam;
import javax.ws.rs.core.MediaType;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

import static org.apache.commons.lang3.ObjectUtils.defaultIfNull;

@Path("/customers")
@Slf4j
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
@Singleton
public class CustomerDashboardResource {

    private final CustomerSummaryService customerSummaryService;
    private final Clock clock;

    @Inject
    public CustomerDashboardResource(CustomerSummaryService customerSummaryService, Clock clock) {
        this.customerSummaryService = customerSummaryService;
        this.clock = clock;
    }

    @GET
    @Timed
    public List<CustomerSummary> getCustomerSummaries(@QueryParam("yearWeekFrom") Integer yearWeekFrom,
                                                      @QueryParam("yearWeekUntil") Integer yearWeekUntil,
                                                      @Pattern(regexp = TradeLane.EMPTY_OR_CORRECT)
                                                      @QueryParam("tradeLane") String tradeLaneString,
                                                      @QueryParam("portsOfLoad") Set<Integer> portsOfLoad,
                                                      @QueryParam("portsOfDischarge") Set<Integer> portsOfDischarge,
                                                      @QueryParam("limit") @DefaultValue("30") Integer limit,
                                                      @QueryParam("customerKeys") Set<String> customerKeys) {

        int currentYearWeek = new YearAndWeek(LocalDateTime.now(clock)).toInt();
        yearWeekFrom = defaultIfNull(yearWeekFrom, currentYearWeek);
        yearWeekUntil = defaultIfNull(yearWeekUntil, currentYearWeek);
        TradeLane tradeLane = TradeLane.of(tradeLaneString).orElse(null);

        if (customerKeys.isEmpty()) {
            return customerSummaryService
                    .getTopLoadedCustomerSummaries(yearWeekFrom, yearWeekUntil, tradeLane, portsOfLoad, portsOfDischarge, limit);
        } else {
            return customerSummaryService
                    .getSpecificCustomerSummaries(yearWeekFrom, yearWeekUntil, tradeLane, portsOfLoad, portsOfDischarge, customerKeys);
        }

    }

    @GET
    @Path("/{customerId}")
    @Timed
    public List<CustomerWeeklySummary> getCustomerSummaries(@PathParam("customerId") @NotBlank String customerKey,
                                                            @QueryParam("yearWeekFrom") Integer yearWeekFrom,
                                                            @QueryParam("yearWeekUntil") Integer yearWeekUntil,
                                                            @Pattern(regexp = TradeLane.EMPTY_OR_CORRECT)
                                                            @QueryParam("tradeLane") String tradeLaneString,
                                                            @QueryParam("portOfLoad") Set<Integer> portsOfLoad,
                                                            @QueryParam("portOfDischarge") Set<Integer> portsOfDischarge) {

        int currentYearWeek = new YearAndWeek(LocalDateTime.now(clock)).toInt();
        yearWeekFrom = defaultIfNull(yearWeekFrom, currentYearWeek);
        yearWeekUntil = defaultIfNull(yearWeekUntil, currentYearWeek);
        TradeLane tradeLane = TradeLane.of(tradeLaneString).orElse(null);

        return customerSummaryService.getCustomerWeeklySummaries(customerKey, yearWeekFrom, yearWeekUntil, tradeLane, portsOfLoad, portsOfDischarge);
    }

}
