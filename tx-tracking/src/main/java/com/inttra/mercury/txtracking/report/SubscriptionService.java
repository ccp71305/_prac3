package com.inttra.mercury.txtracking.report;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.google.inject.name.Named;
import com.inttra.mercury.config.ServiceDefinition;
import com.inttra.mercury.condition.ConditionEvaluator;
import com.inttra.mercury.condition.ConditionOperator;
import com.inttra.mercury.txtracking.model.Subscription;
import com.inttra.mercury.txtracking.model.TargetType;
import com.inttra.mercury.txtracking.model.ValueType;
import lombok.extern.slf4j.Slf4j;

import jakarta.ws.rs.core.GenericType;
import jakarta.ws.rs.core.MultivaluedHashMap;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Slf4j
@Singleton
public class SubscriptionService {

    private final NetworkServiceClient client;
    private final ServiceDefinition serviceDefinition;
    private final String NETWORK_SERVICE_KEY = "subscription";

    private final String MODULE_TYPE = "TxReport";
    final static String REPORT_NAME_ACTION_PARAM = "report_name";
    final static String INDEX_ACTION_PARAM = "index";
    final static String TYPE_PARAM = "type";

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

    public List<Subscription> getReports() {
        List<Subscription> listSubscriptions = getSubscriptions(-100);
        List<Subscription> subscriptions = new ArrayList<>();
        Map<String, Object> valuesMap = new HashMap<>();
        List lst = Arrays.asList("reportName");
        if (lst != null && !lst.isEmpty()) {
            valuesMap.put(String.format(ConditionEvaluator.SOURCE_VALUES_KEY_FORMAT, TargetType.TRANSACTION_PARTY.name(), ValueType.INTTRA_COMPANY_ID.name()), lst);

        }

        for (Subscription subscription : listSubscriptions) {
            if (ConditionEvaluator.evaluateConditions(subscription.getConditions(),
                    ConditionOperator.AND,
                    valuesMap
            )) {
                subscriptions.add(subscription);
            }
        }
        return subscriptions;
    }
}

