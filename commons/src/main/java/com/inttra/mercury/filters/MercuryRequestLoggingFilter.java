package com.inttra.mercury.filters;

import com.inttra.mercury.log.MercuryHttpRequestLogAppender;
import java.io.IOException;
import javax.ws.rs.container.ContainerRequestContext;
import javax.ws.rs.container.ContainerRequestFilter;
import javax.ws.rs.container.ContainerResponseContext;
import javax.ws.rs.container.ContainerResponseFilter;
import lombok.extern.slf4j.Slf4j;

/**
 * Logging filter for request and response data
 *
 */
@Slf4j
public class MercuryRequestLoggingFilter implements ContainerRequestFilter, ContainerResponseFilter {

    @Override
    public void filter(ContainerRequestContext containerRequestContext) throws IOException {
        logRequest(containerRequestContext);
    }

    @Override
    public void filter(ContainerRequestContext containerRequestContext, ContainerResponseContext containerResponseContext) throws IOException {
        logResponse(containerResponseContext);
    }

    public void logRequest(ContainerRequestContext containerRequestContext) {
        StringBuilder buffer = new StringBuilder(256);
        buffer.setLength(0);
        buffer.append("\n");
        MercuryHttpRequestLogAppender.extractRequestAttributesToBuffer(containerRequestContext, buffer);
        MercuryHttpRequestLogAppender.extractRequestHeadersToBuffer(containerRequestContext.getHeaders(), buffer);
        try {
            MercuryHttpRequestLogAppender.extractRequestPayloadToBuffer(containerRequestContext.getEntityStream(), buffer);
        } catch (IOException ex) {
            MercuryHttpRequestLogAppender.appendToBuffer(buffer, "Error logging request payload -> " + ex);
        }
        log.debug(buffer.toString());
    }

    public void logResponse(ContainerResponseContext containerResponseContext) {
        StringBuilder buffer = new StringBuilder(256);
        buffer.setLength(0);
        buffer.append("\n");
        MercuryHttpRequestLogAppender.extractResponseAttributesToBuffer(containerResponseContext, buffer);
        MercuryHttpRequestLogAppender.extractResponseHeadersToBuffer(containerResponseContext.getHeaders(), buffer);
        MercuryHttpRequestLogAppender.extractResponsePayloadToBuffer(containerResponseContext.getEntity(), buffer);
        log.debug(buffer.toString());
    }
}
