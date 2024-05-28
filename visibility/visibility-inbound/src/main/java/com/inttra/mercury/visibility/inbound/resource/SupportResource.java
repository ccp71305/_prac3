package com.inttra.mercury.visibility.inbound.resource;

import com.codahale.metrics.annotation.Timed;
import com.google.inject.Singleton;
import com.inttra.mercury.visibility.common.model.containerEvent.OutboundThreshold;
import com.inttra.mercury.visibility.inbound.model.ContainerEventMigrationStatus;
import com.inttra.mercury.visibility.inbound.model.ContainerEventRollbackRequest;
import com.inttra.mercury.visibility.inbound.model.ProcessRequest;
import com.inttra.mercury.visibility.inbound.service.ContainerEventMigrationService;
import com.inttra.mercury.visibility.inbound.service.CustomerType;
import com.inttra.mercury.visibility.inbound.service.EmailService;
import com.inttra.mercury.visibility.inbound.service.OutboundThresholdService;
import com.inttra.mercury.visibility.inbound.service.ReprocessService;
import io.dropwizard.jersey.jsr310.LocalDateParam;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import lombok.extern.slf4j.Slf4j;

import jakarta.annotation.security.RolesAllowed;
import jakarta.inject.Inject;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import jakarta.validation.ValidationException;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.SecurityContext;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@Singleton
@Slf4j
@Path("/support")
@Api(value = "Visibility Support API")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class SupportResource {
    private final EmailService emailService;
    private final ReprocessService reprocessService;
    private final ContainerEventMigrationService containerEventMigrationService;

    private final OutboundThresholdService outboundThresholdService;

    @Inject
    public SupportResource(EmailService emailService,
                           ReprocessService reprocessService,
                           ContainerEventMigrationService containerEventMigrationService,
                           OutboundThresholdService outboundThresholdService) {
        this.emailService = emailService;
        this.reprocessService = reprocessService;
        this.containerEventMigrationService = containerEventMigrationService;
        this.outboundThresholdService = outboundThresholdService;
    }

    @POST
    @Timed
    @ApiOperation(
            value = "Send inbound error report to Carrier or Trading Partner (EDI ID) ",
            hidden = true,
            notes = "Notes: 1. Carrier or Trading Partner (EDI ID) must have an error report subscription for Container Events. " +
                    "2. When customerType is scacCode, the customer code must a valid SCAC Code with a Container Event Error Report Subscription" +
                    "3. When customerType is ediId, the customer code must a valid EDI ID with a Container Event Error Report Subscription")
    @ApiImplicitParams({@ApiImplicitParam(name = "Authorization", example = "Bearer <your-token-here>", required = true, dataType = "string", paramType = "header")})
    @Path("/report/email/{customerType}/{customerCode}")
    @RolesAllowed({"NETWORK_USER", "NETWORK_ADMIN"})
    public Map<String, String> emailCarrierErrorReport(@Context SecurityContext sc,
                                                       @PathParam("customerType") CustomerType customerType,
                                                       @PathParam("customerCode") String customerCode,
                                                       @ApiParam(name = "startDate", value = "Start Date for collecting errors. If not provided, defaults to prior day.")
                                                       @QueryParam("startDate") LocalDateParam startDate,
                                                       @ApiParam(name = "endDate", value = "End Date for collecting errors. If not provided, defaults to current date.")
                                                       @QueryParam("endDate") LocalDateParam endDate) {
        LocalDate sd = (startDate != null) ? startDate.get() : null;
        LocalDate ed = (endDate != null) ? endDate.get() : null;
        if (CustomerType.scacCode == customerType) {
            return emailService.sendInboundErrorReportByScacCode(customerCode, sd, ed);
        } else if (CustomerType.ediId == customerType) {
            return emailService.sendInboundErrorReportByEdiId(customerCode, sd, ed);
        } else if (CustomerType.companyId == customerType) {
            return emailService.sendInboundErrorReportByInttraCompanyId(customerCode, sd, ed);
        } else {
            throw new WebApplicationException("Invalid customer type", Response.Status.BAD_REQUEST);
        }
    }

    @POST
    @Timed
    @ApiOperation(
            value = "Reprocess inbound transaction",
            hidden = true,
            notes = "Notes: Provide Container Event Id to be reprocessed")
    @ApiImplicitParams({@ApiImplicitParam(name = "Authorization", example = "Bearer <your-token-here>", required = true, dataType = "string", paramType = "header")})
    @Path("/reprocess/inbound/{inboundContainerEventId}")
    @RolesAllowed({"NETWORK_USER", "NETWORK_ADMIN"})
    public List<String> reprocessInboundContainerEvent(@Context SecurityContext sc,
                                                       @PathParam("inboundContainerEventId") String inboundContainerEventId) {
        return reprocessService.reprocessInbound(inboundContainerEventId);
    }

    @POST
    @Timed
    @ApiOperation(
            value = "Reprocess outbound transaction",
            hidden = true,
            notes = "Notes: Provide Container Event Outbound Id (IPF ID) and Sort Key to be reprocessed")
    @ApiImplicitParams({@ApiImplicitParam(name = "Authorization", example = "Bearer <your-token-here>", required = true, dataType = "string", paramType = "header")})
    @Path("/reprocess/outbound/{ipfId}/{sortKey}")
    @RolesAllowed({"NETWORK_USER", "NETWORK_ADMIN"})
    public List<String> reprocessOutboundContainerEvent(@Context SecurityContext sc,
                                                        @PathParam("ipfId") Integer ipfId,
                                                        @PathParam("sortKey") String sortKey) {
        return reprocessService.reprocessOutbound(ipfId, sortKey);
    }

    @POST
    @Timed
    @ApiOperation(
            value = "Reprocess outbound PI transaction",
            hidden = true,
            notes = "Notes: Provide the list of container event ids and subscription ids to be processed")
    @ApiImplicitParams({@ApiImplicitParam(name = "Authorization", example = "Bearer <your-token-here>", required = true, dataType = "string", paramType = "header")})
    @Path("/reprocess/partnerintegrator")
    @RolesAllowed({"NETWORK_USER", "NETWORK_ADMIN"})
    public Response reprocessPIOutboundContainerEvent(@Context SecurityContext sc,
                                                          @Valid @NotNull ProcessRequest request) {
        reprocessService.sendTPartnerIntegratorSqs(request);
        return Response.status(Response.Status.OK.getStatusCode()).build();
    }

    @POST
    @Timed
    @ApiOperation(
            value = "Migrate a Customer's T&T Subscription Core (Oracle) to Network Services",
            hidden = true,
            notes = "Notes: Must provide a valid INTTRA Company Id")
    @ApiImplicitParams({@ApiImplicitParam(name = "Authorization", example = "Bearer <your-token-here>", required = true, dataType = "string", paramType = "header")})
    @Path("/migrate/customer/{inttraCompanyId}")
    @RolesAllowed({"NETWORK_ADMIN"})
    public ContainerEventMigrationStatus migrateCompany(@Context HttpServletRequest request,
                                                        @PathParam("inttraCompanyId") Integer inttraCompanyId) {
        try {
            String userToken = request.getHeader("Authorization");
            return containerEventMigrationService.migrateCustomerToNetworkServices(inttraCompanyId, userToken);
        } catch (ValidationException e) {
            throw new WebApplicationException(String.format("Failed to process request for INTTRA Company ID %s, due to: %s", inttraCompanyId, e.getMessage()), e, Response.Status.BAD_REQUEST);
        }
    }

    @POST
    @Timed
    @ApiOperation(
            value = "Rollback a previously migrated T&T Subscription - Enable Core, Disable Network Services",
            hidden = true,
            notes = "Notes: Must provide a valid INTTRA Company Id")
    @ApiImplicitParams({@ApiImplicitParam(name = "Authorization", example = "Bearer <your-token-here>", required = true, dataType = "string", paramType = "header")})
    @Path("/rollback/customer/")
    @RolesAllowed({"NETWORK_ADMIN"})
    public ContainerEventMigrationStatus rollbackCompany(@Context HttpServletRequest request,
                                                         ContainerEventRollbackRequest containerEventRollbackRequest) {
        try {
            String userToken = request.getHeader("Authorization");
            return containerEventMigrationService.rollbackMigratedCustomerFromNetworkServices(containerEventRollbackRequest, userToken);
        } catch (ValidationException e) {
            throw new WebApplicationException(String.format("Failed to process request for INTTRA Company ID %s, due to: %s", containerEventRollbackRequest.getInttraCompanyId(), e.getMessage()), e, Response.Status.BAD_REQUEST);
        }
    }

    @GET
    @Timed
    @ApiOperation(value = "Get a single outboundThreshold", hidden = true)
    @ApiImplicitParams({@ApiImplicitParam(name = "Authorization", example = "Bearer <your-token-here>", required = true, dataType = "string", paramType = "header")})
    @Path("/outboundThreshold/{id}")
    @RolesAllowed({"NETWORK_ADMIN"})
    public List<OutboundThreshold> getOutboundThreshold(@PathParam("id") int integrationProfileFormatId) {
        return outboundThresholdService.getThresholds(integrationProfileFormatId);
    }

    @GET
    @Timed
    @ApiOperation(value = "Get all outboundThreshold for a single Integration Profile Format", hidden = true)
    @ApiImplicitParams({@ApiImplicitParam(name = "Authorization", example = "Bearer <your-token-here>", required = true, dataType = "string", paramType = "header")})
    @Path("/outboundThreshold")
    @RolesAllowed({"NETWORK_ADMIN"})
    public List<OutboundThreshold> getAllOutboundThreshold() {
        return outboundThresholdService.getThresholds(null);
    }

    @PUT
    @Timed
    @ApiOperation(value = "Update ContainerEvent.OutboundThreshold", hidden = true)
    @ApiImplicitParams({@ApiImplicitParam(name = "Authorization", example = "Bearer <your-token-here>", required = true, dataType = "string", paramType = "header")})
    @Path("/outboundThreshold/{integrationProfileFormatId}")
    @Produces(MediaType.APPLICATION_JSON)
    @RolesAllowed({"NETWORK_ADMIN"})
    public OutboundThreshold updateOutboundThreshold(@PathParam("integrationProfileFormatId") Integer integrationProfileFormatId,
                                                     OutboundThreshold outboundThreshold) {
        if (integrationProfileFormatId == null) {
            throw new WebApplicationException("Missing integrationProfileFormatId", Response.Status.BAD_REQUEST);
        }
        if (outboundThreshold == null) {
            throw new WebApplicationException("Missing Outbound Threshold Request", Response.Status.BAD_REQUEST);
        }
        if (!integrationProfileFormatId.equals(outboundThreshold.getIntegrationProfileFormatId())) {
            throw new WebApplicationException(String.format("URL IPF ID: %s does not match Request Body IPF ID: %s", integrationProfileFormatId, outboundThreshold.getIntegrationProfileFormatId()), Response.Status.BAD_REQUEST);
        }
        OutboundThreshold updateThreshold = outboundThresholdService.updateOutboundThreshold(outboundThreshold);
        if (updateThreshold == null) {
            throw new WebApplicationException(String.format("Failed to update %s", outboundThreshold.getIntegrationProfileFormatId()), Response.Status.INTERNAL_SERVER_ERROR);
        } else {
            return updateThreshold;
        }
    }

}

