package com.inttra.mercury.booking.model.Common.Artifacts;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBIgnore;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.google.common.base.Strings;
import com.inttra.mercury.booking.model.Common.Types.ContactType;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.Document;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRole;
import com.inttra.mercury.booking.model.Party;
import com.inttra.mercury.booking.validation.ValidationContext;
import java.util.Arrays;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.Valid;
import javax.validation.constraints.Min;
import javax.validation.constraints.Size;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import org.omg.CORBA.Environment;

import static java.util.stream.Collectors.joining;

@Data
@DynamoDBDocument
@NoArgsConstructor
@AllArgsConstructor
public class TransactionParty implements Party {
    public static final String ERROR_999990 = "999990";

    @JsonProperty
    private String partyRole;

    @Size(max = 35, message = ERROR_999990)
    @JsonProperty
    private String partyINTTRACompanyId;

    @Size(max = 35, message = ERROR_999990)
    @JsonProperty
    private String partyAlias;

    @Size(max = 35, message = ERROR_999990)
    @JsonProperty
    private String partyName1;

    @Size(max = 35, message = ERROR_999990)
    @JsonProperty
    private String partyName2;

    @Size(max = 35, message = ERROR_999990)
    @JsonProperty
    private String dunsNumber;

    @Size(max = 35, message = ERROR_999990)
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

    @Valid
    private List<Charge> charges = new ArrayList<>();


    @Min(0)
    private String partyResolvedAlias;
    
    @JsonIgnore
    private String partyScac;

    @JsonIgnore
    @Override
    public String getPartyName() {
        return String.join(" ", Arrays.asList(Strings.nullToEmpty(partyName1), Strings.nullToEmpty(partyName2)));
    }

    @JsonIgnore
    public void setPartyNameABC(String partyName) {
        String[] partyNames = partyName.split("[\\r\\n]+");
        if(partyNames != null && partyNames.length >= 1) {
            partyName1 = partyNames[0];
        }
        if(partyNames != null && partyNames.length >= 2) {
            partyName2 = partyNames[1];
        }
    }

    public static TransactionPartyBuilder builder() {
        return new TransactionPartyBuilder();
    }

    public void addRequestedDocument(Document document) {
        if (this.requestedDocuments == null) {
            this.requestedDocuments = new ArrayList<Document>();
        }

        this.requestedDocuments.add(document);
    }

    public void addContact(Contact contact) {
        if (this.contacts == null) {
            this.contacts = new ArrayList<Contact>();
        }
        this.contacts.add(contact);
    }

    @Override
    public PartyRole calcPartyRole() {
        try {
            return PartyRole.valueOf(partyRole);
        } catch (RuntimeException e) {
            return null;
        }
    }

    @JsonIgnore
    public String getPartyId() {
        return partyINTTRACompanyId;
    }

    public void setRole(PartyRole partyRole){
        this.partyRole = partyRole.toString();
    }

    public void setPartyId(String id) {
        this.partyINTTRACompanyId = id;
    }

    @JsonIgnore
    public boolean isResolvedParty(TransactionParty transactionParty, ValidationContext context) {
        Optional<TransactionParty> resolvedParty = context.getResolvedParties().values().stream()
                .filter(party -> party.calcPartyRole() != null && party.calcPartyRole() == transactionParty.calcPartyRole())
                .findFirst();
        return (resolvedParty.isPresent() && resolvedParty.get().getPartyId() != null);
    }

    /**
     * Used by email template
     */
    @JsonIgnore
    @DynamoDBIgnore
    public List<Contact> getInformationContacts() {
        return this.contacts.stream()
            .filter(c -> c.getContactType() == ContactType.InformationContact)
            .collect(Collectors.toList());
    }

    @JsonIgnore
    @DynamoDBIgnore
    public List<String> getPushNotificationEmailAddresses() {
        if (contacts != null) {
            return this.contacts.stream().filter(contact -> ContactType.NotificationContact.equals(contact.getContactType()))
                .map(Contact::getEmails).filter(Objects::nonNull).flatMap(List::stream)
                .collect(Collectors.toList());
        }
        return Collections.emptyList();
    }

    public static class TransactionPartyBuilder {
        protected String partyRole;
        protected String partyINTTRACompanyId;
        protected String partyAlias;
        protected String partyName1;
        protected String partyName2;
        protected String dunsNumber;
        protected String passThroughCode;
        protected Address address;
        protected List<Contact> contacts = new ArrayList<>();;
        protected List<Document> requestedDocuments = new ArrayList<>();;
        protected List<Charge> charges = new ArrayList<>();;
        protected String partyResolvedAlias;
        protected String partyScac;

        protected TransactionPartyBuilder() {
        }

        public TransactionParty.TransactionPartyBuilder partyRole(String partyRole) {
            this.partyRole = partyRole;
            return this;
        }

        public TransactionParty.TransactionPartyBuilder partyINTTRACompanyId(String partyINTTRACompanyId) {
            this.partyINTTRACompanyId = partyINTTRACompanyId;
            return this;
        }

        public TransactionParty.TransactionPartyBuilder partyAlias(String partyAlias) {
            this.partyAlias = partyAlias;
            return this;
        }

        public TransactionParty.TransactionPartyBuilder partyName1(String partyName1) {
            this.partyName1 = partyName1;
            return this;
        }

        public TransactionParty.TransactionPartyBuilder partyName2(String partyName2) {
            this.partyName2 = partyName2;
            return this;
        }

        public TransactionParty.TransactionPartyBuilder dunsNumber(String dunsNumber) {
            this.dunsNumber = dunsNumber;
            return this;
        }

        public TransactionParty.TransactionPartyBuilder passThroughCode(String passThroughCode) {
            this.passThroughCode = passThroughCode;
            return this;
        }

        public TransactionParty.TransactionPartyBuilder address(Address address) {
            this.address = address;
            return this;
        }

        public TransactionParty.TransactionPartyBuilder contacts(List<Contact> contacts) {
            this.contacts = contacts;
            return this;
        }

        public TransactionParty.TransactionPartyBuilder requestedDocuments(List<Document> requestedDocuments) {
            this.requestedDocuments = requestedDocuments;
            return this;
        }

        public TransactionParty.TransactionPartyBuilder charges(List<Charge> charges) {
            this.charges = charges;
            return this;
        }

        public TransactionParty.TransactionPartyBuilder partyResolvedAlias(String partyResolvedAlias) {
            this.partyResolvedAlias = partyResolvedAlias;
            return this;
        }

        public TransactionParty.TransactionPartyBuilder partyScac(String partyScac) {
            this.partyScac = partyScac;
            return this;
        }

        public TransactionParty build() {
            return new TransactionParty(partyRole, partyINTTRACompanyId, partyAlias, partyName1, partyName2, dunsNumber, passThroughCode, address, contacts, requestedDocuments, charges, partyResolvedAlias, partyScac);
        }

        public String toString() {
            return "com.inttra.mercury.booking.model.Common.Artifacts.TransactionParty.TransactionPartyBuilder(partyRole=" + this.partyRole + ", partyINTTRACompanyId=" + this.partyINTTRACompanyId + ", partyAlias=" + this.partyAlias + ", partyName1=" + this.partyName1 + ", partyName2=" + this.partyName2 + ", dunsNumber=" + this.dunsNumber + ", passThroughCode=" + this.passThroughCode + ", address=" + this.address + ", contacts=" + this.contacts + ", requestedDocuments=" + this.requestedDocuments + ", charges=" + this.charges + ", partyResolvedAlias=" + this.partyResolvedAlias + ", partyScac=" + this.partyScac + ")";
        }

    }
}
