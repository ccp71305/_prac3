package com.inttra.mercury.booking.outbound.subscription;

import com.google.inject.Inject;
import com.inttra.mercury.booking.model.BookingState;
import com.inttra.mercury.booking.model.Contract;
import com.inttra.mercury.booking.networkservices.subscription.SubscriptionServiceImpl;
import com.inttra.mercury.booking.networkservices.subscription.model.Action;
import com.inttra.mercury.booking.networkservices.subscription.model.ActionType;
import com.inttra.mercury.booking.networkservices.subscription.model.Subscription;
import com.inttra.mercury.booking.outbound.model.EnrichedAttributes;
import com.inttra.mercury.booking.outbound.services.ServiceHelper;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

public class SubscriptionProvider {

    private SubscriptionServiceImpl networkSubscriptionService;

    @Inject
    public SubscriptionProvider(SubscriptionServiceImpl networkSubscriptionService){
        this.networkSubscriptionService = networkSubscriptionService;
    }

    public List<Subscription> getSubscriptions(Contract contract,EnrichedAttributes resolvedAttributes) throws Exception{
        List<Integer> inttraCompanyIdList =
            getInttraCompanyIdsForSubscription(contract,resolvedAttributes);

        List<Subscription> networkSubscriptionList =
            networkSubscriptionService.getSubscriptions(inttraCompanyIdList,contract.getBookingStateValue());

        return networkSubscriptionList;

    }

    public List<Integer> getInttraCompanyIdsForSubscription(Contract contract, EnrichedAttributes resolvedAttributes){

        List<Integer> inttraCompanyIdList = new ArrayList<>();

        // Add TransactionPartyId
        inttraCompanyIdList.addAll(
            contract
                .getTransactionParties()
                .stream()
                .map(transactionParty -> ServiceHelper.getResolvedPartyByRole(resolvedAttributes, transactionParty.calcPartyRole()))
                .filter(resolvedParty -> resolvedParty.isPresent())
                .map(resolvedParty -> Integer.valueOf(resolvedParty.get().getPartyId()))
                .distinct()
                .collect(Collectors.toList()));
        // Todo: Add other non-transactional partyIds

        return inttraCompanyIdList;

    }


}
