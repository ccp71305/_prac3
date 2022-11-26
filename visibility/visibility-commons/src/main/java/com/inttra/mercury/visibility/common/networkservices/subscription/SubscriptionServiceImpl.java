package com.inttra.mercury.visibility.common.networkservices.subscription;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.google.inject.name.Named;
import com.inttra.mercury.cache.local.WithLocalCache;
import com.inttra.mercury.config.ServiceDefinition;
import com.inttra.mercury.visibility.common.networkservices.NetworkServiceClient;
import com.inttra.mercury.visibility.common.networkservices.participant.model.ModuleType;
import com.inttra.mercury.visibility.common.networkservices.subscription.model.Subscription;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import javax.ws.rs.core.GenericType;
import java.util.Collections;
import java.util.List;

@Slf4j
@Singleton
public class SubscriptionServiceImpl implements SubscriptionService {

    private final String SUBSCRIPTION_SERVICE_KEY = "subscription";
    private final String MODULE_TYPE = ModuleType.ContainerEvent.name();

    private final NetworkServiceClient client;
    private final ServiceDefinition serviceDefinition;

    @Inject
    public SubscriptionServiceImpl(@Named(SUBSCRIPTION_SERVICE_KEY) final ServiceDefinition serviceDefinition,
                                   final NetworkServiceClient client) {
        this.client = client;
        this.serviceDefinition = serviceDefinition;
    }

    @Override
    @WithLocalCache(cacheName = "CE_SUBSCRIPTION_BY_COMPANY_ID_CACHE", maximumSize = 1500, expireAfterWriteInMinutes = 30, enableMetrics = true)
    public List<Subscription> getSubscriptionsByCompanyId(String inttraCompanyId) {
        log.info("CACHE: {} - inttraCompanyId: {}, none: none", "CE_SUBSCRIPTION_BY_COMPANY_ID_CACHE", inttraCompanyId);
        String serviceUri = serviceDefinition.getUri() + "/" + MODULE_TYPE + (inttraCompanyId != null ? ("/" + inttraCompanyId) : "");
        return sendRequest(serviceUri);
    }

    @Override
    @WithLocalCache(cacheName = "CE_SUBSCRIPTION_CACHE", maximumSize = 1500, expireAfterWriteInMinutes = 30, enableMetrics = true)
    public List<Subscription> getSubscriptions() {
        log.info("CACHE: {} - all: {}, none: none", "CE_SUBSCRIPTION_CACHE", "all");
        return getSubscriptionsByCompanyId(null);
    }

    @Override
    @WithLocalCache(cacheName = "CE_SUBSCRIPTION_BY_HASH", maximumSize = 500, expireAfterWriteInMinutes = 30, enableMetrics = true)
    public Subscription findByHashKey(String hashKey) {
        log.info("CACHE: {} - hashKey: {}, none: none", "CE_SUBSCRIPTION_BY_HASH", hashKey);
        if (StringUtils.isBlank(hashKey)) {
            log.warn("HashKey must be provided");
            return null;
        }
        String serviceUri = serviceDefinition.getUri() + "/subscription/" + hashKey;
        return client.get(serviceUri, null, Subscription.class).orElse(null);
    }

    @Override
    @WithLocalCache(cacheName = "CE_SUBSCRIPTION_BY_EDI_ID_CACHE", maximumSize = 1500, expireAfterWriteInMinutes = 30, enableMetrics = true)
    public List<Subscription> getSubscriptionsByEdiId(String ediId) {
        log.info("CACHE: {} - ediId: {}, none: none", "CE_SUBSCRIPTION_BY_EDI_ID_CACHE", ediId);
        String serviceUri = serviceDefinition.getUri() + "/" + MODULE_TYPE + "/ediid" + (ediId != null ? ("/" + ediId) : "");
        return sendRequest(serviceUri);
    }

    private List<Subscription> sendRequest(String serviceUri) {
        return client.get(serviceUri, null, new GenericType<List<Subscription>>(){}).orElse(Collections.emptyList());
    }

}
