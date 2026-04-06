package com.inttra.mercury.booking.outbound.model;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBIgnore;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.inttra.mercury.booking.model.BookingState;
import com.inttra.mercury.booking.model.Common.Artifacts.TransactionParty;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRole;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import lombok.extern.slf4j.Slf4j;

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
@Slf4j
public class MultiVersionAttributes {
    private Map<String, List<TransactionParty>> partyMap = new HashMap<>();
    private Map<String, List<NotificationCollector>> notificationMap = new HashMap<>();
    
    @DynamoDBIgnore
    public boolean hasCodedParties() {
        return !partyMap.isEmpty() && checkForCodedParty();
    }
    
    @DynamoDBIgnore
    public boolean hasPushNotificationDetails() {
        return !notificationMap.isEmpty();
    }
    
    @DynamoDBIgnore
    public void addCodedParty(PartyRole role, TransactionParty party) {
        try {
            if (null != role && null != party) {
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
        }catch (Exception ex) {
            log.error("Exception when adding coded party to MVA for role {}, party name {}, party company id {}, exception message is {}",
                role, party.getPartyName(), party.getPartyINTTRACompanyId(), ex.getMessage());
            throw ex;
        }
    }
    
    @DynamoDBIgnore
    public void recordPushNotificationDetails(PartyRole role, TransactionParty party, BookingState state) {
        try {
            if (null != role && null != party && null != state) {
                List<String> pushEmails = party.getPushNotificationEmailAddresses();
    
                if (pushEmails != null && !pushEmails.isEmpty()) {
        
                    NotificationCollector notifyObj = new NotificationCollector();
                    notifyObj.setPushNTEmails(pushEmails);
                    notifyObj.setCarrierStatus(state.isCarrierStatus());
                    notifyObj.setPartyRole(role.toString());
                    notifyObj.setBookingState(state.name());
        
                    if (party.getPartyINTTRACompanyId() != null) {
                        notifyObj.setInttraCompanyId(party.getPartyINTTRACompanyId());
                    }
        
                    if (notificationMap.containsKey(role.toString())) {
                        // update existing party if party is non-coded
                        if (state.isCarrierStatus()) {
                            notificationMap.get(role.toString()).add(notifyObj);
                        } else {
                            // for customer statuses, we override previous version value if present for both coded and non-code parties
                            updatePushNotificationRecord(role, notifyObj, party.getPartyINTTRACompanyId() != null);
                        }
                    } else {
                        List<NotificationCollector> notifyList = new ArrayList<>();
                        notifyList.add(notifyObj);
                        notificationMap.put(role.toString(), notifyList);
                    }
                } // end if push emails not empty
            }
            
        }catch (Exception ex) {
            log.error("Exception when recording push notification details for role {}, party name {}, exception message is {}",
                role, party.getPartyName(), ex.getMessage());
            throw ex;
        }
    }
    
    private void updatePushNotificationRecord(PartyRole role, NotificationCollector newVersion, boolean isCodedParty) {
        NotificationCollector prevVersion = notificationMap.get(role.toString()).stream()
            .filter(p -> !p.isCarrierStatus())
            .filter(p -> isCodedParty == !StringUtils.isBlank(p.getInttraCompanyId()))
            .findFirst().orElse(null);
        
        if (prevVersion != null) {
            notificationMap.get(role.toString()).remove(prevVersion);
        }
        
        notificationMap.get(role.toString()).add(newVersion);
    }
    
    @DynamoDBIgnore
    public void addNonCodedParty(PartyRole role, TransactionParty party) {
        try {
            if (null != role && null != party) {
        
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
        }catch (Exception ex) {
            log.error("Exception when adding non-coded parties to MVA for role {}, party name {}, exception message is {}",
                role, party.getPartyName(), ex.getMessage());
            throw ex;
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
    
    @DynamoDBIgnore
    @JsonIgnore
    public long numOfPushNotificationRecords() {
        return notificationMap.values().size();
    }
    
    private boolean checkForPartyCompany(String role, TransactionParty aParty) {
        List<TransactionParty> partiesForRole = partyMap.get(role);
        boolean contains = partiesForRole.stream()
            .filter(Objects::nonNull)
            .anyMatch(party-> aParty.getPartyINTTRACompanyId().equalsIgnoreCase(party.getPartyINTTRACompanyId()));
        
        return contains;
    }
    
    @DynamoDBIgnore
    @JsonIgnore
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
    @JsonIgnore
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
    @JsonIgnore
    public Stream<NotificationCollector> getAllPushNotifications() {
        return notificationMap.values()
            .stream()
            .filter(Objects::nonNull)
            .flatMap(coll -> coll.stream())
            .filter(Objects::nonNull);
    }
    
    @DynamoDBIgnore
    @JsonIgnore
    public Stream<TransactionParty> getBooker() {
        return partyMap.getOrDefault(PartyRole.Booker.toString(), Collections.EMPTY_LIST).stream();
    }
    
    @DynamoDBIgnore
    public Stream<TransactionParty> getParty(PartyRole partyRole) {
        return partyMap.getOrDefault(partyRole.toString(), Collections.EMPTY_LIST).stream();
    }
    
    @DynamoDBIgnore
    @JsonIgnore
    public Stream<TransactionParty> getShipper() {
        return partyMap.getOrDefault(PartyRole.Shipper.toString(), Collections.EMPTY_LIST).stream();
    }
    
    @DynamoDBIgnore
    @JsonIgnore
    public Stream<TransactionParty> getForwarder() {
        return partyMap.getOrDefault(PartyRole.Forwarder.toString(), Collections.EMPTY_LIST).stream();
    }
    
    @DynamoDBIgnore
    @JsonIgnore
    public Stream<TransactionParty> getCarrier() {
        return partyMap.getOrDefault(PartyRole.Carrier.toString(), Collections.EMPTY_LIST).stream();
    }
    
    @DynamoDBIgnore
    @JsonIgnore
    public Stream<TransactionParty> getConsignee() {
        return partyMap.getOrDefault(PartyRole.Consignee.toString(), Collections.EMPTY_LIST).stream();
    }
    
    @DynamoDBIgnore
    @JsonIgnore
    public Stream<TransactionParty> getContractParty() {
        return partyMap.getOrDefault(PartyRole.ContractParty.toString(), Collections.EMPTY_LIST).stream();
    }
    
    @DynamoDBIgnore
    @JsonIgnore
    public Stream<TransactionParty> getFreightPayer() {
        return partyMap.getOrDefault(PartyRole.FreightPayer.toString(), Collections.EMPTY_LIST).stream();
    }
    
    @DynamoDBIgnore
    @JsonIgnore
    public Stream<TransactionParty> getMessageRecipient() {
        return partyMap.getOrDefault(PartyRole.MessageRecipient.toString(), Collections.EMPTY_LIST).stream();
    }
    
    @DynamoDBIgnore
    @JsonIgnore
    public Stream<TransactionParty> getMainNotifyParty() {
        return partyMap.getOrDefault(PartyRole.MainNotifyParty.toString(), Collections.EMPTY_LIST).stream();
    }
    
    @DynamoDBIgnore
    @JsonIgnore
    public Stream<TransactionParty> getFirstAdditionalNotifyParty() {
        return partyMap.getOrDefault(PartyRole.FirstAdditionalNotifyParty.toString(), Collections.EMPTY_LIST).stream();
    }
    
    @DynamoDBIgnore
    @JsonIgnore
    public Stream<TransactionParty> getSecondAdditionalNotifyParty() {
        return partyMap.getOrDefault(PartyRole.SecondAdditionalNotifyParty.toString(), Collections.EMPTY_LIST).stream();
    }
}
