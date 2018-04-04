package com.inttra.mercury.cfast.dashboards.carrier.resource;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.cfast.dashboards.carrier.service.CarrierDashboardService;
import com.inttra.mercury.cfast.dashboards.core.contract.ContractStatus;
import com.inttra.mercury.cfast.networkclients.participant.NetworkParticipantServiceClient;
import io.dropwizard.jersey.jsr310.LocalDateParam;
import lombok.extern.slf4j.Slf4j;

import javax.validation.constraints.Pattern;
import javax.ws.rs.Consumes;
import javax.ws.rs.GET;
import javax.ws.rs.Path;
import javax.ws.rs.PathParam;
import javax.ws.rs.Produces;
import javax.ws.rs.QueryParam;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.SecurityContext;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;

@Path("/carriers")
@Slf4j
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
@Singleton
public class CarrierDashboardResource {
    private static final String TRADE_LANE_PATTERN = "((AF|AS|EU|OC|NA|SA)-(AF|AS|EU|OC|NA|SA))?";
    private final CarrierDashboardService carrierDashboardService;
    private final NetworkParticipantServiceClient networkParticipantServiceClient;

    @Inject
    public CarrierDashboardResource(CarrierDashboardService carrierDashboardService, NetworkParticipantServiceClient networkParticipantServiceClient) {
        this.carrierDashboardService = carrierDashboardService;
        this.networkParticipantServiceClient = networkParticipantServiceClient;
    }

    @GET
    public List<CarrierSummary> getCarriersDashboard(@Context SecurityContext securityContext,
                                         @QueryParam("date") LocalDateParam date,
                                         @Pattern(regexp = TRADE_LANE_PATTERN)
                                         @QueryParam("tradeLane") String tradeLane,
                                         @QueryParam("contractStatus") ContractStatus contractStatus) {
        final User user = (User) securityContext.getUserPrincipal();
        LocalDate requestedDate = date == null ? LocalDate.now(ZoneId.of("UTC")) : date.get();
        contractStatus = contractStatus == null ? ContractStatus.ACTIVE : contractStatus;
        int globalParticipantId = networkParticipantServiceClient.getGlobalParticipantId(user.getCompanyId());

        return carrierDashboardService.getCarrierSummaries(globalParticipantId, requestedDate, contractStatus, tradeLane);
    }

    @GET
    @Path("/{carrierId}")
    public List<ContractSummary> getCarrierDashboardDetails(@Context SecurityContext securityContext,
                                                            @PathParam("carrierId") int carrierId,
                                                            @QueryParam("date") LocalDateParam date,
                                                            @Pattern(regexp = TRADE_LANE_PATTERN) @QueryParam("tradeLane") String tradeLane,
                                                            @QueryParam("contractStatus") ContractStatus contractStatus) {
        final User user = (User) securityContext.getUserPrincipal();
        LocalDate requestedDate = date == null ? LocalDate.now(ZoneId.of("UTC")) : date.get();
        contractStatus = contractStatus == null ? ContractStatus.ACTIVE : contractStatus;
        int globalParticipantId = networkParticipantServiceClient.getGlobalParticipantId(user.getCompanyId());

        return carrierDashboardService.getContractSummaries(globalParticipantId, carrierId, requestedDate, contractStatus, tradeLane);
    }
}
