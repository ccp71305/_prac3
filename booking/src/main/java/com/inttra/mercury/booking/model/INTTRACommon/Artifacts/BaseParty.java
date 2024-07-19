package com.inttra.mercury.booking.model.INTTRACommon.Artifacts;

import java.util.ArrayList;
import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import com.inttra.mercury.booking.model.Common.Artifacts.Address;
import com.inttra.mercury.booking.model.Common.Artifacts.Contact;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRole;

import lombok.Data;
import lombok.NoArgsConstructor;

@DynamoDBDocument
@Data
@NoArgsConstructor
@JsonPropertyOrder({
    "partyINTTRACompanyId",
    "partyAlias",
    "partyName",
    "dunsNumber",
    "passThroughCode",
    "address",
    "contacts"
})
public abstract class BaseParty {

    @Size(min = 1, max = 35)
    private String partyINTTRACompanyId;

    @Size(max = 35)
    private String partyAlias;

    @Size(max = 35)
    private String partyName;

    @Size(max = 35)
    private String dunsNumber;

    @Size(max = 35)
    private String passThroughCode;

    @Valid
    private Address address;

    @Valid
    private List<Contact> contacts = new ArrayList<Contact>();
    
    @JsonIgnore
    private String partyScac;

    @JsonIgnore
    public void addContact(Contact contact) {
        if (this.contacts == null) {
            this.contacts = new ArrayList<Contact>();
        }
        this.contacts.add(contact);
    }

    @JsonIgnore
    public abstract PartyRole getPartyRole();

    @JsonIgnore
    public String getPartyId() {
        return partyINTTRACompanyId;
    }

    @Min(0)
    private String partyResolvedAlias;
}
