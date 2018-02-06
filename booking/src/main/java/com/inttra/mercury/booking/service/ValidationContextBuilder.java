package com.inttra.mercury.booking.service;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.booking.enrichment.LocationEnrichment;
import com.inttra.mercury.booking.model.Booking;
import com.inttra.mercury.booking.model.BookingState;
import com.inttra.mercury.booking.model.Contract;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.LocationAdditionalInfo;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRole;
import com.inttra.mercury.booking.model.Party;
import com.inttra.mercury.booking.util.MessageSupport;
import com.inttra.mercury.booking.validation.ValidationContext;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.tuple.ImmutablePair;

import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Slf4j
@Singleton
public class ValidationContextBuilder {
    private static final String INTTRA_ALIAS_OWNER = "1000";
    private static final MessageSupport messages = new MessageSupport("PartyValidations");
    private static final String PV_17_MESSAGE = messages.resolveMessage("PV-17", MessageSupport.newELContext());
    private static final String PV_18_MESSAGE = messages.resolveMessage("PV-18", MessageSupport.newELContext());

    private final BookingLocator bookingLocator;
    private final LocationEnrichment locationEnrichment;
    private final PartyLocator partyLocator;

    @Inject
    public ValidationContextBuilder(final BookingLocator bookingLocator,
                                    final LocationEnrichment locationEnrichment,
                                    final PartyLocator partyLocator) {
        this.bookingLocator = bookingLocator;
        this.locationEnrichment = locationEnrichment;
        this.partyLocator = partyLocator;
    }

    public ValidationContext buildValidationContext(final InttraPrincipal actor,
                                                    final Contract contract) throws Exception {
        // Party P would like to take action A on booking B with input I
        final BookingState action = contract.getBookingStateValue();
        if (action == null) {
            throw new IllegalArgumentException(String.format("Can't determine action for contract %s", contract));
        }

        // Collect all request params for fetching parties
        final String bookerPartyId = contract.getBooker().getPartyId();
        final String carrierPartyId = contract.getCarrier().getPartyId();
        final Set<Party> resolvedParties = this.collectPartiesInParallel(contract);
        final List<LocationAdditionalInfo> locationAdditionalInfos = this.locationEnrichment.enrichTransactionLocation(contract, bookerPartyId);
        final Booking booking = bookingLocator.getBooking(carrierPartyId, bookerPartyId, contract);

        return new ValidationContext(actor, booking, resolvedParties, new HashSet<>(locationAdditionalInfos));
    }

    private Set<Party> collectPartiesInParallel(Contract contract) {
        final Set<ImmutablePair<Party, String>> requestParams = new HashSet<>();

        requestParams.add(new ImmutablePair<>(contract.getBooker(), INTTRA_ALIAS_OWNER));
        requestParams.add(new ImmutablePair<>(contract.getCarrier(), contract.getBooker().getPartyId()));
        requestParams.addAll(Arrays.stream(PartyRole.values())
                .map(contract::getParty)
                .filter(p -> p != null && p.getPartyRole() != PartyRole.Booker && p.getPartyRole() != PartyRole.Carrier)
                .map(p -> new ImmutablePair<>(p, contract.getBooker().getPartyId()))
                .collect(Collectors.toSet()));

        // Get parties in parallel
        return requestParams.parallelStream()
                .map(param -> {
                    Party resolvedParty = partyLocator.resolveParty(param.left, param.right);
                    if (param.left.getPartyRole() == PartyRole.Booker && resolvedParty == null) {
                        throw new IllegalArgumentException(PV_17_MESSAGE);
                    } else if (param.left.getPartyRole() == PartyRole.Carrier && resolvedParty == null) {
                        throw new IllegalArgumentException(PV_18_MESSAGE);
                    }
                    return resolvedParty;
                })
                .collect(Collectors.toSet());
    }
}
