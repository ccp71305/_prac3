package com.inttra.mercury.filters;

import com.inttra.mercury.log.MercuryServiceRequestLogger;
import com.inttra.mercury.resources.util.HttpHeaderEnum;
import java.io.IOException;
import java.util.UUID;
import javax.annotation.Priority;
import javax.servlet.http.HttpServletRequest;
import javax.ws.rs.container.ContainerRequestContext;
import javax.ws.rs.container.ContainerRequestFilter;
import javax.ws.rs.container.ContainerResponseContext;
import javax.ws.rs.container.ContainerResponseFilter;
import javax.ws.rs.container.PreMatching;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.MultivaluedMap;
import javax.ws.rs.ext.Provider;

/**
 * Logging filter for mercury service request and response data
 *
 */
@Provider
@PreMatching
@Priority(1)
public class MercuryRequestLoggingFilter implements ContainerRequestFilter, ContainerResponseFilter {

    private final String xRequestIdHeaderAttribute = HttpHeaderEnum.X_REQUEST_ID.getAttribute();
    private static final MercuryServiceRequestLogger REQUEST_LOGGER =
            new MercuryServiceRequestLogger();

    @Context
    private HttpServletRequest httpServletRequest;

    @Override
    public void filter(ContainerRequestContext containerRequestContext) throws IOException {
        String xRequestIdHeader = null;
        if (httpServletRequest != null) {
            xRequestIdHeader = httpServletRequest.getHeader(xRequestIdHeaderAttribute);
        }
        if (xRequestIdHeader == null) {
            httpServletRequest.setAttribute(xRequestIdHeaderAttribute, UUID.randomUUID().toString());
        } else {
            httpServletRequest.setAttribute(xRequestIdHeaderAttribute, xRequestIdHeader);
        }
        REQUEST_LOGGER.logRequest(containerRequestContext);
    }

    @Override
    public void filter(ContainerRequestContext containerRequestContext,
            ContainerResponseContext containerResponseContext) throws IOException {
        MultivaluedMap<String, Object> headers = containerResponseContext.getHeaders();
        headers.add(xRequestIdHeaderAttribute, httpServletRequest.getAttribute(
                xRequestIdHeaderAttribute));
        REQUEST_LOGGER.logResponse(containerResponseContext);
    }
}
