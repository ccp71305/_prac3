package com.inttra.mercury.visibility.inbound.resource;

import com.codahale.metrics.annotation.Timed;
import com.inttra.mercury.visibility.inbound.service.SupportService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;

import javax.annotation.security.RolesAllowed;
import javax.inject.Inject;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.PathParam;
import javax.ws.rs.Produces;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.SecurityContext;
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
    @ApiOperation(value = "Send inbound error report to carrier")
    @ApiImplicitParams({@ApiImplicitParam(name = "Authorization", example = "Bearer <your-token-here>", required = true, dataType = "string", paramType = "header")})
    @Path("/report/email/scac/{scac}")
    @Produces(MediaType.APPLICATION_JSON)
    @RolesAllowed({"NETWORK_ADMIN"})
    public Map<String, String> emailCarrierErrorReport(@Context SecurityContext sc,
                                                       @PathParam("scac") String scacCode) {
        return supportService.sendInboundErrorReportForScac(scacCode);
    }

    @POST
    @Timed
    @ApiOperation(value = "Send inbound error report to ediId")
    @ApiImplicitParams({@ApiImplicitParam(name = "Authorization", example = "Bearer <your-token-here>", required = true, dataType = "string", paramType = "header")})
    @Path("/report/email/ediId/{ediId}")
    @Produces(MediaType.APPLICATION_JSON)
    @RolesAllowed({"NETWORK_ADMIN"})
    public Map<String, String> emailEdiIdErrorReport(@Context SecurityContext sc,
                                                     @PathParam("ediId") String ediId) {
        return supportService.sendInboundErrorReportForEdiId(ediId);
    }
}
