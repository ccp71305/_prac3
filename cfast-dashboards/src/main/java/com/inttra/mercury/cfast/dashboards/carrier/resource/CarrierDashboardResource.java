package com.inttra.mercury.cfast.dashboards.carrier.resource;

import com.codahale.metrics.annotation.Timed;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.cfast.dashboards.carrier.arguments.CarrierDetailsArguments;
import com.inttra.mercury.cfast.dashboards.carrier.arguments.CarrierSummaryArguments;
import com.inttra.mercury.cfast.dashboards.carrier.model.CarrierSummary;
import com.inttra.mercury.cfast.dashboards.carrier.model.ContractSummary;
import com.inttra.mercury.cfast.dashboards.carrier.service.CarrierDetailsService;
import com.inttra.mercury.cfast.dashboards.carrier.service.CarrierSummaryService;
import com.inttra.mercury.cfast.dashboards.core.allocation.LightAllocation;
import com.inttra.mercury.cfast.dashboards.core.allocation.LightAllocationService;
import com.inttra.mercury.cfast.dashboards.core.contract.ContractStatus;
import com.inttra.mercury.cfast.dashboards.core.contract.LightContract;
import com.inttra.mercury.cfast.dashboards.core.contract.LightContractService;
import com.inttra.mercury.cfast.dashboards.core.supply.LightSupply;
import com.inttra.mercury.cfast.dashboards.core.supply.LightSupplyService;
import com.inttra.mercury.cfast.dashboards.util.TradeLane;
import com.inttra.mercury.cfast.networkclients.participant.CachingCompanyToParticipantResolver;
import io.dropwizard.jersey.jsr310.LocalDateParam;
import io.swagger.annotations.Api;
import lombok.extern.slf4j.Slf4j;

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
import java.time.Clock;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Path("/carriers")
@Slf4j
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
@Singleton
@Api(value = "Carrier Dashboard API")
public class CarrierDashboardResource {
    public static final String CARRIER_SUMMARY_TIMER_STATS = "carrier.summary.resource";
    public static final String CARRIER_DETAILS_TIMER_STATS = "carrier.details.resource";

    private final CachingCompanyToParticipantResolver networkParticipantServiceClient;
    private final CarrierSummaryService carrierSummaryService;
    private final CarrierDetailsService carrierDetailsService;
    private final LightSupplyService lightSupplyService;
    private final LightAllocationService lightAllocationService;
    private final LightContractService lightContractService;
    private final Clock clock;

    @Inject
    public CarrierDashboardResource(
            CarrierSummaryService carrierSummaryService,
            CarrierDetailsService carrierDetailsService, CachingCompanyToParticipantResolver networkParticipantServiceClient,
            LightSupplyService lightSupplyService,
            LightAllocationService lightAllocationService,
            LightContractService lightContractService,
            Clock clock) {
        this.carrierSummaryService = carrierSummaryService;
        this.carrierDetailsService = carrierDetailsService;
        this.networkParticipantServiceClient = networkParticipantServiceClient;
        this.lightSupplyService = lightSupplyService;
        this.lightAllocationService = lightAllocationService;
        this.lightContractService = lightContractService;
        this.clock = clock;
    }

    @GET
    @Timed(name = CARRIER_SUMMARY_TIMER_STATS, absolute = true)
    public List<CarrierSummary> getCarrierSummaries(@Context SecurityContext securityContext,
                                                    @QueryParam("date") LocalDateParam date,
                                                    @Pattern(regexp = TradeLane.EMPTY_OR_CORRECT) @QueryParam("tradeLane") String tradeLane,
                                                    @QueryParam("contractStatus") ContractStatus contractStatus,
                                                    @QueryParam("carrierId") Integer carrierId,
                                                    @QueryParam("serviceId") Integer serviceId) {
        if (serviceId != null && carrierId == null) {
            throw new WebApplicationException(Response.Status.BAD_REQUEST);
        }

        final User user = (User) securityContext.getUserPrincipal();
        final CarrierSummaryArguments arguments = CarrierSummaryArguments.builder()
                .globalParticipantId(networkParticipantServiceClient.getGlobalParticipantId(user.getCompanyId()))
                .date(date == null ? LocalDate.now(clock) : date.get())
                .contractStatus(contractStatus == null ? ContractStatus.ACTIVE : contractStatus)
                .tradeLane(tradeLane)
                .carrierId(carrierId)
                .serviceId(serviceId)
                .build();

        return carrierSummaryService.getCarrierSummaries(arguments);
    }

    @GET
    @Path("/{carrierId}")
    @Timed(name = CARRIER_DETAILS_TIMER_STATS, absolute = true)
    public List<ContractSummary> getContractSummaries(@Context SecurityContext securityContext,
                                                      @PathParam("carrierId") int carrierId,
                                                      @QueryParam("serviceId") Integer serviceId,
                                                      @QueryParam("date") LocalDateParam date,
                                                      @Pattern(regexp = TradeLane.EMPTY_OR_CORRECT) @QueryParam("tradeLane") String tradeLane,
                                                      @QueryParam("contractStatus") ContractStatus contractStatus) {
        final User user = (User) securityContext.getUserPrincipal();
        final CarrierDetailsArguments arguments = CarrierDetailsArguments.builder()
                .globalParticipantId(networkParticipantServiceClient.getGlobalParticipantId(user.getCompanyId()))
                .date(date == null ? LocalDate.now(clock) : date.get())
                .contractStatus(contractStatus == null ? ContractStatus.ACTIVE : contractStatus)
                .tradeLane(tradeLane)
                .carrierId(carrierId)
                .serviceId(serviceId)
                .build();

        return carrierDetailsService.getContractSummaries(arguments);
    }

    @GET
    @Path("/{carrierId}/{contractId}")
    public List<LightSupply> getSupplies(@Context SecurityContext securityContext,
                                         @PathParam("carrierId") int carrierId,
                                         @QueryParam("serviceId") Integer serviceId,
                                         @PathParam("contractId") String contractId,
                                         @Pattern(regexp = TradeLane.EMPTY_OR_CORRECT) @QueryParam("tradeLane") String tradeLane) {
        final User user = (User) securityContext.getUserPrincipal();
        final int globalParticipantId = networkParticipantServiceClient.getGlobalParticipantId(user.getCompanyId());

        final Optional<LightContract> contract = lightContractService.getContractBy(contractId);
        if (!contract.isPresent()
                || contract.get().getGlobalParticipantId() != globalParticipantId
                || contract.get().getCarrierParticipantId() != carrierId) {
            throw new WebApplicationException(Response.Status.NOT_FOUND);
        }

        return lightSupplyService.getSuppliesBy(globalParticipantId, carrierId, contractId, tradeLane, serviceId);
    }

    @GET
    @Path("/{carrierId}/{contractId}/{supplyId}")
    public List<LightAllocation> getAllocations(@Context SecurityContext securityContext,
                                                @PathParam("carrierId") int carrierId,
                                                @PathParam("contractId") String contractId,
                                                @PathParam("supplyId") String supplyId,
                                                @Pattern(regexp = TradeLane.EMPTY_OR_CORRECT) @QueryParam("tradeLane") String tradeLane) {
        final User user = (User) securityContext.getUserPrincipal();
        final int globalParticipantId = networkParticipantServiceClient.getGlobalParticipantId(user.getCompanyId());

        final Optional<LightSupply> supply = lightSupplyService.getSupplyBy(globalParticipantId, carrierId, contractId, tradeLane);
        if (!supply.isPresent()) {
            throw new WebApplicationException(Response.Status.NOT_FOUND);
        }

        return lightAllocationService.getAllocationsBySupply(globalParticipantId, supplyId);
    }
}
