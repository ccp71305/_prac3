package com.inttra.mercury.visibility.common.networkservices.subscription;

import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.google.inject.name.Named;
import com.inttra.mercury.cache.local.WithLocalCache;
import com.inttra.mercury.config.ServiceDefinition;
import com.inttra.mercury.subscription.ContainerEventPreferences;
import com.inttra.mercury.visibility.common.model.containerEvent.ReferenceType;
import com.inttra.mercury.visibility.common.networkservices.NetworkServiceClient;
import com.inttra.mercury.visibility.common.networkservices.participant.model.ModuleType;
import com.inttra.mercury.visibility.common.networkservices.subscription.model.Subscription;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import javax.ws.rs.core.GenericType;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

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
        String serviceUri = serviceDefinition.getUri() + "/" + MODULE_TYPE + (inttraCompanyId != null ? ("/" + inttraCompanyId) : "");
        return sendRequest(serviceUri);
    }

    @Override
    @WithLocalCache(cacheName = "CE_SUBSCRIPTION", maximumSize = 1500, expireAfterWriteInMinutes = 30, enableMetrics = true)
    public List<Subscription> getSubscriptions() {
        return getSubscriptionsByCompanyId(null);
    }

    @Override
    @WithLocalCache(cacheName = "CE_SUBSCRIPTION_BY_HASH", maximumSize = 500, expireAfterWriteInMinutes = 30, enableMetrics = true)
    public Subscription findByHashKey(String hashKey) {
        if (Strings.isNullOrEmpty(hashKey)) {
            log.warn("HashKey must be provided");
            return null;
        }
        String serviceUri = serviceDefinition.getUri() + "/subscription/" + hashKey;
        Optional<Subscription> subscription = client.get(serviceUri, null, Subscription.class);
        return subscription.map(this::validateSubscriptionPreferences).orElse(null);
    }

    @Override
    @WithLocalCache(cacheName = "CE_SUBSCRIPTION_BY_EDI_ID_CACHE", maximumSize = 1500, expireAfterWriteInMinutes = 30, enableMetrics = true)
    public List<Subscription> getSubscriptionsByEdiId(String ediId) {
        String serviceUri = serviceDefinition.getUri() + "/" + MODULE_TYPE + "/ediid" + (ediId != null ? ("/" + ediId) : "");
        return sendRequest(serviceUri);
    }

    private List<Subscription> sendRequest(String serviceUri) {
        Optional<List<Subscription>> subscriptions = client.get(serviceUri, null, new GenericType<List<Subscription>>(){});
        if (subscriptions.isPresent()) {
            List<Subscription> subscriptionList = subscriptions.get();
            subscriptionList.forEach(this::validateSubscriptionPreferences);
            return subscriptionList;
        } else {
            return Collections.emptyList();
        }

    }

    private Subscription validateSubscriptionPreferences(Subscription subscription) {
        Map<String, String> preferences = subscription.getPreferences();
        if ( preferences != null) {
            resolveBooleanValue(preferences, ContainerEventPreferences.includeSealNumbers.name(), false);
            resolveBooleanValue(preferences, ContainerEventPreferences.isoContainerCodeToGroupCode.name(), false);
            resolveBooleanValue(preferences, ContainerEventPreferences.sendOnlyInttraBooking.name(), false);
            resolveCarrierList(preferences, ContainerEventPreferences.excludedCarrierList.name());
            resolveReferenceList(preferences, ContainerEventPreferences.includeTransactionReferences.name());
        }
        return subscription;
    }

    private void resolveBooleanValue(Map<String, String> preferences, String key, Boolean defaultResult) {
        String value = preferences.get(key);
        if (Strings.isNullOrEmpty(value)) {
            preferences.put(key, defaultResult.toString());
        } else {
            try {
                boolean validateBoolean = Boolean.parseBoolean(value);
            } catch (Exception e) {
                preferences.put(key, defaultResult.toString());
            }
        }
    }

    private void resolveCarrierList(Map<String, String> preferences, String key) {
        String value = preferences.get(key);
        if (Strings.isNullOrEmpty(value)) {
            preferences.put(key, "");
        } else {
            preferences.put(key, value.toUpperCase().replaceAll(" ", "") + ",");
        }
    }

    private void resolveReferenceList(Map<String, String> preferences, String key) {
        String value = preferences.get(key);
        if (Strings.isNullOrEmpty(value)) {
            preferences.put(key, null);
        } else {
            String validatedReferences =
                    Arrays.stream(value.replaceAll(" ", "").split(","))
                            .filter(StringUtils::isNotBlank)
                            .map(referenceName -> {
                                try {
                                    return ReferenceType.valueOf(referenceName);
                                } catch (Exception e) {
                                    return null;
                                }
                            })
                            .filter(Objects::nonNull)
                            .map(ReferenceType::name)
                            .collect(Collectors.joining(","));
            preferences.put(key, validatedReferences);
        }
    }
}
