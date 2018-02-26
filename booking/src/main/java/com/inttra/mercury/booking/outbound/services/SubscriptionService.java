package com.inttra.mercury.booking.outbound.services;

import com.inttra.mercury.booking.model.Contract;
import com.inttra.mercury.booking.networkservices.subscription.SubscriptionServiceImpl;
import com.inttra.mercury.booking.networkservices.subscription.model.Subscription;
import com.inttra.mercury.booking.networkservices.subscription.model.SubscriptionAction;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;
import javax.inject.Inject;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class SubscriptionService {

    private SubscriptionServiceImpl networkSubscriptionService;

    @Inject
    public SubscriptionService(SubscriptionServiceImpl networkSubscriptionService){
        this.networkSubscriptionService = networkSubscriptionService;
    }

    public List<Subscription> getSubscriptions(Contract contract){

        // Stubbed Response.
        return Arrays.asList(getStubbedSubscription());
    }

    private Subscription getStubbedSubscription(){

        SubscriptionAction action =  SubscriptionAction.builder()
            .actionId(1)
            .subscriptionId(1)
            .targetId(2)
            .targetType("IntegrationProfileFormat")
            .build();

        return Subscription.builder()
            .subscriptionId(1)
            .participantId(10)
            .contextCode("BookingApplication")
            .actions(Arrays.asList(action))
            .build();

    }
}
