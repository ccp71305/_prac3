package com.inttra.mercury.booking.outbound.services;

import com.inttra.mercury.booking.model.Booking;
import com.inttra.mercury.booking.model.BookingDetail;
import com.inttra.mercury.booking.model.Common.Artifacts.Contact;
import com.inttra.mercury.booking.model.Common.Artifacts.TransactionParty;
import com.inttra.mercury.booking.model.Common.Types.ContactType;
import com.inttra.mercury.booking.model.Contract;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRole;
import com.inttra.mercury.booking.model.Party;
import com.inttra.mercury.booking.outbound.model.EnrichedAttributes;
import com.inttra.mercury.booking.outbound.model.SubscriptionParty;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

public class ServiceHelper {

    public static Optional<TransactionParty> getResolvedPartyByRole(EnrichedAttributes resolvedAttributes, PartyRole partyRole) {
        return resolvedAttributes
            .getTransactionPartyList()
            .stream()
            .filter(
                resolvedParty ->
                    resolvedParty.calcPartyRole() == partyRole)
            .findFirst();
    }

    public static List<SubscriptionParty> getPartiesForSubscription(Booking booking) {
        Map<PartyRole, SubscriptionParty> subscriptionPartyMap = new HashMap<>();
        for(int index = 0; index < booking.getDetails().size(); index++) {
            Contract contract = booking.getDetails().get(index).getPayload();
            EnrichedAttributes enrichedAttributes = booking.getDetails().get(index).getEnrichedAttributes();
            for (TransactionParty party : contract.getTransactionParties()) {
                List<String> notificationContactEmailAddressList = new ArrayList<>();
                if(party.getContacts() != null) {
                    notificationContactEmailAddressList = party.getContacts().stream()
                        .filter(contact -> ContactType.NotificationContact.equals(contact.getContactType()))
                        .map(Contact::getEmails).filter(Objects::nonNull).flatMap(List::stream).collect(Collectors.toList());
                }
                SubscriptionParty subscriptionParty = SubscriptionParty.builder().partyRole(party.calcPartyRole())
                    .inttraCompanyId(enrichedAttributes.getInttraCompanyId(party.calcPartyRole()))
                    .pushNotificationEmailAddressList(notificationContactEmailAddressList)
                    .build();

                if(!subscriptionPartyMap.containsKey(subscriptionParty.getPartyRole())) {
                    subscriptionPartyMap.put(subscriptionParty.getPartyRole(), subscriptionParty);
                }
                else {
                    // override the party if the latest party has notification email address.
                    if(subscriptionParty.hasEmailAddresses()) {
                        subscriptionPartyMap.put(subscriptionParty.getPartyRole(), subscriptionParty);
                    }
                }
            }
        }
        return subscriptionPartyMap.values().stream().collect(Collectors.toList());
    }

}
