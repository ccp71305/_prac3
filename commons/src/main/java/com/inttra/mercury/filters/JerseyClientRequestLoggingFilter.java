package com.inttra.mercury.filters;

import com.inttra.mercury.log.ClientLogger;
import com.inttra.mercury.log.MDC_TAG;
import lombok.extern.slf4j.Slf4j;
import org.apache.log4j.MDC;

import javax.annotation.Priority;
import javax.ws.rs.client.ClientRequestContext;
import javax.ws.rs.client.ClientRequestFilter;
import javax.ws.rs.client.ClientResponseContext;
import javax.ws.rs.client.ClientResponseFilter;
import javax.ws.rs.ext.Provider;
import java.io.IOException;
import java.util.UUID;

/**
 * Logging filter for jersey rest client request and response data
 *
 */
@Provider
@Priority(10000)
@Slf4j
public class JerseyClientRequestLoggingFilter implements ClientRequestFilter, ClientResponseFilter {
    private final static String MDC_IDENTIFIER = MDC_TAG.ID.getValue();

    @Override
    public void filter(ClientRequestContext clientRequestContext) throws IOException {
        // Add retry tag to trace individual retry calls
        String mdc_value = "__" + UUID.randomUUID().toString();
        Object mdc = MDC.get(MDC_IDENTIFIER);
        if (mdc != null) {
            mdc_value = mdc.toString() +  mdc_value;
        }
        MDC.put(MDC_IDENTIFIER, mdc_value);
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
        // Remove retry tag
        Object mdc = MDC.get(MDC_IDENTIFIER);
        if (mdc != null) {
            String mdc_value = mdc.toString();
            mdc_value = mdc_value.substring(0, mdc_value.indexOf("__"));
            MDC.put(MDC_IDENTIFIER, mdc_value);
        }

    }
}
