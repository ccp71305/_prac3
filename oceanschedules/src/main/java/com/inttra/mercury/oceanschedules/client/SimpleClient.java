package com.inttra.mercury.oceanschedules.client;

import com.google.inject.Inject;
import com.inttra.mercury.oceanschedules.exception.CommonClientException;
import lombok.extern.slf4j.Slf4j;

import jakarta.ws.rs.ServerErrorException;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.client.Client;
import jakarta.ws.rs.client.Invocation;
import jakarta.ws.rs.client.WebTarget;
import jakarta.ws.rs.core.MultivaluedMap;
import java.util.function.Function;

/**
 * Makes POST and GET API calls to Network Services (INTTRA APIs on AWS platform)
 * Handles failures with access tokens (refresh when necessary)
 * Retries
 */
@Slf4j
public class SimpleClient extends CommonClient {

    @Inject
    public SimpleClient(Client client) {
        super(client);
    }

    @Override
    protected <T> T handleRequestAndResponse(final WebTarget webTarget,
                                             final String method,
                                             final int retries,
                                             final MultivaluedMap<String, Object> headers,
                                             final Function<Invocation.Builder, T> function,
                                             final long startTime) {
        Exception lastException = null;
        for (int i = 0; i < retries; i++) {
            final Invocation.Builder request = prepareRequest(webTarget, headers);
            try {
                return function.apply(request);
            } catch (ServerErrorException wae) {
                lastException = wae;
                log.warn(RETRY_ERROR_MESSAGE, wae.getClass().getName(), method, webTarget.getUri().toString(), wae.getMessage(), wae.getResponse().getEntity());
            } catch (WebApplicationException wae) {
                log.error(API_ERROR_MESSAGE, wae.getClass().getName(), method, webTarget.getUri().toString(), wae.getMessage(), wae.getResponse());
                return null;
            } catch (Exception wae) {
                log.error(CRITICAL_ERROR_MESSAGE, wae.getClass().getName(), method, webTarget.getUri().toString(), wae.getMessage());
                throw wae;
            }
        }
        throw new CommonClientException(String.format("Error calling %s after %s retries.", webTarget.getUri().toString(), retries), lastException);
    }
}

