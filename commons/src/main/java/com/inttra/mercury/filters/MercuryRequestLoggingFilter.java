package com.inttra.mercury.filters;

import com.google.common.base.Strings;
import com.inttra.mercury.log.MercuryServiceRequestLogger;
import com.inttra.mercury.resources.util.HttpHeaderEnum;
import org.slf4j.MDC;

import javax.annotation.Priority;
import javax.ws.rs.container.ContainerRequestContext;
import javax.ws.rs.container.ContainerRequestFilter;
import javax.ws.rs.container.ContainerResponseContext;
import javax.ws.rs.container.ContainerResponseFilter;
import javax.ws.rs.container.PreMatching;
import javax.ws.rs.ext.Provider;
import java.io.IOException;
import java.util.UUID;

/**
 * Logging filter for mercury service request and response data
 *
 */
@Provider
@PreMatching
@Priority(1)
public class MercuryRequestLoggingFilter implements ContainerRequestFilter, ContainerResponseFilter {
    private final String MDC_IDENTIFIER = "ID";
    private final String xRequestIdHeaderAttribute = HttpHeaderEnum.X_REQUEST_ID.getAttribute();
    private static final MercuryServiceRequestLogger REQUEST_LOGGER =
            new MercuryServiceRequestLogger();

    @Override
    public void filter(ContainerRequestContext containerRequestContext) throws IOException {
        String mdc_value = UUID.randomUUID().toString();
        if (!Strings.isNullOrEmpty(containerRequestContext.getHeaderString(xRequestIdHeaderAttribute))) {
            mdc_value = containerRequestContext.getHeaderString(xRequestIdHeaderAttribute);
        } else if (containerRequestContext.getSecurityContext() != null) {
            if (containerRequestContext.getSecurityContext().getUserPrincipal() != null) {
                mdc_value = containerRequestContext.getSecurityContext().getUserPrincipal().toString();
            }
        }
        MDC.put(MDC_IDENTIFIER,mdc_value);

        String xRequestIdHeader = containerRequestContext.getHeaderString(xRequestIdHeaderAttribute);
        if (xRequestIdHeader == null) {
            xRequestIdHeader = UUID.randomUUID().toString();
            containerRequestContext.getHeaders().add(xRequestIdHeaderAttribute, xRequestIdHeader);
        }
        REQUEST_LOGGER.logRequest(containerRequestContext);
    }

    @Override
    public void filter(ContainerRequestContext containerRequestContext,
            ContainerResponseContext containerResponseContext) throws IOException {
        String xRequestIdHeader = containerRequestContext.getHeaderString(xRequestIdHeaderAttribute);
        String xRequestIdHeaderResponse = containerResponseContext.getHeaderString(xRequestIdHeaderAttribute);
        if (Strings.isNullOrEmpty(xRequestIdHeaderResponse )) {
            containerResponseContext.getHeaders().addFirst(xRequestIdHeaderAttribute,xRequestIdHeader);
        }
        REQUEST_LOGGER.logResponse(containerResponseContext);
        MDC.remove(MDC_IDENTIFIER);
    }
}
