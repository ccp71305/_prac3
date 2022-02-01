package com.inttra.mercury.selfservicereportsengine.engine.resources;

import com.codahale.metrics.annotation.Timed;
import com.google.inject.Inject;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.selfservicereportsengine.engine.services.ReportRequestService;

import javax.annotation.security.RolesAllowed;
import javax.ws.rs.BadRequestException;
import javax.ws.rs.Consumes;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.PathParam;
import javax.ws.rs.Produces;
import javax.ws.rs.WebApplicationException;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.ws.rs.core.SecurityContext;

import static com.inttra.mercury.selfservicereportsengine.engine.common.Constants.INTTRA_COMPANY_ID;

@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
@Path("/admin/")
public class SelfServiceEngineAdminResource {

    private ReportRequestService reportRequestService;

    @Inject
    public SelfServiceEngineAdminResource(ReportRequestService reportRequestService) {
        this.reportRequestService = reportRequestService;
    }

    @POST
    @Timed
    @Path("/reprocess/{requestId}")
    @RolesAllowed({"NETWORK_ADMIN"})
    public boolean reprocessReport(@Context SecurityContext securityContext, @PathParam("requestId") Long requestId) {
        InttraPrincipal loggedInUser = (InttraPrincipal) securityContext.getUserPrincipal();
        verifyIfInttraUser(loggedInUser);

        if(requestId == null || requestId <= 0) {
            throw new BadRequestException("Invalid requestId");
        }
        return reportRequestService.reprocessRequest(requestId);
    }

    private void verifyIfInttraUser(InttraPrincipal loggedInUser) {
        if ((!loggedInUser.getCompanyId().equals(INTTRA_COMPANY_ID))) {
            throw new WebApplicationException(Response.Status.FORBIDDEN);
        }
    }
}
