package com.inttra.mercury.booking.outbound.services;

import com.inttra.mercury.booking.model.Contract;
import com.inttra.mercury.booking.model.Party;
import com.inttra.mercury.booking.networkservices.subscription.model.Action;
import com.inttra.mercury.booking.networkservices.subscription.model.ActionType;
import com.inttra.mercury.booking.networkservices.subscription.model.ContextCode;
import com.inttra.mercury.booking.networkservices.subscription.model.Subscription;
import com.inttra.mercury.booking.outbound.model.EnrichedAttributes;
import com.inttra.mercury.booking.outbound.services.ServiceHelper;
import com.inttra.mercury.booking.outbound.subscription.SubscriptionProvider;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import javax.inject.Inject;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class SubscriptionService {

    private SubscriptionProvider subscriptionProvider;

    @Inject
    public SubscriptionService(
        SubscriptionProvider subscriptionProvider){
        this.subscriptionProvider = subscriptionProvider;
    }

    public List<Subscription> getSubscriptions(Contract contract,EnrichedAttributes resolvedAttributes) throws  Exception{

        List<Subscription> subscriptionList = subscriptionProvider
            .getSubscription(contract, resolvedAttributes);

        // Todo: Adding Stubbed Subscription just incase. will be removed after data population in subscription service.
        if(subscriptionList.size() == 0){

            Action action =  Action.builder()
                .refId("10")
                .actionType(ActionType.EDI)
                .build();
            subscriptionList.add(Subscription.builder()
                .actions(Arrays.asList(action))
                .contextCode(ContextCode.BK_REQUEST)
                .inttraCompnayId(802435)
                .moduleType("Booking")
                .build());
        }

        return subscriptionList;
    }







}
