package com.inttra.mercury.filters;

import com.inttra.mercury.log.ClientLogger;
import lombok.extern.slf4j.Slf4j;

import javax.annotation.Priority;
import javax.ws.rs.client.ClientRequestContext;
import javax.ws.rs.client.ClientRequestFilter;
import javax.ws.rs.client.ClientResponseContext;
import javax.ws.rs.client.ClientResponseFilter;
import javax.ws.rs.ext.Provider;
import java.io.IOException;

/**
 * Logging filter for jersey rest client request and response data
 *
 */
@Provider
@Priority(10000)
@Slf4j
public class JerseyClientRequestLoggingFilter implements ClientRequestFilter, ClientResponseFilter {

    @Override
    public void filter(ClientRequestContext clientRequestContext) throws IOException {
        log.info(ClientLogger.getHost(clientRequestContext));
        if (log.isInfoEnabled()) {
            log.info(ClientLogger.getSimpleRequestLogMessage(clientRequestContext));
        } else  if (log.isDebugEnabled()) {
            log.debug(ClientLogger.getDetailedRequestLogMessage(clientRequestContext));
        }
    }

    @Override
    public void filter(ClientRequestContext clientRequestContext,
            ClientResponseContext clientResponseContext) throws IOException {
        if (log.isInfoEnabled()) {
            log.info(ClientLogger.getSimpleResponseLogMessage(clientRequestContext, clientResponseContext));
        } else if (log.isDebugEnabled()) {
            log.debug(ClientLogger.getDetailedResponseLogMessage(clientRequestContext, clientResponseContext));
        }
    }
}
