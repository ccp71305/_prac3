package com.inttra.mercury.visibility.inbound.resource;

import com.codahale.metrics.annotation.Timed;
import com.inttra.mercury.visibility.inbound.service.CustomerType;
import com.inttra.mercury.visibility.inbound.service.SupportService;
import io.dropwizard.jersey.jsr310.LocalDateParam;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import lombok.extern.slf4j.Slf4j;

import javax.annotation.security.RolesAllowed;
import javax.inject.Inject;
import javax.ws.rs.POST;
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
import java.util.Map;

@Path("/support")
@Slf4j
@Api(value = "Visibility Support API")
public class SupportResource {
    private final SupportService supportService;

    @Inject
    public SupportResource(SupportService supportService) {
        this.supportService = supportService;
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
    @Produces(MediaType.APPLICATION_JSON)
    @RolesAllowed({"NETWORK_USER"})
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
            return supportService.sendInboundErrorReportByScacCode(customerCode, sd, ed);
        } else if (CustomerType.ediId == customerType) {
            return supportService.sendInboundErrorReportByEdiId(customerCode, sd, ed);
        } else if (CustomerType.companyId == customerType) {
            return supportService.sendInboundErrorReportByInttraCompanyId(customerCode, sd, ed);
        } else {
            throw new WebApplicationException("Invalid customer type", Response.Status.BAD_REQUEST);
        }
    }

}

