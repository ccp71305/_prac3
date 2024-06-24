package com.inttra.mercury.sifeed.outprocessor.service;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.google.inject.name.Named;
import com.inttra.mercury.common.networkservices.NetworkServiceClient;
import com.inttra.mercury.config.ServiceDefinition;
import com.inttra.mercury.shippinginstruction.model.EnrichedAttributes;
import com.inttra.mercury.shippinginstruction.model.SIVersion;
import com.inttra.mercury.condition.ConditionEvaluator;
import com.inttra.mercury.condition.ConditionOperator;
import com.inttra.mercury.common.Subscription.Action;
import com.inttra.mercury.common.Subscription.Subscription;
import com.inttra.mercury.common.Subscription.TargetType;
import com.inttra.mercury.common.Subscription.ValueType;
import lombok.extern.slf4j.Slf4j;

import jakarta.ws.rs.core.GenericType;
import jakarta.ws.rs.core.MultivaluedHashMap;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

@Slf4j
@Singleton
public class SubscriptionService {

    private final NetworkServiceClient client;
    private final ServiceDefinition serviceDefinition;
    private final String NETWORK_SERVICE_KEY = "subscription";

    private final String MODULE_TYPE = "shipping-instruction";

    @Inject
    public SubscriptionService(@Named(NETWORK_SERVICE_KEY) final ServiceDefinition serviceDefinition,
                               final NetworkServiceClient client) {
        this.client = client;
        this.serviceDefinition = serviceDefinition;
    }

    public List<Subscription> getSubscriptions(Integer inttraCompanyId) {
        String serviceUri = serviceDefinition.getUri() + "/" + MODULE_TYPE + (inttraCompanyId != null ? ("/" + inttraCompanyId.toString()) : "");
        final MultivaluedHashMap<String, Integer> params = new MultivaluedHashMap<>();

        Optional<List<Subscription>> subscriptions = client.get(serviceUri, params, new GenericType<List<Subscription>>() {
        });
        return subscriptions.orElse(Collections.emptyList());
    }

    public List<Subscription> getSubscriptions() {
        return getSubscriptions(null);
    }

    public Subscription findByHashKey(String hashKey) {
        String serviceUri = serviceDefinition.getUri() + "/subscription/" + hashKey;
        final MultivaluedHashMap<String, Integer> params = new MultivaluedHashMap<>();
        Optional<Subscription> subscription = client.get(serviceUri, params, Subscription.class);
        return subscription.orElse(null);
    }

    public List<String> getSubscribedIPFList(SIVersion siVersion) {
        List<Subscription> listSubscriptions = getSubscriptions(-100);
        List<String> ipfs = new ArrayList<>();
        Map<String, Object> valuesMap = new HashMap<>();
        List lst = getAllTransactionPartyId(siVersion);
        if (lst != null && !lst.isEmpty()) {
            valuesMap.put(String.format(ConditionEvaluator.SOURCE_VALUES_KEY_FORMAT, TargetType.TRANSACTION_PARTY.name(), ValueType.INTTRA_COMPANY_ID.name()), lst);
        }

        for (Subscription subscription : listSubscriptions) {
            if (ConditionEvaluator.evaluateConditions(Collections.unmodifiableList(subscription.getConditions()),
                    ConditionOperator.AND,
                    valuesMap
            )) {
                ipfs.addAll(subscription.getEDIActions().stream().filter(Objects::nonNull).map(Action::getRefId).collect(Collectors.toList()));
            }
        }
        return ipfs;
    }

    private List<String> getAllTransactionPartyId(SIVersion siVersion) {
        EnrichedAttributes enrichedAttributes = siVersion.getEnrichedAttributes();

        if (enrichedAttributes != null && enrichedAttributes.getTransactionPartyList() != null) {
            return enrichedAttributes.getTransactionPartyList();
        }
        return Collections.emptyList();
    }
}
