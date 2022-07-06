package com.inttra.mercury.connections.resource;

import com.codahale.metrics.annotation.Timed;
import com.google.inject.Inject;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.connections.model.PaymentRegistrationRequest;
import com.inttra.mercury.connections.service.CustomerConnectionService;
import lombok.extern.slf4j.Slf4j;

import javax.annotation.security.RolesAllowed;
import javax.validation.Valid;
import javax.validation.constraints.NotNull;
import javax.ws.rs.Consumes;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.SecurityContext;

import static com.inttra.mercury.util.CommonConstants.COMPANY_USER_ADMIN_ROLE;
import static com.inttra.mercury.util.CommonConstants.NETWORK_ADMIN_ROLE;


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

    @POST
    @Timed
    @Path("/paymentregistration")
    @RolesAllowed({NETWORK_ADMIN_ROLE, COMPANY_USER_ADMIN_ROLE})
    public void registerForPayments(@Context SecurityContext securityContext, @NotNull @Valid PaymentRegistrationRequest paymentRegistrationRequest) {
        InttraPrincipal loggedInUser = (InttraPrincipal) securityContext.getUserPrincipal();
        customerConnectionService.registerForPayments(loggedInUser, paymentRegistrationRequest);
    }
}
