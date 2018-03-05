package com.inttra.mercury.booking.outbound.services;

import com.inttra.mercury.booking.model.Common.Artifacts.TransactionParty;
import com.inttra.mercury.booking.model.Contract;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.SimpleParty;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRole;
import com.inttra.mercury.booking.model.Party;
import com.inttra.mercury.booking.networkservices.subscription.SubscriptionServiceImpl;
import com.inttra.mercury.booking.networkservices.subscription.model.Subscription;
import com.inttra.mercury.booking.networkservices.subscription.model.SubscriptionAction;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import javax.inject.Inject;
import lombok.extern.slf4j.Slf4j;
import com.inttra.mercury.booking.outbound.*;

@Slf4j
public class SubscriptionService {

//    private SubscriptionServiceImpl networkSubscriptionService;

    @Inject
    public SubscriptionService(){
        //this.networkSubscriptionService = networkSubscriptionService;
    }

    public List<Subscription> getSubscriptions(Contract contract){

        // Stubbed response
        return Arrays.asList(getStubbedSubscription());


    }

    // Todo: this method to be removed post actual implementation.
    private Subscription getStubbedSubscription(){

        SubscriptionAction action =  SubscriptionAction.builder()
            .actionId(1)
            .subscriptionId(1)
            .targetId(2)
            .targetType("IntegrationProfileFormat")
            .build();

        return Subscription.builder()
            .subscriptionId(1)
            .participantId(199)
            .contextCode("requestBooking")
            .actions(Arrays.asList(action))
            .build();

    }
}
