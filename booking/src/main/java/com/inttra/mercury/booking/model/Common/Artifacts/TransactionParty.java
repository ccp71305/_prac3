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
import com.inttra.mercury.booking.util.EnumValidator;
import com.inttra.mercury.booking.validation.ValidationContext;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.apache.commons.lang3.StringUtils;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

@Data
@DynamoDBDocument
public class TransactionParty implements Party {
    public static final String ERROR_999990 = "999990";
    public static final String ERROR_555555 = "555555";

    @JsonProperty
    @EnumValidator(enumType = PartyRole.class, message = ERROR_555555)
    @ApiModelProperty(required = true, value = "Party Role.") //TODO: whu not enum?
    private String partyRole;

    @Size(max = 35, message = ERROR_999990)
    @JsonProperty
    @ApiModelProperty(value = "Must be INTTRA Partner ID if provided. Booker and Carrier - must include partyINTTRACompanyId or partyAlias.")
    private String partyINTTRACompanyId;

    @Size(max = 35, message = ERROR_999990)
    @JsonProperty
    @ApiModelProperty(value = "Must be Alias defined in INTTRA Network if provided. Booker and Carrier - must include partyINTTRACompanyId or partyAlias.")
    private String partyAlias;

    @JsonProperty
    @DynamoDBIgnore
    private String partyName;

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
    @ApiModelProperty(value = "The contact at the specified party.")
    private List<Contact> contacts = new ArrayList<Contact>();

    @Valid
    private List<Document> requestedDocuments = new ArrayList<Document>();

    @Valid
    private List<Charge> charges = new ArrayList<>();

    @Min(0)
    private String partyResolvedAlias;
    
    @JsonIgnore
    private String partyScac;

    public TransactionParty(String partyRole, String partyINTTRACompanyId, String partyAlias, String partyName1, String partyName2, String dunsNumber, String passThroughCode, Address address, List<Contact> contacts, List<Document> requestedDocuments, List<Charge> charges, String partyResolvedAlias, String partyScac) {
        this.partyRole = partyRole;
        this.partyINTTRACompanyId = partyINTTRACompanyId;
        this.partyAlias = partyAlias;
        this.partyName = String.join("", Arrays.asList(partyName1, partyName2).stream().filter(Objects::nonNull).collect(Collectors.toList()));;
        this.partyName1 = partyName1;
        this.partyName2 = partyName2;
        this.dunsNumber = dunsNumber;
        this.passThroughCode = passThroughCode;
        this.address = address;
        this.contacts = contacts;
        this.requestedDocuments = requestedDocuments;
        this.charges = charges;
        this.partyResolvedAlias = partyResolvedAlias;
        this.partyScac = partyScac;
    }

    // Contructor for partyName this will be removed , once UI changes are completed
    public TransactionParty(String partyRole, String partyINTTRACompanyId, String partyAlias, String partyName, String dunsNumber, String passThroughCode, Address address, List<Contact> contacts, List<Document> requestedDocuments, List<Charge> charges, String partyResolvedAlias, String partyScac) {
        this.partyRole = partyRole;
        this.partyINTTRACompanyId = partyINTTRACompanyId;
        this.partyAlias = partyAlias;
        this.partyName = partyName;
        this.dunsNumber = dunsNumber;
        this.passThroughCode = passThroughCode;
        this.address = address;
        this.contacts = contacts;
        this.requestedDocuments = requestedDocuments;
        this.charges = charges;
        this.partyResolvedAlias = partyResolvedAlias;
        this.partyScac = partyScac;
    }

    public TransactionParty() {
    }

    public static TransactionPartyBuilder builder() {
        return new TransactionPartyBuilder();
    }

    @Override
    public String getPartyName() {
        if(StringUtils.isBlank(partyName1) && StringUtils.isNotBlank(partyName2)){
            String temp = partyName2;
            partyName1 = temp;
            partyName2 = "";
        }
        if(Strings.isNullOrEmpty(partyName)) {
            this.partyName = String.join("", Arrays.asList(partyName1, partyName2).stream().filter(Objects::nonNull).collect(Collectors.toList()));
        }
        return this.partyName;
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
                .filter(party -> party.calcPartyRole() != null && party.getPartyINTTRACompanyId()!= null && party.calcPartyRole() == transactionParty.calcPartyRole())
                .findFirst();
        return (resolvedParty.isPresent() && resolvedParty.get().getPartyId() != null);
    }

    /**
     * Used by email template
     */
    @JsonIgnore
    @DynamoDBIgnore
    public List<Contact> getInformationContacts() {
        if (contacts != null) {
          return this.contacts.stream()
              .filter(c -> c.getContactType() == ContactType.InformationContact)
              .collect(Collectors.toList());
        }
        return Collections.emptyList();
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

    @JsonIgnore
    @DynamoDBIgnore
    public List<Contact> getNotificationContacts() {
        if (contacts != null) {
            return this.contacts.stream()
                .filter(c -> c.getContactType() == ContactType.NotificationContact)
                .collect(Collectors.toList());
        }
        return Collections.emptyList();        
    }
    
    protected boolean canEqual(Object other) {
        return other instanceof TransactionParty;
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
