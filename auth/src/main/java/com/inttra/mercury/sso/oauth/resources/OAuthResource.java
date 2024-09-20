package com.inttra.mercury.sso.oauth.resources;

import com.codahale.metrics.annotation.Timed;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.sso.oauth.services.rp.RelyingPartyService;
import com.inttra.mercury.sso.oauth.services.rp.RelyingPartyServiceException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import lombok.extern.slf4j.Slf4j;

import java.io.IOException;

@Singleton
@Path("/sso/oauth2")
@Produces({MediaType.APPLICATION_JSON})
@Slf4j
public class OAuthResource {

    private RelyingPartyService relyingPartyService;

    @Inject
    public OAuthResource(RelyingPartyService relyingPartyService) {
        this.relyingPartyService = relyingPartyService;
    }


    @GET
    @Path("/oid")
    @Timed
    public void getUserSession(@Context HttpServletRequest httpServletRequest, @Context HttpServletResponse httpServletResponse) throws IOException {
        try {
            relyingPartyService.processAuthorizationResponse(httpServletRequest, httpServletResponse);
        }
        catch (RelyingPartyServiceException ex) {
            relyingPartyService.handleRelyingPartyServiceException(httpServletResponse, ex);
        }
    }
}
