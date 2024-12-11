package com.inttra.mercury.domainwhitelist.resource;

import com.codahale.metrics.annotation.Timed;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.domainwhitelist.model.CompanyDomainWhitelist;
import com.inttra.mercury.domainwhitelist.service.DomainWhiteListService;
import jakarta.annotation.security.RolesAllowed;
import jakarta.validation.Valid;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.SecurityContext;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import java.sql.SQLIntegrityConstraintViolationException;
import java.util.List;

import static com.inttra.mercury.user.utils.Constants.INTTRA_COMPANY_ID;

@Singleton
@Path("/participant/domainwhitelist")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@Slf4j
public class DomainWhitelistResource {


    private DomainWhiteListService domainWhiteListService;

    @Inject
    public DomainWhitelistResource(DomainWhiteListService domainWhiteListService) {
        this.domainWhiteListService = domainWhiteListService;

    }


    @POST
    @Timed
    @RolesAllowed({"USER_MGMT_ADMIN","REGISTRATION_ADMIN"})
    public CompanyDomainWhitelist addDomainWhitelist(@Context SecurityContext context, @Valid CompanyDomainWhitelist domainWhitelist) {

        try {
            InttraPrincipal inttraPrincipal = (InttraPrincipal) context.getUserPrincipal();
            validateLoggedInUserCompany(inttraPrincipal);
            validateRequest(domainWhitelist);
            return domainWhiteListService.addDomainWhitelist(domainWhitelist, inttraPrincipal);
        } catch (Exception e) {
            log.error("Exception in adding domain whitelist for request {} ", domainWhitelist, e);
            if (e.getCause() instanceof SQLIntegrityConstraintViolationException) {
                if (e.getMessage().contains("Duplicate entry")) {
                    log.error("Domain {} already whitelisted for company {} ", domainWhitelist.getDomain(), domainWhitelist.getInttraCompanyId());
                    throw new WebApplicationException("Domain already whitelisted for company", Response.Status.BAD_REQUEST);
                } else if (e.getMessage().contains("foreign key constraint fails")) {
                    log.error("Invalid Company ID {} in domain whitelist reqeust {} ", domainWhitelist.getInttraCompanyId(), domainWhitelist);
                    throw new WebApplicationException("Invalid Company ID", Response.Status.BAD_REQUEST);
                }
            }
            throw e;
        }
    }

    @GET
    @Timed
    @Path("/{inttraCompanyId}")
    public List<CompanyDomainWhitelist> getDomainsByInttraCompanyId(@Context SecurityContext securityContext,@PathParam("inttraCompanyId") int inttraCompanyId) {
        InttraPrincipal loggedInUser = (InttraPrincipal) securityContext.getUserPrincipal();
        validateLoggedInUserCompany(loggedInUser);
        return domainWhiteListService.getDomainsByInttraCompanyId(inttraCompanyId);

    }

    @GET
    @Timed
    @Path("/id/{id}")
    public CompanyDomainWhitelist getDomainsById(@Context SecurityContext securityContext,@PathParam("id") int id) {
        InttraPrincipal loggedInUser = (InttraPrincipal) securityContext.getUserPrincipal();
        validateLoggedInUserCompany(loggedInUser);
        return domainWhiteListService.getDomainsById(id);

    }

    @GET
    @Timed
    @Path("/domain/{domain}")
    public List<CompanyDomainWhitelist> getDomainsByDomainName(@Context SecurityContext securityContext,@PathParam("domain") String domain) {
        InttraPrincipal loggedInUser = (InttraPrincipal) securityContext.getUserPrincipal();
        validateLoggedInUserCompany(loggedInUser);
        if(StringUtils.isBlank(domain)){
            throw new WebApplicationException("Invalid Domain in the request", Response.Status.BAD_REQUEST);
        }
        return domainWhiteListService.getDomainsByDomainName(domain);
    }


    @DELETE
    @Timed
    @Path("/{id}")
    @RolesAllowed({"USER_MGMT_ADMIN"})
    public void deleteDomainById(@Context SecurityContext context, @PathParam("id") int id) {
        InttraPrincipal inttraPrincipal = (InttraPrincipal) context.getUserPrincipal();
        validateLoggedInUserCompany(inttraPrincipal);
        domainWhiteListService.deleteDomainById(id, inttraPrincipal);

    }

    private void validateRequest(CompanyDomainWhitelist domainWhitelist) {
        if (StringUtils.isBlank(domainWhitelist.getDomain()) || domainWhitelist.getInttraCompanyId() == 0) {
            log.error("Domain whitelist request missing mandatory fields ", domainWhitelist.toString());
            throw new WebApplicationException("Domain whitelist request missing mandatory fields", Response.Status.BAD_REQUEST);
        }

        if (StringUtils.countMatches(domainWhitelist.getDomain(), ".") < 1) {
            throw new WebApplicationException("Invalid Domain in the request", Response.Status.BAD_REQUEST);
        }

        if (domainWhitelist.getDomain().startsWith(".") || domainWhitelist.getDomain().endsWith(".")) {
            throw new WebApplicationException("Invalid Domain in the request", Response.Status.BAD_REQUEST);

        }
        if (StringUtils.isBlank(domainWhitelist.getDomain().replace(".", ""))) {
            throw new WebApplicationException("Invalid Domain in the request", Response.Status.BAD_REQUEST);
        }

        if (StringUtils.length(domainWhitelist.getDomain()) > 256) {
            throw new WebApplicationException("Domain too long", Response.Status.BAD_REQUEST);
        }

    }

    private void validateLoggedInUserCompany(InttraPrincipal loggedInUser) {
        if (!INTTRA_COMPANY_ID.equals(loggedInUser.getCompanyId().toString())) {
            throw new WebApplicationException(Response.Status.FORBIDDEN);
        }
    }

}
