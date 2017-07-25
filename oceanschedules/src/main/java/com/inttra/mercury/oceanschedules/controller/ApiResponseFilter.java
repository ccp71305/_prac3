package com.inttra.mercury.oceanschedules.controller;

import com.inttra.mercury.resources.util.HttpHeaderEnum;
import java.io.IOException;
import javax.annotation.Priority;
import javax.ws.rs.container.ContainerRequestContext;
import javax.ws.rs.container.ContainerResponseContext;
import javax.ws.rs.container.ContainerResponseFilter;

/**
 * This filter manages browser pre-flight requests, cross-origin requests and
 * cache-control
 *
 */
@Priority(15)
public class ApiResponseFilter implements ContainerResponseFilter {

    @Override
    public void filter(ContainerRequestContext requestContext, ContainerResponseContext responseContext) throws IOException {
        if (requestContext.getMethod().equals(AccessControlAllowables.PREFLIGHT_REQUEST_METHOD.getAllowable())) {
            String originHeader = requestContext.getHeaderString(HttpHeaderEnum.ORIGIN.getAttribute());
            if (isOriginAllowed(originHeader)) {
                responseContext.getHeaders().add(AccessControlAllowables.ALLOW_ORIGIN.getAllowable(), originHeader);
                responseContext.getHeaders().add(AccessControlAllowables.ALLOW_HEADERS.getAllowable(), AccessControlAllowables.ALLOW_HEADERS_VALUE.getAllowable());
                responseContext.getHeaders().add(AccessControlAllowables.ALLOW_CREDENTIALS.getAllowable(), AccessControlAllowables.ALLOW_CREDENTIALS_VALUE.getAllowable());
                responseContext.getHeaders().add(AccessControlAllowables.ALLOW_METHODS.getAllowable(), AccessControlAllowables.ALLOW_METHODS_VALUE.getAllowable());
            }
        }
    }

    private boolean isOriginAllowed(String originHeader) {
        return true;
    }

}
