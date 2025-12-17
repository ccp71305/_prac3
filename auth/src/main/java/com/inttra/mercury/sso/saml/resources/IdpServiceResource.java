package com.inttra.mercury.sso.saml.resources;

import com.codahale.metrics.annotation.Timed;
import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.sso.saml.services.idp.IdpService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.SecurityContext;
import lombok.extern.slf4j.Slf4j;


@Singleton
@Path("/saml/idp")
@Produces({
            MediaType.TEXT_HTML,
            MediaType.APPLICATION_XML
        })
@Slf4j
public class IdpServiceResource {

    private IdpService idpService;
    public static final String SINGLE_SIGN_ON_REDIRECT_PATH = "redirect/singlesignonservice";
    public static final String SINGLE_SIGN_ON_POST_PATH = "post/singlesignonservice";
    public static final String SINGLE_LOGOUT_REDIRECT_PATH = "redirect/singlelogout";
    public static final String SINGLE_LOGOUT_POST_PATH = "post/singlelogout";

    @Inject
    public IdpServiceResource(IdpService idpService) {
        this.idpService = idpService;
    }

    @GET
    @Timed
    @Path("/metadata")
    @Produces(MediaType.APPLICATION_XML)
    public String getIdpMetadata(@QueryParam("entityId") String entityIdBase64Encoded) {
        try {
            if (Strings.isNullOrEmpty(entityIdBase64Encoded)) {
                log.debug("Get IDP metadata");
                return idpService.getMetaData();
            } else {
                return idpService.getMetadataForEntityIdAsString(entityIdBase64Encoded);
            }

        } catch (Exception e) {
            log.error("Exception in /saml/idp/metadata",e);
            throw new RuntimeException(e);
        }
    }


    @GET
    @Timed
    @Path("/singlesignonservice")
    public void singleSingleOnService(@Context SecurityContext securityContext, @Context HttpServletRequest request, @Context HttpServletResponse response , @QueryParam("serviceName") String serviceName) {
        try {
            idpService.validateSecurityContext(securityContext, request, response);
            InttraPrincipal loggedInUser = (InttraPrincipal) securityContext.getUserPrincipal();
            idpService.doSSOWithServiceName(request, response, loggedInUser, serviceName);
        } catch (Exception ex) {
            log.error("Exception in /saml/idp/singlesignonservice",ex);
            throw new RuntimeException(ex);
        }
    }

    @GET
    @Timed
    @Path(SINGLE_SIGN_ON_REDIRECT_PATH)
    public void singleSignOnServiceRedirect(@Context SecurityContext securityContext, @Context HttpServletRequest request, @Context HttpServletResponse response) {
        try {
            idpService.validateSecurityContext(securityContext, request, response);
            InttraPrincipal loggedInUser = (InttraPrincipal) securityContext.getUserPrincipal();
            idpService.doSSOWithAuthnRequest(request, response, loggedInUser);
        } catch (Exception ex) {
            log.error("Exception in /saml/idp/"+SINGLE_SIGN_ON_REDIRECT_PATH,ex);
            throw new RuntimeException(ex);
        }
    }

    @POST
    @Timed
    @Path(SINGLE_SIGN_ON_POST_PATH)
    public void singleSignOnServicePost(@Context SecurityContext securityContext, @Context HttpServletRequest request, @Context HttpServletResponse response) {
        try {
            idpService.validateSecurityContext(securityContext, request, response);
            InttraPrincipal loggedInUser = (InttraPrincipal) securityContext.getUserPrincipal();
            log.info("Inside IdpServiceResource.singleSignOnServicePost - InttraPrincipal: {}", loggedInUser.toString());
            idpService.doSSOWithAuthnRequest(request, response, loggedInUser);
        } catch (Exception ex) {
            log.error("Exception in /saml/idp/"+SINGLE_SIGN_ON_POST_PATH,ex);
            throw new RuntimeException(ex);
        }
    }


    @POST
    @Timed
    @Path(SINGLE_LOGOUT_POST_PATH)
    public void singleLogoutPost(@Context HttpServletRequest request, @Context HttpServletResponse response) {
        try {
            idpService.doSingleLogout(request, response);
        } catch (Exception ex) {
            log.error("Exception in /saml/idp/"+SINGLE_LOGOUT_POST_PATH,ex);
            throw new RuntimeException(ex);
        }
    }


    @GET
    @Timed
    @Path(SINGLE_LOGOUT_REDIRECT_PATH)
    public void singleLogoutRedirect(@Context HttpServletRequest request, @Context HttpServletResponse response) {
        try {
            idpService.doSingleLogout(request, response);
        } catch (Exception ex) {
            log.error("Exception in /saml/idp/"+SINGLE_LOGOUT_REDIRECT_PATH,ex);
            throw new RuntimeException(ex);
        }
    }

}
