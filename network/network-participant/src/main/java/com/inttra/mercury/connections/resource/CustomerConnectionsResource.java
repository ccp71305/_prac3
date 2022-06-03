package com.inttra.mercury.connections.resource;

import com.codahale.metrics.annotation.Timed;
import com.google.inject.Inject;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.connections.service.CustomerConnectionService;
import lombok.extern.slf4j.Slf4j;

import javax.annotation.security.RolesAllowed;
import javax.ws.rs.Consumes;
import javax.ws.rs.GET;
import javax.ws.rs.Path;
import javax.ws.rs.PathParam;
import javax.ws.rs.Produces;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.SecurityContext;


@Path("/customerconnections")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@Slf4j
public class CustomerConnectionsResource {

    private CustomerConnectionService customerConnectionService;

    @Inject
    public CustomerConnectionsResource(CustomerConnectionService customerConnectionService) {
        this.customerConnectionService = customerConnectionService;
    }

    @GET
    @Timed
    @Path("/{inttraCompanyId}")
    @RolesAllowed({"NETWORK_ADMIN", "COMPANY_USER_ADMIN"})
    public void registerForPayments(@Context SecurityContext securityContext, @PathParam("inttraCompanyId") String inttraCompanyId) {
        InttraPrincipal loggedInUser = (InttraPrincipal) securityContext.getUserPrincipal();
        customerConnectionService.registerForPayments(loggedInUser, inttraCompanyId);
    }
}
