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
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;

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

        final String bookerPartyId = contract.getBooker().getPartyId();
        final String carrierPartyId = contract.getCarrier().getPartyId();
        final Set<Party> resolvedParties = this.collectPartiesInParallel(contract);
        final List<LocationAdditionalInfo> locationAdditionalInfos = this.locationEnrichment.enrichTransactionLocation(contract, bookerPartyId);
        final Booking booking = bookingLocator.getBooking(carrierPartyId, bookerPartyId, contract);

        return new ValidationContext(actor, booking, resolvedParties, new HashSet<>(locationAdditionalInfos));
    }

    private Set<Party> collectPartiesInParallel(Contract contract) {

        // Collect all request params for fetching parties
        final Set<PartyRequestParams> partyRequestParams = new HashSet<>();
        partyRequestParams.add(new PartyRequestParams(contract.getBooker(), INTTRA_ALIAS_OWNER));
        partyRequestParams.add(new PartyRequestParams(contract.getCarrier(), contract.getBooker().getPartyId()));
        partyRequestParams.addAll(Arrays.stream(PartyRole.values())
                .map(contract::getParty)
                .filter(p -> p != null && p.getPartyRole() != PartyRole.Booker && p.getPartyRole() != PartyRole.Carrier)
                .map(p -> new PartyRequestParams(p, contract.getBooker().getPartyId()))
                .collect(Collectors.toSet()));

        // Get parties in parallel
        return partyRequestParams.parallelStream()
                .map(this::resolvePartyAndVerify)
                .collect(Collectors.toSet());
    }

    private Party resolvePartyAndVerify(PartyRequestParams partyRequestParams) {
        final PartyRole partyRole = partyRequestParams.getParty().getPartyRole();
        final Party resolvedParty = partyLocator.resolveParty(partyRequestParams.getParty(), partyRequestParams.getOwnerInttraCompanyId());

        if (partyRole == PartyRole.Booker && resolvedParty == null) {
            throw new IllegalArgumentException(PV_17_MESSAGE);
        } else if (partyRole == PartyRole.Carrier && resolvedParty == null) {
            throw new IllegalArgumentException(PV_18_MESSAGE);
        }
        return resolvedParty;
    }
}

@AllArgsConstructor
@Data
class PartyRequestParams {
    private Party party;
    private String ownerInttraCompanyId;
}
