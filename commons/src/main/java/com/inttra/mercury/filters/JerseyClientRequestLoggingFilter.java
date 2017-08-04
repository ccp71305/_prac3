package com.inttra.mercury.filters;

import com.inttra.mercury.log.JerseyClientRequestLogger;
import com.inttra.mercury.log.MercuryRequestConsoleLogAppender;
import java.io.IOException;
import javax.annotation.Priority;
import javax.ws.rs.client.ClientRequestContext;
import javax.ws.rs.client.ClientRequestFilter;
import javax.ws.rs.client.ClientResponseContext;
import javax.ws.rs.client.ClientResponseFilter;

/**
 * Logging filter for jersey rest client request and response data
 *
 */
@Priority(10000)
public class JerseyClientRequestLoggingFilter implements ClientRequestFilter, ClientResponseFilter {

    private static final JerseyClientRequestLogger JERSEY_CLIENT_LOGGER = new JerseyClientRequestLogger(new MercuryRequestConsoleLogAppender());

    @Override
    public void filter(ClientRequestContext clientRequestContext) throws IOException {
        JERSEY_CLIENT_LOGGER.logRequest(clientRequestContext);
    }

    @Override
    public void filter(ClientRequestContext clientRequestContext, ClientResponseContext clientResponseContext) throws IOException {
        JERSEY_CLIENT_LOGGER.logResponse(clientResponseContext);
    }
}
