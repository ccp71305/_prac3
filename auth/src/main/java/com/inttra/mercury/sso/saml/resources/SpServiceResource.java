package com.inttra.mercury.sso.saml.resources;

import com.codahale.metrics.annotation.Timed;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.sso.saml.services.sp.SpService;
import lombok.extern.slf4j.Slf4j;

import javax.ws.rs.GET;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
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

    public static final String ASSERTION_CONSUMER_SERVICE_POST_PATH = "post/assertionconsumerservice";
    public static final String SINGLE_LOGOUT_REDIRECT_PATH = "redirect/singlelogout";
    public static final String SINGLE_LOGOUT_POST_PATH = "post/singlelogout";


    @Inject
    public SpServiceResource(SpService spService) {
        this.spService = spService;
    }


    @GET
    @Timed
    @Path("/metadata")
    @Produces(MediaType.APPLICATION_XML)
    public String getIdpMetadata() {
        try {
            log.debug("Get SP metadata");
            return spService.getMetaData();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }


}
