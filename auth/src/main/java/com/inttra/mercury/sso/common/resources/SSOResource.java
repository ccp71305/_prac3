package com.inttra.mercury.sso.common.resources;

import com.codahale.metrics.annotation.Timed;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.sso.common.services.SSOService;
import lombok.extern.slf4j.Slf4j;

import javax.servlet.http.HttpServletResponse;
import javax.ws.rs.GET;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.QueryParam;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.MediaType;

@Singleton
@Path("/sso")
@Produces({
        MediaType.TEXT_HTML,
        MediaType.APPLICATION_XML
})
@Slf4j
public class SSOResource {
    private SSOService ssoService;

    @Inject
    public SSOResource(SSOService ssoService) {
        this.ssoService = ssoService;
    }


    @GET
    @Timed
    @Path("/getmappedurl")
    public String getMappedUrl(@QueryParam("destinationParams") String destinationParamsBas64Encoded) {
        return ssoService.getMappedUrl(destinationParamsBas64Encoded);
    }

    @GET
    @Timed
    @Path("/getusersession")
    public void getUserSession(@Context HttpServletResponse httpServletResponse,
                                 @QueryParam("refererHost") String refererHostBase64Encoded,
                                 @QueryParam("destinationParams") String destinationParamsBase64Encoded) {
        ssoService.getUserSession(httpServletResponse, refererHostBase64Encoded, destinationParamsBase64Encoded);
    }
}
