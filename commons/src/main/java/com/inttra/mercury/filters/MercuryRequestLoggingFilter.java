package com.inttra.mercury.filters;

import com.google.common.base.Strings;
import com.inttra.mercury.log.ContainerLogger;
import com.inttra.mercury.log.MDC_TAG;
import com.inttra.mercury.resources.util.HttpHeaderEnum;
import lombok.extern.slf4j.Slf4j;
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
@Slf4j
public class MercuryRequestLoggingFilter implements ContainerRequestFilter, ContainerResponseFilter {
    private final String MDC_IDENTIFIER = MDC_TAG.ID.getValue();
    private final String xRequestIdHeaderAttribute = HttpHeaderEnum.X_REQUEST_ID.getAttribute();

    @Override
    public void filter(ContainerRequestContext containerRequestContext) throws IOException {
        String mdc_value = UUID.randomUUID().toString();
        if (!Strings.isNullOrEmpty(containerRequestContext.getHeaderString(xRequestIdHeaderAttribute))) {
            mdc_value = containerRequestContext.getHeaderString(xRequestIdHeaderAttribute);
        } else if (containerRequestContext.getSecurityContext() != null &&
                containerRequestContext.getSecurityContext().getUserPrincipal() != null) {
            mdc_value = containerRequestContext.getSecurityContext().getUserPrincipal().toString();
        }
        MDC.put(MDC_IDENTIFIER, mdc_value);

        if (Strings.isNullOrEmpty(containerRequestContext.getHeaderString(xRequestIdHeaderAttribute))) {
            containerRequestContext.getHeaders().add(xRequestIdHeaderAttribute, mdc_value);
        }
        log.info(ContainerLogger.getHost(containerRequestContext));

        if (log.isInfoEnabled()) {
            log.info(ContainerLogger.getSimpleRequestLogMessage(containerRequestContext));
        } else  if (log.isDebugEnabled()) {
            log.debug(ContainerLogger.getDetailedRequestLogMessage(containerRequestContext));
        }
     }

    @Override
    public void filter(ContainerRequestContext containerRequestContext,
                       ContainerResponseContext containerResponseContext) throws IOException {
        String xRequestIdHeader = containerRequestContext.getHeaderString(xRequestIdHeaderAttribute);
        String xRequestIdHeaderResponse = containerResponseContext.getHeaderString(xRequestIdHeaderAttribute);
        if (Strings.isNullOrEmpty(xRequestIdHeaderResponse )) {
            containerResponseContext.getHeaders().addFirst(xRequestIdHeaderAttribute, xRequestIdHeader);
        }
        if (log.isInfoEnabled()) {
            log.info(ContainerLogger.getSimpleResponseLogMessage(containerRequestContext, containerResponseContext));
        } else if (log.isDebugEnabled()) {
            log.debug(ContainerLogger.getDetailedResponseLogMessage(containerRequestContext, containerResponseContext));
        }
        MDC.remove(MDC_IDENTIFIER);
    }
}
