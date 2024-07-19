package com.inttra.mercury.booking.networkservices.participant;

import com.inttra.mercury.booking.model.BookingState;
import com.inttra.mercury.booking.model.Common.Artifacts.NetworkParticipant;
import com.inttra.mercury.booking.model.Common.Artifacts.TransactionParty;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRole;
import com.inttra.mercury.booking.model.Party;
import com.inttra.mercury.booking.networkservices.participant.model.ParticipantHierarchy;
import com.inttra.mercury.booking.networkservices.partnerships.PartnershipService;
import com.inttra.mercury.booking.validation.ValidationContext;
import lombok.extern.slf4j.Slf4j;

import jakarta.inject.Inject;
import jakarta.inject.Singleton;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Response;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@Singleton
@Slf4j
public class SubmitterPartyValidator {
    
    private final NetworkParticipantService networkParticipantService;
    private final PartnershipService partnershipService;
    
    @Inject
    public SubmitterPartyValidator(NetworkParticipantService networkParticipantService, PartnershipService partnershipService){
        this.networkParticipantService = networkParticipantService;
        this.partnershipService = partnershipService;
    }
    
    public boolean submitterPartyInHierarchy(ValidationContext context) {        
        if(!isActorSameAsBooker(context)) {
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
                // a child participant company can submit booking for a parent. 
                // so if the submitter party is a child in hierarchy, include its parent participant's inttracompany id
                NetworkParticipant globalParent = networkParticipantService.getByNetworkParticipantId(submitterParty.getGlobalParentId())
                    .orElseThrow(() -> new IllegalArgumentException("Network Participant not found for Global Parent having NP id = "+submitterParty.getGlobalParentId() +
                        " of Submitter Party having CompanyId =" +submitterParty.getInttraCompanyId()));
                
                companies.add(globalParent.getInttraCompanyId());
                return matchParties(context, companies);
            }
        }else{
            // submitter party is same as booker. so align with BookingAuthorizer checkCounterpartyAccess 
            return context.getBooking() != null ? context.getBooking().calcState() == BookingState.REQUEST : true;                 
        }
    }
    
    public boolean submitterPartyInPartnershipRelation(ValidationContext context){
        if(!isActorSameAsBooker(context)){
            try {
                NetworkParticipant submitterParty = networkParticipantService.getByInttraCompanyId(context.getActor().getCompanyId().toString())
                    .orElseThrow(() -> new IllegalArgumentException("Network Participant not found for actor" + context.getActor().getCompanyId()));
                
                Set<String> companies = partnershipService.getPartnershipParticipants(submitterParty.getId()).stream()
                    .filter(Objects::nonNull)
                    .map(x -> x.getInttraCompanyId())
                    .collect(Collectors.toSet());
                return matchParties(context, companies);
            } catch (WebApplicationException ex) {                
                if(ex.getResponse().getStatusInfo().toEnum() == Response.Status.NOT_FOUND)
                    return false; //Network API throws WebApplicationException when Response.Status.NOT_FOUND
                else throw ex;
            }
        }else{
            // submitter party is same as booker. so align with BookingAuthorizer checkCounterpartyAccess 
            return context.getBooking() != null ? context.getBooking().calcState() == BookingState.REQUEST : true;
        }        
    }
    
    private boolean isActorSameAsBooker(ValidationContext context){
        
        if(context.getActor().getCompanyId() == null) throw new IllegalStateException("Actor Principal's company not found"); // not likely, safeguard
        String actorCompany = context.getActor().getCompanyId().toString();
        
        Collection<TransactionParty> resolvedParties = context.getResolvedParties().values();
        TransactionParty booker = calcBookerParty(resolvedParties); 
        
        String bookerId = context.getBooking() == null ? (booker != null ? booker.getPartyId() : null) : context.getBooker().getPartyId();
        
        if (bookerId == null) throw new IllegalStateException("Booker id not found in request"); // not likely to happen. just a sageguard
        return actorCompany.equalsIgnoreCase(bookerId);
    }
    
    private TransactionParty calcBookerParty(Collection<TransactionParty> parties){
        return parties
            .stream()
            .filter(Objects::nonNull)
            .filter(party -> party.calcPartyRole().equals(PartyRole.Booker))
            .findFirst()
            .orElse(null);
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
            companyIds.retainAll(counterPartyOrgIds);
            return !companyIds.isEmpty();
        } else {
            Set<String> resolvedPartyOrgIds = context.getResolvedParties().values()
                .stream()
                .filter(Objects::nonNull)
                .filter(e -> e.getPartyRole().equalsIgnoreCase(PartyRole.Booker.name())
                    || e.getPartyRole().equalsIgnoreCase(PartyRole.Shipper.name())
                    || e.getPartyRole().equalsIgnoreCase(PartyRole.Forwarder.name()))
                .map(Party::getPartyId)
                .collect(Collectors.toSet());
            companyIds.retainAll(resolvedPartyOrgIds);
            return !companyIds.isEmpty();
        }
    }
} // EOF
