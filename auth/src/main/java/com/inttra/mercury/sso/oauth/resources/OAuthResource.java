package com.inttra.mercury.sso.oauth.resources;

import com.codahale.metrics.annotation.Timed;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.sso.oauth.services.rp.RelyingPartyService;
import com.inttra.mercury.sso.oauth.services.rp.RelyingPartyServiceException;
import lombok.extern.slf4j.Slf4j;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.ws.rs.GET;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.MediaType;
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
