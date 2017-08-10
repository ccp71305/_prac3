package com.inttra.mercury.filters;

import com.inttra.mercury.log.MercuryRequestConsoleLogAppender;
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
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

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
            new MercuryServiceRequestLogger(new MercuryRequestConsoleLogAppender());
    private final Logger rootLogger = (Logger) LoggerFactory.getLogger(Logger.ROOT_LOGGER_NAME);

    @Context
    private HttpServletRequest httpServletRequest;

    @Override
    public void filter(ContainerRequestContext containerRequestContext) throws IOException {
        String xRequestIdHeader = httpServletRequest.getHeader(xRequestIdHeaderAttribute);
        MultivaluedMap<String, String> headers = containerRequestContext.getHeaders();
        if (xRequestIdHeader != null) {
            headers.add(xRequestIdHeaderAttribute,
                    xRequestIdHeader);
        } else {
            headers.add(xRequestIdHeaderAttribute,
                    UUID.randomUUID().toString());
        }
        if (rootLogger.isDebugEnabled()) {
            REQUEST_LOGGER.logRequest(containerRequestContext);
        }
    }

    @Override
    public void filter(ContainerRequestContext containerRequestContext,
            ContainerResponseContext containerResponseContext) throws IOException {
        if (rootLogger.isDebugEnabled()) {
            REQUEST_LOGGER.logResponse(containerResponseContext);
        }
    }
}
