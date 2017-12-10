package com.inttra.mercury.filters;

import com.inttra.mercury.log.ClientLogger;
import com.inttra.mercury.resources.util.HttpHeaderEnum;
import lombok.extern.slf4j.Slf4j;

import javax.annotation.Priority;
import javax.ws.rs.client.ClientRequestContext;
import javax.ws.rs.client.ClientRequestFilter;
import javax.ws.rs.client.ClientResponseContext;
import javax.ws.rs.client.ClientResponseFilter;
import javax.ws.rs.ext.Provider;
import java.io.IOException;
import java.time.Duration;
import java.time.Instant;
import java.util.UUID;

/**
 * Logging filter for jersey rest client request and response data
 *
 */
@Provider
@Priority(10000)
@Slf4j
public class JerseyClientRequestLoggingFilter implements ClientRequestFilter, ClientResponseFilter {
    private final String xRequestServiceId = HttpHeaderEnum.X_REQUEST_SERVICE_ID.getAttribute();
    private final String xRequestServiceTime = HttpHeaderEnum.X_REQUEST_SERVICE_TIME.getAttribute();

    @Override
    public void filter(ClientRequestContext clientRequestContext) throws IOException {
        String serviceId = UUID.randomUUID().toString();
        clientRequestContext.setProperty(xRequestServiceId, serviceId);
        clientRequestContext.setProperty(xRequestServiceTime, Instant.now());
        if (log.isInfoEnabled()) {
            log.info("{}\t{}",serviceId,ClientLogger.getSimpleRequestLogMessage(clientRequestContext));
        } else  if (log.isDebugEnabled()) {
            log.debug("{}\t{}",serviceId,ClientLogger.getDetailedRequestLogMessage(clientRequestContext));
        }
    }

    @Override
    public void filter(ClientRequestContext clientRequestContext,
            ClientResponseContext clientResponseContext) throws IOException {
        Instant end = Instant.now();
        Instant start = getStartTime(clientRequestContext);
        double duration = getDuration(start,end);

        String serviceId = getServiceId(clientRequestContext);

        String format = "{}\t{}\t{}\t{}\t{} ms";
        if (duration > 1000) {
            duration = duration / 1000.0;
            format = format.replaceAll(" ms$", " s");
        }
        if (log.isInfoEnabled()) {
            log.info(format, serviceId, ClientLogger.getSimpleResponseLogMessage(clientRequestContext, clientResponseContext), start, end, duration);
        } else if (log.isDebugEnabled()) {
            log.debug(format, serviceId, ClientLogger.getDetailedResponseLogMessage(clientRequestContext, clientResponseContext), start, end, duration);
        }
        clientRequestContext.removeProperty(xRequestServiceId);
        clientRequestContext.removeProperty(xRequestServiceTime);
    }

    private Instant getStartTime(ClientRequestContext clientRequestContext) {
        Object start = clientRequestContext.getProperty(xRequestServiceTime);
        if (start != null) {
            return (Instant)start;
        }
        return null;
    }

    private String getServiceId(ClientRequestContext clientRequestContext) {
        Object id = clientRequestContext.getProperty(xRequestServiceId);
        if (id != null) {
            return (String)id;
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
