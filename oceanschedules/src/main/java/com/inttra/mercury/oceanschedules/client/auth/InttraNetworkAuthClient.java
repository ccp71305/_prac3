package com.inttra.mercury.oceanschedules.client.auth;

import com.inttra.mercury.oceanschedules.client.NetworkClientInterface;
import com.inttra.mercury.oceanschedules.config.ServiceDiscoveryConfig;
import lombok.extern.slf4j.Slf4j;

import javax.inject.Inject;
import javax.inject.Named;
import javax.inject.Singleton;
import javax.ws.rs.client.Client;
import javax.ws.rs.client.Invocation;
import javax.ws.rs.client.WebTarget;
import java.util.Map;

@Singleton
@Slf4j
public class InttraNetworkAuthClient implements NetworkClientInterface {
    // copied from ResourceType.INTTRA_OAUTH
    private static final String CONFIG_NAME = "inttra-oauth";
    private static final int RETRY_LIMIT = 4;

    private final Client client;
    private final ServiceDiscoveryConfig serviceDiscoveryConfig;
    private final String url;
    private Token token;

    @Inject
    public InttraNetworkAuthClient(Client client, @Named(CONFIG_NAME) ServiceDiscoveryConfig serviceDiscoveryConfig) {
        this.client = client;
        this.token = null;
        this.serviceDiscoveryConfig = serviceDiscoveryConfig;
        this.url = getUrlFromServiceDiscoveryConfig(this.serviceDiscoveryConfig);
    }

    public Token getToken() {
        return token;
    }

    public synchronized boolean newToken() {
        // Guard against generating tokens for every thread making a newToken request.
        if (token == null || !token.isValid()) {

            Exception lastException = null;
            int retryCount = 1;
            while (retryCount <= RETRY_LIMIT) {
                try {
                    long start = System.currentTimeMillis();
                    WebTarget target = client.target(url);
                    Invocation.Builder request = target.request();
                    for (Map.Entry<String, String> header : serviceDiscoveryConfig.getHeaders().entrySet()) {
                        if (header.getKey() != null) {
                            request = request.header(header.getKey(), header.getValue());
                        }
                    }
                    token = request.get(Token.class);
                    log.debug("Get call: " + url + " in (ms): " + (System.currentTimeMillis() - start));
                    lastException = null;
                    break;
                } catch (Exception e) {
                    log.error("INTTRA Auth Token Refresh Failure Attempt #{} due to: {}", retryCount, e.getMessage());
                    lastException = e;
                }
                retryCount++;
            }
            if (lastException != null) {
                throw new RuntimeException(lastException);
            }
            return true;
        }
        return false;
    }
}

