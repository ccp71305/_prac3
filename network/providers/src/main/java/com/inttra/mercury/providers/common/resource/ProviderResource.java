package com.inttra.mercury.providers.common.resource;

import com.codahale.metrics.annotation.Timed;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.providers.common.model.ProviderInvocation;
import com.inttra.mercury.providers.common.model.ProviderRequest;
import com.inttra.mercury.providers.common.model.ProviderType;
import com.inttra.mercury.providers.common.service.ProviderService;
import lombok.extern.slf4j.Slf4j;

import javax.annotation.security.RolesAllowed;
import javax.validation.Valid;
import javax.validation.constraints.NotNull;
import javax.ws.rs.Consumes;
import javax.ws.rs.GET;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.QueryParam;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.SecurityContext;
import java.util.List;

import static com.inttra.mercury.util.CommonConstants.COMPANY_USER_ADMIN_ROLE;
import static com.inttra.mercury.util.CommonConstants.NETWORK_ADMIN_ROLE;

@Singleton
@Path("/provider")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@Slf4j
public class ProviderResource {

    private ProviderService providerService;

    @Inject
    public ProviderResource(ProviderService providerService) {
        this.providerService = providerService;
    }

    @POST
    @Timed
    @Path("/")
    @RolesAllowed({NETWORK_ADMIN_ROLE, COMPANY_USER_ADMIN_ROLE})
    public ProviderInvocation process(@Context SecurityContext securityContext, @Valid @NotNull ProviderRequest providerRequest) {
        InttraPrincipal inttraPrincipal = (InttraPrincipal) securityContext.getUserPrincipal();
        return providerService.processProviderInvocation(inttraPrincipal, providerRequest);
    }

    @GET
    @Timed
    @Path("/")
    public List<ProviderInvocation> getInvocations(@Context SecurityContext securityContext,
                                                   @QueryParam("providertype") @Valid @NotNull ProviderType providerType,
                                                   @QueryParam("requestorNetworkParticipantId") @Valid  int requestorNetworkParticipantId,
                                                   @QueryParam("requestorInttraCompanyId") @Valid  String requestorInttraCompanyId) {
        InttraPrincipal inttraPrincipal = (InttraPrincipal) securityContext.getUserPrincipal();
        return providerService.getInvocations(inttraPrincipal, providerType, requestorNetworkParticipantId, requestorInttraCompanyId);
    }
}
