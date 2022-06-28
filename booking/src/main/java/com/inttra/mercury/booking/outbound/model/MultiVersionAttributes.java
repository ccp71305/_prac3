package com.inttra.mercury.booking.outbound.model;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBIgnore;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.inttra.mercury.booking.model.Common.Artifacts.TransactionParty;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRole;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@JsonIgnoreProperties(ignoreUnknown = true)
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@DynamoDBDocument
public class MultiVersionAttributes {
    private Map<String, List<TransactionParty>> partyMap = new HashMap<>();
    
    @DynamoDBIgnore
    public boolean hasCodedParties() {
        return !partyMap.isEmpty() && checkForCodedParty();
    }
    
    @DynamoDBIgnore
    /**
     * the invariant here is that, if client code requests to add a TransactionParty to the 
     * MVA party map, with a non null Inttra Company id and non-empty push NT contact, for a given PartyRole, 
     * and there is already a TransactionParty in the map with the given role and non null Inttra Company 
     * id, then the previous entry is replaced with the new entry. 
     * Applicable in Customer status versions. For e.g a resolved Shipper TransactionParty push NT 
     * could be updated in an AMEND and in such cases, the latter TransactionParty needs to be persisted.
     *  
     */
    public void addCodedParty(PartyRole role, TransactionParty party) {
        if (null != party) {
            if (partyMap.containsKey(role.toString())) {
                if (party.getPartyINTTRACompanyId() != null && !checkForPartyCompany(role.toString(), party)) {
                    // new TransactionParty for the same role.
                    // e.g. a different Shipper or Forwarder could be added in subsequent customer versions
                    partyMap.get(role.toString()).add(party);
                } else {
                    // the same party exists in the map.
                    // Override the Party in the map only if the latest party has push notification address
                    if (party.getPartyINTTRACompanyId() != null && !party.getPushNotificationEmailAddresses().isEmpty()) {
                        TransactionParty targetParty = partyMap.get(role.toString()).stream()
                                .filter(p -> null != p.getPartyINTTRACompanyId() && p.getPartyINTTRACompanyId().equalsIgnoreCase(party.getPartyINTTRACompanyId()))
                                .findFirst().orElse(null);
                        if (targetParty != null)
                            partyMap.get(role.toString()).remove(targetParty);
                        partyMap.get(role.toString()).add(party);
                    }
                }
            } else {
                List<TransactionParty> partyToAdd = new ArrayList<>();
                partyToAdd.add(party);
                partyMap.put(role.toString(), partyToAdd);
            }
        }
    }
    
    @DynamoDBIgnore
    /**
     * The invariant here is that, if client code requests to add a TransactionParty to the 
     * MVA partyMap, with a non null Inttra Company id and non-empty push NT contact, for a given PartyRole,
     * then the TransactionParty is simply added to the List of TransactionParty for the given role.
     * Applicable in Carrier status versions, where the carrier Push NT is simply transaction in nature 
     * and need not be a) persisted and b) any Push NT parties present from Customer versions should 
     * not be over-ridden.
     * In such a case, where such a List of TransactionParty has size > 1, the customer version if 
     * present, will always be the first entry.
     */
    public void addCodedPartyWithoutOverride(PartyRole role, TransactionParty party) {
        if (null != party) {
            if (partyMap.containsKey(role.toString())) {
                if (party.getPartyINTTRACompanyId() != null
                    && checkForPartyCompany(role.toString(), party)
                    && !party.getPushNotificationEmailAddresses().isEmpty()) {
                    partyMap.get(role.toString()).add(party);
                }
            } else {
                List<TransactionParty> partyToAdd = new ArrayList<>();
                partyToAdd.add(party);
                partyMap.put(role.toString(), partyToAdd);
            }
        }
    }
    
    @DynamoDBIgnore
    /**
     * The invariant here, is that, if client code requests to add a TransactionParty to the 
     * MVA partyMap, with a null Inttra Company id and a non-empty Push NT contact, for a given PartyRole, 
     * and there is already a TransactionParty in the map with the given role and null Inttra Company 
     * id, then the previous entry is replaced with the new entry.
     * Applicable in Customer status versions. For e.g a MessageRecipient TransactionParty push NT 
     * could be updated in an AMEND and in such cases, the latter TransactionParty needs to be persisted.
     */
    public void addNonCodedParty(PartyRole role, TransactionParty party) {
        if(party != null) {
            if (partyMap.containsKey(role.toString())) {
                // Override the Party in the map only if the latest party has push notification address
                if (!party.getPushNotificationEmailAddresses().isEmpty()) {
                    TransactionParty targetParty = partyMap.get(role.toString()).stream()
                        .filter(p -> null == p.getPartyINTTRACompanyId())
                        .findFirst().orElse(null);
                    if (targetParty != null)
                        partyMap.get(role.toString()).remove(targetParty);
                    partyMap.get(role.toString()).add(party);
                }
            } else {
                List<TransactionParty> partyToAdd = new ArrayList<>();
                partyToAdd.add(party);
                partyMap.put(role.toString(), partyToAdd);
            }
        }
    }
    
    @DynamoDBIgnore
    /**
     * The invariant here is that, if client code requests to add a TransactionParty to the 
     * MVA partyMap, with a null Inttra Company id and a non-empty Push NT contact, for a given PartyRole,
     * then simply add the new TransactionParty to the List of TransactionParty for the given role. 
     * Applicable in Carrier status versions, where the carrier Push NT is simply transaction in nature 
     * and need not be a) persisted and b) any Push NT parties present from Customer versions should 
     * not be over-ridden.
     */
    public void addNonCodedPartyWithoutOverride(PartyRole role, TransactionParty party) {
        if(party != null) {
            if(partyMap.containsKey(role.toString())) {
                // No override, if the incoming party has Push NT, just add the party to the Map 
                if(!party.getPushNotificationEmailAddresses().isEmpty()) {
                    partyMap.get(role.toString()).add(party);
                }
            } else {
                List<TransactionParty> partyToAdd = new ArrayList<>();
                partyToAdd.add(party);
                partyMap.put(role.toString(), partyToAdd);
            }
        }
    }
    
    @DynamoDBIgnore
    public boolean checkForCodedParty() {
        Optional<TransactionParty> codedParty = partyMap.values()
            .stream()
            .filter(Objects::nonNull)
            .flatMap(coll -> coll.stream())
            .filter(Objects::nonNull)
            .filter(party -> party.getPartyINTTRACompanyId() != null)
            .findFirst();
        return codedParty.isPresent();            
    }

    @DynamoDBIgnore
    @JsonIgnore
    public long numberOfCodedParties() {
        return partyMap.values()
            .stream()
            .filter(Objects::nonNull)
            .flatMap(coll -> coll.stream())
            .filter(Objects::nonNull)
            .filter(party -> party.getPartyINTTRACompanyId() != null)
            .count();
    }
    
    @DynamoDBIgnore
    @JsonIgnore
    public long numberOfNonCodedParties() {
        return partyMap.values()
            .stream()
            .filter(Objects::nonNull)
            .flatMap(coll -> coll.stream())
            .filter(Objects::nonNull)
            .filter(party -> party.getPartyINTTRACompanyId() == null)
            .count();
    }
    
    @DynamoDBIgnore
    @JsonIgnore
    public long sizeForPartyRole(PartyRole role) {
        if(partyMap.containsKey(role.toString())) {
            return partyMap.values().stream()
                .filter(Objects::nonNull)
                .flatMap(coll -> coll.stream())
                .filter(Objects::nonNull)
                .filter(p -> role.toString().equalsIgnoreCase(p.getPartyRole()))
                .count();
        }
        return 0;
    }
    
    private boolean checkForPartyCompany(String role, TransactionParty aParty) {
        List<TransactionParty> partiesForRole = partyMap.get(role);
        boolean contains = partiesForRole.stream()
            .filter(Objects::nonNull)
            .anyMatch(party-> aParty.getPartyINTTRACompanyId().equalsIgnoreCase(party.getPartyINTTRACompanyId()));
        
        return contains;
    }
    
    @DynamoDBIgnore
    public Stream<TransactionParty> getAllParties() {
        List<TransactionParty> allParties = partyMap.values()
            .stream()
            .filter(Objects::nonNull)
            .flatMap(coll-> coll.stream())
            .filter(Objects::nonNull)
            .collect(Collectors.toList());
        
        return allParties.stream();
    }
    
    @DynamoDBIgnore
    public Stream<String> getAllPartyCompanyIds() {
        List<String> allParties = partyMap.values()
            .stream()
            .filter(Objects::nonNull)
            .flatMap(coll-> coll.stream())
            .filter(Objects::nonNull)
            .map(party-> party.getPartyINTTRACompanyId())
            .distinct()
            .collect(Collectors.toList());
        return allParties.stream();
    }
    
    @DynamoDBIgnore
    public Stream<TransactionParty> getAllCustomerStatusParties() {
        List<TransactionParty> custStatusParties = partyMap.values()
            .stream()
            .filter(Objects::nonNull)
            .filter(list -> list.size() > 1)
            .map(elem -> elem.get(0))            
            .filter(Objects::nonNull)
            .collect(Collectors.toList());
        
        return custStatusParties.stream();
    }
    
    @DynamoDBIgnore
    public Stream<TransactionParty> getBooker() {
        return partyMap.getOrDefault(PartyRole.Booker.toString(), Collections.EMPTY_LIST).stream();
    }
    
    @DynamoDBIgnore
    public Stream<TransactionParty> getParty(PartyRole partyRole) {
        return partyMap.getOrDefault(partyRole.toString(), Collections.EMPTY_LIST).stream();
    }
    
    @DynamoDBIgnore
    public Stream<TransactionParty> getShipper() {
        return partyMap.getOrDefault(PartyRole.Shipper.toString(), Collections.EMPTY_LIST).stream();
    }
    
    @DynamoDBIgnore
    public Stream<TransactionParty> getForwarder() {
        return partyMap.getOrDefault(PartyRole.Forwarder.toString(), Collections.EMPTY_LIST).stream();
    }
    
    @DynamoDBIgnore
    public Stream<TransactionParty> getCarrier() {
        return partyMap.getOrDefault(PartyRole.Carrier.toString(), Collections.EMPTY_LIST).stream();
    }
    
    @DynamoDBIgnore
    public Stream<TransactionParty> getConsignee() {
        return partyMap.getOrDefault(PartyRole.Consignee.toString(), Collections.EMPTY_LIST).stream();
    }
    
    @DynamoDBIgnore
    public Stream<TransactionParty> getContractParty() {
        return partyMap.getOrDefault(PartyRole.ContractParty.toString(), Collections.EMPTY_LIST).stream();
    }
    
    @DynamoDBIgnore
    public Stream<TransactionParty> getFreightPayer() {
        return partyMap.getOrDefault(PartyRole.FreightPayer.toString(), Collections.EMPTY_LIST).stream();
    }
    
    @DynamoDBIgnore
    public Stream<TransactionParty> getMessageRecipient() {
        return partyMap.getOrDefault(PartyRole.MessageRecipient.toString(), Collections.EMPTY_LIST).stream();
    }
    
    @DynamoDBIgnore
    public Stream<TransactionParty> getMainNotifyParty() {
        return partyMap.getOrDefault(PartyRole.MainNotifyParty.toString(), Collections.EMPTY_LIST).stream();
    }
    
    @DynamoDBIgnore
    public Stream<TransactionParty> getFirstAdditionalNotifyParty() {
        return partyMap.getOrDefault(PartyRole.FirstAdditionalNotifyParty.toString(), Collections.EMPTY_LIST).stream();
    }
    
    @DynamoDBIgnore
    public Stream<TransactionParty> getSecondAdditionalNotifyParty() {
        return partyMap.getOrDefault(PartyRole.SecondAdditionalNotifyParty.toString(), Collections.EMPTY_LIST).stream();
    }
}
