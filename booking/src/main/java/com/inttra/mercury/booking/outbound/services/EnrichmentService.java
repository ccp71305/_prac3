package com.inttra.mercury.booking.outbound.services;

import com.inttra.mercury.booking.networkservices.subscription.model.Subscription;
import com.inttra.mercury.booking.model.Contract;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PackageTypeCodeType;
import com.inttra.mercury.booking.outbound.enrichment.EquipmentEnrichment;
import com.inttra.mercury.booking.outbound.enrichment.LocationEnrichment;
import com.inttra.mercury.booking.outbound.enrichment.PackageEnrichment;
import com.inttra.mercury.booking.outbound.enrichment.PartyEnrichment;
import com.inttra.mercury.booking.outbound.model.EnrichedAttributes;
import com.inttra.mercury.booking.util.Json;
import lombok.extern.slf4j.Slf4j;

import jakarta.inject.Inject;

@Slf4j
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


    public Contract enrich(Contract contract, EnrichedAttributes enrichedAttributes, Subscription subscription,
                           Integer networkParticipantId, boolean convertContainerCodes) {
        return enrich(contract, enrichedAttributes, subscription, networkParticipantId, convertContainerCodes, true,
                true);
    }


    public Contract enrich(Contract contract, EnrichedAttributes enrichedAttributes, Subscription subscription,
                           Integer networkParticipantId, boolean convertContainerCodes,
                           boolean resolvePartyAlias, boolean resolveLocationAlias) {
        Contract copyOfContract = Json.fromJsonString(Json.toJsonString(contract), contract.getClass());
        // enrichment for party
        this.contractEnrichment(copyOfContract, enrichedAttributes, subscription, networkParticipantId,
            convertContainerCodes, resolvePartyAlias, resolveLocationAlias);

        log.debug("enrichment completed for participantId : {} ", networkParticipantId);
        return copyOfContract;
    }


    public void contractEnrichment(Contract contract,
                                   EnrichedAttributes enrichedAttributes,
                                   Subscription subscription,
                                   Integer ownerNetworkParticipantId,
                                   boolean convertContainerCodes,
                                   boolean resolvePartyAlias,
                                   boolean resolveLocationAlias) {

        // transaction party enrichment
        partyEnrichment.enrichTransactionParties(contract, enrichedAttributes, ownerNetworkParticipantId, resolvePartyAlias);

        // Haulage party enrichment
        partyEnrichment.enrichHaulageParties(contract, enrichedAttributes, ownerNetworkParticipantId, resolvePartyAlias);

        // TransactionLocation enrichment.
        locationEnrichment.enrichTransactionLocations(contract, enrichedAttributes, ownerNetworkParticipantId, resolveLocationAlias);

        // Transport leg enrichment
        locationEnrichment.enrichTransportLegLocations(contract,enrichedAttributes,ownerNetworkParticipantId, resolveLocationAlias);

        // Charge Location enrichment.
        locationEnrichment.enrichChargeLocations(contract,enrichedAttributes,ownerNetworkParticipantId, resolveLocationAlias);

        // Enrich PackageTypeCode. As the Outbound Format is EDIFACT, PackageTypeCode is set to EDI.
        packageEnrichment.enrichPackageLines(contract, enrichedAttributes, PackageTypeCodeType.EDI, subscription);

        // Equipment Enrichment
        equipmentEnrichment.enrichEquipments(contract, convertContainerCodes, subscription);
    }

}
