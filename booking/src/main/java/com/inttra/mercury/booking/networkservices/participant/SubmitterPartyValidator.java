package com.inttra.mercury.booking.networkservices.participant;

import com.inttra.mercury.booking.model.Common.Artifacts.NetworkParticipant;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRole;
import com.inttra.mercury.booking.model.Party;
import com.inttra.mercury.booking.networkservices.participant.model.ParticipantHierarchy;
import com.inttra.mercury.booking.validation.ValidationContext;
import lombok.extern.slf4j.Slf4j;

import javax.inject.Inject;
import javax.inject.Singleton;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@Singleton
@Slf4j
public class SubmitterPartyValidator {
    
    private NetworkParticipantService networkParticipantService;
    
    @Inject
    public SubmitterPartyValidator(NetworkParticipantService networkParticipantService){
        this.networkParticipantService = networkParticipantService;
    }
    
    public boolean submitterPartyInHierarchy(ValidationContext context) {        

            NetworkParticipant submitterParty = networkParticipantService.getByInttraCompanyId(context.getActor().getCompanyId().toString())
                .orElseThrow(() -> new IllegalArgumentException("Network Participant not found for actor" + context.getActor().getCompanyId()));
    
            Set<String> companies;
            if (submitterParty.getGlobalParentId() == null) {
                // submitter party is parent in hierarchy
                companies = resolveParent(submitterParty);
                return matchParties(context, companies);
            } else {
                // submitter party has a global parent. it is a child in hierarchy  
                companies = resolveChild(submitterParty);
                return matchParties(context, companies);
            }
    }
    
    private Set<String> resolveParent(NetworkParticipant participant){
        Optional<List<ParticipantHierarchy>> participantHierarchies = networkParticipantService.getAllChildren(participant.getInttraCompanyId());
        return participantHierarchies.map(hierarchies -> hierarchies.stream()
            .filter(Objects::nonNull)
            .map(ParticipantHierarchy::getChildInttraCompanyId)
            .map(String::valueOf)
            .collect(Collectors.toSet()))
            .orElse(new HashSet<>());
    }
    
    private Set<String> resolveChild(NetworkParticipant participant){
        return networkParticipantService.getParticipantsByParentId(participant.getGlobalParentId())
            .stream()
            .map(e -> e.getInttraCompanyId())
            .collect(Collectors.toSet());        
    }
    
    private boolean matchParties(ValidationContext context, Set<String> companyIds) {
        if (context.getBooking() != null) {
            Set<String> counterPartyOrgIds = context.getBooking()
                .calcValidRequestParties()
                .stream()
                .map(Party::getPartyId)
                .collect(Collectors.toSet());
            counterPartyOrgIds.retainAll(companyIds);
            return !counterPartyOrgIds.isEmpty();
        } else {
            Set<String> resolvedPartyOrgIds = context.getResolvedParties().values()
                .stream()
                .filter(Objects::nonNull)
                .filter(e -> e.getPartyRole().equalsIgnoreCase(PartyRole.Booker.name())
                    || e.getPartyRole().equalsIgnoreCase(PartyRole.Shipper.name())
                    || e.getPartyRole().equalsIgnoreCase(PartyRole.Forwarder.name()))
                .map(Party::getPartyId)
                .collect(Collectors.toSet());
            resolvedPartyOrgIds.retainAll(companyIds);
            return !resolvedPartyOrgIds.retainAll(companyIds);
        }
    }
} // EOF
