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
import java.time.Duration;
import java.time.Instant;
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
    private final String xRequestTime = HttpHeaderEnum.X_REQUEST_TIME.getAttribute();

    @Override
    public void filter(ContainerRequestContext containerRequestContext) throws IOException {
        containerRequestContext.setProperty(xRequestTime, Instant.now());
        String mdc_value = UUID.randomUUID().toString();
        if (!Strings.isNullOrEmpty(containerRequestContext.getHeaderString(xRequestIdHeaderAttribute))) {
            mdc_value = containerRequestContext.getHeaderString(xRequestIdHeaderAttribute);
        }
        MDC.put(MDC_IDENTIFIER, mdc_value);

        if (Strings.isNullOrEmpty(containerRequestContext.getHeaderString(xRequestIdHeaderAttribute))) {
            containerRequestContext.getHeaders().add(xRequestIdHeaderAttribute, mdc_value);
        }

        if (log.isInfoEnabled()) {
            log.info(ContainerLogger.getSimpleRequestLogMessage(containerRequestContext));
        } else  if (log.isDebugEnabled()) {
            log.debug(ContainerLogger.getDetailedRequestLogMessage(containerRequestContext));
        }
     }

    @Override
    public void filter(ContainerRequestContext containerRequestContext,
                       ContainerResponseContext containerResponseContext) throws IOException {
        Instant end = Instant.now();
        Instant start = getStartTime(containerRequestContext);
        double duration = getDuration(start,end);

        String xRequestIdHeader = containerRequestContext.getHeaderString(xRequestIdHeaderAttribute);
        String xRequestIdHeaderResponse = containerResponseContext.getHeaderString(xRequestIdHeaderAttribute);
        if (Strings.isNullOrEmpty(xRequestIdHeaderResponse )) {
            containerResponseContext.getHeaders().addFirst(xRequestIdHeaderAttribute, xRequestIdHeader);
        }

        String format = "{}\t{}\t{}\t{} ms";
        if (duration > 1000) {
            duration = duration / 1000.0;
            format = "{}\t{}\t{}\t{} s";
        }

        if (log.isInfoEnabled()) {
            log.info(format, ContainerLogger.getSimpleResponseLogMessage(containerRequestContext, containerResponseContext), start, end, duration);
        } else if (log.isDebugEnabled()) {
            log.debug(format, ContainerLogger.getDetailedResponseLogMessage(containerRequestContext, containerResponseContext), start, end, duration);
        }
        MDC.remove(MDC_IDENTIFIER);
        containerRequestContext.removeProperty(xRequestTime);
    }

    private Instant getStartTime(ContainerRequestContext containerRequestContext) {
        Object start = containerRequestContext.getProperty(xRequestTime);
        if (start != null) {
            return (Instant)start;
        }
        return null;
    }

    private double getDuration(Instant start, Instant end) {
        if (start != null) {
            return Duration.between(start,end).toMillis() / 1.0;
        }
        return 0.0;
    }
}
