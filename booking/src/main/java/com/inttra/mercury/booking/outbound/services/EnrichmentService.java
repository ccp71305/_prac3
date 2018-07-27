package com.inttra.mercury.booking.outbound.services;

import com.inttra.mercury.booking.model.Contract;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PackageTypeCodeType;
import com.inttra.mercury.booking.outbound.enrichment.EquipmentEnrichment;
import com.inttra.mercury.booking.outbound.enrichment.LocationEnrichment;
import com.inttra.mercury.booking.outbound.enrichment.PackageEnrichment;
import com.inttra.mercury.booking.outbound.enrichment.PartyEnrichment;
import com.inttra.mercury.booking.outbound.model.EnrichedAttributes;
import javax.inject.Inject;
import org.apache.http.MethodNotSupportedException;

public class EnrichmentService {

    private PartyEnrichment partyEnrichment;
    private LocationEnrichment locationEnrichment;
    private PackageEnrichment packageEnrichment;
    private EquipmentEnrichment equipmentEnrichment;

    @Inject
    public EnrichmentService(LocationEnrichment locationEnrichment,
                             PartyEnrichment partyEnrichment,
                             PackageEnrichment packageEnrichment,
                             EquipmentEnrichment equipmentEnrichment) {
        this.locationEnrichment = locationEnrichment;
        this.partyEnrichment = partyEnrichment;
        this.packageEnrichment = packageEnrichment;
        this.equipmentEnrichment = equipmentEnrichment;
    }

    public void contractEnrichment(Contract contract,
                                   EnrichedAttributes enrichedAttributes,
                                   Integer ownerNetworkParticipantId,
                                   boolean convertContainerCodes,
                                   boolean needPartyAliasResolution,
                                   boolean needLocationAliasResolution) {

        // transaction party enrichment
        partyEnrichment.enrichTransactionParties(contract, enrichedAttributes, ownerNetworkParticipantId, needPartyAliasResolution);

        // Haulage party enrichment
        partyEnrichment.enrichHaulageParties(contract, enrichedAttributes, ownerNetworkParticipantId, needPartyAliasResolution);

        // TransactionLocation enrichment.
        locationEnrichment.enrichTransactionLocations(contract, enrichedAttributes, ownerNetworkParticipantId, needLocationAliasResolution);

        // Transport leg enrichment
        locationEnrichment.enrichTransportLegLocations(contract,enrichedAttributes,ownerNetworkParticipantId, needLocationAliasResolution);

        // Charge Location enrichment.
        locationEnrichment.enrichChargeLocations(contract,enrichedAttributes,ownerNetworkParticipantId, needLocationAliasResolution);

        // Enrich PackageTypeCode. As the Outbound Format is EDIFACT, PackageTypeCode is set to EDI.
        packageEnrichment.enrichCargoLineOuterPackage(contract, enrichedAttributes, PackageTypeCodeType.EDI);

        // Equipment Enrichment
        equipmentEnrichment.enrichEquipments(contract, convertContainerCodes);
    }

}
