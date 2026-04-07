package com.inttra.mercury.externalservice.divisions.resource;

import com.codahale.metrics.annotation.Timed;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.externalservice.divisions.model.Division;
import com.inttra.mercury.externalservice.divisions.service.DivisionsService;
import com.inttra.mercury.validator.AccountValidator;
import jakarta.annotation.security.RolesAllowed;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.ForbiddenException;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.SecurityContext;

import java.util.List;
import java.util.Map;

import static com.inttra.mercury.util.CommonConstants.INTTRA_COMPANY_ID;
import static com.inttra.mercury.util.CommonConstants.NETWORK_ADMIN_ROLE;

@Singleton
@Path("/external/divisions")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class DivisionsResource {

    private static final String WTG_INTERNAL_ROLE = "WTG_INTERNAL";

    private final DivisionsService externalDivisionsService;

    @Inject
    public DivisionsResource(DivisionsService externalDivisionsService) {
        this.externalDivisionsService = externalDivisionsService;
    }

    @GET
    @Timed
    @RolesAllowed({"WTG_INTERNAL", "NETWORK_ADMIN"})
    public List<Division> getDivisions(@Context SecurityContext securityContext,
                                       @NotNull @Positive(message = "inttraUserId has to be greater than 0") @QueryParam("inttraUserId") Integer inttraUserId,
                                       @NotNull @Positive(message = "globalParentCompanyId has to be greater than 0") @QueryParam("globalParentCompanyId") Integer globalParentCompanyId) {
        validateUserAuthorization(securityContext);
        return externalDivisionsService.getDivisions(inttraUserId, globalParentCompanyId);
    }

    private void validateUserAuthorization(SecurityContext securityContext) {
        if (securityContext == null || !(securityContext.getUserPrincipal() instanceof InttraPrincipal)) {
            throw new ForbiddenException();
        }

        InttraPrincipal inttraPrincipal = (InttraPrincipal) securityContext.getUserPrincipal();
        Map<String, String> roleCompanyIdMap = Map.of(
                NETWORK_ADMIN_ROLE, INTTRA_COMPANY_ID,
                WTG_INTERNAL_ROLE, INTTRA_COMPANY_ID);

        AccountValidator.validateUserAuthorization(inttraPrincipal, roleCompanyIdMap);
    }
}