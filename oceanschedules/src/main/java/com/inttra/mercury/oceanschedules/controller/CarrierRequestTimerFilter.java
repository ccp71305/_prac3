package com.inttra.mercury.oceanschedules.controller;

import com.inttra.mercury.oceanschedules.config.ServiceDiscoveryConfig;
import com.inttra.mercury.resources.util.HttpHeaderEnum;
import java.io.IOException;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;
import javax.annotation.Priority;
import javax.ws.rs.client.ClientRequestContext;
import javax.ws.rs.client.ClientRequestFilter;
import javax.ws.rs.client.ClientResponseContext;
import javax.ws.rs.client.ClientResponseFilter;
import javax.ws.rs.ext.Provider;
import lombok.extern.slf4j.Slf4j;

/**
 * rest client request timer for api subscribed carriers
 *
 */
@Slf4j
@Provider
@Priority(9000)
public class CarrierRequestTimerFilter implements ClientRequestFilter, ClientResponseFilter {

    private final static String RESPONSE_LOG_FORMAT = "duration: {} ms";
    private final String xRequestServiceId = HttpHeaderEnum.X_REQUEST_SERVICE_ID.getAttribute();
    private static final String REQUEST_START_TIME = "REQUEST_START_TIME";
    private Set<String> subscribedCarrierUris;

    @Override
    public void filter(ClientRequestContext clientRequestContext) throws IOException {
        String serviceId = UUID.randomUUID().toString();
        clientRequestContext.setProperty(xRequestServiceId, serviceId);
        if (subscribedCarrierUris.contains(clientRequestContext.getUri().getHost())) {
            clientRequestContext.setProperty(REQUEST_START_TIME, System.currentTimeMillis());
        }
    }

    @Override
    public void filter(ClientRequestContext clientRequestContext, ClientResponseContext clientResponseContext) throws IOException {
        Object requestStartTime = clientRequestContext.getProperty(REQUEST_START_TIME);
        if (requestStartTime != null) {
            long totalTime = System.currentTimeMillis() - (long) requestStartTime;
            log.info("Request time to " + clientRequestContext.getUri() + " is " + totalTime + "ms");
            //log.info(RESPONSE_LOG_FORMAT, getServiceId(clientRequestContext), "Request time to " + clientRequestContext.getUri(), totalTime);
        }

    }

    public void setSubscribedCarrierUris(List<ServiceDiscoveryConfig> subscribedCarrierConfigs) {
        subscribedCarrierUris = subscribedCarrierConfigs.stream().map((ServiceDiscoveryConfig subscribedCarrierConfig) -> {
            return subscribedCarrierConfig.getDomain();
        }).collect(Collectors.toSet());
    }

    private String getServiceId(ClientRequestContext clientRequestContext) {
        Object id = clientRequestContext.getProperty(xRequestServiceId);
        if (id != null) {
            return (String) id;
        }
        return null;
    }
}
