package com.inttra.mercury.booking.outbound.services;

import com.inttra.mercury.booking.model.Contract;
import com.inttra.mercury.booking.networkservices.subscription.model.Subscription;
import com.inttra.mercury.booking.networkservices.subscription.model.SubscriptionAction;
import java.util.Arrays;
import java.util.List;
import javax.inject.Inject;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class SubscriptionService {

//    private SubscriptionServiceImpl networkSubscriptionService;

    @Inject
    public SubscriptionService(){
        //this.networkSubscriptionService = networkSubscriptionService;
    }

    public List<Subscription> getSubscriptions(Contract contract){

        // Stubbed response
        SubscriptionAction action =  SubscriptionAction.builder()
            .actionId(1)
            .subscriptionId(1)
            .targetId(8)
            .targetType("IntegrationProfileFormat")
            .build();

        return Arrays.asList(Subscription.builder()
            .subscriptionId(1)
            .participantId(199)
            .contextCode("requestBooking")
            .actions(Arrays.asList(action))
            .build());
    }
}
