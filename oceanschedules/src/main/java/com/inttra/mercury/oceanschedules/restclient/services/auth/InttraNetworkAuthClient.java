package com.inttra.mercury.oceanschedules.restclient.services.auth;

import com.google.common.base.Strings;
import com.inttra.mercury.oceanschedules.config.OceanSchedulesConfig;
import com.inttra.mercury.oceanschedules.config.ServiceDiscoveryConfig;
import com.inttra.mercury.oceanschedules.util.ResourceType;
import lombok.extern.slf4j.Slf4j;

import javax.inject.Inject;
import javax.inject.Singleton;
import javax.ws.rs.client.Client;
import javax.ws.rs.client.Invocation;
import javax.ws.rs.client.WebTarget;
import java.util.Map;

@Singleton
@Slf4j
public class InttraNetworkAuthClient {
    private static final String INTTRA_OAUTH = ResourceType.INTTRA_OAUTH.getType();
    private static final int RETRY_LIMIT = 4;

    private final Client client;
    private ServiceDiscoveryConfig inttraAuthConfig;
    private String url;
    private Token token;

    @Inject
    public InttraNetworkAuthClient(Client client, OceanSchedulesConfig oceanSchedulesConfig) {
        this.client = client;
        this.token = null;
        this.url = null;
        this.inttraAuthConfig = null;
        oceanSchedulesConfig.getServiceDiscovery()
            .getInttraResources().stream()
            .filter((ServiceDiscoveryConfig serviceConfig) -> INTTRA_OAUTH.equals(serviceConfig.getType()))
            .forEach((ServiceDiscoveryConfig serviceConfig) -> {
                inttraAuthConfig = serviceConfig;
                if (!Strings.isNullOrEmpty(serviceConfig.getProtocol()) &&
                        !Strings.isNullOrEmpty(serviceConfig.getDomain()) &&
                        !Strings.isNullOrEmpty(serviceConfig.getBaseUri()))
                    url = serviceConfig.getProtocol() + "://" + serviceConfig.getDomain();
                if (!Strings.isNullOrEmpty(serviceConfig.getPort())) {
                    url = url + ":" + serviceConfig.getPort();
                }
                url = url + serviceConfig.getBaseUri();
                if (!Strings.isNullOrEmpty(serviceConfig.getPath())) {
                    url = url + serviceConfig.getPath();
                }
            });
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
                    for (Map.Entry<String, String> header : inttraAuthConfig.getHeaders().entrySet()) {
                        if (header.getKey() != null) {
                            request = request.header(header.getKey(), header.getValue());
                        }
                    }
                    token = request.get(Token.class);
                    log.debug("Get call: " + url + " in (ms): " + (System.currentTimeMillis() - start));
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
