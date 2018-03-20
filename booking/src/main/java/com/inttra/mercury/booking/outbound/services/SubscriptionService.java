package com.inttra.mercury.booking.outbound.services;

import com.inttra.mercury.booking.model.Contract;
import com.inttra.mercury.booking.model.Party;
import com.inttra.mercury.booking.networkservices.subscription.model.Subscription;
import com.inttra.mercury.booking.outbound.model.EnrichedAttributes;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import javax.inject.Inject;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class SubscriptionService {

    private com.inttra.mercury.booking.networkservices.subscription.SubscriptionService networkSubscriptionService;

    @Inject
    public SubscriptionService(
        com.inttra.mercury.booking.networkservices.subscription.SubscriptionService networkSubscriptionService){
        this.networkSubscriptionService = networkSubscriptionService;
    }

    public List<Subscription> getSubscriptions(Contract contract,EnrichedAttributes resolvedAttributes) throws  Exception{

        List<Integer> inttraCompanyIdList =
            getInttraCompanyIdsForSubscription(contract,resolvedAttributes);

        return networkSubscriptionService
            .getSubscriptions(inttraCompanyIdList,contract.getBookingStateValue());


    }


    private List<Integer> getInttraCompanyIdsForSubscription(Contract contract,EnrichedAttributes resolvedAttributes){

        List<Integer> inttraCompanyIdList = new ArrayList<>();

        // Add TransactionPartyId
        inttraCompanyIdList.addAll(contract
            .getTransactionParties()
            .stream()
            .map(transactionParty -> ServiceHelper.getResolvedParty(resolvedAttributes,transactionParty))
            .filter(resolvedParty -> resolvedParty.isPresent())
            .map(resolvedParty -> resolvedParty.get())
            .map(resolvedParty -> Integer.getInteger(resolvedParty.getPartyId()))
            .distinct()
            .collect(Collectors.toList()));

        // Todo: Add other non-transactional partyIds

        return inttraCompanyIdList;

    }



}
