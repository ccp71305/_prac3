package com.inttra.mercury.booking.outbound.services;

import com.inttra.mercury.booking.model.Common.Artifacts.NetworkParticipant;
import com.inttra.mercury.booking.model.Contract;
import com.inttra.mercury.booking.outbound.enrichment.LocationEnrichment;
import com.inttra.mercury.booking.outbound.enrichment.PartyEnrichment;
import com.inttra.mercury.booking.outbound.model.EnrichedAttributes;
import javax.inject.Inject;

public class EnrichmentService {

    private PartyEnrichment partyEnrichment;
    private LocationEnrichment locationEnrichment;

    @Inject
    public EnrichmentService(LocationEnrichment locationEnrichment,PartyEnrichment partyEnrichment){
        this.locationEnrichment = locationEnrichment;
        this.partyEnrichment = partyEnrichment;
    }

    public void contractEnrichment(Contract contract, EnrichedAttributes enrichedAttributes){
        NetworkParticipant carrier = partyEnrichment.getCarrierNetworkParticipant(enrichedAttributes);

        // transaction party enrichment
        partyEnrichment.enrichTransactionParties(contract,enrichedAttributes,carrier);

        // TransactionLocation enrichment.
        locationEnrichment.enrichTransactionLocations(contract,enrichedAttributes,carrier);

        // set inttraReference
        contract.setInttraReference(enrichedAttributes.getInttraReference());
    }

}
