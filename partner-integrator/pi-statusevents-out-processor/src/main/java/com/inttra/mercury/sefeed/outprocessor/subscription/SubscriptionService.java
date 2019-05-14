package com.inttra.mercury.sefeed.outprocessor.subscription;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.google.inject.name.Named;
import com.inttra.mercury.common.networkservices.NetworkServiceClient;
import com.inttra.mercury.common.schema.visibility.export.v1.ExportSEPartInt;
import com.inttra.mercury.common.schema.visibility.export.v1.PIPartiesWithAccessType;
import com.inttra.mercury.config.ServiceDefinition;
import com.inttra.mercury.subscription.ConditionEvaluator;
import com.inttra.mercury.subscription.model.Action;
import com.inttra.mercury.subscription.model.ActionType;
import com.inttra.mercury.subscription.model.ConditionOperator;
import com.inttra.mercury.subscription.model.Subscription;
import lombok.extern.slf4j.Slf4j;

import javax.ws.rs.core.GenericType;
import javax.ws.rs.core.MultivaluedHashMap;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Slf4j
@Singleton
public class SubscriptionService {

    private final NetworkServiceClient client;
    private final ServiceDefinition serviceDefinition;
    private final String NETWORK_SERVICE_KEY = "subscription";

    //private final String MODULE_TYPE = "pistatusevents";
    private final String MODULE_TYPE = "container-event";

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

    public List<String> getSubscriptionList(ExportSEPartInt se) {
        List<Subscription> listSubscriptions = getSubscriptions(-100);
        PIPartiesWithAccessType parties = se.getTransactions().getTransaction().getContent().getProperties().getPartiesWithAccess();
        List<String> partyList = parties.getPartyIdentifier().stream().map(x -> x.getValue()).collect(Collectors.toList());
        List<Action> actions = new ArrayList<>();
        List<String> ipfs = new ArrayList<>();

        HashMap map = new HashMap();
        map.put(ConditionEvaluator.CONDITION_CONTEXT_CODE, "requestBooking");
        for (Subscription subscription : listSubscriptions) {
            if (ConditionEvaluator.evaluateConditions(subscription.getConditions(),
                    ConditionOperator.AND,
                    map
            )) {
                actions.addAll(subscription.getActions());
            }
        }
        for (Action action : actions) {
            if (action.getActionType() == ActionType.EDI) {
                String ipfId = action.getRefId();
                ipfs.add(ipfId);
            }
        }
        return ipfs;
    }
}
