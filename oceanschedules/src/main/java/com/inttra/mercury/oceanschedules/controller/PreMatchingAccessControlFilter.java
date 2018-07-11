package com.inttra.mercury.oceanschedules.controller;

import com.inttra.mercury.oceanschedules.security.ClientJsonWebTokenRTO;
import com.inttra.mercury.oceanschedules.security.UserJsonWebTokenRTO;
import com.inttra.mercury.oceanschedules.util.RequestContextProperty;
import java.io.IOException;
import javax.annotation.Priority;
import javax.ws.rs.container.ContainerRequestContext;
import javax.ws.rs.container.ContainerRequestFilter;
import javax.ws.rs.container.PreMatching;
import javax.ws.rs.core.Response;
import lombok.extern.slf4j.Slf4j;

/**
 * This filter determines whether a request is allowed to an api depending on a
 * requester's access privileges
 *
 */
@PreMatching
@Priority(15)
@Slf4j
public class PreMatchingAccessControlFilter implements ContainerRequestFilter {

    public static enum Resources {

        SCHEDULE_RESOURCE("schedule", true, true),
        SWAGGER_API_DOCS("inttra/mercury/apidocs", false, false);

        private final String uri;
        private final boolean appSecure;
        private final boolean userSecure;

        private Resources(String uri, boolean appSecure, boolean userSecure) {
            this.uri = uri;
            this.appSecure = appSecure;
            this.userSecure = userSecure;
        }

        public String getUri() {
            return uri;
        }

        public boolean isAppSecure() {
            return appSecure;
        }

        public boolean isUserSecure() {
            return userSecure;
        }
    }

    @Override
    public void filter(ContainerRequestContext requestContext) throws IOException {

        ClientJsonWebTokenRTO clientJwt = (ClientJsonWebTokenRTO) requestContext.getProperty(RequestContextProperty.CLIENT_JWT.getProperty());
        UserJsonWebTokenRTO userJwt = (UserJsonWebTokenRTO) requestContext.getProperty(RequestContextProperty.USER_JWT.getProperty());
        log.debug("PreMatchingAccessControlFilter -> uri request -> {0}", requestContext.getUriInfo().getPath());
        String requestUri = requestContext.getUriInfo().getPath();

        if (Resources.SCHEDULE_RESOURCE.getUri().equals(requestUri)) {
            if (Resources.SCHEDULE_RESOURCE.isAppSecure() && clientJwt == null) {
                requestContext.abortWith(Response.status(Response.Status.FORBIDDEN).build());
            }
            if (Resources.SCHEDULE_RESOURCE.isUserSecure() && userJwt == null) {
                requestContext.abortWith(Response.status(Response.Status.UNAUTHORIZED).build());
            }
            //allow method invocation
            if (null != clientJwt) {
                log.debug("PreMatchingAccessControlFilter -> client jwt -> {0}", clientJwt.toString());
            }
            if (null != userJwt) {
                log.debug("PreMatchingAccessControlFilter -> user jwt -> {0}", userJwt.toString());
            }
        } else if (Resources.SWAGGER_API_DOCS.getUri().equals(requestUri)) {
            //allow open api
        } else {
            requestContext.abortWith(Response.status(Response.Status.NOT_FOUND).build());
        }
    }

}
