package com.inttra.mercury.filters;

import com.inttra.mercury.log.MercuryRequestConsoleLogAppender;
import com.inttra.mercury.log.MercuryServiceRequestLogger;
import java.io.IOException;
import javax.annotation.Priority;
import javax.ws.rs.container.ContainerRequestContext;
import javax.ws.rs.container.ContainerRequestFilter;
import javax.ws.rs.container.ContainerResponseContext;
import javax.ws.rs.container.ContainerResponseFilter;

/**
 * Logging filter for mercury service request and response data
 *
 */
@Priority(0)
public class MercuryRequestLoggingFilter implements ContainerRequestFilter, ContainerResponseFilter {

    private static final MercuryServiceRequestLogger REQUEST_LOGGER = new MercuryServiceRequestLogger(new MercuryRequestConsoleLogAppender());

    @Override
    public void filter(ContainerRequestContext containerRequestContext) throws IOException {
        REQUEST_LOGGER.logRequest(containerRequestContext);
    }

    @Override
    public void filter(ContainerRequestContext containerRequestContext, ContainerResponseContext containerResponseContext) throws IOException {
        REQUEST_LOGGER.logResponse(containerResponseContext);
    }
}
