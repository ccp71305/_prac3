package com.inttra.mercury.sso.resources;

import com.codahale.metrics.annotation.Timed;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.sso.services.idp.SSOIdpService;
import lombok.extern.slf4j.Slf4j;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.ws.rs.GET;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.QueryParam;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.SecurityContext;

@Singleton
@Path("/sso/idp")
@Produces({
            MediaType.TEXT_HTML,
            MediaType.APPLICATION_XML
        })
@Slf4j
public class SSOIdpServiceResource {

    private SSOIdpService ssoIdpService;

    @Inject
    public SSOIdpServiceResource(SSOIdpService ssoIdpService) {
        this.ssoIdpService = ssoIdpService;
    }

    @GET
    @Timed
    @Path("/metadata")
    @Produces(MediaType.APPLICATION_XML)
    public String getIdpMetadata(@Context SecurityContext securityContext) {
        try {
            log.debug("Get IDP metadata");
            return ssoIdpService.getMetaData();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @GET
    @Timed
    @Path("/singlesignonservice")
    public void singleSingleOnService(@Context SecurityContext securityContext, @Context HttpServletRequest request, @Context HttpServletResponse response , @QueryParam("serviceName") String serviceName) {
        InttraPrincipal loggedInUser = (InttraPrincipal) securityContext.getUserPrincipal();
        try {
            ssoIdpService.doSSOWithServiceName(response, loggedInUser, serviceName);
        } catch (Exception ex) {
            throw new RuntimeException(ex);
        }
    }

    @GET
    @Timed
    @Path("redirect/singlesignonservice")
    public void singleSignOnServiceRedirect(@Context SecurityContext securityContext, @Context HttpServletRequest request, @Context HttpServletResponse response) {
        try {
            InttraPrincipal loggedInUser = (InttraPrincipal) securityContext.getUserPrincipal();
            ssoIdpService.doSSOWithAuthnRequest(request, response, loggedInUser);
        }
        catch (Exception ex) {
            throw new RuntimeException(ex);
        }
    }

    @POST
    @Timed
    @Path("post/singlesignonservice")
    public void singleSignOnServicePost(@Context SecurityContext securityContext, @Context HttpServletRequest request, @Context HttpServletResponse response) {
        try {
            InttraPrincipal loggedInUser = (InttraPrincipal) securityContext.getUserPrincipal();
            ssoIdpService.doSSOWithAuthnRequest(request, response, loggedInUser);
        }
        catch (Exception ex) {
            throw new RuntimeException(ex);
        }
    }

}
