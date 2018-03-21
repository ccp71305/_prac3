package com.inttra.mercury.booking.outbound.subscription;

import com.google.inject.Inject;
import com.inttra.mercury.booking.model.Contract;
import com.inttra.mercury.booking.networkservices.subscription.model.Subscription;
import com.inttra.mercury.booking.outbound.model.EnrichedAttributes;
import com.inttra.mercury.booking.outbound.services.ServiceHelper;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class SubscriptionProvider {

    private com.inttra.mercury.booking.networkservices.subscription.SubscriptionService networkSubscriptionService;

    @Inject
    public SubscriptionProvider(com.inttra.mercury.booking.networkservices.subscription.SubscriptionService networkSubscriptionService){
        this.networkSubscriptionService = networkSubscriptionService;
    }

    public List<Subscription> getSubscription(Contract contract,EnrichedAttributes resolvedAttributes) throws Exception{
        List<Integer> inttraCompanyIdList =
            getInttraCompanyIdsForSubscription(contract,resolvedAttributes);

        List<Subscription> networkSubscriptionList = networkSubscriptionService.getSubscriptions(inttraCompanyIdList,contract.getBookingStateValue());

        return networkSubscriptionList;

    }

    public List<Integer> getInttraCompanyIdsForSubscription(Contract contract, EnrichedAttributes resolvedAttributes){

        List<Integer> inttraCompanyIdList = new ArrayList<>();

        // Add TransactionPartyId
        inttraCompanyIdList.addAll(
            contract
                .getTransactionParties()
                .stream()
                .map(transactionParty -> ServiceHelper.getResolvedPartyByRole(resolvedAttributes, transactionParty.getPartyRole()))
                .filter(resolvedParty -> resolvedParty.isPresent())
                .map(resolvedParty -> Integer.valueOf(resolvedParty.get().getPartyId()))
                .distinct()
                .collect(Collectors.toList()));
        // Todo: Add other non-transactional partyIds

        return inttraCompanyIdList;

    }


}
