package com.inttra.mercury.booking.model.Common.Artifacts;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.Document;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRole;
import com.inttra.mercury.booking.model.Party;
import com.inttra.mercury.booking.model.request.types.BRTransactionPartyRole;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import javax.validation.Valid;
import javax.validation.constraints.Min;
import javax.validation.constraints.Size;

import com.inttra.mercury.booking.validation.ValidationContext;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@DynamoDBDocument
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class TransactionParty implements Party{

    @JsonProperty
    private String partyRole;

    @Size(min = 1, max = 35)
    @JsonProperty
    private String partyINTTRACompanyId;

    @Size(max = 35)
    @JsonProperty
    private String partyAlias;

    @Size(max = 35)
    @JsonProperty
    private String partyName;

    @Size(max = 35)
    @JsonProperty
    private String dunsNumber;

    @Size(max = 35)
    @JsonProperty
    private String passThroughCode;

    @Valid
    @JsonProperty
    private Address address;

    @Valid
    @JsonProperty
    private List<Contact> contacts = new ArrayList<Contact>();

    @Valid
    private List<Document> requestedDocuments = new ArrayList<Document>();

    @Min(0)
    private String partyResolvedAlias;
    
    private String partyScac;
    
    public TransactionParty(PartyRole partyRole, String partyName) {
    	this.partyRole = partyRole.toString();
    	this.partyName = partyName;
    }

    @JsonIgnore
    public void addRequestedDocument(Document document) {
        if (this.requestedDocuments == null) {
            this.requestedDocuments = new ArrayList<Document>();
        }

        this.requestedDocuments.add(document);
    }

    @JsonIgnore
    public void addContact(Contact contact) {
        if (this.contacts == null) {
            this.contacts = new ArrayList<Contact>();
        }
        this.contacts.add(contact);
    }

    public PartyRole getPartyRole() {
        return Arrays.stream(PartyRole.values())
            .filter(value -> value.toString().equalsIgnoreCase(this.partyRole))
            .findFirst()
            .orElse(null);
    }

    @JsonIgnore
    public String getPartyId() {
        return partyINTTRACompanyId;
    }

    public TransactionParty(String inttraCompanyId, PartyRole role) {
        this.setPartyINTTRACompanyId(inttraCompanyId);
        this.setPartyRole(role.toString());
    }

    public void setRole(PartyRole partyRole){
        this.partyRole = partyRole.toString();
    }

    @JsonIgnore
    public boolean isResolvedParty(TransactionParty transactionParty, ValidationContext context) {
        Optional<Party> resolvedParty = context.getResolvedParties().values().stream()
                .filter(party -> party.getPartyRole() != null && party.getPartyRole() == transactionParty.getPartyRole())
                .findFirst();
        return (resolvedParty.isPresent() && resolvedParty.get().getPartyId() != null);
    }
}
