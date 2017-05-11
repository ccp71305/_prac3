package com.inttra.mercury.oceanschedules.controller;

import java.io.IOException;
import javax.annotation.Priority;
import javax.servlet.http.HttpServletRequest;
import javax.ws.rs.container.ContainerRequestContext;
import javax.ws.rs.container.ContainerRequestFilter;
import javax.ws.rs.container.PreMatching;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.Response;

/**
 * This filter verifies whether a request is made on the correct http or https
 * protocol
 *
 */
@PreMatching
@Priority(5)
public class PreMatchingSSLFilter implements ContainerRequestFilter {

    private final boolean SSL_ENABLED = false;

    @Context
    private HttpServletRequest httpServletRequest;

    @Override
    public void filter(ContainerRequestContext crc) throws IOException {
        if (!checkSSLEnforcement()) {
            crc.abortWith(Response.status(Response.Status.FORBIDDEN).build());
        }
    }

    private boolean checkSSLEnforcement() {
        if (SSL_ENABLED) {
            return httpServletRequest.isSecure();
        } else {
            return !httpServletRequest.isSecure();
        }
    }

}
