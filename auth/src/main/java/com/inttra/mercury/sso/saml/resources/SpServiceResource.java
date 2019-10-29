package com.inttra.mercury.sso.saml.resources;

import com.codahale.metrics.annotation.Timed;
import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.sso.saml.services.sp.SpService;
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

@Singleton
@Path("/saml/sp")
@Produces({
        MediaType.TEXT_HTML,
        MediaType.APPLICATION_XML
})
@Slf4j
public class SpServiceResource {

    private SpService spService;
    public static final String ASSERTION_CONSUMER_SERVICE_POST_PATH = "/post/assertionconsumerservice";
    public static final String SINGLE_LOGOUT_REDIRECT_PATH = "/redirect/singlelogout";
    public static final String SINGLE_LOGOUT_POST_PATH = "/post/singlelogout";
    private static final String METADATA_PATH = "/metadata";
    private static final String SEND_AUTHENTICATION_REQUEST = "/sendauthnrequest";
    private static final String PROCESS_RESPONSE_POST = "/post/processresponse";
    private static final String PROCESS_RESPONSE_REDIRECT = "/redirect/processresponse";


    @Inject
    public SpServiceResource(SpService spService) {
        this.spService = spService;
    }


    /**
     * Get SP Metadata
     * @return Xml Metadata
     */
    @GET
    @Timed
    @Path(METADATA_PATH)
    @Produces(MediaType.APPLICATION_XML)
    public String getSpMetadata(@QueryParam("entityId") String entityIdBase64Encoded) {
        try {
            if (Strings.isNullOrEmpty(entityIdBase64Encoded)) {
                log.debug("Get SP metadata");
                return spService.getMetaData();
            } else {
                return spService.getMetadataForEntityIdAsString(entityIdBase64Encoded);
            }
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Get request to send Saml AuthnRequest.
     * @param request HttpServletRequest
     * @param response HttpServletResponse
     * @param referrerUrlBase64Encoded referer url in base64 encoded format
     * @param destinationUrlBase64Encoded destination url in base64 encoded format
     */
    @GET
    @Timed
    @Path(SEND_AUTHENTICATION_REQUEST)
    public void sendAuthNRequest(@Context HttpServletRequest request,
                                 @Context HttpServletResponse response,
                                 @QueryParam("referer") String referrerUrlBase64Encoded,
                                 @QueryParam("destinationUrl") String destinationUrlBase64Encoded) {
        try {
            log.debug("Post AuthNRequest");
            spService.sendAuthNRequest(response, referrerUrlBase64Encoded, destinationUrlBase64Encoded);
        } catch (Exception ex) {
            throw new RuntimeException(ex);
        }
    }


    /**
     * Process Response (for AuthNRequest).
     * @param request HttpServletRequest
     * @param response HttpServletResponse
     */
    @POST
    @Timed
    @Path(PROCESS_RESPONSE_POST)
    public void processResponsePost(@Context HttpServletRequest request, @Context HttpServletResponse response) {
        try {
            log.debug("Process Response - Post");
            spService.processResponseMessage(request, response);
        } catch (Exception ex) {
            throw new RuntimeException(ex);
        }
    }

    /**
     * Process Response (for AuthNRequest).
     * @param request HttpServletRequest
     * @param response HttpServletResponse
     */
    @GET
    @Timed
    @Path(PROCESS_RESPONSE_REDIRECT)
    public void processResponseRedirect(@Context HttpServletRequest request, @Context HttpServletResponse response) {
        try {
            log.debug("Process Response - Redirect");
            spService.processResponseMessage(request, response);
        } catch (Exception ex) {
            throw new RuntimeException(ex);
        }
    }

    /**
     * Single LogOut using POST bindings
     * @param request HttpServletRequest
     * @param response HttpServletResponse
     */
    @POST
    @Timed
    @Path(SINGLE_LOGOUT_POST_PATH)
    public void singleLogoutPost(@Context HttpServletRequest request, @Context HttpServletResponse response) {
        try {
            spService.doSingleLogout(request, response);
        } catch (Exception ex) {
            throw new RuntimeException(ex);
        }
    }

    /**
     * Single LogOut using REDIRECT bindings
     * @param request HttpServletRequest
     * @param response HttpServletResponse
     */
    @GET
    @Timed
    @Path(SINGLE_LOGOUT_REDIRECT_PATH)
    public void singleLogoutRedirect(@Context HttpServletRequest request, @Context HttpServletResponse response) {
        try {
            spService.doSingleLogout(request, response);
        } catch (Exception ex) {
            throw new RuntimeException(ex);
        }
    }


}
