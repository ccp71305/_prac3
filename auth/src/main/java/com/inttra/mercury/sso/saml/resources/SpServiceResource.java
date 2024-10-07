package com.inttra.mercury.sso.saml.resources;

import com.codahale.metrics.annotation.Timed;
import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.sso.saml.services.sp.SpService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import lombok.extern.slf4j.Slf4j;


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
            log.error("Error during metadata", e);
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
            log.info("SpServiceResource:sendAuthNRequest referrerUrlBase64Encoded {} destinationUrlBase64Encoded {}",referrerUrlBase64Encoded,destinationUrlBase64Encoded);
            spService.sendAuthNRequest(response, referrerUrlBase64Encoded, destinationUrlBase64Encoded);
        } catch (Exception ex) {
            log.error("Error while sending authentication request:", ex);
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
    @Path(ASSERTION_CONSUMER_SERVICE_POST_PATH)
    public void processResponsePost(@Context HttpServletRequest request, @Context HttpServletResponse response) {
        try {
            log.debug("Process Response - Post");
            spService.processResponseMessage(request, response);
        } catch (Exception ex) {
            log.error("Error during processing response:", ex);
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
            log.error("Error during singlelogout post:", ex);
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
            log.error("Error during singlelogout redirect:", ex);
            throw new RuntimeException(ex);
        }
    }


}
