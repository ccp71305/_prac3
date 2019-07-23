package com.inttra.mercury.sefeed.outprocessor.service;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.google.inject.name.Named;
import com.inttra.mercury.common.networkservices.NetworkServiceClient;
import com.inttra.mercury.config.ServiceDefinition;
import com.inttra.mercury.subscription.ConditionEvaluator;
import com.inttra.mercury.subscription.model.Action;
import com.inttra.mercury.subscription.model.ConditionOperator;
import com.inttra.mercury.subscription.model.Subscription;
import lombok.extern.slf4j.Slf4j;

import javax.ws.rs.core.GenericType;
import javax.ws.rs.core.MultivaluedHashMap;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

@Slf4j
@Singleton
class SubscriptionService {

    private final NetworkServiceClient client;
    private final ServiceDefinition serviceDefinition;
    private final String NETWORK_SERVICE_KEY = "subscription";

    private final String MODULE_TYPE = "container-event";

    @Inject
    public SubscriptionService(@Named(NETWORK_SERVICE_KEY) final ServiceDefinition serviceDefinition,
                               final NetworkServiceClient client) {
        this.client = client;
        this.serviceDefinition = serviceDefinition;
    }

    private List<Subscription> getSubscriptions(Integer inttraCompanyId) {
        String serviceUri = serviceDefinition.getUri() + "/" + MODULE_TYPE + (inttraCompanyId != null ? ("/" + inttraCompanyId.toString()) : "");
        final MultivaluedHashMap<String, Integer> params = new MultivaluedHashMap<>();

        Optional<List<Subscription>> subscriptions = client.get(serviceUri, params, new GenericType<List<Subscription>>() {
        });
        return subscriptions.orElse(Collections.emptyList());
    }

    public List<String> getSubscriptionList(Integer inttraCompanyId) {
        List<Subscription> listSubscriptions = getSubscriptions(inttraCompanyId);
        List<String> ipfs = new ArrayList<>();
        HashMap map = new HashMap();
        for (Subscription subscription : listSubscriptions) {
            if (ConditionEvaluator.evaluateConditions(subscription.getConditions(),
                    ConditionOperator.AND,
                    map
            )) {
                ipfs.addAll(subscription.getEDIActions().stream().filter(Objects::nonNull).map(Action::getRefId).collect(Collectors.toList()));
            }
        }
        return ipfs;
    }
}
