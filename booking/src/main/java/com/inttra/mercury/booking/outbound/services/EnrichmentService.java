package com.inttra.mercury.booking.outbound.services;

import com.inttra.mercury.booking.model.Contract;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PackageTypeCodeType;
import com.inttra.mercury.booking.outbound.enrichment.LocationEnrichment;
import com.inttra.mercury.booking.outbound.enrichment.PackageEnrichment;
import com.inttra.mercury.booking.outbound.enrichment.PartyEnrichment;
import com.inttra.mercury.booking.outbound.model.EnrichedAttributes;
import org.apache.http.MethodNotSupportedException;


import javax.inject.Inject;

public class EnrichmentService {

    private PartyEnrichment partyEnrichment;
    private LocationEnrichment locationEnrichment;
    private PackageEnrichment packageEnrichment;

    @Inject
    public EnrichmentService(LocationEnrichment locationEnrichment,PartyEnrichment partyEnrichment,
                             PackageEnrichment packageEnrichment) {
        this.locationEnrichment = locationEnrichment;
        this.partyEnrichment = partyEnrichment;
        this.packageEnrichment = packageEnrichment;
    }


    public void contractEnrichment(Contract contract, EnrichedAttributes enrichedAttributes,Integer ownerNetworkParticipantId)throws MethodNotSupportedException {

        // transaction party enrichment
        partyEnrichment.enrichTransactionParties(contract,enrichedAttributes,ownerNetworkParticipantId);

        // TransactionLocation enrichment.
        locationEnrichment.enrichTransactionLocations(contract,enrichedAttributes,ownerNetworkParticipantId);

        // set inttraReference
        contract.setInttraReference(enrichedAttributes.getInttraReference());

        // Enrich PackageTypeCode. As the Outbound Format is EDIFACT, PackageTypeCode is set to EDI.
        packageEnrichment.enrichCargoLineOuterPackage(contract,enrichedAttributes, PackageTypeCodeType.EDI);

        // Haulage party enrichment
        partyEnrichment.enrichHaulageParties(contract,enrichedAttributes,ownerNetworkParticipantId);
    }

}
