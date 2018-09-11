package com.inttra.mercury.booking.outbound.services;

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
                           Integer networkParticipantId, boolean convertContainerCodes,
                           TransactionParty originalCarrier) {
        return enrich(contract, enrichedAttributes, networkParticipantId, convertContainerCodes, true, true, originalCarrier);
    }


    public Contract enrich(Contract contract, EnrichedAttributes enrichedAttributes,
                           Integer networkParticipantId, boolean convertContainerCodes,
                           boolean resolvePartyAlias, boolean resolveLocationAlias,
                           TransactionParty originalCarrier) {
        Contract copyOfContract = Json.fromJsonString(Json.toJsonString(contract), contract.getClass());

        // enrichment for party
        this.contractEnrichment(copyOfContract, enrichedAttributes, networkParticipantId,
            convertContainerCodes, resolvePartyAlias, resolveLocationAlias);

        if (originalCarrier != null) {
            replaceWithOriginalCarrier(originalCarrier, copyOfContract);
        }

        log.info("enrichment completed for participantId : {} ", networkParticipantId);
        return copyOfContract;
    }

    /**
     * For brand swap to replace outbound carrier with the proper carrier from history
     */
    private void replaceWithOriginalCarrier(TransactionParty carrier, Contract copyOfContract) {
        List<TransactionParty> parties = copyOfContract.getTransactionParties();
        if (parties != null) {
            for (int i=0; i<parties.size(); i++) {
                TransactionParty curr = parties.get(i);
                if (curr.getPartyRole().equals(PartyRole.Carrier.name())
                    && !curr.getPartyId().equals(carrier.getPartyId())) {

                    parties.set(i, carrier);
                    return;
                }
            }
        }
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
