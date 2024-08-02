package com.inttra.mercury.rates.networkservices;

import com.google.inject.Inject;
import com.inttra.mercury.auth.model.Token;
import com.inttra.mercury.rates.networkservices.auth.AuthClient;
import lombok.extern.slf4j.Slf4j;

import jakarta.ws.rs.NotAuthorizedException;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.ServerErrorException;
import jakarta.ws.rs.WebApplicationException;;
import jakarta.ws.rs.client.Client;
import jakarta.ws.rs.client.Invocation;
import jakarta.ws.rs.client.WebTarget;
import jakarta.ws.rs.core.GenericType;
import jakarta.ws.rs.core.MultivaluedMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

import static jakarta.ws.rs.core.MediaType.APPLICATION_JSON;

@Slf4j
public class NetworkClient {
    private static final int RETRY_LIMIT = 2;
    private final Client client;
    private final AuthClient authClient;

    @Inject
    public NetworkClient(Client client, AuthClient authClient) {
        this.client = client;
        this.authClient = authClient;
    }

    public <T, P> T get(final String url, final MultivaluedMap<String, P> params, final GenericType<T> response) {
        return get(url, params, (request) -> request.get(response));
    }

    private <T, P> T get(final String url,
                         final MultivaluedMap<String, P> params,
                         final Function<Invocation.Builder, T> function) {
        final WebTarget webTarget = createWebTargetWithParameters(url, params);
        Exception lastException = null;
        for (int i = 0; i < RETRY_LIMIT; i++) {
            final Invocation.Builder request = createRequest(webTarget);
            try {
                return function.apply(request);
            } catch (NotAuthorizedException | ServerErrorException | NotFoundException wae) {
                log.warn("Retryable error making a GET request to service: {} with error: {}, response: {}, Attempt # {}", webTarget.getUri().toString(), wae.getMessage(), wae.getResponse().getEntity(), i+1);
                lastException = wae;
            } catch (WebApplicationException wae) {
                log.error("Failed making a GET request to service: {} with error: {}, response: {}", webTarget.getUri().toString(), wae.getMessage(), wae.getResponse().getEntity());
                return null;
            } catch (Exception e) {
                log.error("Critical error making a GET request to service: {} with error: {}", webTarget.getUri().toString(), e.getMessage());
                throw e;
            }
        }
        throw new WebApplicationException(String.format("Error calling %s after %s retries.", webTarget.getUri().toString(), RETRY_LIMIT), lastException);
    }

    private <P> WebTarget createWebTargetWithParameters(final String url, final MultivaluedMap<String, P> params) {
        WebTarget target = client.target(url);
        if (params != null) {
            for (Map.Entry<String, List<P>> entry : params.entrySet()) {
                if (entry.getKey() != null && entry.getValue() != null && entry.getValue().size() > 0) {
                    for (P value : entry.getValue()) {
                        target = target.queryParam(entry.getKey(), value);
                    }
                }
            }
        }
        return target;
    }

    private Invocation.Builder createRequest(final WebTarget webTarget) {
        Token token = authClient.getToken();
        return webTarget
                .request()
                .header("Authorization", token.getTokenType() + " " + token.getAccessToken())
                .accept(APPLICATION_JSON);
    }

}
