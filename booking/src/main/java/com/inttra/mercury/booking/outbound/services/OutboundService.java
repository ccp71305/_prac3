package com.inttra.mercury.booking.outbound.services;

import com.inttra.mercury.booking.model.Common.Artifacts.NetworkParticipant;
import com.inttra.mercury.booking.model.Contract;
import com.inttra.mercury.booking.outbound.enrichment.PartyEnrichment;
import com.inttra.mercury.booking.outbound.model.EnrichedAttributes;
import javax.inject.Inject;
import javax.inject.Singleton;
import lombok.extern.slf4j.Slf4j;

@Singleton
@Slf4j
public class OutboundService {

    private PartyEnrichment partyEnrichment;

    @Inject
    public OutboundService(PartyEnrichment partyEnrichment) {
        this.partyEnrichment = partyEnrichment;
    }

    public void processBookingOutbound(
        Contract inputContract, EnrichedAttributes enrichedAttributes) {

        NetworkParticipant networkParticipant =
            partyEnrichment.getCarrierNetworkParticipant(enrichedAttributes);
        if (networkParticipant == null) {
            // Todo: need to review the error text.
            throw new IllegalArgumentException("could not resolve carrier.");
        }
        partyEnrichment.enrichTransactionParties(
            inputContract, enrichedAttributes, networkParticipant.getId());
    }
}
