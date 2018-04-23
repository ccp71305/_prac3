package com.inttra.mercury.cfast.dashboards.carrier.resource;

import com.codahale.metrics.annotation.Timed;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.cfast.dashboards.carrier.model.CarrierSummary;
import com.inttra.mercury.cfast.dashboards.carrier.model.ContractSummary;
import com.inttra.mercury.cfast.dashboards.carrier.service.CarrierDetailsService;
import com.inttra.mercury.cfast.dashboards.carrier.service.CarrierSummaryService;
import com.inttra.mercury.cfast.dashboards.carrier.service.LightAllocationService;
import com.inttra.mercury.cfast.dashboards.carrier.service.LightContractService;
import com.inttra.mercury.cfast.dashboards.carrier.service.LightSupplyService;
import com.inttra.mercury.cfast.dashboards.core.allocation.LightAllocation;
import com.inttra.mercury.cfast.dashboards.core.contract.ContractStatus;
import com.inttra.mercury.cfast.dashboards.core.contract.LightContract;
import com.inttra.mercury.cfast.dashboards.core.supply.LightSupply;
import com.inttra.mercury.cfast.dashboards.util.TradeLane;
import com.inttra.mercury.cfast.networkclients.participant.CachingCompanyToParticipantResolver;
import io.dropwizard.jersey.jsr310.LocalDateParam;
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
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.Optional;

@Path("/carriers")
@Slf4j
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
@Singleton
public class CarrierDashboardResource {

    private final CarrierSummaryService carrierSummaryService;
    private final CarrierDetailsService carrierDetailsService;
    private final CachingCompanyToParticipantResolver networkParticipantServiceClient;
    private final LightSupplyService lightSupplyService;
    private final LightAllocationService lightAllocationService;
    private final LightContractService lightContractService;

    @Inject
    public CarrierDashboardResource(
            CarrierSummaryService carrierSummaryService,
            CarrierDetailsService carrierDetailsService, CachingCompanyToParticipantResolver networkParticipantServiceClient,
            LightSupplyService lightSupplyService,
            LightAllocationService lightAllocationService,
            LightContractService lightContractService) {
        this.carrierSummaryService = carrierSummaryService;
        this.carrierDetailsService = carrierDetailsService;
        this.networkParticipantServiceClient = networkParticipantServiceClient;
        this.lightSupplyService = lightSupplyService;
        this.lightAllocationService = lightAllocationService;
        this.lightContractService = lightContractService;
    }

    @GET
    @Timed
    public List<CarrierSummary> getCarrierSummaries(@Context SecurityContext securityContext,
                                                    @QueryParam("date") LocalDateParam date,
                                                    @Pattern(regexp = TradeLane.EMPTY_OR_CORRECT)
                                                    @QueryParam("tradeLane") String tradeLane,
                                                    @QueryParam("contractStatus") ContractStatus contractStatus) {
        final User user = (User) securityContext.getUserPrincipal();
        final int globalParticipantId = networkParticipantServiceClient.getGlobalParticipantId(user.getCompanyId());
        final LocalDate requestDate = date == null ? LocalDate.now(ZoneId.of("UTC")) : date.get();
        final ContractStatus requestContractStatus = contractStatus == null ? ContractStatus.ACTIVE : contractStatus;

        return carrierSummaryService.getCarrierSummaries(globalParticipantId, requestDate, requestContractStatus, tradeLane);
    }

    @GET
    @Path("/{carrierId}")
    @Timed
    public List<ContractSummary> getContractSummaries(@Context SecurityContext securityContext,
                                                      @PathParam("carrierId") int carrierId,
                                                      @QueryParam("date") LocalDateParam date,
                                                      @Pattern(regexp = TradeLane.EMPTY_OR_CORRECT) @QueryParam("tradeLane") String tradeLane,
                                                      @QueryParam("contractStatus") ContractStatus contractStatus) {
        final User user = (User) securityContext.getUserPrincipal();
        final int globalParticipantId = networkParticipantServiceClient.getGlobalParticipantId(user.getCompanyId());
        final LocalDate requestDate = date == null ? LocalDate.now(ZoneId.of("UTC")) : date.get();
        final ContractStatus requestContractStatus = contractStatus == null ? ContractStatus.ACTIVE : contractStatus;

        return carrierDetailsService.getContractSummaries(globalParticipantId, carrierId, requestDate,
                requestContractStatus, tradeLane);
    }

    @GET
    @Path("/{carrierId}/{contractId}")
    @Timed
    public List<LightSupply> getSupplies(@Context SecurityContext securityContext,
                                                         @PathParam("carrierId") int carrierId,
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

        return lightSupplyService.getSuppliesBy(globalParticipantId, carrierId, contractId, tradeLane);
    }

    @GET
    @Path("/{carrierId}/{contractId}/{supplyId}")
    @Timed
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

        return lightAllocationService.getAllocationsBy(globalParticipantId, supplyId);
    }
}
