package com.inttra.mercury.booking.outbound.services;

import com.inttra.mercury.booking.inbound.confirmation.ConfirmPendingMessage;
import com.inttra.mercury.booking.inbound.confirmation.artifacts.BCReference;
import com.inttra.mercury.booking.inbound.confirmation.types.BCReferenceType;
import com.inttra.mercury.booking.model.Common.Artifacts.TransactionParty;
import com.inttra.mercury.booking.model.Contract;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PackageTypeCodeType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRole;
import com.inttra.mercury.booking.outbound.enrichment.EquipmentEnrichment;
import com.inttra.mercury.booking.outbound.enrichment.LocationEnrichment;
import com.inttra.mercury.booking.outbound.enrichment.PackageEnrichment;
import com.inttra.mercury.booking.outbound.enrichment.PartyEnrichment;
import com.inttra.mercury.booking.outbound.model.EnrichedAttributes;
import javax.inject.Inject;

import com.inttra.mercury.booking.util.Json;
import lombok.extern.slf4j.Slf4j;

import java.util.List;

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


    public Contract enrich(Contract contract, EnrichedAttributes enrichedAttributes,
                           Integer networkParticipantId, boolean convertContainerCodes) {
        return enrich(contract, enrichedAttributes, networkParticipantId, convertContainerCodes, true, true);
    }


    public Contract enrich(Contract contract, EnrichedAttributes enrichedAttributes,
                           Integer networkParticipantId, boolean convertContainerCodes,
                           boolean resolvePartyAlias, boolean resolveLocationAlias) {
        Contract copyOfContract = Json.fromJsonString(Json.toJsonString(contract), contract.getClass());
        // enrichment for party
        this.contractEnrichment(copyOfContract, enrichedAttributes, networkParticipantId,
            convertContainerCodes, resolvePartyAlias, resolveLocationAlias);

        log.info("enrichment completed for participantId : {} ", networkParticipantId);
        return copyOfContract;
    }


    public void contractEnrichment(Contract contract,
                                   EnrichedAttributes enrichedAttributes,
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
        packageEnrichment.enrichCargoLineOuterPackage(contract, enrichedAttributes, PackageTypeCodeType.EDI);

        // Equipment Enrichment
        equipmentEnrichment.enrichEquipments(contract, convertContainerCodes);
    }

}
